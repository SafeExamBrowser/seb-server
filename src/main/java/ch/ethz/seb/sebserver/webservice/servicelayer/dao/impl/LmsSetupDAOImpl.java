/*
 * Copyright (c) 2019 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.LmsSetupRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.*;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import ch.ethz.seb.sebserver.webservice.servicelayer.dao.*;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.mybatis.dynamic.sql.dsl.SelectDSL;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ch.ethz.seb.sebserver.gbl.api.APIMessage;
import ch.ethz.seb.sebserver.gbl.api.APIMessage.APIMessageException;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.client.ClientCredentialService;
import ch.ethz.seb.sebserver.gbl.client.ClientCredentials;
import ch.ethz.seb.sebserver.gbl.client.ProxyData;
import ch.ethz.seb.sebserver.gbl.model.Domain;
import ch.ethz.seb.sebserver.gbl.model.EntityDependency;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.institution.LmsSetup;
import ch.ethz.seb.sebserver.gbl.model.institution.LmsSetup.LmsType;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.InstitutionRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.LmsSetupRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.LmsSetupRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.LmsSetupRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.impl.BulkAction;

@Lazy
@Component
public class LmsSetupDAOImpl implements LmsSetupDAO {

    private final LmsSetupRecordMapper lmsSetupRecordMapper;
    private final ClientCredentialService clientCredentialService;

    protected LmsSetupDAOImpl(
            final LmsSetupRecordMapper lmsSetupRecordMapper,
            final ClientCredentialService clientCredentialService) {

        this.lmsSetupRecordMapper = lmsSetupRecordMapper;
        this.clientCredentialService = clientCredentialService;
    }

    @Override
    public EntityType entityType() {
        return EntityType.LMS_SETUP;
    }

    @Override
    @Transactional(readOnly = true)
    public Result<LmsSetup> byPK(final Long id) {
        return recordById(id)
                .flatMap(this::toDomainModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Long> getLmsSetupIdByConnectionId(final String connectionId) {
        return Result.tryCatch(() -> {
            final List<Long> find = lmsSetupRecordMapper.selectIdsByExample()
                    .where(LmsSetupRecordDynamicSqlSupport.connectionId, isEqualTo(connectionId))
                    .build()
                    .execute();

            if (find == null || find.isEmpty()) {
                throw new NoResourceFoundException(EntityType.LMS_SETUP, "No LMSSetup with connection_id:" + connectionId);
            }

            return find.getFirst();
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<LmsSetup>> all(final Long institutionId, final Boolean active) {

        return Result.tryCatch(() -> {
            final List<LmsSetupRecord> records = this.lmsSetupRecordMapper.select(c -> c
                    .where(
                            LmsSetupRecordDynamicSqlSupport.institutionId,
                            isEqualToWhenPresent(institutionId))
                    .and(
                            LmsSetupRecordDynamicSqlSupport.active,
                            isEqualToWhenPresent(BooleanUtils.toIntegerObject(active))));

            return records.stream()
                    .map(this::toDomainModel)
                    .flatMap(DAOLoggingSupport::logAndSkipOnError)
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<Long>> idsOfActiveWithFullIntegration(final Long institutionId) {
        return Result.tryCatch(() -> this.lmsSetupRecordMapper.selectIdsByExample()
                .where(
                        LmsSetupRecordDynamicSqlSupport.institutionId,
                        isEqualToWhenPresent(institutionId))
                .and(
                        LmsSetupRecordDynamicSqlSupport.active,
                        isEqualTo(1))
                .and(
                        integrationActive,
                        isEqualTo(1))
                .build()
                .execute());
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<Long>> allIdsFullIntegration() {
        return Result.tryCatch(() -> {
            final List<String> types = Arrays.stream(LmsType.values())
                    .filter(type -> type.features.contains(LmsSetup.Features.LMS_FULL_INTEGRATION))
                    .map(LmsType::name)
                    .collect(Collectors.toList());

            return this.lmsSetupRecordMapper.selectIdsByExample()
                    .where(lmsType, isIn(types))
                    .build()
                    .execute();
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<LmsSetup>> allMatching(
            final FilterMap filterMap,
            final Predicate<LmsSetup> predicate) {

        return Result.tryCatch(() -> this.lmsSetupRecordMapper.select(c -> {
            final SelectDSL.QueryExpressionWhereBuilder whereClause =
                    (filterMap.getBoolean(FilterMap.ATTR_ADD_INSITUTION_JOIN))
                            ? c
                                    .join(InstitutionRecordDynamicSqlSupport.institutionRecord)
                                    .on(InstitutionRecordDynamicSqlSupport.id,
                                            SqlBuilder.isEqualTo(LmsSetupRecordDynamicSqlSupport.institutionId))
                                    .where(
                                            LmsSetupRecordDynamicSqlSupport.institutionId,
                                            isEqualToWhenPresent(filterMap.getInstitutionId()))
                            : c
                                    .where(
                                            LmsSetupRecordDynamicSqlSupport.institutionId,
                                            isEqualToWhenPresent(filterMap.getInstitutionId()));

            return whereClause
                    .and(
                            LmsSetupRecordDynamicSqlSupport.name,
                            isLikeWhenPresent(filterMap.getName()))
                    .and(
                            LmsSetupRecordDynamicSqlSupport.lmsType,
                            isEqualToWhenPresent(filterMap.getLmsSetupType()))
                    .and(
                            LmsSetupRecordDynamicSqlSupport.active,
                            isEqualToWhenPresent(filterMap.getActiveAsInt()));
        })
                .stream()
                .map(this::toDomainModel)
                .flatMap(DAOLoggingSupport::logAndSkipOnError)
                .filter(predicate)
                .collect(Collectors.toList()));
    }

    @Override
    @Transactional
    public boolean isUpToDate(final LmsSetup lmsSetup) {
        try {
            final LmsSetupRecord record = this.lmsSetupRecordMapper.selectByPrimaryKey(lmsSetup.id)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            EntityType.LMS_SETUP,
                            String.valueOf(lmsSetup.id)));
            if (lmsSetup.updateTime == null) {
                return record.getUpdateTime() == null;
            }
            return lmsSetup.updateTime.equals(record.getUpdateTime());
        } catch (final Exception e) {
            log.error("Failed to check sync on LmsSetup: {}", lmsSetup);
            return false;
        }
    }

    @Override
    @Transactional
    public Result<LmsSetup> save(final LmsSetup lmsSetup) {
        return recordById(lmsSetup.id)
                .map(rec -> {

                    // the name must be unique within the institution the LMS setup belongs to
                    checkUniqueName(lmsSetup.name, rec.getInstitutionId(), rec.getId());

                    lmsSetupRecordMapper.update(c -> c
                            .set(name).equalToOrNull(lmsSetup.name)
                            .set(lmsUrl).equalToOrNull(lmsSetup.lmsApiUrl)
                            .set(lmsClientname).equalToOrNull(lmsSetup.lmsAuthName)
                            .set(lmsClientsecret).equalToOrNull(this.encryptForSave(lmsSetup.lmsAuthSecret))
                            .set(lmsRestApiToken).equalToOrNull(this.encryptForSave(lmsSetup.lmsRestApiToken))
                            .set(lmsProxyHost).equalToOrNull(lmsSetup.getProxyHost())
                            .set(lmsProxyPort).equalToOrNull(lmsSetup.getProxyPort())
                            .set(lmsProxyAuthUsername).equalToOrNull(lmsSetup.proxyAuthUsername)
                            .set(lmsProxyAuthSecret).equalToOrNull(this.encryptForSave(lmsSetup.proxyAuthSecret))
                            .set(updateTime).equalTo(System.currentTimeMillis())
                            .set(connectionId).equalToWhenPresent(createConnectionIdIfNotExists(lmsSetup.id))
                            .where(LmsSetupRecordDynamicSqlSupport.id, isIn(lmsSetup.id)));

                    return this.lmsSetupRecordMapper.selectByPrimaryKey(lmsSetup.id)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    EntityType.LMS_SETUP,
                                    String.valueOf(lmsSetup.id)));
                })
                .flatMap(this::toDomainModel)
                .onError(TransactionHandler::rollback);
    }



    @Override
    @Transactional
    public Result<LmsSetup> createNew(final LmsSetup lmsSetup) {
        return Result.tryCatch(() -> {

            checkUniqueName(lmsSetup);
            final String connectionId = UUID.randomUUID().toString();

            final LmsSetupRecord newRecord = new LmsSetupRecord(
                    null,
                    lmsSetup.institutionId,
                    lmsSetup.name,
                    (lmsSetup.lmsType != null) ? lmsSetup.lmsType.name() : null,
                    lmsSetup.lmsApiUrl,
                    lmsSetup.lmsAuthName,
                    this.encryptForSave(lmsSetup.lmsAuthSecret),
                    this.encryptForSave(lmsSetup.lmsRestApiToken),
                    lmsSetup.getProxyHost(),
                    lmsSetup.getProxyPort(),
                    lmsSetup.proxyAuthUsername,
                    this.encryptForSave(lmsSetup.proxyAuthSecret),
                    System.currentTimeMillis(),
                    BooleanUtils.toInteger(false),
                    connectionId,
                    0);

            this.lmsSetupRecordMapper.insert(newRecord);
            return newRecord;
        })
                .flatMap(this::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<Collection<EntityKey>> setActive(final Set<EntityKey> all, final boolean active) {
        return Result.tryCatch(() -> {

            final List<Long> ids = extractListOfPKs(all);
            if (ids == null || ids.isEmpty()) {
                return Collections.emptyList();
            }

            lmsSetupRecordMapper.update(c -> c
                    .set(updateTime).equalTo(System.currentTimeMillis())
                    .set(LmsSetupRecordDynamicSqlSupport.active).equalTo(BooleanUtils.toIntegerObject(active))
                    .where(LmsSetupRecordDynamicSqlSupport.id, isIn(ids)));

            return ids.stream()
                    .map(id -> new EntityKey(id, EntityType.LMS_SETUP))
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional
    public Result<LmsSetup> setIntegrationActive(final Long id, final boolean active) {
        return Result.tryCatch(() -> {

            lmsSetupRecordMapper.update(c -> c
                    .set(updateTime).equalTo(System.currentTimeMillis())
                    .set(integrationActive).equalTo(BooleanUtils.toIntegerObject(active))
                    .where(LmsSetupRecordDynamicSqlSupport.id, isEqualTo(id)));

            return recordById(id).getOrThrow();
        })
                .flatMap(this::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isIntegrationActive(final Long lmsSetupId) {
        try {
            return this.lmsSetupRecordMapper.count(c -> c
                    .where(LmsSetupRecordDynamicSqlSupport.id, isEqualTo(lmsSetupId))
                    .and(integrationActive, isEqualTo(BooleanUtils.toInteger(true)))) > 0;
        } catch (final Exception e) {
            log.warn("Failed to verify if full LMS integration is active: {}", e.getMessage());
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isActive(final String modelId) {
        if (StringUtils.isBlank(modelId)) {
            return false;
        }

        return this.lmsSetupRecordMapper.count(c -> c
                .where(LmsSetupRecordDynamicSqlSupport.id, isEqualTo(Long.valueOf(modelId)))
                .and(LmsSetupRecordDynamicSqlSupport.active, isEqualTo(BooleanUtils.toInteger(true)))) > 0;
    }

    @Override
    @Transactional
    public Result<Collection<EntityKey>> delete(final Set<EntityKey> all) {
        return Result.tryCatch(() -> {

            final List<Long> ids = extractListOfPKs(all);
            if (ids == null || ids.isEmpty()) {
                return Collections.emptyList();
            }

            this.lmsSetupRecordMapper.delete(c -> c
                    .where(LmsSetupRecordDynamicSqlSupport.id, isIn(ids)));

            return ids.stream()
                    .map(id -> new EntityKey(id, EntityType.LMS_SETUP))
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Set<EntityDependency> getDependencies(final BulkAction bulkAction) {
        // all of institution
        if (bulkAction.sourceType == EntityType.INSTITUTION) {
            return getDependencies(bulkAction, this::allIdsOfInstitution);
        }

        return Collections.emptySet();
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<LmsSetup>> allOf(final Set<Long> pks) {
        return Result.tryCatch(() -> {

            if (pks == null || pks.isEmpty()) {
                return Collections.emptyList();
            }

            return this.lmsSetupRecordMapper.select(c -> c
                    .where(LmsSetupRecordDynamicSqlSupport.id, isIn(new ArrayList<>(pks))))
                    .stream()
                    .map(this::toDomainModel)
                    .flatMap(DAOLoggingSupport::logAndSkipOnError)
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<ClientCredentials> getLmsAPIAccessCredentials(final String lmsSetupId) {
        return Result.tryCatch(() -> {
            final LmsSetupRecord record = this.lmsSetupRecordMapper
                    .selectByPrimaryKey(Long.parseLong(lmsSetupId))
                    .orElseThrow(() -> new ResourceNotFoundException(EntityType.LMS_SETUP, lmsSetupId));

            return new ClientCredentials(
                    record.getLmsClientname(),
                    record.getLmsClientsecret(),
                    record.getLmsRestApiToken());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<ProxyData> getLmsAPIAccessProxyData(final String lmsSetupId) {
        return Result.tryCatch(() -> {
            final LmsSetupRecord record = this.lmsSetupRecordMapper
                    .selectByPrimaryKey(Long.parseLong(lmsSetupId))
                    .orElseThrow(() -> new ResourceNotFoundException(EntityType.LMS_SETUP, lmsSetupId));

            if (StringUtils.isNoneBlank(record.getLmsProxyHost())) {
                return new ProxyData(
                        record.getLmsProxyHost(),
                        record.getLmsProxyPort(),
                        new ClientCredentials(
                                record.getLmsProxyAuthUsername(),
                                record.getLmsProxyAuthSecret()));
            } else {
                throw new RuntimeException("No proxy settings for LmsSetup: " + lmsSetupId);
            }
        });
    }

    private Result<Collection<EntityDependency>> allIdsOfInstitution(final EntityKey institutionKey) {
        return Result.tryCatch(() -> this.lmsSetupRecordMapper.select(c -> c
                .where(LmsSetupRecordDynamicSqlSupport.institutionId,
                        isEqualTo(Long.valueOf(institutionKey.modelId))))
                .stream()
                .map(rec -> new EntityDependency(
                        institutionKey,
                        new EntityKey(rec.getId(), EntityType.LMS_SETUP),
                        rec.getName(),
                        rec.getLmsUrl()))
                .collect(Collectors.toList()));
    }

    private Result<LmsSetupRecord> recordById(final Long id) {
        return Result.tryCatch(() -> this.lmsSetupRecordMapper.selectByPrimaryKey(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        EntityType.LMS_SETUP,
                        String.valueOf(id))));
    }

    private Result<LmsSetup> toDomainModel(final LmsSetupRecord record) {

        return Result.tryCatch(() -> new LmsSetup(
                record.getId(),
                record.getInstitutionId(),
                record.getName(),
                LmsType.valueOf(record.getLmsType()),
                record.getLmsClientname(),
                decryptForView(record.getLmsClientsecret()),
                record.getLmsUrl(),
                decryptForView(record.getLmsRestApiToken()),
                record.getLmsProxyHost(),
                record.getLmsProxyPort(),
                record.getLmsProxyAuthUsername(),
                decryptForView(record.getLmsProxyAuthSecret()),
                BooleanUtils.toBooleanObject(record.getActive()),
                record.getUpdateTime(),
                record.getConnectionId(),
                BooleanUtils.toBooleanObject(record.getIntegrationActive())));
    }

    private String encryptForSave(final String input) {
        if (StringUtils.isBlank(input)) {
            return input;
        }
        // check if input is already encrypted and possible to decrypt
        if (this.clientCredentialService.decrypt(input).hasError()) {
            return this.clientCredentialService.encrypt(input).get().toString();
        } else {
            return input;
        }
    }

    private String decryptForView(final String input) {
        if (StringUtils.isBlank(input)) {
            return input;
        }

        return this.clientCredentialService
                .decrypt(input)
                .map(String::valueOf)
                .getOr(input);
    }

    // check if same name already exists for the same institution
    // if true an APIMessageException with a field validation error is thrown
    private void checkUniqueName(final LmsSetup lmsSetup) {
        checkUniqueName(lmsSetup.name, lmsSetup.institutionId, lmsSetup.id);
    }

    private void checkUniqueName(final String lmsSetupName, final Long institutionId, final Long lmsSetupId) {

        final long otherWithSameName = this.lmsSetupRecordMapper
                .count(c -> c.where(LmsSetupRecordDynamicSqlSupport.name, isEqualTo(lmsSetupName))
                        .and(LmsSetupRecordDynamicSqlSupport.institutionId, isEqualTo(institutionId))
                        .and(LmsSetupRecordDynamicSqlSupport.id, isNotEqualToWhenPresent(lmsSetupId)));

        if (otherWithSameName > 0) {
            throw new APIMessageException(APIMessage.fieldValidationError(
                    Domain.LMS_SETUP.ATTR_NAME,
                    "lmsSetup:name:name.notunique"));
        }
    }

    private String createConnectionIdIfNotExists(final Long id) {
        try {
            final LmsSetupRecord rec = recordById(id).getOrThrow();
            if (StringUtils.isBlank(rec.getConnectionId())) {
                return UUID.randomUUID().toString();
            }
            return null;
        } catch (final Exception e) {
            log.warn("Failed to check connection id", e);
            return null;
        }
    }

}
