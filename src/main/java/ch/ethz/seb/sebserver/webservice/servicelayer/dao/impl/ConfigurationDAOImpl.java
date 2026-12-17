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
import java.util.function.Predicate;
import java.util.stream.Collectors;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.*;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.*;
import org.apache.commons.lang3.BooleanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.Configuration;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.gbl.util.Utils;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationNodeRecord;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationRecord;

@Lazy
@Component
public class ConfigurationDAOImpl implements ConfigurationDAO {

    private final Logger log = LoggerFactory.getLogger(ConfigurationDAOImpl.class);

    private final ConfigurationRecordMapper configurationRecordMapper;
    private final ConfigurationNodeRecordMapper configurationNodeRecordMapper;
    private final ConfigurationDAOBatchService configurationDAOBatchService;
    private final ConfigurationValueRecordMapper configurationValueRecordMapper;

    protected ConfigurationDAOImpl(
            final ConfigurationRecordMapper configurationRecordMapper,
            final ConfigurationNodeRecordMapper configurationNodeRecordMapper,
            final ConfigurationDAOBatchService configurationDAOBatchService, 
            final ConfigurationValueRecordMapper configurationValueRecordMapper) {

        this.configurationRecordMapper = configurationRecordMapper;
        this.configurationNodeRecordMapper = configurationNodeRecordMapper;
        this.configurationDAOBatchService = configurationDAOBatchService;
        this.configurationValueRecordMapper = configurationValueRecordMapper;
    }

