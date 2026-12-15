/*
 * Copyright (c) 2023 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl;

import static org.mybatis.dynamic.sql.SqlBuilder.*;

import java.io.Serial;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import ch.ethz.seb.sebserver.gbl.model.exam.Exam;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.*;
import org.apache.commons.lang3.BooleanUtils;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.exam.ScreenProctoringSettings;
import ch.ethz.seb.sebserver.gbl.model.session.ScreenProctoringGroup;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ScreenProctoringGroopRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ScreenProctoringGroupDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.TransactionHandler;

@Lazy
@Component
public class ScreenProctoringGroupDAOImpl implements ScreenProctoringGroupDAO {

    private static final Logger log = LoggerFactory.getLogger(ScreenProctoringGroupDAOImpl.class);

    private final ScreenProctoringGroopRecordMapper screenProctoringGroopRecordMapper;
    private final AdditionalAttributeRecordMapper additionalAttributeRecordMapper;

    public ScreenProctoringGroupDAOImpl(
            final ScreenProctoringGroopRecordMapper screenProctoringGroopRecordMapper,
            final AdditionalAttributeRecordMapper additionalAttributeRecordMapper) {

        this.screenProctoringGroopRecordMapper = screenProctoringGroopRecordMapper;
        this.additionalAttributeRecordMapper = additionalAttributeRecordMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Boolean> isServiceInUse(final Long examId) {
        return Result.tryCatch(() -> this.additionalAttributeRecordMapper.count(c -> c
                .where(
                        AdditionalAttributeRecordDynamicSqlSupport.entityType,
                        SqlBuilder.isEqualTo(EntityType.EXAM.name()))
                .and(
                        AdditionalAttributeRecordDynamicSqlSupport.entityId,
                        SqlBuilder.isEqualTo(examId))
                .and(
                        AdditionalAttributeRecordDynamicSqlSupport.name,
                        SqlBuilder.isEqualTo(ScreenProctoringSettings.ATTR_ENABLE_SCREEN_PROCTORING))
                .and(
                        AdditionalAttributeRecordDynamicSqlSupport.value,
                        SqlBuilder.isEqualTo(String.valueOf(Boolean.TRUE)))) > 0);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<ScreenProctoringGroup> getScreenProctoringGroup(final Long pk) {
        return Result.tryCatch(() -> this.screenProctoringGroopRecordMapper
                .selectByPrimaryKey(pk)
                .orElseThrow(() -> new ResourceNotFoundException(
                        EntityType.SCREEN_PROCTORING_GROUP,
                        String.valueOf(pk))))
                .map(this::toDomainModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<ScreenProctoringGroup> getScreenProctoringGroup(final String uuid) {
        return Result.tryCatch(() -> this.screenProctoringGroopRecordMapper.select(c -> c
                .where(ScreenProctoringGroopRecordDynamicSqlSupport.uuid, isEqualTo(uuid)))
                .getFirst())
                .map(this::toDomainModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ScreenProctoringGroup>> getCollectingGroups(final Long examId) {
        return Result.tryCatch(() -> this.screenProctoringGroopRecordMapper
                .select(c -> c
                .where(ScreenProctoringGroopRecordDynamicSqlSupport.examId, isEqualTo(examId)))
                .stream()
                .map(this::toDomainModel)
                .collect(Collectors.toList()));
    }

    @Override
    @Transactional
    public Result<ScreenProctoringGroup> reservePlaceInCollectingGroup(final Long examId, final int maxSize) {

        return Result.tryCatch(() -> {
            final Optional<ScreenProctoringGroopRecord> room =
                    this.screenProctoringGroopRecordMapper
                            .select(c -> c
                            .where(ScreenProctoringGroopRecordDynamicSqlSupport.examId, isEqualTo(examId)))
                            .stream()
                            .filter(r -> maxSize <= 0 || r.getSize() < maxSize)
                            .findFirst();

            if (room.isPresent()) {
                return room.get();
            } else {
                throw new AllGroupsFullException();
            }
        })
                .map(this::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<ScreenProctoringGroup> releasePlaceInCollectingGroup(final Long examId, final Long groupId) {
        return Result.tryCatch(() -> {
            final ScreenProctoringGroopRecord record =
                    this.screenProctoringGroopRecordMapper.selectByPrimaryKey(groupId)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    EntityType.SCREEN_PROCTORING_GROUP,
                                    String.valueOf(groupId)));

            this.screenProctoringGroopRecordMapper.update(c -> c
                    .set(ScreenProctoringGroopRecordDynamicSqlSupport.size)
                    .equalTo(record.getSize() - 1)
                    .where(ScreenProctoringGroopRecordDynamicSqlSupport.id, isEqualTo(groupId)));

            return this.screenProctoringGroopRecordMapper.selectByPrimaryKey(groupId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            EntityType.SCREEN_PROCTORING_GROUP,
                            String.valueOf(groupId)));
        })
                .map(this::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<ScreenProctoringGroup> createNewGroup(final ScreenProctoringGroup group) {
        return Result.tryCatch(() -> {

            final ScreenProctoringGroopRecord screenProctoringGroopRecord = new ScreenProctoringGroopRecord(
                    null, group.examId, group.uuid, group.name, 0, group.additionalData,
                    BooleanUtils.toIntegerObject(group.isFallback), 
                    group.sebGroupId);

            this.screenProctoringGroopRecordMapper.insert(screenProctoringGroopRecord);

            return this.screenProctoringGroopRecordMapper
                    .selectByPrimaryKey(screenProctoringGroopRecord.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            EntityType.SCREEN_PROCTORING_GROUP,
                            String.valueOf(screenProctoringGroopRecord.getId())));
        })
                .map(this::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<EntityKey> deleteGroup(final Long pk) {
        return Result.tryCatch(() -> {

            this.screenProctoringGroopRecordMapper
                    .deleteByPrimaryKey(pk);

            return new EntityKey(pk, EntityType.SCREEN_PROCTORING_GROUP);
        })
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<Collection<EntityKey>> deleteGroups(final Long examId) {
        final Result<Collection<EntityKey>> tryCatch = Result.tryCatch(() -> {

            final List<Long> ids = this.screenProctoringGroopRecordMapper
                    .selectIdsByExample()
                    .where(ScreenProctoringGroopRecordDynamicSqlSupport.examId, isEqualTo(examId))
                    .build()
                    .execute();

            if (ids == null || ids.isEmpty()) {
                log.info("No screen proctoring groups found for exam to delete: {}", examId);
                return Collections.emptyList();
            }

            this.screenProctoringGroopRecordMapper.delete(c -> c
                    .where(ScreenProctoringGroopRecordDynamicSqlSupport.id, isIn(ids)));

            return ids.stream()
                    .map(roomId -> new EntityKey(
                            String.valueOf(roomId),
                            EntityType.REMOTE_PROCTORING_ROOM))
                    .collect(Collectors.toList());

        });
        return tryCatch.onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public void updateGroupSize(
            final String groupUUID,
            final Integer activeCount,
            final Integer totalCount) {

        try {
            this.screenProctoringGroopRecordMapper.update(c -> c
                    .set(ScreenProctoringGroopRecordDynamicSqlSupport.size)
                    .equalToOrNull(activeCount)
                    .where(ScreenProctoringGroopRecordDynamicSqlSupport.uuid, isEqualTo(groupUUID))
                    .and(ScreenProctoringGroopRecordDynamicSqlSupport.size, isNotEqualTo(activeCount)));

        } catch (final Exception e) {
            log.warn("Failed to update SPS group size: {}", e.getMessage());
        }
    }

    @Override
    @Transactional
    public void resetAllForExam(final Long examId) {
        try {

            this.screenProctoringGroopRecordMapper.update(c -> c
                    .set(ScreenProctoringGroopRecordDynamicSqlSupport.size)
                    .equalTo(0)
                    .where(ScreenProctoringGroopRecordDynamicSqlSupport.examId, isEqualTo(examId)));

        } catch (final Exception e) {
            log.warn("Failed to reset SPS groups size: {}", e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasActiveGroups() {
        try {
            return this.screenProctoringGroopRecordMapper
                    .count(c -> c
                    .leftJoin(ExamRecordDynamicSqlSupport.examRecord)
                    .on(
                            ScreenProctoringGroopRecordDynamicSqlSupport.examId,
                            isEqualTo(ExamRecordDynamicSqlSupport.id))
                    .where(ExamRecordDynamicSqlSupport.status, isEqualTo(Exam.ExamStatus.RUNNING.name()))) > 0;
        } catch (final Exception e) {
            log.error("Failed to check active screen proctoring groups: ", e);
            return false;
        }
    }

    @Override
    @Transactional
    public void updateName(final Long groupId, final String name) {
        try  {

            this.screenProctoringGroopRecordMapper.update(c -> c
                    .set(ScreenProctoringGroopRecordDynamicSqlSupport.name)
                    .equalToOrNull(name)
                    .where(ScreenProctoringGroopRecordDynamicSqlSupport.id, isEqualTo(groupId)));
            
        } catch (final Exception e) {
            log.error("Failed to update name of group: {} new name {}", groupId, name);
        }
    }

    @Override
    @Transactional
    public Result<ScreenProctoringGroup> updateFromSPS(final Long id, final ScreenProctoringGroup groupOnSPS) {
        return Result.tryCatch(() -> {
            this.screenProctoringGroopRecordMapper.update(c -> c
                    .set(ScreenProctoringGroopRecordDynamicSqlSupport.uuid).equalToOrNull(groupOnSPS.uuid)
                    .set(ScreenProctoringGroopRecordDynamicSqlSupport.data).equalToOrNull(groupOnSPS.additionalData)
                    .where(ScreenProctoringGroopRecordDynamicSqlSupport.id, isEqualTo(id)));
            
            return id;
        })
                .flatMap(this::getScreenProctoringGroup)
                .onError(TransactionHandler::rollback);
    }

    private ScreenProctoringGroup toDomainModel(final ScreenProctoringGroopRecord record) {
        return new ScreenProctoringGroup(
                record.getId(),
                record.getExamId(),
                record.getUuid(),
                record.getName(),
                record.getSize(),
                record.getData(),
                BooleanUtils.toBooleanObject(record.getIsFallback()),
                record.getSebGroupId());
    }
    
    public static final class AllGroupsFullException extends RuntimeException {
        @Serial
        private static final long serialVersionUID = 3283129187819160485L;
    }

}
