/*
 * Copyright (c) 2019 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationValueRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;
import static org.mybatis.dynamic.sql.SqlBuilder.isIn;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import ch.ethz.seb.sebserver.webservice.servicelayer.dao.*;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NonNull;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.mybatis.dynamic.sql.update.MyBatis3UpdateModelAdapter;
import org.mybatis.dynamic.sql.update.UpdateDSL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationAttribute;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationTableValues;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationTableValues.TableValue;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationValue;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationAttributeRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationAttributeRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationValueRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationValueRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationAttributeRecord;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationRecord;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationValueRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.sebconfig.ExamConfigInitService;

@Lazy
@Component
public class ConfigurationValueDAOImpl implements ConfigurationValueDAO {

    private static final Logger log = LoggerFactory.getLogger(ConfigurationValueDAOImpl.class);

    private final ConfigurationValueRecordMapper configurationValueRecordMapper;
    private final ConfigurationAttributeRecordMapper configurationAttributeRecordMapper;
    private final ConfigurationRecordMapper configurationRecordMapper;
    private final ConfigurationDAOBatchService configurationDAOBatchService;
    private final ExamConfigInitService examConfigInitService;

    protected ConfigurationValueDAOImpl(
            final ConfigurationValueRecordMapper configurationValueRecordMapper,
            final ConfigurationAttributeRecordMapper configurationAttributeRecordMapper,
            final ConfigurationRecordMapper configurationRecordMapper,
            final ConfigurationDAOBatchService configurationDAOBatchService,
            final ExamConfigInitService examConfigInitService) {

        this.configurationValueRecordMapper = configurationValueRecordMapper;
        this.configurationAttributeRecordMapper = configurationAttributeRecordMapper;
        this.configurationRecordMapper = configurationRecordMapper;
        this.configurationDAOBatchService = configurationDAOBatchService;
        this.examConfigInitService = examConfigInitService;
    }

    @Override
    public EntityType entityType() {
        return EntityType.CONFIGURATION_VALUE;
    }

    @Override
    @Transactional(readOnly = true)
    public Result<ConfigurationValue> byPK(final Long id) {
        return recordById(id)
                .flatMap(ConfigurationValueDAOImpl::toDomainModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ConfigurationValue>> allMatching(
            final FilterMap filterMap,
            final Predicate<ConfigurationValue> predicate) {

        return Result.tryCatch(() -> this.configurationValueRecordMapper
                .selectByExample()
                .where(
                        ConfigurationValueRecordDynamicSqlSupport.institutionId,
                        SqlBuilder.isEqualToWhenPresent(filterMap.getInstitutionId()))
                .and(
                        ConfigurationValueRecordDynamicSqlSupport.configurationId,
                        SqlBuilder.isEqualToWhenPresent(filterMap.getConfigValueConfigId()))
                .and(
                        ConfigurationValueRecordDynamicSqlSupport.configurationAttributeId,
                        SqlBuilder.isEqualToWhenPresent(filterMap.getConfigValueAttributeId()))
                .build()
                .execute()
                .stream()
                .map(ConfigurationValueDAOImpl::toDomainModel)
                .flatMap(DAOLoggingSupport::logAndSkipOnError)
                .filter(predicate)
                .collect(Collectors.toList()));
    }

    @Override
    public Result<String> getConfigAttributeValue(final Long configId, final Long attrId) {
        return Result.tryCatch(() -> {

            final List<ConfigurationValueRecord> records = this.configurationValueRecordMapper.selectByExample()
                    .where(
                            ConfigurationValueRecordDynamicSqlSupport.configurationId,
                            isEqualTo(configId))

                    .and(
                            ConfigurationValueRecordDynamicSqlSupport.configurationAttributeId,
                            SqlBuilder.isEqualTo(attrId))
                    .build()
                    .execute();

            if (records == null) {
                throw new NoSuchElementException(
                        "No SEB setting attribute value found for configId: " + configId + " attrId: " + attrId);
            }
            if (records.size() > 1) {
                log.warn("Found more then one attribute value for configId: {}, attrId:{} select first one.", configId,
                        attrId);
            }

            final String value = records.get(0).getValue();
            if (value == null) {
                return StringUtils.EMPTY;
            }
            return value;
        });
    }

    @Override
    public Result<Collection<ConfigurationValue>> getConfigAttributeValues(final Long configId, final Set<Long> attrIds) {
        return Result.tryCatch(() -> {
            if (attrIds == null || attrIds.isEmpty()) {
                return Collections.emptyList();
            }
            
            return this.configurationValueRecordMapper
                    .selectByExample()
                    .where(
                            ConfigurationValueRecordDynamicSqlSupport.configurationId,
                            SqlBuilder.isEqualTo(configId))
                    .and(
                            ConfigurationValueRecordDynamicSqlSupport.configurationAttributeId,
                            SqlBuilder.isIn(attrIds))
                    .build()
                    .execute()
                    .stream()
                    .map(ConfigurationValueDAOImpl::toDomainModel)
                    .flatMap(DAOLoggingSupport::logAndSkipOnError)
                    .toList();
        });
    }

    @Override
    public void applyIgnoreSEBService(final Long institutionId, final Long configurationId) {
        try {

            final String val = this.getConfigAttributeValue(configurationId, 318L).getOrThrow();
            final boolean ignoreSEBService = BooleanUtils.toBoolean(val);
            if (ignoreSEBService) {
                // set default values sebServicePolicy
                this.setDefaultValues(institutionId, configurationId, 300L)
                        .onError(error -> log.warn("Failed to set defaultValue on IgnoreSEBService for sebServicePolicy"));
                // set default values enableWindowsUpdate
                this.setDefaultValues(institutionId, configurationId, 321L)
                        .onError(error -> log.warn("Failed to set defaultValue on IgnoreSEBService for enableWindowsUpdate"));
                // set default values enableChromeNotifications
                this.setDefaultValues(institutionId, configurationId, 322L)
                        .onError(error -> log.warn("Failed to set defaultValue on IgnoreSEBService for enableChromeNotifications"));
                // set default values allowScreenSharing
                this.setDefaultValues(institutionId, configurationId, 303L)
                        .onError(error -> log.warn("Failed to set defaultValue on IgnoreSEBService for allowScreenSharing"));
            }

        } catch (final Exception e) {
            log.error("Failed to apply Ignore SEB Service to configuration: {}", configurationId, e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ConfigurationValue>> allOf(final Set<Long> pks) {
        return Result.tryCatch(() -> {

            if (pks == null || pks.isEmpty()) {
                return Collections.emptyList();
            }

            return this.configurationValueRecordMapper.selectByExample()
                    .where(ConfigurationValueRecordDynamicSqlSupport.id, isIn(new ArrayList<>(pks)))
                    .build()
                    .execute()
                    .stream()
                    .map(ConfigurationValueDAOImpl::toDomainModel)
                    .flatMap(DAOLoggingSupport::logAndSkipOnError)
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ConfigurationValue>> allRootAttributeValues(
            final Long institutionId,
            final Long configurationId) {

        return Result.tryCatch(() -> this.configurationValueRecordMapper
                .selectByExample()
                .join(ConfigurationAttributeRecordDynamicSqlSupport.configurationAttributeRecord)
                .on(
                        ConfigurationAttributeRecordDynamicSqlSupport.id,
                        SqlBuilder.equalTo(ConfigurationValueRecordDynamicSqlSupport.configurationAttributeId))
                .where(
                        ConfigurationValueRecordDynamicSqlSupport.institutionId,
                        SqlBuilder.isEqualToWhenPresent(institutionId))
                .and(
                        ConfigurationValueRecordDynamicSqlSupport.configurationId,
                        SqlBuilder.isEqualTo(configurationId))
                .and(
                        ConfigurationAttributeRecordDynamicSqlSupport.parentId,
                        SqlBuilder.isNull())
                .build()
                .execute()
                .stream()
                .map(ConfigurationValueDAOImpl::toDomainModel)
                .flatMap(DAOLoggingSupport::logAndSkipOnError)
                .collect(Collectors.toSet()));
    }

    @Override
    @Transactional
    public Result<ConfigurationValue> createNew(final ConfigurationValue data) {
        return checkInstitutionalIntegrity(data)
                .map(this::checkFollowUpIntegrity)
                .map(this::checkCreationIntegrity)
                .flatMap(this::attributeRecord)
                .map(attributeRecord -> {

                    final String value = (data.value != null)
                            ? data.value
                            : attributeRecord.getDefaultValue();
                    final ConfigurationValueRecord newRecord = new ConfigurationValueRecord(
                            null,
                            data.institutionId,
                            data.configurationId,
                            data.attributeId,
                            data.listIndex,
                            value);

                    this.configurationValueRecordMapper.insert(newRecord);

                    List<ConfigurationValueRecord> newResults = configurationValueRecordMapper
                            .selectByExample()
                            .where(
                                    institutionId,
                                    SqlBuilder.isEqualToWhenPresent(data.institutionId))
                            .and(
                                    configurationId,
                                    isEqualTo(data.configurationId))
                            .and(
                                    configurationAttributeId,
                                    isEqualTo(data.attributeId))
                            .and(
                                    listIndex,
                                    isEqualTo(data.listIndex))
                            .build()
                            .execute();

                    if (newResults == null || newResults.size() != 1) {
                        log.warn("Expected one value but found none or more then one: {}", newResults);
                        return newRecord;
                    }

                    return newResults.get(0);
                })
                .flatMap(ConfigurationValueDAOImpl::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<ConfigurationValue> save(final ConfigurationValue data) {
        return checkInstitutionalIntegrity(data)
                .map(this::checkFollowUpIntegrity)
                .map(this::saveData)
                .flatMap(ConfigurationValueDAOImpl::toDomainModel)
                .onError(TransactionHandler::rollback);
    }
    
    @Override
    public Result<ConfigurationValue> saveForce(final ConfigurationValue data) {
        return checkInstitutionalIntegrity(data)
                .map(this::saveData)
                .flatMap(ConfigurationValueDAOImpl::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<Void> saveQuitPassword(final Long configId, final String pwd) {
        return Result.tryCatch(() -> {

            final Long hashedQuitPasswordId = configurationAttributeRecordMapper.selectIdsByExample()
                    .where(ConfigurationAttributeRecordDynamicSqlSupport.name, isEqualTo("hashedQuitPassword"))
                    .build()
                    .execute()
                    .get(0);

            UpdateDSL<MyBatis3UpdateModelAdapter<Integer>> dsl = UpdateDSL.updateWithMapper(
                    configurationValueRecordMapper::update, configurationValueRecord);

            if (StringUtils.isNotBlank(pwd)) {
                dsl = dsl.set(value).equalTo(pwd);
            } else {
                dsl = dsl.set(value).equalToNull();
            }

            final Integer execute = dsl.where(configurationId, isEqualTo(configId))
                    .and(configurationAttributeId, isEqualTo(hashedQuitPasswordId))
                    .build()
                    .execute();

            if (execute == null || execute != 1) {
                throw new NoResourceFoundException(EntityType.CONFIGURATION_VALUE, "Failed to force save");
            }
        });
    }

    @Override
    @Transactional
    public Result<Collection<EntityKey>> delete(final Set<EntityKey> all) {
        return Result.tryCatch(() -> extractPKsFromKeys(all)
                .stream()
                .map(pk -> {
                    this.configurationValueRecordMapper.deleteByPrimaryKey(pk);
                    return new EntityKey(pk, EntityType.CONFIGURATION_VALUE);
                })
                .collect(Collectors.toList()));
    }

    @Override
    @Transactional(readOnly = true)
    public Result<ConfigurationTableValues> getTableValues(
            final Long institutionId,
            final Long configurationId,
            final Long attributeId) {

        return attributeRecordById(attributeId)
                .flatMap(this::getAttributeMapping)
                .map(attributeMapping -> {
                    // get all values of the table
                    final List<Long> attrs = (attributeMapping != null && !attributeMapping.isEmpty())
                            ? new ArrayList<>(attributeMapping.keySet())
                            : Collections.emptyList();
                    final List<TableValue> values = this.configurationValueRecordMapper.selectByExample()
                            .where(
                                    ConfigurationValueRecordDynamicSqlSupport.institutionId,
                                    isEqualTo(institutionId))
                            .and(
                                    ConfigurationValueRecordDynamicSqlSupport.configurationId,
                                    isEqualTo(configurationId))
                            .and(
                                    ConfigurationValueRecordDynamicSqlSupport.configurationAttributeId,
                                    SqlBuilder.isInWhenPresent(attrs))
                            .build()
                            .execute()
                            .stream()
                            .map(value -> new TableValue(
                                    value.getConfigurationAttributeId(),
                                    value.getListIndex(),
                                    value.getValue()))
                            .collect(Collectors.toList());

                    return new ConfigurationTableValues(
                            institutionId,
                            configurationId,
                            attributeId,
                            values);
                });
    }

    @Override
    @Transactional
    public Result<List<List<ConfigurationValue>>> getOrderedTableValues(
            final Long institutionId,
            final Long configurationId,
            final Long attributeId,
            final boolean fixMissingValues) {

        return Result.tryCatch(() -> {

            final List<ConfigurationAttributeRecord> attributes = this.configurationAttributeRecordMapper
                    .selectByExample()
                    .where(
                            ConfigurationAttributeRecordDynamicSqlSupport.parentId,
                            SqlBuilder.isEqualTo(attributeId))
                    .build()
                    .execute()
                    .stream()
                    .sorted((r1, r2) -> r1.getName().compareToIgnoreCase(r2.getName()))
                    .toList();

            final Map<Integer, Map<Long, ConfigurationValue>> indexMapping = createIndexMapping(
                    institutionId,
                    configurationId,
                    attributeId);

            checkIndexIntegrity(
                    institutionId,
                    configurationId,
                    attributeId,
                    indexMapping,
                    true);

            final List<List<ConfigurationValue>> result = new ArrayList<>();
            final List<Integer> rows = new ArrayList<>(indexMapping.keySet());
            rows.sort(Comparator.naturalOrder());
            rows.forEach(i -> {

                final Map<Long, ConfigurationValue> rowValuesMapping = indexMapping.get(i);
                final List<ConfigurationValue> rowValues = attributes
                        .stream()
                        .map(attr -> {
                            final ConfigurationValue configurationValue = rowValuesMapping.get(attr.getId());
                            if (configurationValue == null && fixMissingValues) {
                                return handleMissingValue(attr, institutionId, configurationId, i);
                            }
                            return configurationValue;
                        })
                        .collect(Collectors.toList());
                result.add(rowValues);
            });

            return result;
        });
    }

    @Override
    public int getTableSize(final Long configurationId, final Long attributeId) {
        try {

            final Long childAttributeId = this.configurationAttributeRecordMapper
                    .selectIdsByExample()
                    .where(
                            ConfigurationAttributeRecordDynamicSqlSupport.parentId,
                            isEqualTo(attributeId))
                    .build()
                    .execute()
                    .stream().findFirst().orElse(null);

            final Long count = configurationValueRecordMapper
                    .countByExample()
                    .where(
                            ConfigurationValueRecordDynamicSqlSupport.configurationId,
                            isEqualTo(configurationId))
                    .and(
                            ConfigurationValueRecordDynamicSqlSupport.configurationAttributeId,
                            isEqualTo(childAttributeId)
                    )
                    .build()
                    .execute();
            
            return count.intValue();

        } catch (final Exception e) {
            log.warn("Failed to get seb settings attribute table size for table: {}", attributeId, e);
        }
        return 0;
    }

    @Override
    @Transactional
    public Result<ConfigurationTableValues> saveTableValues(final ConfigurationTableValues value) {
        return this.checkTableIntegrity(value)
                .flatMap(this.configurationDAOBatchService::saveNewTableValues)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<Set<EntityKey>> setDefaultValues(
            final Long institutionId,
            final Long configurationId,
            final Long attributeId) {

        return attributeRecordById(attributeId)
                .flatMap(this::getAttributeMapping)
                .map(attributeMapping -> {

                    final Set<EntityKey> tableValues = new HashSet<>();
                    if (attributeMapping != null && !attributeMapping.isEmpty()) {
                        final List<Long> attrs = new ArrayList<>(attributeMapping.keySet());
                        tableValues.addAll(this.configurationValueRecordMapper.selectByExample()
                                .where(
                                        ConfigurationValueRecordDynamicSqlSupport.institutionId,
                                        isEqualTo(institutionId))
                                .and(
                                        ConfigurationValueRecordDynamicSqlSupport.configurationId,
                                        isEqualTo(configurationId))
                                .and(
                                        ConfigurationValueRecordDynamicSqlSupport.configurationAttributeId,
                                        SqlBuilder.isInWhenPresent(attrs))
                                .build()
                                .execute()
                                .stream()
                                .map(r -> new EntityKey(r.getId(), EntityType.CONFIGURATION_VALUE))
                                .collect(Collectors.toSet()));

                        // if there are table values, delete them first and init defaults
                        if (!tableValues.isEmpty()) {
                            this.delete(tableValues)
                                    .getOrThrow();

                            initTableValues(institutionId, configurationId, attributeId);
                        }
                    }

                    // get the attribute value reset to defaultValue and save
                    final List<ConfigurationValueRecord> values = this.configurationValueRecordMapper.selectByExample()
                            .where(
                                    ConfigurationValueRecordDynamicSqlSupport.institutionId,
                                    isEqualTo(institutionId))
                            .and(
                                    ConfigurationValueRecordDynamicSqlSupport.configurationId,
                                    isEqualTo(configurationId))
                            .and(
                                    ConfigurationValueRecordDynamicSqlSupport.configurationAttributeId,
                                    SqlBuilder.isEqualTo(attributeId))
                            .build()
                            .execute();

                    if (values.isEmpty()) {
                        return tableValues;
                    } else {
                        if (values.size() > 1) {
                            throw new IllegalStateException("Expected one but get: " + values.size());
                        }

                        final ConfigurationAttributeRecord attribute = this.configurationAttributeRecordMapper
                                .selectByPrimaryKey(attributeId);
                        final String defaultValue = attribute.getDefaultValue();

                        final ConfigurationValueRecord oldRec = values.get(0);
                        final ConfigurationValueRecord newRec = new ConfigurationValueRecord(
                                oldRec.getId(),
                                oldRec.getInstitutionId(),
                                oldRec.getConfigurationId(),
                                oldRec.getConfigurationAttributeId(),
                                oldRec.getListIndex(),
                                defaultValue);

                        this.configurationValueRecordMapper.updateByPrimaryKey(newRec);

                        final HashSet<EntityKey> result = new HashSet<>();
                        result.add(new EntityKey(newRec.getId(), EntityType.CONFIGURATION_VALUE));
                        result.addAll(tableValues);
                        return result;
                    }
                });
    }

    private void initTableValues(final Long institutionId, final Long configurationId, final Long attributeId) {
        // get table init values and save
        final List<Long> childAttributes = this.configurationAttributeRecordMapper.selectIdsByExample()
                .where(
                        ConfigurationAttributeRecordDynamicSqlSupport.parentId,
                        isEqualTo(attributeId))
                .build()
                .execute();
        // get all attributes and map the names to id's
        final Map<String, ConfigurationAttribute> attributeMap = this.configurationAttributeRecordMapper
                .selectByExample()
                .build()
                .execute()
                .stream()
                .map(ConfigurationAttributeDAOImpl::toDomainModel)
                .map(Result::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        attr -> attr.name,
                        Function.identity()));

        this.examConfigInitService
                .getAdditionalDefaultValues(institutionId, configurationId, attributeMap::get)
                .stream()
                .filter(attrValue -> childAttributes.contains(attrValue.attributeId))
                .forEach(attrValue -> this.configurationValueRecordMapper
                        .insert(new ConfigurationValueRecord(
                                null,
                                attrValue.institutionId,
                                attrValue.configurationId,
                                attrValue.attributeId,
                                attrValue.listIndex,
                                attrValue.value)));
    }

    // get all attributes of the table (columns) mapped to attribute id
    private Result<Map<Long, ConfigurationAttributeRecord>> getAttributeMapping(
            final ConfigurationAttributeRecord attributeRecord) {

        return Result.tryCatch(() -> {
            final List<ConfigurationAttributeRecord> columnAttributes =
                    this.configurationAttributeRecordMapper.selectByExample()
                            .where(
                                    ConfigurationAttributeRecordDynamicSqlSupport.parentId,
                                    isEqualTo(attributeRecord.getId()))
                            .build()
                            .execute();

            return columnAttributes
                    .stream()
                    .collect(Collectors.toMap(ConfigurationAttributeRecord::getId, Function.identity()));
        });
    }

    private Result<ConfigurationAttributeRecord> attributeRecord(final ConfigurationValue value) {
        return attributeRecordById(value.attributeId);
    }

    private Result<ConfigurationAttributeRecord> attributeRecordById(final Long id) {
        return Result.tryCatch(() -> {
            final ConfigurationAttributeRecord record = this.configurationAttributeRecordMapper
                    .selectByPrimaryKey(id);
            if (record == null) {
                throw new ResourceNotFoundException(
                        EntityType.CONFIGURATION_ATTRIBUTE,
                        String.valueOf(id));
            }
            return record;
        });
    }

    private Result<ConfigurationValueRecord> recordById(final Long id) {
        return Result.tryCatch(() -> {
            final ConfigurationValueRecord record = this.configurationValueRecordMapper
                    .selectByPrimaryKey(id);
            if (record == null) {
                throw new ResourceNotFoundException(
                        EntityType.CONFIGURATION_VALUE,
                        String.valueOf(id));
            }
            return record;
        });
    }

    private static Result<ConfigurationValue> toDomainModel(final ConfigurationValueRecord record) {
        return Result.tryCatch(() -> new ConfigurationValue(
                record.getId(),
                record.getInstitutionId(),
                record.getConfigurationId(),
                record.getConfigurationAttributeId(),
                record.getListIndex(),
                record.getValue()));
    }

    private Result<ConfigurationValue> checkInstitutionalIntegrity(final ConfigurationValue data) {
        return Result.tryCatch(() -> {
            final ConfigurationRecord r = this.configurationRecordMapper.selectByPrimaryKey(data.configurationId);
            if (r.getInstitutionId().longValue() != data.institutionId.longValue()) {
                throw new IllegalArgumentException("Institutional integrity constraint violation");
            }
            return data;
        });
    }

    private ConfigurationValue checkFollowUpIntegrity(final ConfigurationValue data) {
        checkFollowUp(data.configurationId);
        return data;
    }

    private void checkFollowUp(final Long configurationId) {
        final ConfigurationRecord config = this.configurationRecordMapper
                .selectByPrimaryKey(configurationId);

        if (!BooleanUtils.toBoolean(config.getFollowup())) {
            throw new IllegalArgumentException(
                    "Forbidden to modify an configuration value of a none follow-up configuration");
        }
    }

    private ConfigurationValue checkCreationIntegrity(final ConfigurationValue data) {
        final Long exists = this.configurationValueRecordMapper.countByExample()
                .where(
                        ConfigurationValueRecordDynamicSqlSupport.configurationId,
                        isEqualTo(data.configurationId))
                .and(
                        ConfigurationValueRecordDynamicSqlSupport.configurationAttributeId,
                        isEqualTo(data.attributeId))
                .and(
                        ConfigurationValueRecordDynamicSqlSupport.listIndex,
                        isEqualTo(data.listIndex))
                .build()
                .execute();

        if (exists != null && exists > 0) {
            throw new IllegalArgumentException(
                    "The configuration value already exists");
        }

        return data;
    }

    private Optional<Long> getByProperties(final ConfigurationValue data) {
        return this.configurationValueRecordMapper.selectIdsByExample()
                .where(
                        ConfigurationValueRecordDynamicSqlSupport.configurationId,
                        isEqualTo(data.configurationId))
                .and(
                        ConfigurationValueRecordDynamicSqlSupport.configurationAttributeId,
                        isEqualTo(data.attributeId))
                .and(
                        ConfigurationValueRecordDynamicSqlSupport.listIndex,
                        isEqualTo(data.listIndex))
                .build()
                .execute()
                .stream()
                .findFirst();
    }

    private ConfigurationValueRecord saveData(final ConfigurationValue data) {
        final Long id;
        if (data.id == null) {

            id = getByProperties(data)
                    .orElseGet(() -> {
                        log.debug("Missing SEB exam configuration attrribute value for: {}", data);
                        log.debug("Use self-healing strategy to recover from missing SEB exam "
                                        + "configuration attrribute value\n**** Create new AttributeValue for: {}",
                                data);

                        createNew(data);
                        return getByProperties(data)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                        EntityType.CONFIGURATION_VALUE,
                                        String.valueOf(data.attributeId)));

                    });
        } else {
            id = data.id;
        }

        final ConfigurationValueRecord newRecord = new ConfigurationValueRecord(
                id,
                null,
                null,
                null,
                data.listIndex,
                data.value);

        Integer execute = UpdateDSL.updateWithMapper(configurationValueRecordMapper::update, configurationValueRecord)
                .set(listIndex).equalTo(data.listIndex)
                .set(value).equalTo(data.value)
                .where(ConfigurationValueRecordDynamicSqlSupport.id, isEqualTo(id))
                .build()
                .execute();
        //this.configurationValueRecordMapper.updateByPrimaryKey(newRecord);
        return this.configurationValueRecordMapper.selectByPrimaryKey(id);
    }

    private ConfigurationValue handleMissingValue(
            final ConfigurationAttributeRecord attr,
            final Long institutionId,
            final Long configurationId,
            final int index) {

        if (log.isDebugEnabled()) {
            log.debug("Missing SEB Setting value detected for attribute: {} try to create one", attr);
        }

        // first try to find value if one already exists, return that
        Optional<ConfigurationValueRecord> first = this.configurationValueRecordMapper.selectByExample()
                .where(
                        ConfigurationValueRecordDynamicSqlSupport.configurationId,
                        isEqualTo(configurationId))
                .and(
                        configurationAttributeId,
                        isEqualTo(attr.getId()))
                .and(
                        listIndex,
                        isEqualTo(index))
                .build()
                .execute()
                .stream()
                .findFirst();

        if (first.isPresent()) {
            log.info("Found missing SEB Setting value: {}", first.get());
            return toDomainModel(first.get()).getOr(null);
        }

        // TODO make this directly not with createNew since this makes varous checks and is slow
        final ConfigurationValue newValue = createNew(new ConfigurationValue(
                null,
                institutionId,
                configurationId,
                attr.getId(),
                index,
                attr.getDefaultValue()))
                .onError(error -> log.error("Failed to create missing SEB Setting value: {}", error.getMessage()))
                .getOr(null);

            log.info("Created missing SEB Setting value : {} for attribute: {}", newValue, attr);

        return newValue;
    }

    private  Result<ConfigurationTableValues> checkTableIntegrity(
            final ConfigurationTableValues value) {

        return Result.tryCatch(() -> {
            // check that the table values indices are correct and concise. If not throw
            final Map<Integer, Map<Long, ConfigurationValue>> indexMapping = new HashMap<>();
            value.values.forEach(val -> {
                final Map<Long, ConfigurationValue> rowValues = indexMapping.computeIfAbsent(
                        val.listIndex,
                        key -> new HashMap<>());
                rowValues.put(
                        val.attributeId,
                        new ConfigurationValue(null, null, value.configurationId, val.attributeId, val.listIndex, val.value));
            });

            checkIndexIntegrity(
                    value.institutionId,
                    value.configurationId,
                    value.attributeId,
                    indexMapping,
                    false);

            return value;
        });
    }

    private void checkIndexIntegrity(
            final Long institutionId,
            final Long configId,
            final Long parentAttributeId,
            final Map<Integer, Map<Long, ConfigurationValue>> indexMapping,
            final boolean fixIt) {

        if (indexMapping == null || indexMapping.isEmpty()) {
            return;
        }

        // check if the table indices are concise. If not and fixIt is true, fix it otherwise throw?
        final List<Integer> rows = new ArrayList<>(indexMapping.keySet());
        rows.sort(Comparator.naturalOrder());

        int size = rows.size();
        int last = rows.getLast();
        if (size <= last) {

            final ConfigurationAttributeRecord parentAttr = configurationAttributeRecordMapper.selectByPrimaryKey(parentAttributeId);
            final String attrName = parentAttr != null ? parentAttr.getName() : String.valueOf(parentAttributeId);

            log.warn("Table index integrity mismatch detected for attribute: {} size: {} last index: {}", attrName, size, last);
            if (fixIt) {

                log.info("Going to fix the table value row mismatch. Current index mapping:");
                logIndexMapping(indexMapping);

                try {

                    // first go through all rows and set new indexes to fix gaps
                    final List<TableValue> tableValues = new ArrayList<>();
                    final ConfigurationTableValues value = new ConfigurationTableValues(
                            institutionId,
                            configId,
                            parentAttributeId,
                            tableValues
                    );

                    int index = 0;
                    for (Integer rowId : rows) {
                        Map<Long, ConfigurationValue> vals = indexMapping.get(rowId);
                        if (vals != null) {
                            for (ConfigurationValue v :vals.values()) {
                                tableValues.add(new TableValue(
                                        v.attributeId,
                                        index,
                                        v.value
                                ));
                            }
                            index++;
                        }
                    }

                    // save the new fixed values
                    final ConfigurationTableValues newlySavedValues = configurationDAOBatchService
                            .saveNewTableValues(value)
                            .getOrThrow();

                    // re-fetch the indexMapping from newly saved values
                    final Map<Integer, Map<Long, ConfigurationValue>> newIndexMapping = createIndexMapping(
                            institutionId,
                            configId,
                            parentAttributeId);

                    // push to current index mapping
                    indexMapping.clear();
                    indexMapping.putAll(newIndexMapping);

                    log.info("Fixed index mapping:");
                    logIndexMapping(indexMapping);

                } catch (Exception e) {
                    log.error("Failed to repair table value row mismatch. cause: {}", e.getMessage());
                    throw e;
                }

            } else {
                throw new IllegalArgumentException("Table index integrity mismatch detected for attribute: " + attrName);
            }
        }
    }

    private @NonNull Map<Integer, Map<Long, ConfigurationValue>> createIndexMapping(
            final Long institutionId,
            final Long configurationId,
            final Long parentAttributeId) {

        final Map<Integer, Map<Long, ConfigurationValue>> indexMapping = new HashMap<>();
        this.configurationValueRecordMapper
                .selectByExample()
                .join(ConfigurationAttributeRecordDynamicSqlSupport.configurationAttributeRecord)
                .on(
                        ConfigurationAttributeRecordDynamicSqlSupport.id,
                        SqlBuilder.equalTo(ConfigurationValueRecordDynamicSqlSupport.configurationAttributeId))
                .where(
                        ConfigurationValueRecordDynamicSqlSupport.institutionId,
                        isEqualTo(institutionId))
                .and(
                        ConfigurationValueRecordDynamicSqlSupport.configurationId,
                        isEqualTo(configurationId))
                .and(
                        ConfigurationAttributeRecordDynamicSqlSupport.parentId,
                        SqlBuilder.isEqualTo(parentAttributeId))
                .build()
                .execute()
                .forEach(rec -> {
                    final Map<Long, ConfigurationValue> rowValues = indexMapping.computeIfAbsent(
                            rec.getListIndex(),
                            key -> new HashMap<>());
                    rowValues.put(
                            rec.getConfigurationAttributeId(),
                            ConfigurationValueDAOImpl
                                    .toDomainModel(rec)
                                    .getOrThrow());
                });

        return indexMapping;
    }

    private void logIndexMapping(final Map<Integer, Map<Long, ConfigurationValue>> indexMap) {
        try {

            final List<Integer> rows = new ArrayList<>(indexMap.keySet());
            rows.sort(Comparator.naturalOrder());
            for (Integer row : rows) {
                final Map<Long, ConfigurationValue> longConfigurationValueMap = indexMap.get(row);
                log.info("--> {} ", longConfigurationValueMap);
            }

        } catch (Exception e) {
            log.error("Failed to log indexMap: {}", e.getMessage());
        }
    }


}
