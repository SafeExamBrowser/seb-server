/*
 * Copyright (c) 2026 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.integration.dao;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.API.BulkActionType;
import ch.ethz.seb.sebserver.gbl.api.APIMessage;
import ch.ethz.seb.sebserver.gbl.api.APIMessage.APIMessageException;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.Domain;
import ch.ethz.seb.sebserver.gbl.model.Entity;
import ch.ethz.seb.sebserver.gbl.model.EntityDependency;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.GrantEntity;
import ch.ethz.seb.sebserver.gbl.model.exam.Exam;
import ch.ethz.seb.sebserver.gbl.model.exam.Exam.ExamStatus;
import ch.ethz.seb.sebserver.gbl.model.exam.Exam.ExamType;
import ch.ethz.seb.sebserver.gbl.model.exam.QuizData;
import ch.ethz.seb.sebserver.gbl.model.institution.LmsSetup;
import ch.ethz.seb.sebserver.gbl.model.institution.LmsSetup.LmsType;
import ch.ethz.seb.sebserver.gbl.util.Pair;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.AdditionalAttributeRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.AdditionalAttributeRecord;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ExamRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.impl.BulkAction;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.AdditionalAttributesDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.DuplicateResourceException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ExamDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.NoResourceFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.ExamDAOImpl;

/** Integration tests for {@link ExamDAOImpl} (and the underlying ExamRecordDAO).
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * exam-test-data.sql for the rest). Times far in the past (2000/2001) or far in the future (2999) are used so that
 * the time dependent functions do not depend on the current time.
 * <pre>
 *  id | inst | lms | external | owner | type    | status    | active | lms avail. | name / start - end
 *   1 | 1    | 1   | quiz1    | user1 | MANAGED | RUNNING   | 1      | 1          | Exam Running 2000 - 2999 (supporter user2,user5,
 *     |      |     |          |       |         |           |        |            | browser keys bek1, last modified 1000)
 *   2 | 1    | 1   | quiz2    | user4 | BYOD    | UP_COMING | 1      | 1          | Exam Upcoming 2999-06-01 10:00 - 12:00
 *   3 | 1    | 1   | quiz3    | user1 | MANAGED | FINISHED  | 1      | 1          | Exam Finished 2001 (exam template 1)
 *   4 | 1    | 1   | quiz4    | user1 | MANAGED | ARCHIVED  | 1      | 0          | Exam Archived 2001 (excluded from deletion)
 *   5 | 2    | 2   | quiz5    | user4 | VDI     | RUNNING   | 1      | 1          | Exam Inst2 2000 - 2999 (supporter user4)
 *   6 | 1    | 1   | quiz6    | user1 | MANAGED | RUNNING   | 0      | 1          | Exam Inactive 2000 - 2999
 *   7 | 1    |     | manual7  | user1 | BYOD    | UP_COMING | 1      | 1          | Manual Exam 2999-06-01 08:00 (follow-up exam 2)
 *   8 | 1    | 1   | quiz8    | user1 | MANAGED | RUNNING   | 1      | 1          | Exam Locked 2000 (locked by upd_x_1000)
 *   9 | 1    | 1   | quiz9    | user1 | MANAGED | TEST_RUN  | 1      | 1          | Exam TestRun 2999
 *  10 | 1    | 1   | quiz10   | user1 | MANAGED | UP_COMING | 1      | 1          | Exam Late 2000 - 2999 (should be running)
 *  11 | 1    | 1   | quiz11   | user1 | MANAGED | RUNNING   | 1      | 0          | Exam Overdue 2000 (should be finished)
 *
 *  additional attributes: exam 1 quiz_description, enableScreenProctoring true for 1, 2 and 6, false for 5
 *  client connections: 1 (exam 1), 2 (no exam)
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:exam-test-data.sql" })
public class ExamDAOImplTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L);
    private static final long HOUR = 60 * 60 * 1000L;

    @Autowired
    private ExamDAO examDAO;
    @Autowired
    private ExamRecordMapper examRecordMapper;
    @Autowired
    private AdditionalAttributeRecordMapper additionalAttributeRecordMapper;
    @Autowired
    private AdditionalAttributesDAO additionalAttributesDAO;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.EXAM, this.examDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<Exam> result = this.examDAO.byPK(1L);
        assertNoError(result);

        final Exam exam = result.get();
        assertEquals(Long.valueOf(1L), exam.id);
        assertEquals(Long.valueOf(1L), exam.institutionId);
        assertEquals(Long.valueOf(1L), exam.lmsSetupId);
        assertEquals("quiz1", exam.externalId);
        assertEquals(Boolean.TRUE, exam.lmsAvailable);
        assertEquals("Exam Running", exam.name);
        assertEquals(2000, exam.startTime.getYear());
        assertEquals(2999, exam.endTime.getYear());
        assertEquals(ExamType.MANAGED, exam.type);
        assertEquals("user1", exam.owner);
        assertEquals(Arrays.asList("user2", "user5"), List.copyOf(exam.supporter));
        assertEquals(ExamStatus.RUNNING, exam.status);
        assertNull(exam.quitPassword);
        assertEquals(Boolean.TRUE, exam.sebRestriction);
        assertEquals("bek1", exam.browserExamKeys);
        assertEquals(Boolean.TRUE, exam.active);
        assertNull(exam.lastUpdate);
        assertNull(exam.examTemplateId);
        assertEquals(Long.valueOf(1000L), exam.lastModified);
        assertNull(exam.followUpId);
        assertEquals(Boolean.FALSE, exam.excludeFromDeletion);
        assertEquals("Running description", exam.getDescription());
        assertEquals("true", exam.getAdditionalAttribute("enableScreenProctoring"));
    }

    @Test
    public void testByPKOtherValues() {
        final Exam exam = this.examDAO.byPK(4L).get();
        assertEquals(ExamStatus.ARCHIVED, exam.status);
        assertEquals(Boolean.FALSE, exam.lmsAvailable);
        assertEquals(Boolean.TRUE, exam.excludeFromDeletion);
        assertTrue(exam.supporter.isEmpty());

        assertEquals(Long.valueOf(1L), this.examDAO.byPK(3L).get().examTemplateId);
        assertEquals(Long.valueOf(2L), this.examDAO.byPK(7L).get().followUpId);
        assertNull(this.examDAO.byPK(7L).get().lmsSetupId);
        assertEquals("upd_x_1000", this.examDAO.byPK(8L).get().lastUpdate);
        assertEquals(Boolean.FALSE, this.examDAO.byPK(6L).get().active);
    }

    @Test
    public void testByPKWithoutName() {
        // without quiz name the external id in brackets is used as name
        this.examRecordMapper.update(c -> c
                .set(ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamRecordDynamicSqlSupport.quizName)
                .equalToNull()
                .where(ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamRecordDynamicSqlSupport.id,
                        org.mybatis.dynamic.sql.SqlBuilder.isEqualTo(2L)));
        assertEquals("[quiz2]", this.examDAO.byPK(2L).get().name);
    }

    @Test
    public void testByPKWithNullAdditionalAttribute() {
        this.additionalAttributeRecordMapper.insert(
                new AdditionalAttributeRecord(null, EntityType.EXAM.name(), 3L, "nullAttribute", null));

        final Result<Exam> result = this.examDAO.byPK(3L);
        assertNoError(result);
        assertNull(result.get().getAdditionalAttribute("nullAttribute"));
    }

    @Test
    public void testByPKNotExisting() {
        assertNotFound(this.examDAO.byPK(9999L));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<Exam>> result = this.examDAO.allOf(ids(1L, 5L, 9999L));
        assertNoError(result);
        assertEquals(ids(1L, 5L), ids(result.get()));
        assertTrue(this.examDAO.allOf(Collections.emptySet()).get().isEmpty());
        assertTrue(this.examDAO.allOf(null).get().isEmpty());
    }

    @Test
    public void testByExternalIdLike() {
        assertEquals(Long.valueOf(1L), this.examDAO.byExternalIdLike("quiz1").getOrThrow().id);
        assertEquals(Long.valueOf(7L), this.examDAO.byExternalIdLike("manual%").getOrThrow().id);
        // more than one: quiz1, quiz10, quiz11
        assertTrue(this.examDAO.byExternalIdLike("quiz1%").getError() instanceof IllegalStateException);
        assertTrue(this.examDAO.byExternalIdLike("nothing").getError() instanceof NoResourceFoundException);
    }

    @Test
    public void testExamGrantEntity() {
        final GrantEntity byPK = this.examDAO.examGrantEntityByPK(5L).getOrThrow();
        assertEquals(Long.valueOf(2L), byPK.getInstitutionId());
        // the supporter and the owner
        assertEquals("user4,user4", byPK.getOwnerId());
        assertNotFound(this.examDAO.examGrantEntityByPK(9999L));

        final GrantEntity byConnection = this.examDAO.examGrantEntityByClientConnection(1L).getOrThrow();
        assertEquals("1", byConnection.getModelId());
        // connection without exam
        assertTrue(this.examDAO.examGrantEntityByClientConnection(2L).hasError());
        assertNotFound(this.examDAO.examGrantEntityByClientConnection(9999L));
    }

    @Test
    public void testAll() {
        assertEquals(ALL_IDS, ids(this.examDAO.all(null, null).getOrThrow()));
        assertEquals(ids(1L, 2L, 3L, 4L, 7L, 8L, 9L, 10L, 11L), ids(this.examDAO.all(1L, true).getOrThrow()));
        assertEquals(ids(6L), ids(this.examDAO.all(1L, false).getOrThrow()));
        assertEquals(ids(5L), ids(this.examDAO.all(2L, true).getOrThrow()));
        assertEquals(ids(1L, 5L, 2L, 3L, 4L, 7L, 8L, 9L, 10L, 11L), ids(this.examDAO.all(null, true).getOrThrow()));
    }

    @Test
    public void testAllWithoutActiveFlag() {
        // the institution is used also without active flag
        assertEquals(ids(5L), ids(this.examDAO.all(2L, null).getOrThrow()));
        assertEquals(
                ids(1L, 2L, 3L, 4L, 6L, 7L, 8L, 9L, 10L, 11L),
                ids(this.examDAO.all(1L, null).getOrThrow()));
    }

    @Test
    public void testAllInstitutionIdsByQuizId() {
        assertEquals(List.of(1L), List.copyOf(this.examDAO.allInstitutionIdsByQuizId("quiz1").getOrThrow()));
        assertEquals(List.of(2L), List.copyOf(this.examDAO.allInstitutionIdsByQuizId("quiz5").getOrThrow()));
        // inactive exam
        assertTrue(this.examDAO.allInstitutionIdsByQuizId("quiz6").getOrThrow().isEmpty());
        assertTrue(this.examDAO.allInstitutionIdsByQuizId(" ").getOrThrow().isEmpty());
        assertTrue(this.examDAO.allInstitutionIdsByQuizId(null).getOrThrow().isEmpty());
    }

    // ---- allMatching / getExamsForStatus ----------------------------------------------------

    @Test
    public void testAllMatchingNoFilter() {
        assertEquals(ALL_IDS, allMatching(new FilterMap()));
    }

    @Test
    public void testAllMatchingActiveAndInstitution() {
        assertEquals(ids(6L), allMatching(filter(Entity.FILTER_ATTR_ACTIVE, "false")));
        assertEquals(ids(5L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "2")));
        assertEquals(ids(5L), allMatching(filter(LmsSetup.FILTER_ATTR_LMS_SETUP, "2")));
        assertEquals(ids(1L, 2L, 3L, 4L, 7L, 8L, 9L, 10L, 11L), allMatching(new FilterMap.Builder()
                .put(Entity.FILTER_ATTR_ACTIVE, "true")
                .put(Entity.FILTER_ATTR_INSTITUTION, "1")
                .create()));
    }

    @Test
    public void testAllMatchingJoins() {
        assertEquals(ids(5L), allMatching(new FilterMap.Builder()
                .put(FilterMap.ATTR_ADD_INSITUTION_JOIN, "true")
                .put(Entity.FILTER_ATTR_INSTITUTION, "2")
                .create()));
        // the LMS setup join leaves out exams without LMS setup
        final Set<Long> withLms = new HashSet<>(ALL_IDS);
        withLms.remove(7L);
        assertEquals(withLms, allMatching(filter(FilterMap.ATTR_ADD_LMS_SETUP_JOIN, "true")));
    }

    @Test
    public void testAllMatchingType() {
        assertEquals(ids(2L, 7L), allMatching(filter(Exam.FILTER_ATTR_TYPE, ExamType.BYOD.name())));
        assertEquals(ids(2L, 5L, 7L), allMatching(filter(Exam.FILTER_ATTR_TYPE, "BYOD,VDI")));
    }

    @Test
    public void testAllMatchingStatus() {
        assertEquals(ids(2L, 7L, 10L), allMatching(filter(Exam.FILTER_ATTR_STATUS, ExamStatus.UP_COMING.name())));
        assertEquals(ids(3L, 4L), allMatching(filter(Exam.FILTER_ATTR_STATUS, "FINISHED,ARCHIVED")));
    }

    @Test
    public void testAllMatchingSupporter() {
        assertEquals(ids(1L), allMatching(filter(FilterMap.ATTR_SUPPORTER_USER_ID, "user5")));
        assertEquals(ids(5L), allMatching(filter(FilterMap.ATTR_SUPPORTER_USER_ID, "user4")));
    }

    @Test
    public void testAllMatchingHideMissing() {
        final Set<Long> available = new HashSet<>(ALL_IDS);
        available.removeAll(ids(4L, 11L));
        assertEquals(available, allMatching(filter(Exam.FILTER_ATTR_HIDE_MISSING, "true")));
    }

    @Test
    public void testAllMatchingName() {
        assertEquals(ids(1L), allMatching(filter(Domain.EXAM.ATTR_QUIZ_NAME, "Running")));
        assertEquals(ids(7L), allMatching(filter(QuizData.FILTER_ATTR_NAME, "Manual")));
        assertEquals(ids(2L), allMatching(filter(QuizData.FILTER_ATTR_NAME, "Upcoming")));
    }

    @Test
    public void testAllMatchingFromTime() {
        // exams that end after the given time or have no end time
        assertEquals(
                ids(1L, 2L, 5L, 6L, 7L, 9L, 10L),
                allMatching(filter(Domain.EXAM.ATTR_QUIZ_START_TIME, "2500-01-01T00:00:00Z")));
    }

    @Test
    public void testAllMatchingStartDay() {
        // exams starting on the day of the given time in the time zone of the user
        final long day = new DateTime(2999, 6, 1, 15, 0, DateTimeZone.UTC).getMillis();
        assertEquals(ids(2L, 7L), allMatching(new FilterMap.Builder()
                .put(Exam.FILTER_ATTR_START_TIME_MILLIS, String.valueOf(day))
                .put(FilterMap.ATTR_USER_TIME_ZONE, "UTC")
                .create()));
    }

    @Test
    public void testAllMatchingPredicate() {
        final Result<Collection<Exam>> result = this.examDAO.allMatching(
                filter(Entity.FILTER_ATTR_INSTITUTION, "1"),
                exam -> "user4".equals(exam.owner));
        assertNoError(result);
        assertEquals(ids(2L), ids(result.get()));
    }

    @Test
    public void testGetExamsForStatus() {
        assertEquals(
                ids(1L, 5L, 6L, 8L, 11L),
                ids(this.examDAO.getExamsForStatus(new FilterMap(), e -> true, ExamStatus.RUNNING).getOrThrow()));
        assertEquals(
                ids(2L, 7L, 9L, 10L),
                ids(this.examDAO.getExamsForStatus(
                        new FilterMap(), e -> true, ExamStatus.UP_COMING, ExamStatus.TEST_RUN).getOrThrow()));
        // without status all exams
        assertEquals(ALL_IDS, ids(this.examDAO.getExamsForStatus(new FilterMap(), e -> true).getOrThrow()));
        // a status filter overrides the given status
        assertEquals(ids(3L), ids(this.examDAO.getExamsForStatus(
                filter(Exam.FILTER_ATTR_STATUS, ExamStatus.FINISHED.name()),
                e -> true,
                ExamStatus.RUNNING).getOrThrow()));
    }

    // ---- id and state queries ---------------------------------------------------------------

    @Test
    public void testAllRunningExamIds() {
        // active, running or test run and not locked
        assertEquals(ids(1L, 5L, 9L, 11L), new HashSet<>(this.examDAO.allRunningExamIds().getOrThrow()));
    }

    @Test
    public void testAllExamIds() {
        assertEquals(ALL_IDS, new HashSet<>(this.examDAO.allExamIds().getOrThrow()));
    }

    @Test
    public void testAllIdsOfInstitution() {
        // only active exams
        assertEquals(
                ids(1L, 2L, 3L, 4L, 7L, 8L, 9L, 10L, 11L),
                new HashSet<>(this.examDAO.allIdsOfInstitution(1L).getOrThrow()));
        assertEquals(ids(5L), new HashSet<>(this.examDAO.allIdsOfInstitution(2L).getOrThrow()));
    }

    @Test
    public void testAllIdsOfRunning() {
        // active, running or test run and available on the LMS
        assertEquals(ids(1L, 8L, 9L), new HashSet<>(this.examDAO.allIdsOfRunning(1L).getOrThrow()));
        assertEquals(ids(5L), new HashSet<>(this.examDAO.allIdsOfRunning(2L).getOrThrow()));
    }

    @Test
    public void testAllIdsOfRunningWithScreenProctoringEnabled() {
        // exam 2 is not running, exam 5 has screen proctoring disabled and exam 6 is not active
        assertEquals(
                ids(1L),
                new HashSet<>(this.examDAO.allIdsOfRunningWithScreenProctoringEnabled().getOrThrow()));
    }

    @Test
    public void testAllForLMSUpdate() {
        // active, with LMS, not archived and not locked
        assertEquals(ids(1L, 2L, 3L, 5L, 9L, 10L, 11L), ids(this.examDAO.allForLMSUpdate().getOrThrow()));
    }

    @Test
    public void testAllActiveForLMSSetup() {
        assertEquals(
                ids(1L, 2L, 3L, 8L, 9L, 10L, 11L),
                ids(this.examDAO.allActiveForLMSSetup(List.of(1L)).getOrThrow()));
        assertEquals(ids(5L), ids(this.examDAO.allActiveForLMSSetup(List.of(2L)).getOrThrow()));
        assertEquals(
                ids(1L, 2L, 3L, 5L, 8L, 9L, 10L, 11L),
                ids(this.examDAO.allActiveForLMSSetup(List.of(1L, 2L)).getOrThrow()));
        assertTrue(this.examDAO.allActiveForLMSSetup(Collections.emptyList()).getOrThrow().isEmpty());
        assertTrue(this.examDAO.allActiveForLMSSetup(null).getOrThrow().isEmpty());
    }

    @Test
    public void testAllForLMSSetup() {
        // not archived, also inactive
        assertEquals(ids(1L, 2L, 3L, 6L, 8L, 9L, 10L, 11L), ids(this.examDAO.allForLMSSetup(1L).getOrThrow()));
        assertTrue(this.examDAO.allForLMSSetup(9999L).getOrThrow().isEmpty());
    }

    @Test
    public void testHasNoneArchivedExamsForLMSSetup() {
        assertTrue(this.examDAO.hasNoneArchivedExamsForLMSSetup(1L));
        assertTrue(this.examDAO.hasNoneArchivedExamsForLMSSetup(2L));
        assertFalse(this.examDAO.hasNoneArchivedExamsForLMSSetup(9999L));
    }

    @Test
    public void testAllThatNeedsStatusUpdate() {
        // exam 10 is up-coming but should be running, exam 11 is running but should be finished
        assertEquals(
                ids(10L, 11L),
                ids(this.examDAO.allThatNeedsStatusUpdate(HOUR, HOUR).getOrThrow()));
    }

    @Test
    public void testIsRunningAndIsActive() {
        assertTrue(this.examDAO.isRunning(1L));
        assertTrue(this.examDAO.isRunning(9L));
        assertFalse(this.examDAO.isRunning(2L));
        assertFalse(this.examDAO.isRunning(9999L));

        assertTrue(this.examDAO.isActive("1"));
        assertFalse(this.examDAO.isActive("6"));
        assertFalse(this.examDAO.isActive("9999"));
        assertFalse(this.examDAO.isActive(" "));
    }

    @Test
    public void testUpToDate() {
        final Exam exam = this.examDAO.byPK(1L).get();
        assertTrue(this.examDAO.upToDate(exam));
        assertFalse(this.examDAO.upToDate(withLastModified(exam, 999L)));
        // no last modified
        assertTrue(this.examDAO.upToDate(this.examDAO.byPK(2L).get()));
        assertFalse(this.examDAO.upToDate(withLastModified(exam, null)));
    }

    @Test
    public void testSetModifiedAndMarkUpdate() {
        final Exam exam = this.examDAO.byPK(1L).get();
        this.examDAO.setModified(1L);
        assertFalse(this.examDAO.upToDate(exam));
        assertTrue(this.examDAO.byPK(1L).get().lastModified > 1000L);

        this.examDAO.markUpdate(3L);
        assertTrue(this.examDAO.byPK(3L).get().lastModified > 3000L);
    }

    // ---- create / save ----------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final Result<Exam> result = this.examDAO.createNew(newExam(1L, 1L, "quizNew", "New Exam", "pwd",
                Map.of("newAttr", "newValue")));
        assertNoError(result);

        final Exam created = result.get();
        assertNotNull(created.id);
        assertFalse(ALL_IDS.contains(created.id));
        assertEquals(Long.valueOf(1L), created.institutionId);
        assertEquals(Long.valueOf(1L), created.lmsSetupId);
        assertEquals("quizNew", created.externalId);
        assertEquals("New Exam", created.name);
        assertEquals(ExamType.MANAGED, created.type);
        assertEquals("user1", created.owner);
        assertEquals(List.of("user2"), List.copyOf(created.supporter));
        assertEquals(ExamStatus.UP_COMING, created.status);
        assertEquals(Boolean.TRUE, created.active);
        assertEquals(Boolean.TRUE, created.lmsAvailable);
        assertEquals(Boolean.TRUE, created.sebRestriction);
        assertNotNull(created.lastModified);
        // the quit password is stored encrypted and decrypted for the model
        assertEquals("pwd", created.quitPassword);
        assertNotEquals("pwd", this.examRecordMapper.selectByPrimaryKey(created.id).get().getQuitPassword());
        assertEquals("newValue", created.getAdditionalAttribute("newAttr"));

        assertEquals("New Exam", this.examDAO.byPK(created.id).get().name);
    }

    @Test
    public void testCreateNewAlreadyImported() {
        // the same quiz of the same LMS can be imported once per institution
        final Result<Exam> result = this.examDAO.createNew(newExam(1L, 1L, "quiz1", "Exam Running", null, null));
        assertTrue(result.getError() instanceof DuplicateResourceException);
        assertEquals(ALL_IDS, allIds());

        assertNoError(this.examDAO.createNew(newExam(2L, 1L, "quiz1", "Exam Running", null, null)));
    }

    @Test
    public void testCreateNewManualExamNameNotUnique() {
        final Result<Exam> result = this.examDAO.createNew(newExam(1L, null, "manualNew", "Manual Exam", null, null));
        assertTrue(result.getError() instanceof DuplicateResourceException);
        assertEquals(ALL_IDS, allIds());

        // the same name in another institution
        assertNoError(this.examDAO.createNew(newExam(2L, null, "manualNew", "Manual Exam", null, null)));
    }

    @Test
    public void testSave() {
        final Exam exam = this.examDAO.byPK(3L).get();
        final Result<Exam> result = this.examDAO.save(new Exam(
                exam.id, exam.institutionId, exam.lmsSetupId, exam.externalId, exam.lmsAvailable,
                "Changed Name", exam.startTime, exam.endTime, ExamType.BYOD, exam.owner,
                List.of("user5"), exam.status, "quit", false, "bek-new", exam.active, null, null,
                exam.lastModified, 1L, null, Map.of("savedAttr", "savedValue")));
        assertNoError(result);

        final Exam saved = result.get();
        assertEquals(ExamType.BYOD, saved.type);
        assertEquals(List.of("user5"), List.copyOf(saved.supporter));
        assertEquals("quit", saved.quitPassword);
        assertEquals("bek-new", saved.browserExamKeys);
        assertEquals(Long.valueOf(1L), saved.followUpId);
        assertEquals("savedValue", saved.getAdditionalAttribute("savedAttr"));
        assertTrue(saved.lastModified > 3000L);
        // the name of an exam with LMS comes from the LMS and is not changed
        assertEquals("Exam Finished", saved.name);
        // the exam template is not changed and the SEB restriction is always set
        assertEquals(Long.valueOf(1L), saved.examTemplateId);
        assertEquals(Boolean.TRUE, saved.sebRestriction);
        // the status is not changed by save
        assertEquals(ExamStatus.FINISHED, saved.status);
    }

    @Test
    public void testSaveManualExam() {
        final Exam exam = this.examDAO.byPK(7L).get();
        final DateTime newStart = new DateTime(2999, 7, 1, 10, 0, DateTimeZone.UTC);
        final Exam saved = this.examDAO.save(new Exam(
                exam.id, exam.institutionId, null, exam.externalId, exam.lmsAvailable,
                "Manual Exam Changed", newStart, null, exam.type, exam.owner,
                null, exam.status, null, true, null, exam.active, null, null,
                exam.lastModified, null, null, null))
                .getOrThrow();

        // the name and times of an exam without LMS can be changed
        assertEquals("Manual Exam Changed", saved.name);
        assertEquals(newStart.getMillis(), saved.startTime.getMillis());
        assertTrue(saved.supporter.isEmpty());
        assertNull(saved.followUpId);
    }

    @Test
    public void testSaveArchived() {
        final Exam exam = this.examDAO.byPK(4L).get();
        final Result<Exam> result = this.examDAO.save(exam);
        assertTrue(result.getError() instanceof APIMessageException);
        assertEquals(
                APIMessage.ErrorMessage.INTEGRITY_VALIDATION.messageCode,
                ((APIMessageException) result.getError()).getAPIMessages().iterator().next().messageCode);
    }

    @Test
    public void testSaveArchivedWithOtherStatus() {
        // exam 4 is archived, also when the given status is another one
        final Exam exam = this.examDAO.byPK(4L).get();
        final Result<Exam> result = this.examDAO.save(new Exam(
                exam.id, exam.institutionId, exam.lmsSetupId, exam.externalId, exam.lmsAvailable,
                exam.name, exam.startTime, exam.endTime, ExamType.BYOD, exam.owner,
                exam.supporter, ExamStatus.FINISHED, null, true, null, exam.active, null, null,
                exam.lastModified, null, null, null));
        assertTrue(result.hasError());
        assertEquals(ExamType.MANAGED, this.examDAO.byPK(4L).get().type);
    }

    @Test
    public void testSaveLocked() {
        final Result<Exam> result = this.examDAO.save(this.examDAO.byPK(8L).get());
        assertTrue(result.getError() instanceof IllegalStateException);
    }

    @Test
    public void testSaveNotExisting() {
        // without exam id the cache eviction (key #exam.id) fails before the DAO is called
        final Exam withoutId = newExam(1L, 1L, "x", "x", null, null);
        assertThrows(IllegalArgumentException.class, () -> this.examDAO.save(withoutId));
        final Exam exam = this.examDAO.byPK(1L).get();
        assertNotFound(this.examDAO.save(withLastModified(withId(exam, 9999L), exam.lastModified)));
    }

    @Test
    public void testUpdateQuizData() {
        final DateTime start = new DateTime(2999, 8, 1, 10, 0, DateTimeZone.UTC);
        final QuizData quizData = new QuizData(
                "quiz1-new", 1L, 1L, LmsType.MOCKUP, "Quiz Updated", "new description",
                start, start.plusHours(2), "http://start", Map.of("q", "v"));

        final Result<QuizData> result = this.examDAO.updateQuizData(1L, quizData, "upd_1");
        assertNoError(result);

        final Exam exam = this.examDAO.byPK(1L).get();
        assertEquals("quiz1-new", exam.externalId);
        assertEquals("Quiz Updated", exam.name);
        assertEquals(start.getMillis(), exam.startTime.getMillis());
        assertEquals("upd_1", exam.lastUpdate);
        assertEquals("new description", exam.getDescription());
        assertEquals("http://start", exam.getAdditionalAttribute(QuizData.QUIZ_ATTR_START_URL));
        assertNotNull(exam.getAdditionalAttribute(Exam.ADDITIONAL_ATTR_QUIZ_ATTRIBUTES));
    }

    @Test
    public void testUpdateQuizDataLocked() {
        final QuizData quizData = new QuizData(
                "quiz8", 1L, 1L, LmsType.MOCKUP, "x", null, (DateTime) null, (DateTime) null, null, null);
        assertTrue(this.examDAO.updateQuizData(8L, quizData, "upd").getError() instanceof IllegalStateException);
        assertTrue(this.examDAO.updateQuizData(9999L, quizData, "upd").getError() instanceof NoResourceFoundException);
    }

    // ---- single value updates ---------------------------------------------------------------

    @Test
    public void testUpdateState() {
        final Result<Exam> result = this.examDAO.updateState(1L, ExamStatus.FINISHED, null);
        assertNoError(result);
        assertEquals(ExamStatus.FINISHED, result.get().status);
        assertTrue(result.get().lastModified > 1000L);
    }

    @Test
    public void testUpdateStateLocked() {
        // exam 8 is locked by upd_x_1000
        assertTrue(this.examDAO.updateState(8L, ExamStatus.FINISHED, "other").getError()
                instanceof IllegalStateException);
        assertEquals(ExamStatus.RUNNING, this.examDAO.byPK(8L).get().status);
        // the lock owner and a call without update id can change the state
        assertNoError(this.examDAO.updateState(8L, ExamStatus.FINISHED, "upd_x_1000"));
        assertNoError(this.examDAO.updateState(8L, ExamStatus.ARCHIVED, null));
        assertNotFound(this.examDAO.updateState(9999L, ExamStatus.FINISHED, null));
    }

    @Test
    public void testSetSEBRestriction() {
        assertEquals(Boolean.FALSE, this.examDAO.setSEBRestriction(1L, false).getOrThrow().sebRestriction);
        assertEquals(Boolean.TRUE, this.examDAO.setSEBRestriction(1L, true).getOrThrow().sebRestriction);
        assertNotFound(this.examDAO.setSEBRestriction(9999L, true));
    }

    @Test
    public void testApplySupporter() {
        assertEquals(
                List.of("user2", "user5", "user4"),
                List.copyOf(this.examDAO.applySupporter(this.examDAO.byPK(1L).get(), "user4").getOrThrow().supporter));
        assertEquals(
                List.of("user1"),
                List.copyOf(this.examDAO.applySupporter(this.examDAO.byPK(2L).get(), "user1").getOrThrow().supporter));
        // without exam id the cache eviction (key #exam.id) fails before the DAO is called
        final Exam withoutId = newExam(1L, 1L, "x", "x", null, null);
        assertThrows(IllegalArgumentException.class, () -> this.examDAO.applySupporter(withoutId, "user1"));
    }

    @Test
    public void testUpdateSupporterAccounts() {
        this.examDAO.updateSupporterAccounts(2L, new java.util.LinkedHashSet<>(List.of("user1", "user2")));
        assertEquals(List.of("user1", "user2"), List.copyOf(this.examDAO.byPK(2L).get().supporter));

        this.examDAO.updateSupporterAccounts(1L, Collections.emptySet());
        assertTrue(this.examDAO.byPK(1L).get().supporter.isEmpty());
    }

    @Test
    public void testNumOfExamsReferencingSupporter() {
        assertEquals(1, this.examDAO.numOfExamsReferencingSupporter("user5"));
        assertEquals(1, this.examDAO.numOfExamsReferencingSupporter("user4"));
        assertEquals(0, this.examDAO.numOfExamsReferencingSupporter("nobody"));
    }

    @Test
    public void testUpdateQuitPassword() {
        this.examDAO.updateQuitPassword(this.examDAO.byPK(1L).get(), "secret");
        final Exam exam = this.examDAO.byPK(1L).get();
        assertEquals("secret", exam.quitPassword);
        final String cipher = this.examRecordMapper.selectByPrimaryKey(1L).get().getQuitPassword();
        assertNotEquals("secret", cipher);

        // the same password is not stored again
        this.examDAO.updateQuitPassword(exam, "secret");
        assertEquals(cipher, this.examRecordMapper.selectByPrimaryKey(1L).get().getQuitPassword());

        // no password removes the password
        this.examDAO.updateQuitPassword(exam, null);
        assertNull(this.examDAO.byPK(1L).get().quitPassword);
    }

    @Test
    public void testSaveBrowserExamKeys() {
        this.examDAO.saveBrowserExamKeys(2L, "bek2");
        assertEquals("bek2", this.examDAO.byPK(2L).get().browserExamKeys);
        this.examDAO.saveBrowserExamKeys(1L, null);
        assertNull(this.examDAO.byPK(1L).get().browserExamKeys);
    }

    @Test
    public void testMarkLMSAvailability() {
        this.examDAO.markLMSAvailability(1L, "quiz1", false, "upd_1");
        assertEquals(Boolean.FALSE, this.examDAO.byPK(1L).get().lmsAvailable);
        assertEquals("upd_1", this.examDAO.byPK(1L).get().lastUpdate);

        this.examDAO.markLMSAvailability(1L, "quiz1", true, "upd_2");
        assertEquals(Boolean.TRUE, this.examDAO.byPK(1L).get().lmsAvailable);

        // unknown quiz or locked exam: no error
        this.examDAO.markLMSAvailability(1L, "unknown", false, "upd_3");
        this.examDAO.markLMSAvailability(1L, "quiz8", false, "upd_3");
        assertEquals(Boolean.TRUE, this.examDAO.byPK(8L).get().lmsAvailable);
    }

    @Test
    public void testGetAppSignatureKeySalt() {
        final String salt = this.examDAO.getAppSignatureKeySalt(1L);
        assertFalse(salt.isBlank());
        // the salt is created once
        assertEquals(salt, this.examDAO.getAppSignatureKeySalt(1L));
        assertNotEquals(salt, this.examDAO.getAppSignatureKeySalt(2L));
    }

    @Test
    public void testExcludeFromDeletion() {
        final Result<Collection<EntityKey>> result = this.examDAO.excludeFromDeletion(List.of(1L, 2L), false);
        assertNoError(result);
        assertEquals(keys(1L, 2L), new HashSet<>(result.get()));
        assertEquals(Boolean.TRUE, this.examDAO.byPK(1L).get().excludeFromDeletion);
        assertEquals(Boolean.TRUE, this.examDAO.byPK(2L).get().excludeFromDeletion);

        // reset
        assertNoError(this.examDAO.excludeFromDeletion(List.of(1L, 4L), true));
        assertEquals(Boolean.FALSE, this.examDAO.byPK(1L).get().excludeFromDeletion);
        assertEquals(Boolean.FALSE, this.examDAO.byPK(4L).get().excludeFromDeletion);

        assertTrue(this.examDAO.excludeFromDeletion(Collections.emptyList(), false).getOrThrow().isEmpty());
    }

    @Test
    public void testGetExamsForScheduledDeletion() {
        // archived exams that started before the given time
        assertEquals(ids(4L), ids(this.examDAO.getExamsForScheduledDeletion(System.currentTimeMillis())
                .getOrThrow()));
        assertTrue(this.examDAO.getExamsForScheduledDeletion(
                new DateTime(2000, 1, 1, 0, 0, DateTimeZone.UTC).getMillis()).getOrThrow().isEmpty());
    }

    @Test
    public void testSetActive() {
        final Result<Collection<EntityKey>> result = this.examDAO.setActive(keys(1L, 4L), false);
        assertNoError(result);
        assertEquals(keys(1L, 4L), new HashSet<>(result.get()));
        assertEquals(Boolean.FALSE, this.examDAO.byPK(1L).get().active);
        // archived exams are not changed
        assertEquals(Boolean.TRUE, this.examDAO.byPK(4L).get().active);

        assertNoError(this.examDAO.setActive(keys(1L, 6L), true));
        assertEquals(Boolean.TRUE, this.examDAO.byPK(1L).get().active);
        assertEquals(Boolean.TRUE, this.examDAO.byPK(6L).get().active);
        assertTrue(this.examDAO.setActive(Collections.emptySet(), true).getOrThrow().isEmpty());
    }

    // ---- consecutive exams ------------------------------------------------------------------

    @Test
    public void testGetConsecutiveExamIds() {
        final Pair<Long, Long> ids = this.examDAO.getConsecutiveExamIds(2L);
        assertEquals(Long.valueOf(7L), ids.a);
        assertEquals(Long.valueOf(2L), ids.b);
        assertNull(this.examDAO.getConsecutiveExamIds(1L));
    }

    @Test
    public void testPossibleConsecutiveExams() {
        // exam 7 starts at the same day as exam 2 but already uses exam 2 as follow-up
        assertTrue(this.examDAO.possibleConsecutiveExams(this.examDAO.byPK(2L).get(), DateTimeZone.UTC)
                .getOrThrow().isEmpty());
        // for exam 7 the current follow-up exam 2 is included
        assertEquals(
                ids(2L),
                ids(this.examDAO.possibleConsecutiveExams(this.examDAO.byPK(7L).get(), DateTimeZone.UTC)
                        .getOrThrow()));
    }

    @Test
    public void testGetImportedQuizUUIDs() {
        assertEquals("quiz5", this.examDAO.getImportedQuizUUIDs(2L).getOrThrow());
        assertEquals(
                Set.of("quiz1", "quiz2", "quiz3", "quiz4", "quiz6", "quiz8", "quiz9", "quiz10", "quiz11"),
                Set.of(this.examDAO.getImportedQuizUUIDs(1L).getOrThrow().split(",")));
        assertEquals(11, this.examDAO.getImportedQuizUUIDs(null).getOrThrow().split(",").length);
    }

    // ---- locks ------------------------------------------------------------------------------

    @Test
    public void testPlaceAndReleaseLock() {
        assertFalse(this.examDAO.isLocked(2L).getOrThrow());

        assertEquals(Long.valueOf(2L), this.examDAO.placeLock(2L, "upd_a").getOrThrow());
        assertTrue(this.examDAO.isLocked(2L).getOrThrow());
        assertEquals("upd_a", this.examDAO.byPK(2L).get().lastUpdate);
        // already locked
        assertTrue(this.examDAO.placeLock(2L, "upd_b").getError() instanceof IllegalStateException);

        // only the lock owner can release the lock
        assertTrue(this.examDAO.releaseLock(2L, "upd_b").getError() instanceof IllegalStateException);
        assertTrue(this.examDAO.isLocked(2L).getOrThrow());
        assertEquals(Long.valueOf(2L), this.examDAO.releaseLock(2L, "upd_a").getOrThrow());
        assertFalse(this.examDAO.isLocked(2L).getOrThrow());
        // not locked anymore
        assertTrue(this.examDAO.releaseLock(2L, "upd_a").getError() instanceof IllegalStateException);
    }

    @Test
    public void testPlaceAndReleaseLockWithExam() {
        final Exam exam = this.examDAO.byPK(2L).get();
        // the given exam is returned as it is
        assertSame(exam, this.examDAO.placeLock(exam, "upd_a").getOrThrow());
        assertTrue(this.examDAO.isLocked(2L).getOrThrow());
        assertEquals("upd_a", this.examDAO.byPK(2L).get().lastUpdate);
        assertNoError(this.examDAO.releaseLock(exam, "upd_a"));
        assertFalse(this.examDAO.isLocked(2L).getOrThrow());
    }

    @Test
    public void testLockNotExisting() {
        assertNotFound(this.examDAO.placeLock(9999L, "upd_a"));
        assertNotFound(this.examDAO.releaseLock(9999L, "upd_a"));
        assertNotFound(this.examDAO.isLocked(9999L));
    }

    @Test
    public void testForceUnlock() {
        assertTrue(this.examDAO.isLocked(8L).getOrThrow());
        assertEquals(Long.valueOf(8L), this.examDAO.forceUnlock(8L).getOrThrow());
        assertFalse(this.examDAO.isLocked(8L).getOrThrow());
    }

    @Test
    public void testForceUnlockAll() {
        this.examDAO.placeLock(2L, "upd_x_1000").getOrThrow();
        assertEquals(ids(2L, 8L), new HashSet<>(this.examDAO.forceUnlockAll("upd_x_1000").getOrThrow()));
        assertFalse(this.examDAO.isLocked(2L).getOrThrow());
        assertFalse(this.examDAO.isLocked(8L).getOrThrow());
        assertTrue(this.examDAO.forceUnlockAll("unknown").getOrThrow().isEmpty());
    }

    @Test
    public void testReleaseAgedLocks() {
        // a lock placed now is not aged
        this.examDAO.placeLock(2L, "upd_y_" + System.currentTimeMillis()).getOrThrow();
        this.examDAO.releaseAgedLocks();
        // the lock of exam 8 is older than a minute
        assertFalse(this.examDAO.isLocked(8L).getOrThrow());
        assertTrue(this.examDAO.isLocked(2L).getOrThrow());
    }

    // ---- dependencies -----------------------------------------------------------------------

    @Test
    public void testGetDependencies() {
        assertEquals(ids(5L), dependencyIds(EntityType.INSTITUTION, "2"));
        assertEquals(ids(5L), dependencyIds(EntityType.LMS_SETUP, "2"));
        assertEquals(ids(2L, 5L), dependencyIds(EntityType.USER, "user4"));
        // all exams, also inactive and archived
        final Set<Long> inst1 = new HashSet<>(ALL_IDS);
        inst1.remove(5L);
        assertEquals(inst1, dependencyIds(EntityType.INSTITUTION, "1"));
        assertTrue(dependencyIds(EntityType.EXAM_TEMPLATE, "1").isEmpty());
    }

    @Test
    public void testGetDependenciesNames() {
        final Map<Long, EntityDependency> dependencies = this.examDAO
                .getDependencies(bulkAction(EntityType.USER, "user1", true))
                .stream()
                .collect(Collectors.toMap(d -> Long.valueOf(d.self.modelId), d -> d));

        assertEquals(new EntityKey("user1", EntityType.USER), dependencies.get(1L).parent);
        assertEquals(EntityType.EXAM, dependencies.get(1L).self.entityType);
        assertEquals("Exam Running", dependencies.get(1L).name);
        assertEquals("Running description", dependencies.get(1L).description);
        assertNull(dependencies.get(3L).description);
    }

    @Test
    public void testGetDependenciesNotIncluded() {
        assertTrue(this.examDAO.getDependencies(bulkAction(EntityType.INSTITUTION, "1", false)).isEmpty());
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Result<Collection<EntityKey>> result = this.examDAO.delete(keys(2L, 3L));
        assertNoError(result);
        assertEquals(keys(2L, 3L), new HashSet<>(result.get()));

        final Set<Long> expected = new HashSet<>(ALL_IDS);
        expected.removeAll(ids(2L, 3L));
        assertEquals(expected, allIds());

        // the additional attributes are deleted as well
        assertTrue(this.additionalAttributesDAO.getAdditionalAttributes(EntityType.EXAM, 2L).getOrThrow().isEmpty());
        // exam 7 does not refer to the deleted exam 2 as follow-up anymore
        assertNull(this.examDAO.byPK(7L).get().followUpId);
    }

    @Test
    public void testDeleteWithClientConnections() {
        // exam 1 has a client connection that must be deleted first
        assertTrue(this.examDAO.delete(keys(1L)).hasError());
        assertEquals(ALL_IDS, allIds());
        assertFalse(this.additionalAttributesDAO.getAdditionalAttributes(EntityType.EXAM, 1L).getOrThrow().isEmpty());
    }

    @Test
    public void testDeleteEmpty() {
        assertTrue(this.examDAO.delete(Collections.emptySet()).getOrThrow().isEmpty());
        assertTrue(this.examDAO.delete(null).getOrThrow().isEmpty());
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testDeleteTemplateReferences() {
        final Result<Collection<EntityKey>> result = this.examDAO.deleteTemplateReferences(1L);
        assertNoError(result);
        assertEquals(keys(3L), new HashSet<>(result.get()));

        final Exam exam = this.examDAO.byPK(3L).get();
        assertNull(exam.examTemplateId);
        assertTrue(exam.lastModified > 3000L);
        // other values are kept
        assertEquals("Exam Finished", exam.name);
        assertEquals(ExamStatus.FINISHED, exam.status);

        assertTrue(this.examDAO.deleteTemplateReferences(9999L).getOrThrow().isEmpty());
    }

    // ---- helpers ----------------------------------------------------------------------------

    private Set<Long> allMatching(final FilterMap filterMap) {
        final Result<Collection<Exam>> result = this.examDAO.allMatching(filterMap);
        assertNoError(result);
        return ids(result.get());
    }

    private Set<Long> dependencyIds(final EntityType sourceType, final String modelId) {
        return this.examDAO.getDependencies(bulkAction(sourceType, modelId, true))
                .stream()
                .map(d -> Long.valueOf(d.self.modelId))
                .collect(Collectors.toSet());
    }

    private Set<Long> allIds() {
        return this.examRecordMapper.select(c -> c).stream()
                .map(ExamRecord::getId)
                .collect(Collectors.toSet());
    }

    private static BulkAction bulkAction(
            final EntityType sourceType,
            final String modelId,
            final boolean includeExams) {

        return new BulkAction(
                BulkActionType.HARD_DELETE,
                sourceType,
                Collections.singletonList(new EntityKey(modelId, sourceType)),
                includeExams ? EnumSet.of(EntityType.EXAM) : EnumSet.noneOf(EntityType.class));
    }

    private static Exam newExam(
            final Long institutionId,
            final Long lmsSetupId,
            final String externalId,
            final String name,
            final String quitPassword,
            final Map<String, String> additionalAttributes) {

        return new Exam(
                null, institutionId, lmsSetupId, externalId, true, name,
                new DateTime(2999, 9, 1, 10, 0, DateTimeZone.UTC), null, ExamType.MANAGED, "user1",
                List.of("user2"), ExamStatus.UP_COMING, quitPassword, true, null, true, null, null,
                null, null, false, additionalAttributes);
    }

    private static Exam withId(final Exam exam, final Long id) {
        return new Exam(
                id, exam.institutionId, exam.lmsSetupId, exam.externalId, exam.lmsAvailable, exam.name,
                exam.startTime, exam.endTime, exam.type, exam.owner, exam.supporter, exam.status,
                exam.quitPassword, exam.sebRestriction, exam.browserExamKeys, exam.active, exam.lastUpdate,
                exam.examTemplateId, exam.lastModified, exam.followUpId, exam.excludeFromDeletion, null);
    }

    private static Exam withLastModified(final Exam exam, final Long lastModified) {
        return new Exam(
                exam.id, exam.institutionId, exam.lmsSetupId, exam.externalId, exam.lmsAvailable, exam.name,
                exam.startTime, exam.endTime, exam.type, exam.owner, exam.supporter, exam.status,
                exam.quitPassword, exam.sebRestriction, exam.browserExamKeys, exam.active, exam.lastUpdate,
                exam.examTemplateId, lastModified, exam.followUpId, exam.excludeFromDeletion, null);
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static Set<EntityKey> keys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.EXAM))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<Exam> exams) {
        return exams.stream().map(e -> e.id).collect(Collectors.toSet());
    }

    private static void assertNotFound(final Result<?> result) {
        assertTrue("Expected an error result", result.hasError());
        assertTrue(
                "Expected ResourceNotFoundException but was: " + result.getError(),
                result.getError() instanceof ResourceNotFoundException);
    }

    private static void assertNoError(final Result<?> result) {
        if (result.hasError()) {
            throw new AssertionError("Unexpected error result: " + result.getError(), result.getError());
        }
    }
}
