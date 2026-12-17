/*
 * Copyright (c) 2019 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl;

import static org.mybatis.dynamic.sql.SqlBuilder.*;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import ch.ethz.seb.sebserver.gbl.model.session.ScreenProctoringGroup;
import ch.ethz.seb.sebserver.webservice.servicelayer.session.impl.ExamSessionCacheService;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.mybatis.dynamic.sql.dsl.SelectDSL;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ch.ethz.seb.sebserver.gbl.Constants;
import ch.ethz.seb.sebserver.gbl.api.API.BulkActionType;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.EntityDependency;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.exam.Exam;
import ch.ethz.seb.sebserver.gbl.model.session.ClientConnection;
import ch.ethz.seb.sebserver.gbl.model.session.ClientConnection.ConnectionStatus;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.gbl.util.Utils;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.ClientConnectionTokenMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientConnectionRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientConnectionRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientEventRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientEventRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientIndicatorRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientIndicatorRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientInstructionRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientInstructionRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientNotificationRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientNotificationRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.InstitutionRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ClientConnectionRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.impl.BulkAction;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ClientConnectionDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.DAOLoggingSupport;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.TransactionHandler;

@Lazy
@Component
public class ClientConnectionDAOImpl implements ClientConnectionDAO {

    private final ClientConnectionRecordMapper clientConnectionRecordMapper;
    private final ClientEventRecordMapper clientEventRecordMapper;
    private final ClientInstructionRecordMapper clientInstructionRecordMapper;
    private final ClientIndicatorRecordMapper clientIndicatorRecordMapper;
    private final ClientNotificationRecordMapper clientNotificationRecordMapper;
    private final ClientConnectionTokenMapper clientConnectionMinMapper;
    private final CacheManager cacheManager;

    protected ClientConnectionDAOImpl(
            final ClientConnectionRecordMapper clientConnectionRecordMapper,
            final ClientEventRecordMapper clientEventRecordMapper,
            final ClientInstructionRecordMapper clientInstructionRecordMapper,
            final ClientIndicatorRecordMapper clientIndicatorRecordMapper,
            final ClientNotificationRecordMapper clientNotificationRecordMapper,
            final ClientConnectionTokenMapper clientConnectionMinMapper,
            final CacheManager cacheManager) {

        this.clientConnectionRecordMapper = clientConnectionRecordMapper;
        this.clientEventRecordMapper = clientEventRecordMapper;
        this.clientInstructionRecordMapper = clientInstructionRecordMapper;
        this.clientIndicatorRecordMapper = clientIndicatorRecordMapper;
        this.clientNotificationRecordMapper = clientNotificationRecordMapper;
        this.clientConnectionMinMapper = clientConnectionMinMapper;
        this.cacheManager = cacheManager;
    }

    @Override
    public EntityType entityType() {
        return EntityType.CLIENT_CONNECTION;
    }

    @Override
    @Transactional(readOnly = true)
    public Result<ClientConnection> byPK(final Long id) {
        return recordById(id)
                .flatMap(ClientConnectionDAOImpl::toDomainModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ClientConnection>> allMatching(
            final FilterMap filterMap,
            final Predicate<ClientConnection> predicate) {

        return Result.tryCatch(() -> this.clientConnectionRecordMapper.select(c -> {
            SelectDSL.QueryExpressionWhereBuilder whereClause =
                    (filterMap.getBoolean(FilterMap.ATTR_ADD_INSITUTION_JOIN))
                            ? c
                                    .join(InstitutionRecordDynamicSqlSupport.institutionRecord)
                                    .on(InstitutionRecordDynamicSqlSupport.id,
                                            SqlBuilder.isEqualTo(ClientConnectionRecordDynamicSqlSupport.institutionId))
                                    .where(
                                            ClientConnectionRecordDynamicSqlSupport.institutionId,
                                            isEqualToWhenPresent(filterMap.getInstitutionId()))

                            : c
                                    .where(
                                            ClientConnectionRecordDynamicSqlSupport.institutionId,
                                            isEqualToWhenPresent(filterMap.getInstitutionId()));

            if (filterMap.contains(ClientConnection.FILTER_ATTR_INFO)) {
                whereClause = whereClause
                        .and(
                                ClientConnectionRecordDynamicSqlSupport.clientVersion,
                                isLike(filterMap.getSQLWildcard(ClientConnection.FILTER_ATTR_INFO)),
                                or(
                                        ClientConnectionRecordDynamicSqlSupport.clientOsName,
                                        isLike(filterMap.getSQLWildcard(ClientConnection.FILTER_ATTR_INFO)),
                                        or(
                                                ClientConnectionRecordDynamicSqlSupport.clientAddress,
                                                isLike(filterMap.getSQLWildcard(ClientConnection.FILTER_ATTR_INFO))
                                                )
                                )
                        );
            }

            return whereClause
                    .and(
                            ClientConnectionRecordDynamicSqlSupport.connectionToken,
                            isInWhenPresent(filterMap.getClientConnectionTokenList()))
                    .and(
                            ClientConnectionRecordDynamicSqlSupport.examId,
                            isEqualToWhenPresent(filterMap.getClientConnectionExamId()))
                    .and(
                            ClientConnectionRecordDynamicSqlSupport.status,
                            isEqualToWhenPresent(filterMap.getClientConnectionStatus()))
                    .and(
                            ClientConnectionRecordDynamicSqlSupport.examUserSessionId,
                            isLikeWhenPresent(filterMap.getClientConnectionUserId()))
                    .and(
                            ClientConnectionRecordDynamicSqlSupport.clientAddress,
                            isLikeWhenPresent(filterMap.getClientConnectionIPAddress()));
        })
                .stream()
                .map(ClientConnectionDAOImpl::toDomainModel)
                .flatMap(DAOLoggingSupport::logAndSkipOnError)
                .filter(predicate)
                .collect(Collectors.toList()));
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ClientConnection>> allOf(final Set<Long> pks) {
        if (pks == null || pks.isEmpty()) {
            return Result.of(Collections.emptyList());
        }
        return Result.tryCatch(() -> this.clientConnectionRecordMapper
                .select(c -> c.where(ClientConnectionRecordDynamicSqlSupport.id, SqlBuilder.isIn(new ArrayList<>(pks))))
                .stream()
                .map(ClientConnectionDAOImpl::toDomainModel)
                .flatMap(DAOLoggingSupport::logAndSkipOnError)
                .collect(Collectors.toList()));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = CONNECTION_TOKENS_CACHE,
            key = "#examId",
            unless = "#result.hasError()")
    public Result<Collection<String>> getConnectionTokens(final Long examId) {
        return Result.tryCatch(() -> this.clientConnectionMinMapper
                .selectByExample()
                .where(
                        ClientConnectionRecordDynamicSqlSupport.examId,
                        SqlBuilder.isEqualTo(examId))
                .build()
                .execute()
                .stream()
                .map(ClientConnectionTokenMapper.ClientConnectionTokenRecord::connection_token)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList()));
    }

    @CacheEvict(
            cacheNames = CONNECTION_TOKENS_CACHE,
            key = "#examId")
    public void evictConnectionTokenCache(final Long examId) {
        if (log.isTraceEnabled()) {
            log.debug("Evict SEB connection tokens for exam: {}", examId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<String>> getActiveConnectionTokens(final Long examId) {
        return Result.tryCatch(() -> this.clientConnectionMinMapper
                .selectByExample()
                .where(
                        ClientConnectionRecordDynamicSqlSupport.examId,
                        SqlBuilder.isEqualTo(examId))
                .and(
                        ClientConnectionRecordDynamicSqlSupport.status,
                        SqlBuilder.isEqualTo(ConnectionStatus.ACTIVE.name()))
                .build()
                .execute()
                .stream()
                .map(ClientConnectionTokenMapper.ClientConnectionTokenRecord::connection_token)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList()));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasActiveSEBConnections(final Long examId) {
        try {
            return this.clientConnectionRecordMapper
                    .count(c -> c.where(
                            ClientConnectionRecordDynamicSqlSupport.examId,
                            SqlBuilder.isEqualTo(examId))
                    .and(
                            ClientConnectionRecordDynamicSqlSupport.status,
                            SqlBuilder.isEqualTo(ConnectionStatus.ACTIVE.name()))) > 0;
        } catch (final Exception e) {
            return true;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<String>> getAllActiveConnectionTokens(final Long examId) {
        return Result.tryCatch(() -> this.clientConnectionMinMapper
                .selectByExample()
                .where(
                        ClientConnectionRecordDynamicSqlSupport.examId,
                        SqlBuilder.isEqualTo(examId))
                .and(
                        ClientConnectionRecordDynamicSqlSupport.status,
                        SqlBuilder.isIn(ClientConnection.ACTIVE_STATES))
                .build()
                .execute()
                .stream()
                .map(ClientConnectionTokenMapper.ClientConnectionTokenRecord::connection_token)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList()));
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<String>> getInactiveConnectionTokens(final Set<String> connectionTokens) {
        return Result.tryCatch(() -> {
            if (connectionTokens == null || connectionTokens.isEmpty()) {
                return Collections.emptyList();
            }
            return this.clientConnectionRecordMapper
                    .select(c -> c.where(
                            ClientConnectionRecordDynamicSqlSupport.connectionToken,
                            SqlBuilder.isIn(new ArrayList<>(connectionTokens)))
                    .and(ClientConnectionRecordDynamicSqlSupport.status, isNotEqualTo(ConnectionStatus.ACTIVE.name()))
                    .and(
                            ClientConnectionRecordDynamicSqlSupport.status,
                            isNotEqualTo(ConnectionStatus.READY.name()))
                    .and(ClientConnectionRecordDynamicSqlSupport.status,
                            isNotEqualTo(ConnectionStatus.CONNECTION_REQUESTED.name())))
                    .stream()
                    .map(ClientConnectionRecord::getConnectionToken)
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional
    public Result<ClientConnection> createNew(final ClientConnection data) {
        return Result.tryCatch(() -> {

            final long millisecondsNow = Utils.getMillisecondsNow();
            // NOTE: we use nanoseconds here to get a better precision to better avoid
            //       same value of real concurrent calls on distributed systems
            final long nanosecondsNow = System.nanoTime();
            final ClientConnectionRecord newRecord = new ClientConnectionRecord(
                    null,
                    data.institutionId,
                    data.examId,
                    ConnectionStatus.CONNECTION_REQUESTED.name(),
                    data.connectionToken,
                    data.userSessionId,
                    data.clientAddress,
                    data.sebClientUserId,
                    BooleanUtils.toInteger(data.vdi, 1, 0, 0),
                    data.vdiPairToken,
                    millisecondsNow,
                    nanosecondsNow,
                    data.screenProctoringGroupId,
                    (byte) 0,
                    data.remoteProctoringRoomId,
                    0,
                    Utils.truncateText(data.sebMachineName, 255),
                    Utils.truncateText(data.sebOSName, 255),
                    Utils.truncateText(data.sebVersion, 255),
                    Utils.toByte(data.securityCheckGranted),
                    data.ask,
                    Utils.toByte(data.clientVersionGranted));

            this.clientConnectionRecordMapper.insert(newRecord);
            return newRecord;
        })
                .flatMap(ClientConnectionDAOImpl::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<ClientConnection> save(final ClientConnection data) {
        return Result.tryCatch(() -> {

            final Integer proctoringUpdate = BooleanUtils.isTrue(data.remoteProctoringRoomUpdate) ? 1 : null;
            final Byte spsUpdate = BooleanUtils.isTrue(data.screenProctoringGroupUpdate) ? (byte) 1 : null;

            // NOTE: we use nanoseconds here to get a better precision to better avoid
            //       same value of real concurrent calls on distributed systems
            final long nanosecondsNow = System.nanoTime();
            final ClientConnectionRecord updateRecord = new ClientConnectionRecord(
                    data.id,
                    null,
                    data.examId,
                    data.status != null ? data.status.name() : null,
                    null,
                    data.userSessionId,
                    data.clientAddress,
                    data.sebClientUserId,
                    BooleanUtils.toInteger(data.vdi, 1, 0, 0),
                    data.vdiPairToken,
                    null,
                    nanosecondsNow,
                    null,
                    spsUpdate,
                    null,
                    proctoringUpdate,
                    Utils.truncateText(data.sebMachineName, 255),
                    Utils.truncateText(data.sebOSName, 255),
                    Utils.truncateText(data.sebVersion, 255),
                    Utils.toByte(data.securityCheckGranted),
                    data.ask,
                    Utils.toByte(data.clientVersionGranted));

            this.clientConnectionRecordMapper.updateByPrimaryKeySelective(updateRecord);
            return this.clientConnectionRecordMapper.selectByPrimaryKey(data.id)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            EntityType.CLIENT_CONNECTION,
                            String.valueOf(data.id)));
        })
                .flatMap(ClientConnectionDAOImpl::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<Boolean> saveSecurityCheckStatus(final Long connectionId, final Boolean checkStatus) {
        return Result.tryCatch(() -> {

            // NOTE: we use nanoseconds here to get a better precision to better avoid
            //       same value of real concurrent calls on distributed systems
            final long nanosecondsNow = System.nanoTime();
            this.clientConnectionRecordMapper.update(c -> c
                    .set(ClientConnectionRecordDynamicSqlSupport.securityCheckGranted)
                    .equalToOrNull(Utils.toByte(checkStatus))
                    .set(ClientConnectionRecordDynamicSqlSupport.updateTime)
                    .equalTo(nanosecondsNow)
                    .where(ClientConnectionRecordDynamicSqlSupport.id, isEqualTo(connectionId)));
            return checkStatus != null && checkStatus;
        })
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<Boolean> saveSEBClientVersionCheckStatus(final Long connectionId, final Boolean checkStatus) {
        return Result.tryCatch(() -> {

            // NOTE: we use nanoseconds here to get a better precision to better avoid
            //       same value of real concurrent calls on distributed systems
            final long nanosecondsNow = System.nanoTime();
            this.clientConnectionRecordMapper.update(c -> c
                    .set(ClientConnectionRecordDynamicSqlSupport.clientVersionGranted)
                    .equalToOrNull(Utils.toByte(checkStatus))
                    .set(ClientConnectionRecordDynamicSqlSupport.updateTime)
                    .equalTo(nanosecondsNow)
                    .where(ClientConnectionRecordDynamicSqlSupport.id, isEqualTo(connectionId)));
            return checkStatus != null && checkStatus;
        })
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ClientConnectionRecord>> getAllForScreenProctoringUpdate(final Collection<Long> examIds) {
        return Result.<Collection<ClientConnectionRecord>> tryCatch(() -> {

            if (examIds == null || examIds.isEmpty()) {
                return Collections.emptyList();
            }

            return this.clientConnectionRecordMapper
                    .select(c -> c.where(ClientConnectionRecordDynamicSqlSupport.screenProctoringGroupUpdate, isNotEqualTo((byte) 0))
                    .and(ClientConnectionRecordDynamicSqlSupport.examId, isIn(examIds)));
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ClientConnection>> getScreenProctoringGroupConnections(final Long groupId) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper
                .select(c -> c.where(
                        ClientConnectionRecordDynamicSqlSupport.screenProctoringGroupId,
                        isEqualTo(groupId)))
                .stream()
                .map(ClientConnectionDAOImpl::toDomainModel)
                .flatMap(DAOLoggingSupport::logAndSkipOnError)
                .collect(Collectors.toList()));
    }

    @Override
    @Transactional
    @CacheEvict(
            cacheNames = ExamSessionCacheService.CACHE_NAME_ACTIVE_CLIENT_CONNECTION,
            key = "#connectionToken")
    public Result<Void> assignToScreenProctoringGroup(
            final Long connectionId,
            final String connectionToken,
            final Long groupId) {

        return Result.tryCatch(() -> {
            this.clientConnectionRecordMapper.update(c -> c
                    .set(ClientConnectionRecordDynamicSqlSupport.screenProctoringGroupId).equalToOrNull(groupId)
                    .set(ClientConnectionRecordDynamicSqlSupport.screenProctoringGroupUpdate).equalTo((byte) 0)
                    .where(ClientConnectionRecordDynamicSqlSupport.id, isEqualTo(connectionId)));
        })
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<Integer> clearAllGroupAssignments(final Long examId) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper.update(c -> c
                .set(ClientConnectionRecordDynamicSqlSupport.screenProctoringGroupId).equalToNull()
                .set(ClientConnectionRecordDynamicSqlSupport.remoteProctoringRoomId).equalToNull()
                .where(ClientConnectionRecordDynamicSqlSupport.examId, isEqualTo(examId))))
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    @CacheEvict(
            cacheNames = ExamSessionCacheService.CACHE_NAME_ACTIVE_CLIENT_CONNECTION,
            key = "#connectionToken")
    public void markScreenProctoringApplied(final Long connectionId, final String connectionToken) {
        try {
            this.clientConnectionRecordMapper.update(c -> c
                    .set(ClientConnectionRecordDynamicSqlSupport.screenProctoringGroupUpdate).equalTo((byte) 0)
                    .where(ClientConnectionRecordDynamicSqlSupport.id, isEqualTo(connectionId)));
        } catch (final Exception e) {
            log.error("Failed to unmark SPS for SEB client connection: {}", connectionToken, e);
            TransactionHandler.rollback(e);
        }
    }

    @Override
    @Transactional
    public void markForScreenProctoringUpdate(final Long id) {
        try {
            this.clientConnectionRecordMapper.update(c -> c
                    .set(ClientConnectionRecordDynamicSqlSupport.screenProctoringGroupUpdate).equalTo( (byte) 1)
                    .where(ClientConnectionRecordDynamicSqlSupport.id, isEqualTo(id)));
        } catch (final Exception e) {
           log.error("Failed to mark SEB connection for screen proctoring update: {}", id);
            TransactionHandler.rollback(e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Set<EntityDependency> getDependencies(final BulkAction bulkAction) {
        // only for deletion
        if (bulkAction.type == BulkActionType.ACTIVATE || bulkAction.type == BulkActionType.DEACTIVATE) {
            return Collections.emptySet();
        }
        // only if included
        if (!bulkAction.includesDependencyType(EntityType.CLIENT_CONNECTION)) {
            return Collections.emptySet();
        }

        // define the select function in case of source type
        final Function<EntityKey, Result<Collection<EntityDependency>>> selectionFunction = switch (bulkAction.sourceType) {
            case INSTITUTION -> this::allIdsOfInstitution;
            case LMS_SETUP -> this::allIdsOfLmsSetup;
            case USER -> this::allIdsOfUser;
            case EXAM -> this::allIdsOfExam;
            default -> key -> Result.of(Collections.emptyList()); //empty select function
        };

        return getDependencies(bulkAction, selectionFunction);
    }

    @Override
    @Transactional
    public Result<Collection<EntityKey>> delete(final Set<EntityKey> all) {
        return Result.<Collection<EntityKey>> tryCatch(() -> {

            final List<Long> ids = extractListOfPKs(all);
            if (ids == null || ids.isEmpty()) {
                return Collections.emptyList();
            }

            ids.forEach(this::clearConnectionTokenCache);
            deleteAllRelations(ids);

            this.clientConnectionRecordMapper.delete(c -> c
                    .where(
                            ClientConnectionRecordDynamicSqlSupport.id,
                            SqlBuilder.isIn(ids)));

            return ids.stream()
                    .map(id -> new EntityKey(id, EntityType.CLIENT_CONNECTION))
                    .collect(Collectors.toList());
        })
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<ClientConnection> byConnectionToken(final String connectionToken) {
        return Result.tryCatch(() -> {
            final List<ClientConnectionRecord> list = this.clientConnectionRecordMapper
                    .select(c -> c.where(
                            ClientConnectionRecordDynamicSqlSupport.connectionToken,
                            SqlBuilder.isEqualTo(connectionToken)));

            if (list.isEmpty()) {
                throw new ResourceNotFoundException(EntityType.CLIENT_CONNECTION, "connectionToken");
            }

            if (list.size() > 1) {
                throw new IllegalStateException("Only one ClientConnection expected but there are: " + list.size());
            }

            return list.getFirst();
        })
                .flatMap(ClientConnectionDAOImpl::toDomainModel);
    }

    @Override
    public Result<Boolean> isInInstructionStatus(final Long examId, final String connectionToken) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper
                .select(c -> c.where(
                        ClientConnectionRecordDynamicSqlSupport.connectionToken,
                        SqlBuilder.isEqualTo(connectionToken))
                .and(
                        ClientConnectionRecordDynamicSqlSupport.examId,
                        SqlBuilder.isEqualTo(examId))
                .and(
                        ClientConnectionRecordDynamicSqlSupport.status,
                        SqlBuilder.isEqualTo(ConnectionStatus.ACTIVE.name()),
                        SqlBuilder.or(
                                ClientConnectionRecordDynamicSqlSupport.status,
                                SqlBuilder.isEqualTo(ConnectionStatus.CONNECTION_REQUESTED.name()))))
                .stream()
                .findFirst()
                .isPresent());
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Boolean> isUpToDate(final ClientConnection clientConnection) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper
                .count(c -> c.where(
                        ClientConnectionRecordDynamicSqlSupport.connectionToken,
                        SqlBuilder.isEqualTo(clientConnection.connectionToken))
                .and(
                        ClientConnectionRecordDynamicSqlSupport.updateTime,
                        SqlBuilder.isEqualTo(clientConnection.updateTime))) > 0);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Set<String>> getClientConnectionsOutOfSyc(final Long examId, final Set<Long> timestamps) {
        return Result.tryCatch(() -> {
            final Set<String> result = new HashSet<>();

            this.clientConnectionRecordMapper
                    .select(c -> c.where(
                            ClientConnectionRecordDynamicSqlSupport.examId,
                            SqlBuilder.isEqualTo(examId)))
                    .forEach(cc -> {
                        if (!timestamps.contains(cc.getUpdateTime())) {
                            result.add(cc.getConnectionToken());
                        }
                    });

            return result;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Set<String>> filterForInstructionStatus(final Long examId, final Set<String> connectionToken) {
        if (connectionToken == null || connectionToken.isEmpty()) {
            return Result.ofRuntimeError("Null or empty set reference");
        }
        return Result.tryCatch(() -> this.clientConnectionRecordMapper
                .select(c -> c.where(
                        ClientConnectionRecordDynamicSqlSupport.connectionToken,
                        SqlBuilder.isIn(new ArrayList<>(connectionToken)))
                .and(
                        ClientConnectionRecordDynamicSqlSupport.examId,
                        SqlBuilder.isEqualTo(examId))
                .and(
                        ClientConnectionRecordDynamicSqlSupport.status,
                        SqlBuilder.isIn(ClientConnection.ACTIVE_STATES)
                ))
//                .and(
//                        ClientConnectionRecordDynamicSqlSupport.status,
//                        SqlBuilder.isEqualTo(ConnectionStatus.ACTIVE.name()),
//                        SqlBuilder.or(
//                                ClientConnectionRecordDynamicSqlSupport.status,
//                                SqlBuilder.isEqualTo(ConnectionStatus.CONNECTION_REQUESTED.name())))
                .stream()
                .map(ClientConnectionRecord::getConnectionToken)
                .collect(Collectors.toSet()));
    }

    @Override
    @Transactional(readOnly = true)
    public Result<ClientConnectionRecord> getVDIPairCompanion(
            final Long examId,
            final String clientName) {

        return Result.tryCatch(() -> {
            final List<ClientConnectionRecord> records = this.clientConnectionRecordMapper
                    .select(c -> c.where(
                            ClientConnectionRecordDynamicSqlSupport.examId,
                            SqlBuilder.isEqualTo(examId))
                    .and(
                            ClientConnectionRecordDynamicSqlSupport.virtualClientAddress,
                            SqlBuilder.isEqualTo(clientName)));

            if (records == null || records.size() != 1) {
                throw new ResourceNotFoundException(EntityType.CLIENT_CONNECTION, clientName);
            }

            return records.getFirst();
        });
    }

    @Override
    @Transactional
    public Result<Exam> deleteClientIndicatorValues(final Exam exam) {
        return Result.tryCatch(() -> {

            if (exam.id == null) {
                throw new IllegalArgumentException("Exam.id = null");
            }

            final List<Long> clientConnections = this.clientConnectionRecordMapper.selectIdsByExample()
                    .where(
                            ClientConnectionRecordDynamicSqlSupport.examId,
                            SqlBuilder.isEqualTo(exam.id))
                    .build()
                    .execute();

            if (clientConnections == null || clientConnections.isEmpty()) {
                return exam;
            }

            this.clientIndicatorRecordMapper.delete(c -> c
                    .where(
                            ClientIndicatorRecordDynamicSqlSupport.clientConnectionId,
                            SqlBuilder.isIn(clientConnections)));

            return exam;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ClientConnectionRecord>> getSecurityKeyConnectionRecords(final Long examId) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper
                .select(c -> c.where(
                        ClientConnectionRecordDynamicSqlSupport.examId,
                        SqlBuilder.isEqualTo(examId))
//                .and(
//                        ClientConnectionRecordDynamicSqlSupport.status,
//                        SqlBuilder.isIn(ClientConnection.SECURE_STATES))
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ClientConnectionRecord>> getAllActiveNotGranted(final Long examId) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper
                .select(c -> c.where(
                        ClientConnectionRecordDynamicSqlSupport.status,
                        SqlBuilder.isIn(ClientConnection.SECURE_CHECK_STATES))
                .and(
                        ClientConnectionRecordDynamicSqlSupport.examId,
                        SqlBuilder.isEqualTo(examId))
                .and(
                        ClientConnectionRecordDynamicSqlSupport.securityCheckGranted,
                        SqlBuilder.isEqualTo(Constants.BYTE_FALSE),
                        SqlBuilder.or(
                                ClientConnectionRecordDynamicSqlSupport.securityCheckGranted,
                                SqlBuilder.isNull()))
                .and(ClientConnectionRecordDynamicSqlSupport.ask, SqlBuilder.isNotNull())));
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Long> countSignatureHashes(final Long examId, final String signatureHash) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper
                .count(c -> c.where(
                        ClientConnectionRecordDynamicSqlSupport.examId,
                        SqlBuilder.isEqualTo(examId))
                .and(
                        ClientConnectionRecordDynamicSqlSupport.status,
                        SqlBuilder.isIn(ClientConnection.SECURE_CHECK_STATES))
                .and(
                        ClientConnectionRecordDynamicSqlSupport.ask,
                        SqlBuilder.isEqualTo(signatureHash))));
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ClientConnectionRecord>> getAllActiveNoSEBVersionCheck(final Long examId) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper
                .select(c -> c.where(
                        ClientConnectionRecordDynamicSqlSupport.status,
                        SqlBuilder.isEqualTo(ConnectionStatus.ACTIVE.name()))
                .and(
                        ClientConnectionRecordDynamicSqlSupport.examId,
                        SqlBuilder.isEqualTo(examId))
                .and(
                        ClientConnectionRecordDynamicSqlSupport.clientVersion,
                        SqlBuilder.isNotNull())
                .and(
                        ClientConnectionRecordDynamicSqlSupport.clientVersionGranted,
                        SqlBuilder.isNull())));
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<Long>> getAllConnectionIdsForExam(final Long examId) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper
                .selectIdsByExample()
                .where(
                        ClientConnectionRecordDynamicSqlSupport.examId,
                        SqlBuilder.isEqualTo(examId))
                .build()
                .execute());
    }

    @Override
    @Transactional
    public Result<Collection<EntityKey>> deleteAllForExam(final Long examId) {
        return Result.<Collection<EntityKey>> tryCatch(() -> {

            log.info("Delete all client connection for Exam: {}", examId);

            final List<Long> ids = this.clientConnectionRecordMapper.selectIdsByExample()
                    .where(ClientConnectionRecordDynamicSqlSupport.examId, isEqualTo(examId))
                    .build()
                    .execute();

            if (ids == null || ids.isEmpty()) {
                return Collections.emptyList();
            }

            deleteAllRelations(ids);

            this.clientConnectionRecordMapper.delete(c -> c
                    .where(
                            ClientConnectionRecordDynamicSqlSupport.id,
                            SqlBuilder.isIn(ids)));

            evictConnectionTokenCacheForExam(examId);

            return ids.stream()
                    .map(id -> new EntityKey(id, EntityType.CLIENT_CONNECTION))
                    .collect(Collectors.toList());
        })
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional(readOnly = true)
    public Long numberOfConnectionsOfExam(final Long examId) {
        try {
            return clientConnectionRecordMapper
                    .count(c -> c.where(ClientConnectionRecordDynamicSqlSupport.examId, SqlBuilder.isEqualTo(examId)));
        } catch (Exception e) {
            log.error("Failed to get number of connections for exam with id: {}", examId);
            return -1L;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ClientConnectionRecord>> getAllForUserSessionNameLike(String searchName) {
        return Result.tryCatch(() -> clientConnectionRecordMapper
                .select(c -> c.where(
                        ClientConnectionRecordDynamicSqlSupport.examUserSessionId,
                        SqlBuilder.isLike(Utils.toSQLWildcard(searchName)))));
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Map<Long, String>> getAllIdsForConnectionTokens(final Long examId, final Set<String> connectionTokens) {
        return Result.tryCatch(() -> {
            if (connectionTokens == null || connectionTokens.isEmpty()) {
                return Collections.emptyMap();
            }

            return clientConnectionRecordMapper
                    .select(c -> c.where(ClientConnectionRecordDynamicSqlSupport.examId, isEqualTo(examId))
                    .and(ClientConnectionRecordDynamicSqlSupport.connectionToken, isIn(connectionTokens)))
                    .stream()
                    .collect(Collectors.toMap(ClientConnectionRecord::getId, ClientConnectionRecord::getConnectionToken));
        });
    }

    @Override
    @Transactional(readOnly = true)
    public long numberOfConnectionForSPSGroup(final ScreenProctoringGroup screenProctoringGroup) {
        try {

            return clientConnectionRecordMapper
                    .count(c -> c.where(ClientConnectionRecordDynamicSqlSupport.examId, isEqualTo(screenProctoringGroup.examId))
                    .and(ClientConnectionRecordDynamicSqlSupport.screenProctoringGroupId, isEqualTo(screenProctoringGroup.id)));

        } catch (Exception e) {
            log.error(
                    "Failed to get number of client connection for ScreenProctoringGroup: {} error: {}",
                    screenProctoringGroup.name,
                    e.getMessage());

            return 0;
        }
    }

    private Result<ClientConnectionRecord> recordById(final Long id) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper.selectByPrimaryKey(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        entityType(),
                        String.valueOf(id))));
    }

    public static Result<ClientConnection> toDomainModel(final ClientConnectionRecord record) {
        return Result.tryCatch(() -> {

            final String status = record.getStatus();
            return new ClientConnection(
                    record.getId(),
                    record.getInstitutionId(),
                    record.getExamId(),
                    (StringUtils.isNotBlank(status))
                            ? ConnectionStatus.valueOf(status)
                            : ConnectionStatus.UNDEFINED,
                    record.getConnectionToken(),
                    record.getExamUserSessionId(),
                    record.getClientAddress(),
                    record.getClientOsName(),
                    record.getClientMachineName(),
                    record.getClientVersion(),
                    record.getVirtualClientAddress(),
                    BooleanUtils.toBooleanObject(record.getVdi()),
                    record.getVdiPairToken(),
                    record.getCreationTime(),
                    record.getUpdateTime(),
                    record.getScreenProctoringGroupId(),
                    record.getScreenProctoringGroupUpdate() != null
                            ? BooleanUtils.toBooleanObject(record.getScreenProctoringGroupUpdate())
                            : null,
                    record.getRemoteProctoringRoomId(),
                    BooleanUtils.toBooleanObject(record.getRemoteProctoringRoomUpdate()),
                    Utils.fromByteOrNull(record.getSecurityCheckGranted()),
                    record.getAsk(),
                    Utils.fromByteOrNull(record.getClientVersionGranted()));
        });
    }

    private Result<Collection<EntityDependency>> allIdsOfInstitution(final EntityKey institutionKey) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper.select(c -> c
                .where(
                        ClientConnectionRecordDynamicSqlSupport.institutionId,
                        isEqualTo(Long.parseLong(institutionKey.modelId))))
                .stream()
                .map(rec -> new EntityDependency(
                        institutionKey,
                        new EntityKey(rec.getId(), EntityType.CLIENT_CONNECTION),
                        getDependencyName(rec),
                        rec.getClientAddress()))
                .collect(Collectors.toList()));
    }

    private Result<Collection<EntityDependency>> allIdsOfLmsSetup(final EntityKey lmsSetupKey) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper.select(c -> c
                .leftJoin(ExamRecordDynamicSqlSupport.examRecord)
                .on(
                        ExamRecordDynamicSqlSupport.id,
                        isEqualTo(ClientConnectionRecordDynamicSqlSupport.examId))
                .where(
                        ExamRecordDynamicSqlSupport.lmsSetupId,
                        isEqualTo(Long.parseLong(lmsSetupKey.modelId))))
                .stream()
                .map(rec -> new EntityDependency(
                        lmsSetupKey,
                        new EntityKey(rec.getId(), EntityType.CLIENT_CONNECTION),
                        getDependencyName(rec),
                        rec.getClientAddress()))
                .collect(Collectors.toList()));
    }

    private Result<Collection<EntityDependency>> allIdsOfUser(final EntityKey userKey) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper.select(c -> c
                .leftJoin(ExamRecordDynamicSqlSupport.examRecord)
                .on(
                        ExamRecordDynamicSqlSupport.id,
                        isEqualTo(ClientConnectionRecordDynamicSqlSupport.examId))
                .where(
                        ExamRecordDynamicSqlSupport.owner,
                        isEqualTo(userKey.modelId)))
                .stream()
                .map(rec -> new EntityDependency(
                        userKey,
                        new EntityKey(rec.getId(), EntityType.CLIENT_CONNECTION),
                        getDependencyName(rec),
                        rec.getClientAddress()))
                .collect(Collectors.toList()));
    }

    private Result<Collection<EntityDependency>> allIdsOfExam(final EntityKey examKey) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper.select(c -> c
                .where(
                        ClientConnectionRecordDynamicSqlSupport.examId,
                        isEqualTo(Long.parseLong(examKey.modelId))))
                .stream()
                .map(rec -> new EntityDependency(
                        examKey,
                        new EntityKey(rec.getId(), EntityType.CLIENT_CONNECTION),
                        getDependencyName(rec),
                        rec.getClientAddress()))
                .collect(Collectors.toList()));
    }

    private String getDependencyName(final ClientConnectionRecord record) {
        final String examUserSessionId = record.getExamUserSessionId();
        if (StringUtils.isNotBlank(examUserSessionId)) {
            return examUserSessionId;
        }

        return record.getConnectionToken();
    }

    private void clearConnectionTokenCache(final Long id) {

        try {

            final ClientConnectionRecord rec = recordById(id)
                    .getOrThrow();
            evictConnectionTokenCacheForExam(rec.getExamId());

        } catch (final Exception e) {
            log.error("Failed to clear connection token cache: ", e);
        }
    }

    // Evicts the cache directly since a self-invocation of the @CacheEvict method would bypass the Spring proxy
    private void evictConnectionTokenCacheForExam(final Long examId) {
        if (examId == null) {
            return;
        }

        try {
            final Cache cache = this.cacheManager.getCache(CONNECTION_TOKENS_CACHE);
            if (cache != null) {
                cache.evictIfPresent(examId);
            }
        } catch (final Exception e) {
            log.error("Failed to clear connection token cache for exam: {}", examId, e);
        }
    }

    private void deleteAllRelations(final List<Long> ids) {
        // delete all related client indicators
        this.clientIndicatorRecordMapper.delete(c -> c
                .where(
                        ClientIndicatorRecordDynamicSqlSupport.clientConnectionId,
                        SqlBuilder.isIn(ids)));

        // delete all related client events
        this.clientEventRecordMapper.delete(c -> c
                .where(
                        ClientEventRecordDynamicSqlSupport.clientConnectionId,
                        SqlBuilder.isIn(ids)));

        // delete all related client notifications
        this.clientNotificationRecordMapper.delete(c -> c
                .where(
                        ClientNotificationRecordDynamicSqlSupport.clientConnectionId,
                        SqlBuilder.isIn(ids)));

        // then delete all related client instructions
        final List<String> connectionTokens = this.clientConnectionRecordMapper.select(c -> c
                .where(
                        ClientConnectionRecordDynamicSqlSupport.id,
                        SqlBuilder.isIn(ids)))
                .stream()
                .map(ClientConnectionRecord::getConnectionToken)
                .collect(Collectors.toList());

        if (!connectionTokens.isEmpty()) {

            this.clientInstructionRecordMapper.delete(c -> c
                    .where(
                            ClientInstructionRecordDynamicSqlSupport.connectionToken,
                            SqlBuilder.isIn(connectionTokens)));
        }
    }

    private void markProctoringRoomUpdated(final Collection<ClientConnectionRecord> records) {
        final List<Long> ids = records
                .stream()
                .map(ClientConnectionRecord::getId)
                .collect(Collectors.toList());

        this.clientConnectionRecordMapper.update(c -> c
                .set(ClientConnectionRecordDynamicSqlSupport.remoteProctoringRoomUpdate).equalTo(0)
                .where(ClientConnectionRecordDynamicSqlSupport.id, isIn(ids)));
    }

}
