/*
 * Copyright (c) 2021 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamRecordDynamicSqlSupport.*;
import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamRecordDynamicSqlSupport.lmsSetupId;
import static org.mybatis.dynamic.sql.SqlBuilder.*;

import java.util.*;
import java.util.stream.Collectors;

import ch.ethz.seb.sebserver.gbl.util.Cryptor;
import ch.ethz.seb.sebserver.gbl.util.Pair;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.ExamUUIDMapper;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.*;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.mybatis.dynamic.sql.AndOrCriteriaGroup;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.mybatis.dynamic.sql.dsl.SelectDSL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ch.ethz.seb.sebserver.gbl.Constants;
import ch.ethz.seb.sebserver.gbl.api.APIMessage;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.Domain;
import ch.ethz.seb.sebserver.gbl.model.exam.Exam;
import ch.ethz.seb.sebserver.gbl.model.exam.Exam.ExamStatus;
import ch.ethz.seb.sebserver.gbl.model.exam.Exam.ExamType;
import ch.ethz.seb.sebserver.gbl.model.exam.QuizData;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.gbl.util.Utils;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientConnectionRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.InstitutionRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.LmsSetupRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ExamRecord;

@Lazy
@Component
public class ExamRecordDAO {

    private static final Logger log = LoggerFactory.getLogger(ExamRecordDAO.class);

    private final ExamRecordMapper examRecordMapper;
    private final ExamUUIDMapper examUUIDMapper;
    private final ClientConnectionRecordMapper clientConnectionRecordMapper;
    private final Cryptor cryptor;

    public ExamRecordDAO(
            final ExamRecordMapper examRecordMapper,
            final ExamUUIDMapper examUUIDMapper,
            final ClientConnectionRecordMapper clientConnectionRecordMapper,
            final Cryptor cryptor) {

        this.examRecordMapper = examRecordMapper;
        this.examUUIDMapper = examUUIDMapper;
        this.clientConnectionRecordMapper = clientConnectionRecordMapper;
        this.cryptor = cryptor;
    }

    @Transactional(readOnly = true)
    public Result<ExamRecord> recordById(final Long id) {
        return Result.tryCatch(() -> {
            return this.examRecordMapper.selectByPrimaryKey(id)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            EntityType.EXAM,
                            String.valueOf(id)));
        });
    }

    @Transactional(readOnly = true)
    public Result<Long> idByExternalQuizId(final Long lmsId, final String externalQuizId) {
        return Result.tryCatch(() -> {
            List<Long> ids = this.examRecordMapper.selectIdsByExample()
                    .where(
                            externalId,
                            isEqualToWhenPresent(externalQuizId))
                    .and(lmsSetupId, isEqualToWhenPresent(lmsId))
                    .build()
                    .execute();

            if (ids == null || ids.isEmpty()) {
                throw new NoResourceFoundException(EntityType.EXAM, "No Exam found for externalId: " + externalQuizId + " and lmsSetupId: " + lmsId);
            }

            if (ids.size() > 1) {
                log.warn("Expected one Exam for external Id: {} but found: {}. Take first in the list and go on", externalQuizId ,ids);
            }
            return ids.getFirst();
        });
    }

    @Transactional(readOnly = true)
    public Result<ExamRecord> recordByClientConnection(final Long connectionId) {
        return Result.tryCatch(() -> this.clientConnectionRecordMapper
                .selectByPrimaryKey(connectionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        EntityType.CLIENT_CONNECTION,
                        String.valueOf(connectionId))))
                .flatMap(ccRecord -> recordById(ccRecord.getExamId()));
    }

    @Transactional(readOnly = true)
    public Result<Collection<ExamRecord>> all(final Long institutionId, final Boolean active) {
        return Result.tryCatch(() -> this.examRecordMapper.select(c -> c
                .where(
                        ExamRecordDynamicSqlSupport.institutionId,
                        isEqualToWhenPresent(institutionId))
                .and(
                        ExamRecordDynamicSqlSupport.active,
                        isEqualToWhenPresent(BooleanUtils.toIntegerObject(active)))));
    }

    @Transactional(readOnly = true)
    public Result<Collection<Long>> allInstitutionIdsByQuizId(final String quizId) {
        return Result.tryCatch(() -> {
            if (StringUtils.isBlank(quizId)) {
                return Collections.emptyList();
            }

            return this.examRecordMapper.select(c -> c
                    .where(
                            ExamRecordDynamicSqlSupport.externalId,
                            isEqualTo(quizId))
                    .and(
                            ExamRecordDynamicSqlSupport.active,
                            isEqualToWhenPresent(BooleanUtils.toIntegerObject(true))))
                    .stream()
                    .map(ExamRecord::getInstitutionId)
                    .collect(Collectors.toList());
        });
    }

    @Transactional(readOnly = true)
    public Result<Collection<ExamRecord>> allMatching(final FilterMap filterMap, final List<String> stateNames) {

        return Result.tryCatch(() -> this.examRecordMapper.select(c -> {

            // If we have a sort on institution name, join the institution table
            // If we have a sort on lms setup name, join lms setup table
            // otherwise no join
            SelectDSL.QueryExpressionWhereBuilder whereClause =
                    (filterMap.getBoolean(FilterMap.ATTR_ADD_INSITUTION_JOIN))
                            ? c
                                    .join(InstitutionRecordDynamicSqlSupport.institutionRecord)
                                    .on(
                                            InstitutionRecordDynamicSqlSupport.id,
                                            SqlBuilder.isEqualTo(ExamRecordDynamicSqlSupport.institutionId))
                                    .where(
                                            ExamRecordDynamicSqlSupport.active,
                                            isEqualToWhenPresent(filterMap.getActiveAsInt()))
                            : (filterMap.getBoolean(FilterMap.ATTR_ADD_LMS_SETUP_JOIN))
                                    ? c
                                            .join(LmsSetupRecordDynamicSqlSupport.lmsSetupRecord)
                                            .on(
                                                    LmsSetupRecordDynamicSqlSupport.id,
                                                    SqlBuilder.isEqualTo(ExamRecordDynamicSqlSupport.lmsSetupId))
                                            .where(
                                                    ExamRecordDynamicSqlSupport.active,
                                                    isEqualToWhenPresent(filterMap.getActiveAsInt()))
                                    : c
                                            .where(
                                                    ExamRecordDynamicSqlSupport.active,
                                                    isEqualToWhenPresent(filterMap.getActiveAsInt()));

            // Institution and LMS filter, no multiple OR/IN currently implemented
            whereClause = whereClause
                    .and(
                            ExamRecordDynamicSqlSupport.institutionId,
                            isEqualToWhenPresent(filterMap.getInstitutionId()))
                    .and(
                            ExamRecordDynamicSqlSupport.lmsSetupId,
                            isEqualToWhenPresent(filterMap.getLmsSetupId()));

            // Exam Types (OR/IN when multiple)
            String examType = filterMap.getExamType();
            if (StringUtils.isNotBlank(examType)) {
                if (examType.contains(Constants.LIST_SEPARATOR)) {
                    final List<String> examTypes = Arrays.asList(StringUtils.split(examType, Constants.LIST_SEPARATOR));
                    whereClause = whereClause
                            .and(
                                    ExamRecordDynamicSqlSupport.type,
                                    isInWhenPresent(examTypes));
                } else {
                    whereClause = whereClause
                            .and(
                                    ExamRecordDynamicSqlSupport.type,
                                    isEqualToWhenPresent(examType));
                }
            }

            // Supporter like clause when supporterUUID is available
            final String supporterUUID = filterMap.getSQLWildcard(FilterMap.ATTR_SUPPORTER_USER_ID);
            if (StringUtils.isNotBlank(supporterUUID)) {
                whereClause = whereClause.and(
                        supporter,
                        SqlBuilder.isLike(supporterUUID));
            }

            // SEBSERV-298 hide missing Exams when flag is set
            if (filterMap.getBoolean(Exam.FILTER_ATTR_HIDE_MISSING)) {
                whereClause = whereClause.and(
                        ExamRecordDynamicSqlSupport.lmsAvailable,
                        SqlBuilder.isGreaterThan(0));
            }

            // Exam Status filter, multiple OR/IN possible
            final String examStatus = filterMap.getExamStatus();
            if (StringUtils.isNotBlank(examStatus)) {
                if (examStatus.contains(Constants.LIST_SEPARATOR)) {
                    final List<String> state_names = Arrays.asList(StringUtils.split(examStatus, Constants.LIST_SEPARATOR));
                    whereClause = whereClause
                            .and(
                                    ExamRecordDynamicSqlSupport.status,
                                    isInWhenPresent(state_names));
                } else {
                    whereClause = whereClause
                            .and(
                                    ExamRecordDynamicSqlSupport.status,
                                    isEqualToWhenPresent(examStatus));
                }
            } else if (stateNames != null && !stateNames.isEmpty()) {
                whereClause = whereClause
                        .and(
                                ExamRecordDynamicSqlSupport.status,
                                isIn(stateNames));
            }

            // Start time clause... when FILTER_ATTR_START_TIME_MILLIS is available restrict search on user day span
            //                      otherwise search for Exams with start time greater than given date/time
            final Long startTime = filterMap.getLong(Exam.FILTER_ATTR_START_TIME_MILLIS);
            if (startTime != null) {
                final DateTimeZone userTimeZone = filterMap.getUserTimeZone();
                final Pair<Long, Long> userDaySpanMillis = Utils.getUserDaySpanMillis(startTime, userTimeZone);
                if (userDaySpanMillis != null) {
                    whereClause = whereClause
                            .and(
                                    quizStartTime,
                                    isGreaterThanOrEqualTo( Utils.toDateTimeUTC(userDaySpanMillis.a)),
                                    and(
                                            quizStartTime, 
                                            isLessThanOrEqualTo(Utils.toDateTimeUTC(userDaySpanMillis.b))));
                }
            } else if (filterMap.getExamFromTime() != null) {
                whereClause = whereClause
                        .and(
                                ExamRecordDynamicSqlSupport.quizEndTime,
                                isGreaterThanOrEqualToWhenPresent(filterMap.getExamFromTime()),
                                or(ExamRecordDynamicSqlSupport.quizEndTime, isNull()));
            }

            // Exam name filter
            final String nameCriteria = filterMap.contains(QuizData.FILTER_ATTR_NAME)
                    ? filterMap.getSQLWildcard(QuizData.FILTER_ATTR_NAME)
                    : filterMap.getSQLWildcard(Domain.EXAM.ATTR_QUIZ_NAME);

            return whereClause
                    .and(
                            ExamRecordDynamicSqlSupport.quizName,
                            isLikeWhenPresent(nameCriteria));
        }));
    }

    @Transactional
    public Result<ExamRecord> updateQuitPassword(final Exam exam, final String pwd) {
        return Result.tryCatch(() -> {
            if (exam.id == null) {
                throw new IllegalArgumentException("Exam.id is null");
            }

            final String examQuitPassword = exam.quitPassword != null
                    ? this.cryptor
                    .decrypt(exam.quitPassword)
                    .getOr(exam.quitPassword)
                    .toString()
                    : null;

            if (Objects.equals(examQuitPassword, pwd)) {
                return this.examRecordMapper.selectByPrimaryKey(exam.id)
                        .orElseThrow(() -> new ResourceNotFoundException(EntityType.EXAM, String.valueOf(exam.id)));
            }

            examRecordMapper.update(c -> c
                    .set(quitPassword).equalToOrNull(getEncryptedQuitPassword(pwd))
                    .where(id, isEqualTo(exam.id)));


            return this.examRecordMapper.selectByPrimaryKey(exam.id)
                    .orElseThrow(() -> new ResourceNotFoundException(EntityType.EXAM, String.valueOf(exam.id)));
        })
                .onError(TransactionHandler::rollback);

    }

    @Transactional
    public Result<ExamRecord> updateState(final Long examId, final ExamStatus status, final String updateId) {
        return recordById(examId)
                .map(examRecord -> {
                    if (updateId != null &&
                            BooleanUtils.isTrue(BooleanUtils.toBooleanObject(examRecord.getUpdating()))) {

                        if (!updateId.equals(examRecord.getLastupdate())) {
                            throw new IllegalStateException("Exam is currently locked: " + examRecord.getExternalId());
                        }
                    }

                    examRecordMapper.update(c -> c
                            .set(ExamRecordDynamicSqlSupport.status).equalTo(status.name())
                            .set(lastModified).equalTo(Utils.getMillisecondsNow())
                            .where(id,  isEqualTo(examRecord.getId())));

                    return this.examRecordMapper.selectByPrimaryKey(examId)
                            .orElseThrow(() -> new ResourceNotFoundException(EntityType.EXAM, String.valueOf(examId)));
                })
                .onError(TransactionHandler::rollback);
    }

    @Transactional
    public Result<ExamRecord> save(final Exam exam) {
        return Result.tryCatch(() -> {

            if (exam.id == null) {
                throw new IllegalArgumentException("Exam.id is null");
            }

            // check internal persistent write-lock
            final ExamRecord oldRecord = this.examRecordMapper.selectByPrimaryKey(exam.id)
                    .orElseThrow(() -> new ResourceNotFoundException(EntityType.EXAM, String.valueOf(exam.id)));
            if (BooleanUtils.isTrue(BooleanUtils.toBooleanObject(oldRecord.getUpdating()))) {
                throw new IllegalStateException("Exam is currently locked: " + exam.externalId);
            }

            // an archived exam cannot be edited anymore, regardless of the status given with the data
            if (ExamStatus.ARCHIVED.name().equals(oldRecord.getStatus())) {
                throw new APIMessage.APIMessageException(
                        APIMessage.ErrorMessage.INTEGRITY_VALIDATION.of("Exam is archived"));
            }

            if (exam.status != null && !exam.status.name().equals(oldRecord.getStatus())) {
                log.info(
                    "Exam state change on save. Exam. {}, Old state: {}, new state: {}",
                    exam.externalId,
                    oldRecord.getStatus(),
                    exam.status);
            }

            examRecordMapper.update(clause -> {
                clause
                        .set(supporter).equalToOrNull((exam.supporter != null)
                                ? StringUtils.join(exam.supporter, Constants.LIST_SEPARATOR_CHAR)
                                : null)
                        .set(type).equalTo((exam.type != null)
                                ? exam.type.name()
                                : ExamType.UNDEFINED.name())
                        .set(browserKeys).equalToWhenPresent(exam.browserExamKeys)
                        .set(lmsSebRestriction).equalTo(1) // seb restriction (deprecated)
                        .set(examTemplateId).equalToOrNull(oldRecord.getExamTemplateId())
                        .set(lastModified).equalTo(Utils.getMillisecondsNow())
                        .set(quizName).equalToWhenPresent(exam.lmsSetupId == null ? exam.name : null)
                        .set(quizStartTime).equalToWhenPresent(exam.lmsSetupId == null ? exam.startTime : null)
                        .set(quizEndTime).equalToWhenPresent(exam.lmsSetupId == null ? exam.endTime : null)
                        .set(followupId).equalToOrNull(exam.followUpId);

                if (StringUtils.isBlank(exam.quitPassword)) {
                    clause.set(quitPassword).equalToNull();
                } else {
                    clause.set(quitPassword).equalTo(Objects.requireNonNull(getEncryptedQuitPassword(exam.quitPassword)));
                }

                return clause
                        .where(id, isEqualTo(exam.id));
            });

            return this.examRecordMapper.selectByPrimaryKey(exam.id)
                    .orElseThrow(() -> new ResourceNotFoundException(EntityType.EXAM, String.valueOf(exam.id)));
        })
                .onError(TransactionHandler::rollback);
    }



    @Transactional
    public Result<ExamRecord> updateFromQuizData(
            final Long examId,
            final QuizData quizData,
            final String updateId) {

        return Result.tryCatch(() -> {

            // check internal persistent write-lock
            final ExamRecord oldRecord = this.examRecordMapper.selectByPrimaryKey(examId)
                    .orElseThrow(() -> new NoResourceFoundException(
                            EntityType.EXAM,
                            "No Exam with Id: " + examId + "found!"));

            if (BooleanUtils.isTrue(BooleanUtils.toBooleanObject(oldRecord.getUpdating()))) {
                throw new IllegalStateException("Exam is currently locked: " + examId);
            }

            examRecordMapper.update(c -> c
                    .set(externalId).equalToOrNull(quizData.id)
                    .set(lastupdate).equalToOrNull(updateId)
                    .set(lastModified).equalTo(Utils.getMillisecondsNow())
                    .set(quizName).equalToOrNull(quizData.getName())
                    .set(quizStartTime).equalToOrNull(quizData.getStartTime())
                    .set(quizEndTime).equalToOrNull(quizData.getEndTime())
                    .where(id, isEqualTo(oldRecord::getId)));

            return this.examRecordMapper.selectByPrimaryKey(examId)
                    .orElseThrow(() -> new ResourceNotFoundException(EntityType.EXAM, String.valueOf(examId)));
        })
                .onError(TransactionHandler::rollback);
    }

    @Transactional
    public Result<ExamRecord> updateLmsNotAvailable(final Long examId, final boolean available, final String updateId) {
        return Result.tryCatch(() -> {

            // check internal persistent write-lock
            final ExamRecord oldRecord = this.examRecordMapper.selectByPrimaryKey(examId)
                    .orElseThrow(() -> new ResourceNotFoundException(EntityType.EXAM, String.valueOf(examId)));
            if (BooleanUtils.isTrue(BooleanUtils.toBooleanObject(oldRecord.getUpdating()))) {
                throw new IllegalStateException("Exam is currently locked: " + examId);
            }

            examRecordMapper.update(c -> c
                    .set(lastupdate).equalToOrNull(updateId)
                    .set(lastModified).equalTo(Utils.getMillisecondsNow())
                    .set(lmsAvailable).equalTo(BooleanUtils.toIntegerObject(available))
                    .where(id,  isEqualTo(examId)));

            return this.examRecordMapper.selectByPrimaryKey(examId)
                    .orElseThrow(() -> new ResourceNotFoundException(EntityType.EXAM, String.valueOf(examId)));
        })
                .onError(TransactionHandler::rollback);
    }

    @Transactional
    public Result<ExamRecord> archive(final Long examId) {
        return Result.tryCatch(() -> {

            // check internal persistent write-lock
            final ExamRecord oldRecord = this.examRecordMapper.selectByPrimaryKey(examId)
                    .orElseThrow(() -> new ResourceNotFoundException(EntityType.EXAM, String.valueOf(examId)));
            if (BooleanUtils.isTrue(BooleanUtils.toBooleanObject(oldRecord.getUpdating()))) {
                throw new IllegalStateException("Exam is currently locked: " + examId);
            }

            examRecordMapper.update(c -> c
                    .set(status).equalTo(ExamStatus.ARCHIVED.name())
                    .set(lastModified).equalTo(Utils.getMillisecondsNow())
                    .set(lmsAvailable).equalTo(BooleanUtils.toIntegerObject(false))
                    .where(id,  isEqualTo(examId)));

            return this.examRecordMapper.selectByPrimaryKey(examId)
                    .orElseThrow(() -> new ResourceNotFoundException(EntityType.EXAM, String.valueOf(examId)));
        })
                .onError(TransactionHandler::rollback);
    }

    @Transactional
    public Result<ExamRecord> setSEBRestriction(final Long examId, final boolean sebRestriction) {
        return Result.tryCatch(() -> {

            examRecordMapper.update(c -> c
                    .set(lmsSebRestriction).equalTo(BooleanUtils.toInteger(sebRestriction))
                    .set(lastModified).equalTo(Utils.getMillisecondsNow())
                    .where(id,  isEqualTo(examId)));

            return this.examRecordMapper.selectByPrimaryKey(examId)
                    .orElseThrow(() -> new ResourceNotFoundException(EntityType.EXAM, String.valueOf(examId)));
        })
                .onError(TransactionHandler::rollback);
    }

    @Transactional
    public Result<ExamRecord> createNew(final Exam exam) {
        return Result.tryCatch(() -> {

            // fist check if it is not already existing
            if (exam.lmsSetupId != null) {
                final List<ExamRecord> records = this.examRecordMapper.select(c -> c
                        .where(lmsSetupId, isEqualTo(exam.lmsSetupId))
                        .and(externalId, isEqualTo(exam.externalId)));
                // if there is already an existing imported exam for the quiz, this is
                // used to save instead of create a new one
                if (records != null && !records.isEmpty()) {
                    final ExamRecord examRecord = records.getFirst();
                    // if the same institution tries to import an exam that already exists throw an error
                    if (exam.institutionId.equals(examRecord.getInstitutionId())) {
                        throw new DuplicateResourceException(EntityType.EXAM, exam.externalId);
                    }
                }
            } else {
                final long nameCount = this.examRecordMapper.count(c -> c
                        .where(institutionId, isEqualTo(exam.institutionId))
                        .and(quizName, isEqualTo(exam.name)));
                if (nameCount > 0) {
                    throw new DuplicateResourceException(EntityType.EXAM, exam.name);
                }
            }

            final ExamRecord examRecord = new ExamRecord(
                    null,
                    exam.institutionId,
                    exam.lmsSetupId,
                    exam.externalId,
                    exam.owner,
                    (exam.supporter != null)
                            ? StringUtils.join(exam.supporter, Constants.LIST_SEPARATOR_CHAR)
                            : null,
                    (exam.type != null) ? exam.type.name() : ExamType.UNDEFINED.name(),
                    getEncryptedQuitPassword(exam.quitPassword),
                    null, // browser keys
                    (exam.status != null) ? exam.status.name() : ExamStatus.UP_COMING.name(),
                    1, // seb restriction (deprecated)
                    BooleanUtils.toInteger(false),
                    null, // lastUpdate
                    BooleanUtils.toInteger(true),
                    exam.examTemplateId,
                    Utils.getMillisecondsNow(),
                    exam.name,
                    exam.startTime,
                    exam.endTime,
                    BooleanUtils.toIntegerObject(true),
                    exam.followUpId,
                    BooleanUtils.toIntegerObject(exam.excludeFromDeletion));

            this.examRecordMapper.insert(examRecord);
            return examRecord;
        })
                .onError(TransactionHandler::rollback);
    }

    @Transactional(readOnly = true)
    public Result<Collection<ExamRecord>> allThatNeedsStatusUpdate(final long leadTime, final long followupTime) {
        return Result.tryCatch(() -> {

            final DateTime now = DateTime.now(DateTimeZone.UTC);
            final List<ExamRecord> result = new ArrayList<>();

            // check those on running state that are not within the time-frame anymore
            final List<ExamRecord> running = this.examRecordMapper.select(c -> c
                    .where(
                            ExamRecordDynamicSqlSupport.active,
                            isEqualTo(BooleanUtils.toInteger(true)))
                    .and(
                            ExamRecordDynamicSqlSupport.status,
                            isEqualTo(ExamStatus.RUNNING.name()))
                    .and(
                            ExamRecordDynamicSqlSupport.updating,
                            isEqualTo(BooleanUtils.toInteger(false)))
                    .and( // not within time frame
                            ExamRecordDynamicSqlSupport.quizStartTime,
                            SqlBuilder.isGreaterThanOrEqualToWhenPresent(now.plus(leadTime)),
                            or(
                                    ExamRecordDynamicSqlSupport.quizEndTime,
                                    SqlBuilder.isLessThanWhenPresent(now.minus(followupTime)))));

            // check those in not running state (and not archived) and are within the time-frame or on wrong side of the time-frame
            // if finished but up-coming or running
            final AndOrCriteriaGroup finished = or(
                    ExamRecordDynamicSqlSupport.status,
                    isEqualTo(ExamStatus.FINISHED.name()),
                    and(ExamRecordDynamicSqlSupport.quizEndTime, isNull(),
                            or(
                                    ExamRecordDynamicSqlSupport.quizEndTime, 
                                    SqlBuilder.isGreaterThanOrEqualTo(now.plus(leadTime)))));

            // if up-coming but running or finished
            final AndOrCriteriaGroup upcoming = or(
                    ExamRecordDynamicSqlSupport.status,
                    isIn(ExamStatus.UP_COMING.name(), ExamStatus.TEST_RUN.name()),
                    and(
                            ExamRecordDynamicSqlSupport.quizStartTime,
                            SqlBuilder.isLessThanWhenPresent(now.minus(followupTime))),
                    finished);

            final List<ExamRecord> notRunning = this.examRecordMapper.select(c -> c
                    .where(
                            ExamRecordDynamicSqlSupport.active,
                            isEqualTo(BooleanUtils.toInteger(true)))
                    .and(
                            ExamRecordDynamicSqlSupport.status,
                            isNotEqualTo(ExamStatus.RUNNING.name()))
                    .and(
                            ExamRecordDynamicSqlSupport.status,
                            isNotEqualTo(ExamStatus.ARCHIVED.name()))
                    .and(
                            ExamRecordDynamicSqlSupport.updating,
                            isEqualTo(BooleanUtils.toInteger(false)))
                    .and( // within time frame
                            ExamRecordDynamicSqlSupport.quizStartTime,
                            SqlBuilder.isLessThanWhenPresent(now.plus(leadTime)),
                            and(ExamRecordDynamicSqlSupport.quizEndTime, isNull(), 
                                    or(
                                            ExamRecordDynamicSqlSupport.quizEndTime, 
                                            SqlBuilder.isGreaterThanOrEqualTo(now.minus(followupTime)))),
                            upcoming));

            result.addAll(running);
            result.addAll(notRunning);
            return result;
        });
    }

    @Transactional(readOnly = true)
    public Result<Collection<ExamRecord>> allOf(final Set<Long> pks) {
        return Result.tryCatch(() -> {

            if (pks == null || pks.isEmpty()) {
                return Collections.emptyList();
            }

            return this.examRecordMapper.select(c -> c
                    .where(ExamRecordDynamicSqlSupport.id, isIn(new ArrayList<>(pks))));
        });
    }

    @Transactional
    public Result<ExamRecord> saveBrowserExamKeys(final Long examId, final String bek) {
        return Result.tryCatch(() -> {

            examRecordMapper.update(c -> c
                    .set(browserKeys).equalToOrNull(bek)
                    .set(lastModified).equalTo(Utils.getMillisecondsNow())
                    .where(id,  isEqualTo(examId)));

            return this.examRecordMapper.selectByPrimaryKey(examId)
                    .orElseThrow(() -> new ResourceNotFoundException(EntityType.EXAM, String.valueOf(examId)));
        })
        .onError(TransactionHandler::rollback);
    }

    @Transactional
    public Result<ExamRecord> updateSupporterAccounts(final Long examId, final Set<String> supporterUUIDs) {
        return Result.tryCatch(() -> {

                    final String joinedUUIds = StringUtils.join(supporterUUIDs, Constants.COMMA);
                    examRecordMapper.update(c -> c
                            .set(supporter).equalToOrNull(joinedUUIds)
                            .set(lastModified).equalTo(Utils.getMillisecondsNow())
                            .where(id,  isEqualTo(examId)));

                    return this.examRecordMapper.selectByPrimaryKey(examId)
                            .orElseThrow(() -> new ResourceNotFoundException(EntityType.EXAM, String.valueOf(examId)));
                })
                .onError(TransactionHandler::rollback);
    }

    @Transactional(readOnly = true)
    public int numOfExamsReferencingSupporter(final String uuid) {
        try {
            
            return (int) examRecordMapper.count(c -> c
                    .where(supporter, isLike(Utils.toSQLWildcard(uuid))));
            
        } catch (final Exception e) {
            log.error("Failed to verify number of exams with supporter accounts. cause: {}", e.getMessage());
            return -1;
        }
    }

    @Transactional(readOnly = true)
    public Result<Collection<ExamUUIDMapper.ExamUUID>> allExamUUIDs(final Long lmsSetupId) {
        return Result.tryCatch(() -> {

            if (lmsSetupId == null) {
                return examUUIDMapper
                        .selectByExample()
                        .build()
                        .execute();
            } else {
                return examUUIDMapper
                        .selectByExample()
                        .where(ExamRecordDynamicSqlSupport.lmsSetupId, isEqualTo(lmsSetupId))
                        .build()
                        .execute();
            }
        });
    }

    @Transactional(readOnly = true)
    public Pair<Long, Long> getConsecutiveStartExamId(final Long examId) {
        try {

            final List<ExamRecord> records = examRecordMapper.select(c -> c
                    .where(followupId, isEqualTo(examId)));

            if (records == null || records.isEmpty()) {
                return null;
            }

            final ExamRecord examRecord = records.getFirst();
            if (examRecord.getFollowupId() == null) {
                return null;
            }
            return new Pair<>(examRecord.getId(), examRecord.getFollowupId());

        } catch (final Exception e) {
            log.error("Failed to verify and get Consecutive Start Exam Id. Cause: {}", e.getMessage());
        }
        return null;
    }

    @Transactional(readOnly = true)
    public Result<Collection<ExamRecord>> possibleConsecutiveExams(final Exam exam, final DateTimeZone timeZone) {
        return Result.tryCatch(() -> {

            if (exam.id == null) {
                throw new IllegalArgumentException("Exam.id is null");
            }

            final Set<Long> exclude = new HashSet<>(
                    this.examRecordMapper.select(c -> c
                            .where(followupId, isNotNull()))
                            .stream()
                            .map(ExamRecord::getFollowupId)
                    .toList());
            exclude.add(exam.id);
            this.examRecordMapper.select(c -> c
                    .where(followupId, isEqualTo(exam.id)))
                    .stream()
                    .findFirst()
                    .ifPresent(exclAlso -> exclude.add(exclAlso.getId()));

            final DateTime startTime = exam.getStartTime();
            final DateTime dateTime = startTime.toDateTime(timeZone);
            final Pair<Long, Long> userDaySpanMillis = Utils.getUserDaySpanMillis(dateTime.getMillis(), timeZone);

            return this.examRecordMapper
                    .select(c -> c
                    .where(institutionId, isEqualToWhenPresent(exam.institutionId))
                    .and(active, isNotEqualTo(0))
                    .and(id, isNotInWhenPresent(exclude))
                    .and(status, isNotIn(ExamStatus.ARCHIVED.name(), ExamStatus.FINISHED.name()))
                    .and(quizStartTime,
                            isGreaterThanOrEqualTo(Utils.toDateTimeUTC(userDaySpanMillis.a)),
                            and(
                                    quizStartTime,
                                    isLessThanOrEqualTo(Utils.toDateTimeUTC(userDaySpanMillis.b))))
                    .or(id, isEqualToWhenPresent(exam.followUpId)));
        });
    }

    private String getEncryptedQuitPassword(final String pwd) {
        return (StringUtils.isNotBlank(pwd))
                ?  this.cryptor
                .encryptCheckAlreadyEncrypted(pwd)
                .onError(err -> log.error("failed to encrypt quit password, skip...", err))
                .getOr(pwd)
                .toString()
                : null;
    }
    
}