    @Override
    public EntityType entityType() {
        return EntityType.CONFIGURATION;
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Configuration> byPK(final Long id) {
        return recordById(id)
                .flatMap(ConfigurationDAOImpl::toDomainModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<Configuration>> allOf(final Set<Long> pks) {
        return Result.tryCatch(() -> {

            if (pks == null || pks.isEmpty()) {
                return Collections.emptyList();
            }

            return this.configurationRecordMapper
                    .select(c -> c.where(ConfigurationRecordDynamicSqlSupport.id, isIn(new ArrayList<>(pks))))
                    .stream()
                    .map(ConfigurationDAOImpl::toDomainModel)
                    .flatMap(DAOLoggingSupport::logAndSkipOnError)
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<Configuration>> allMatching(
            final FilterMap filterMap,
            final Predicate<Configuration> predicate) {

        return Result.tryCatch(() -> this.configurationRecordMapper
                .select(c -> c.where(
                        ConfigurationRecordDynamicSqlSupport.institutionId,
                        isEqualToWhenPresent(filterMap.getInstitutionId()))
                .and(
                        ConfigurationRecordDynamicSqlSupport.configurationNodeId,
                        isEqualToWhenPresent(filterMap.getConfigNodeId()))
                .and(
                        ConfigurationRecordDynamicSqlSupport.versionDate,
                        isGreaterThanOrEqualToWhenPresent(filterMap.getConfigFromTime()))
                .and(
                        ConfigurationRecordDynamicSqlSupport.followup,
                        isEqualToWhenPresent(filterMap.getConfigFollowup())))
                .stream()
                .map(ConfigurationDAOImpl::toDomainModel)
                .flatMap(DAOLoggingSupport::logAndSkipOnError)
                .filter(predicate)
                .collect(Collectors.toList()));
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Configuration> getFollowupConfiguration(final Long configNodeId) {
        return Result.tryCatch(() -> this.configurationRecordMapper.select(c -> c
                .where(
                        ConfigurationRecordDynamicSqlSupport.configurationNodeId,
                        isEqualTo(configNodeId))
                .and(
                        ConfigurationRecordDynamicSqlSupport.followup,
                        isEqualTo(BooleanUtils.toInteger(true))))
                .stream()
                .collect(Utils.toSingleton()))
                .flatMap(ConfigurationDAOImpl::toDomainModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Long> getFollowupConfigurationId(final Long configNodeId) {
        return Result.tryCatch(() -> this.configurationRecordMapper
                .selectIdsByExample()
                .where(
                        ConfigurationRecordDynamicSqlSupport.configurationNodeId,
                        isEqualTo(configNodeId))
                .and(
                        ConfigurationRecordDynamicSqlSupport.followup,
                        isEqualTo(BooleanUtils.toInteger(true)))
                .build()
                .execute()
                .stream()
                .collect(Utils.toSingleton()));
    }

    @Override
    public void updateTemplateLegacyData(final Long templateId) {

            // check if first version is still on v0. If so save the old data back into the first version

            try {

                ConfigurationNodeRecord node = this.configurationNodeRecordMapper.selectByPrimaryKey(templateId)
                        .orElse(null);
                if (node == null || node.getName().startsWith(ConfigurationNodeDAO.TEMPORARY_TEMPLATE_PREFIX)) {
                    // If we have a new temporary Configuration Template Node,
                    // we skip the fix since this is not legacy data
                    return;
                }

                long count = this.configurationRecordMapper
                        .count(c -> c.where(
                                ConfigurationRecordDynamicSqlSupport.configurationNodeId,
                                isEqualTo(templateId))
                        .and(ConfigurationRecordDynamicSqlSupport.version, isEqualTo("v0")));

                if (count > 0) {

                    log.info("Update legacy Configuration Template data for template: {}", templateId);

                    saveToHistory(templateId)
                             .flatMap(config -> this.clearHistory(templateId))
                             .getOrThrow();
                }

            } catch (Exception e) {
                log.error(
                        "Failed to update Configuration Template legacy data for template: {} due to error: {}",
                        templateId,
                        e.getMessage());

            }

    }

    @Override
    @Transactional(readOnly = true)
    public Result<Configuration> getConfigurationLastStableVersion(final Long configNodeId) {
        return Result.tryCatch(() -> {
            final List<ConfigurationRecord> configs = this.configurationRecordMapper.select(c -> c
                    .where(
                            ConfigurationRecordDynamicSqlSupport.configurationNodeId,
                            isEqualTo(configNodeId))
                    .and(
                            ConfigurationRecordDynamicSqlSupport.followup,
                            isEqualTo(BooleanUtils.toInteger(false))));
            configs.sort((c1, c2) -> c1.getVersionDate().compareTo(c2.getVersionDate()) * -1);
            return configs.getFirst();
        }).flatMap(ConfigurationDAOImpl::toDomainModel);
    }

    @Override
    @Transactional
    public Result<Configuration> save(final Configuration data) {
        return Result.tryCatch(() -> {

            final ConfigurationRecord stored = recordById(data.id)
                    .getOrThrow();
            checkInstitutionalIntegrity(data, stored)
                    .getOrThrow();

            // only the version name can be changed, all other values are managed by the history functions
            final ConfigurationRecord updateRecord = new ConfigurationRecord(
                    data.id,
                    null,
                    null,
                    data.version,
                    null,
                    null);

            this.configurationRecordMapper.updateByPrimaryKeySelective(updateRecord);
            return this.configurationRecordMapper.selectByPrimaryKey(data.id)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            EntityType.CONFIGURATION,
                            String.valueOf(data.id)));
        })
                .flatMap(ConfigurationDAOImpl::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Result<Configuration> saveToHistory(final Long configurationNodeId) {
        return this.configurationDAOBatchService
                .saveToHistory(configurationNodeId)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Result<Configuration> clearHistory(final Long configurationNodeId) {
        return Result.tryCatch(() -> {
            
            final Long lastStableId = getConfigurationLastStableVersion(configurationNodeId)
                    .getOrThrow()
                    .id;
            final Configuration followup = getFollowupConfiguration(configurationNodeId)
                    .getOrThrow();
            final Long followupId = followup.id;

            List<Long> configurationIds = this.configurationRecordMapper
                    .selectIdsByExample()
                    .where(
                            ConfigurationRecordDynamicSqlSupport.configurationNodeId,
                            isEqualTo(configurationNodeId))
                    .build()
                    .execute()
                    .stream()
                    .filter(pk -> !Objects.equals(pk, lastStableId) && !Objects.equals(pk, followupId))
                    .toList();

            // nothing to clean up. NOTE: this guard is essential, an empty isIn would either throw (2.0) or
            // render no where clause at all and delete all configurations (pre 2.0)
            if (configurationIds.isEmpty()) {
                return followup;
            }

            // delete all Configuration's
            List<ConfigurationRecord> toDelete = this.configurationRecordMapper
                    .select(c -> c.where(ConfigurationRecordDynamicSqlSupport.id, isIn(configurationIds)));

            if (toDelete != null && !toDelete.isEmpty()) {

                log.info("Cleanup History, delete following history entries: {}", toDelete);

                // delete all ConfigurationValue's that belongs to the Configuration's to delete
                this.configurationValueRecordMapper
                        .delete(c -> c.where(ConfigurationValueRecordDynamicSqlSupport.configurationId, isIn(configurationIds)));

                // delete all Configuration's
                this.configurationRecordMapper
                        .delete(c -> c.where(ConfigurationRecordDynamicSqlSupport.id, isIn(configurationIds)));
            }

            return followup;
        });
    }

    @Override
    @Transactional
    public Result<Configuration> undo(final Long configurationNodeId) {
        return this.configurationDAOBatchService
                .undo(configurationNodeId)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<Configuration> restoreToDefaultValues(final Long configurationNodeId) {
        return this.configurationDAOBatchService
                .restoreToDefaultValues(configurationNodeId)
                .flatMap(ConfigurationDAOImpl::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<Configuration> restoreToVersion(final Long configurationNodeId, final Long configId) {
        return this.configurationDAOBatchService
                .restoreToVersion(configurationNodeId, configId)
                .onError(TransactionHandler::rollback);
    }

    private Result<ConfigurationRecord> recordById(final Long id) {
        return Result.tryCatch(() -> this.configurationRecordMapper
                .selectByPrimaryKey(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        EntityType.CONFIGURATION,
                        String.valueOf(id))));
    }

    static Result<Configuration> toDomainModel(final ConfigurationRecord record) {
        return Result.tryCatch(() -> new Configuration(
                record.getId(),
                record.getInstitutionId(),
                record.getConfigurationNodeId(),
                record.getVersion(),
                record.getVersionDate(),
                BooleanUtils.toBooleanObject(record.getFollowup())));
    }

    /** Checks the given data against the stored configuration and its configuration node, so that a
     * configuration can only be changed within its own institution and configuration node. */
    private Result<Configuration> checkInstitutionalIntegrity(
            final Configuration data,
            final ConfigurationRecord stored) {

        return Result.tryCatch(() -> {
            if (!Objects.equals(stored.getInstitutionId(), data.institutionId)) {
                throw new IllegalArgumentException("Institutional integrity constraint violation");
            }
            if (data.configurationNodeId != null
                    && !Objects.equals(stored.getConfigurationNodeId(), data.configurationNodeId)) {
                throw new IllegalArgumentException("Configuration node integrity constraint violation");
            }

            final ConfigurationNodeRecord node =
                    this.configurationNodeRecordMapper.selectByPrimaryKey(stored.getConfigurationNodeId())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    EntityType.CONFIGURATION_NODE,
                                    String.valueOf(stored.getConfigurationNodeId())));
            if (!Objects.equals(node.getInstitutionId(), stored.getInstitutionId())) {
                throw new IllegalArgumentException("Institutional integrity constraint violation");
            }
            return data;
        });
    }

}
