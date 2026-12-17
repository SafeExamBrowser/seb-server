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
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.API.BulkActionType;
import ch.ethz.seb.sebserver.gbl.api.APIMessage;
import ch.ethz.seb.sebserver.gbl.api.APIMessage.APIMessageException;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.Entity;
import ch.ethz.seb.sebserver.gbl.model.EntityDependency;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.exam.Exam.ExamStatus;
import ch.ethz.seb.sebserver.gbl.model.exam.Exam.ExamType;
import ch.ethz.seb.sebserver.gbl.model.exam.ExamConfigurationMap;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationNode.ConfigurationStatus;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationNodeRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamConfigurationMapRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ExamConfigurationMapRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.impl.BulkAction;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ExamConfigurationMapDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.ExamConfigurationMapDAOImpl;

/** Integration tests for {@link ExamConfigurationMapDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * exam-configuration-map-test-data.sql for the rest):
 * <pre>
 *  exams: 1 Exam One (inst 1, lms 1, user1, MANAGED, RUNNING), 2 Exam Two (inst 1, lms 1, user1, BYOD, FINISHED),
 *         3 Exam Three (inst 2, lms 2, user4, UP_COMING), 4 Exam Four (inst 1, lms 1, user1, RUNNING, no mapping)
 *  configuration nodes: 1 Config One, 2 Config Two, 3 Config Finished, 4 Config Inst2 (inst 2) all IN_USE,
 *         5 Config Unused READY_TO_USE. Configurations: 1, 2 (node 1), 3 (node 2), 4 (node 4), 5 (node 5)
 *
 *  map | inst | exam | node | secret   | client group
 *   1  | 1    | 1    | 1    |          |
 *   2  | 1    | 1    | 2    |          | 10
 *   3  | 1    | 2    | 1    | cipher-3 |
 *   4  | 2    | 3    | 4    |          |
 *   5  | 1    | 2    | 3    |          |
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:exam-configuration-map-test-data.sql" })
public class ExamConfigurationMapDAOImplTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L, 4L, 5L);

    @Autowired
    private ExamConfigurationMapDAO examConfigurationMapDAO;
    @Autowired
    private ExamConfigurationMapRecordMapper examConfigurationMapRecordMapper;
    @Autowired
    private ConfigurationNodeRecordMapper configurationNodeRecordMapper;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.EXAM_CONFIGURATION_MAP, this.examConfigurationMapDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<ExamConfigurationMap> result = this.examConfigurationMapDAO.byPK(1L);
        assertNoError(result);

        final ExamConfigurationMap map = result.get();
        assertEquals(Long.valueOf(1L), map.id);
        assertEquals(Long.valueOf(1L), map.institutionId);
        assertEquals(Long.valueOf(1L), map.examId);
        // the exam has no description, the quiz name is used for both
        assertEquals("Exam One", map.examName);
        assertEquals("Exam One", map.examDescription);
        assertNotNull(map.examStartTime);
        assertEquals(2024, map.examStartTime.getYear());
        assertEquals(ExamType.MANAGED, map.examType);
        assertEquals(ExamStatus.RUNNING, map.examStatus);
        assertEquals(Long.valueOf(1L), map.configurationNodeId);
        assertEquals("Config One", map.configName);
        assertEquals("<p>first</p> config", map.configDescription);
        assertEquals(ConfigurationStatus.IN_USE, map.configStatus);
        assertNull(map.clientGroupId);
        assertNull(map.encryptSecret);
        assertNull(map.confirmEncryptSecret);
    }

    @Test
    public void testByPKWithClientGroupAndSecret() {
        assertEquals(Long.valueOf(10L), this.examConfigurationMapDAO.byPK(2L).get().clientGroupId);

        // a secret that can not be decrypted is returned as it is
        final ExamConfigurationMap map = this.examConfigurationMapDAO.byPK(3L).get();
        assertEquals("cipher-3", String.valueOf(map.encryptSecret));
        assertEquals(ExamType.BYOD, map.examType);
        assertEquals(ExamStatus.FINISHED, map.examStatus);
        assertNull(map.examStartTime);
    }

    @Test
    public void testByPKNotExisting() {
        assertNotFound(this.examConfigurationMapDAO.byPK(9999L));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<ExamConfigurationMap>> result = this.examConfigurationMapDAO.allOf(ids(1L, 4L, 9999L));
        assertNoError(result);
        assertEquals(ids(1L, 4L), ids(result.get()));
    }

    @Test
    public void testAllOfEmpty() {
        assertTrue(this.examConfigurationMapDAO.allOf(Collections.emptySet()).get().isEmpty());
        assertTrue(this.examConfigurationMapDAO.allOf(null).get().isEmpty());
    }

    @Test
    public void testAllMatching() {
        assertEquals(ALL_IDS, allMatching(new FilterMap()));
        assertEquals(ids(4L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "2")));
        assertEquals(ids(1L, 2L), allMatching(filter(ExamConfigurationMap.FILTER_ATTR_EXAM_ID, "1")));
        assertEquals(ids(1L, 3L), allMatching(filter(ExamConfigurationMap.FILTER_ATTR_CONFIG_ID, "1")));
        assertEquals(ids(3L), allMatching(new FilterMap.Builder()
                .put(ExamConfigurationMap.FILTER_ATTR_EXAM_ID, "2")
                .put(ExamConfigurationMap.FILTER_ATTR_CONFIG_ID, "1")
                .create()));
        assertTrue(allMatching(filter(ExamConfigurationMap.FILTER_ATTR_EXAM_ID, "4")).isEmpty());
    }

    @Test
    public void testAllMatchingPredicate() {
        final Result<Collection<ExamConfigurationMap>> result = this.examConfigurationMapDAO.allMatching(
                new FilterMap(),
                map -> map.examStatus == ExamStatus.FINISHED);
        assertNoError(result);
        assertEquals(ids(3L, 5L), ids(result.get()));
    }

    @Test
    public void testAllOfExam() {
        assertEquals(ids(1L, 2L), ids(this.examConfigurationMapDAO.allOfExam(1L).getOrThrow()));
        assertEquals(ids(3L, 5L), ids(this.examConfigurationMapDAO.allOfExam(2L).getOrThrow()));
        assertTrue(this.examConfigurationMapDAO.allOfExam(4L).getOrThrow().isEmpty());
    }

    @Test
    public void testByMapping() {
        assertEquals(Long.valueOf(3L), this.examConfigurationMapDAO.byMapping(2L, 1L).getOrThrow().id);
        assertEquals(Long.valueOf(2L), this.examConfigurationMapDAO.byMapping(1L, 2L).getOrThrow().id);
        assertTrue(this.examConfigurationMapDAO.byMapping(1L, 3L).hasError());
    }

    @Test
    public void testGetConfigPasswordCipher() {
        assertEquals("cipher-3", String.valueOf(this.examConfigurationMapDAO.getConfigPasswordCipher(2L, 1L)
                .getOrThrow()));
        // a mapping without secret results in an error since there is no value
        assertTrue(this.examConfigurationMapDAO.getConfigPasswordCipher(1L, 1L).hasError());
        assertTrue(this.examConfigurationMapDAO.getConfigPasswordCipher(1L, 3L).hasError());
    }

    @Test
    public void testGetDefaultConfigurationNode() {
        // the mapping without client group
        assertEquals(Long.valueOf(1L), this.examConfigurationMapDAO.getDefaultConfigurationNode(1L).getOrThrow());
        assertEquals(Long.valueOf(4L), this.examConfigurationMapDAO.getDefaultConfigurationNode(3L).getOrThrow());
        assertTrue(this.examConfigurationMapDAO.getDefaultConfigurationNode(4L).hasError());
        // exam 2 has two mappings without client group
        assertTrue(this.examConfigurationMapDAO.getDefaultConfigurationNode(2L).hasError());
    }

    @Test
    public void testGetConfigurationNodeIdForClientGroup() {
        assertEquals(
                Long.valueOf(2L),
                this.examConfigurationMapDAO.getConfigurationNodeIdForClientGroup(1L, 10L).getOrThrow());
        assertTrue(this.examConfigurationMapDAO.getConfigurationNodeIdForClientGroup(1L, 11L).hasError());
        assertTrue(this.examConfigurationMapDAO.getConfigurationNodeIdForClientGroup(2L, 10L).hasError());
    }

    @Test
    public void testGetConfigurationNodeIds() {
        assertEquals(ids(1L, 2L), new HashSet<>(this.examConfigurationMapDAO.getConfigurationNodeIds(1L).getOrThrow()));
        assertEquals(ids(1L, 3L), new HashSet<>(this.examConfigurationMapDAO.getConfigurationNodeIds(2L).getOrThrow()));
        assertTrue(this.examConfigurationMapDAO.getConfigurationNodeIds(4L).getOrThrow().isEmpty());
    }

    @Test
    public void testGetExamIdsForConfigNodeId() {
        assertEquals(ids(1L, 2L), new HashSet<>(this.examConfigurationMapDAO.getExamIdsForConfigNodeId(1L)
                .getOrThrow()));
        assertEquals(ids(3L), new HashSet<>(this.examConfigurationMapDAO.getExamIdsForConfigNodeId(4L).getOrThrow()));
        assertTrue(this.examConfigurationMapDAO.getExamIdsForConfigNodeId(5L).getOrThrow().isEmpty());
    }

    @Test
    public void testGetExamIdsForConfigId() {
        // configurations 1 and 2 belong to node 1
        assertEquals(ids(1L, 2L), new HashSet<>(this.examConfigurationMapDAO.getExamIdsForConfigId(1L).getOrThrow()));
        assertEquals(ids(1L, 2L), new HashSet<>(this.examConfigurationMapDAO.getExamIdsForConfigId(2L).getOrThrow()));
        assertEquals(ids(3L), new HashSet<>(this.examConfigurationMapDAO.getExamIdsForConfigId(4L).getOrThrow()));
        assertTrue(this.examConfigurationMapDAO.getExamIdsForConfigId(5L).getOrThrow().isEmpty());
        assertTrue(this.examConfigurationMapDAO.getExamIdsForConfigId(9999L).hasError());
    }

    @Test
    public void testCheckNoActiveExamReferences() {
        // used by the running exam 1
        assertFalse(this.examConfigurationMapDAO.checkNoActiveExamReferences(1L).getOrThrow());
        assertFalse(this.examConfigurationMapDAO.checkNoActiveExamReferences(2L).getOrThrow());
        // used by the up-coming exam 3
        assertFalse(this.examConfigurationMapDAO.checkNoActiveExamReferences(4L).getOrThrow());
        // only used by the finished exam 2
        assertTrue(this.examConfigurationMapDAO.checkNoActiveExamReferences(3L).getOrThrow());
        // not used
        assertTrue(this.examConfigurationMapDAO.checkNoActiveExamReferences(5L).getOrThrow());
    }

    // ---- createNew --------------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final Result<ExamConfigurationMap> result = this.examConfigurationMapDAO.createNew(
                new ExamConfigurationMap(1L, 4L, 5L, null));
        assertNoError(result);

        final ExamConfigurationMap created = result.get();
        assertNotNull(created.id);
        assertFalse(ALL_IDS.contains(created.id));
        assertEquals(Long.valueOf(1L), created.institutionId);
        assertEquals(Long.valueOf(4L), created.examId);
        assertEquals("Exam Four", created.examName);
        assertEquals(Long.valueOf(5L), created.configurationNodeId);
        assertEquals("Config Unused", created.configName);
        assertNull(created.clientGroupId);
        assertNull(created.encryptSecret);

        assertEquals(Long.valueOf(5L), this.examConfigurationMapDAO.getDefaultConfigurationNode(4L).getOrThrow());
    }

    @Test
    public void testCreateNewWithClientGroup() {
        final ExamConfigurationMap created = this.examConfigurationMapDAO.createNew(
                new ExamConfigurationMap(1L, 1L, 5L, 11L))
                .getOrThrow();
        assertEquals(Long.valueOf(11L), created.clientGroupId);
        assertEquals(
                Long.valueOf(5L),
                this.examConfigurationMapDAO.getConfigurationNodeIdForClientGroup(1L, 11L).getOrThrow());
    }

    @Test
    public void testCreateNewWithSecret() {
        final Result<ExamConfigurationMap> result = this.examConfigurationMapDAO.createNew(
                withSecret(new ExamConfigurationMap(1L, 4L, 5L, null), "secret", "secret"));
        assertNoError(result);

        final ExamConfigurationMap created = result.get();
        // the secret is stored encrypted and decrypted for the model
        assertEquals("secret", String.valueOf(created.encryptSecret));
        final String cipher = String.valueOf(this.examConfigurationMapDAO.getConfigPasswordCipher(4L, 5L)
                .getOrThrow());
        assertNotEquals("secret", cipher);
        assertEquals("secret", String.valueOf(this.examConfigurationMapDAO.byPK(created.id).get().encryptSecret));
    }

    @Test
    public void testCreateNewSecretMismatch() {
        final Result<ExamConfigurationMap> result = this.examConfigurationMapDAO.createNew(
                withSecret(new ExamConfigurationMap(1L, 4L, 5L, null), "secret", "other"));
        assertPasswordMismatch(result);
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testCreateNewInstitutionalIntegrity() {
        // configuration node 4 belongs to institution 2
        assertIllegalArgument(this.examConfigurationMapDAO.createNew(new ExamConfigurationMap(1L, 4L, 4L, null)));
        // exam 3 belongs to institution 2
        assertIllegalArgument(this.examConfigurationMapDAO.createNew(new ExamConfigurationMap(1L, 3L, 5L, null)));
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testCreateNewNotExisting() {
        assertNotFound(this.examConfigurationMapDAO.createNew(new ExamConfigurationMap(1L, 4L, 9999L, null)));
        assertNotFound(this.examConfigurationMapDAO.createNew(new ExamConfigurationMap(1L, 9999L, 5L, null)));
        assertEquals(ALL_IDS, allIds());
    }

    // ---- save -------------------------------------------------------------------------------

    @Test
    public void testSaveClientGroup() {
        final Result<ExamConfigurationMap> result = this.examConfigurationMapDAO.save(
                withId(1L, new ExamConfigurationMap(1L, 1L, 1L, 11L)));
        assertNoError(result);
        assertEquals(Long.valueOf(11L), result.get().clientGroupId);
        assertEquals(Long.valueOf(11L), this.examConfigurationMapDAO.byPK(1L).get().clientGroupId);
    }

    @Test
    public void testSaveRemovesClientGroup() {
        // without client group an existing client group is removed
        final ExamConfigurationMap saved = this.examConfigurationMapDAO.save(
                withId(2L, new ExamConfigurationMap(1L, 1L, 2L, null)))
                .getOrThrow();
        assertNull(saved.clientGroupId);
        assertNull(this.examConfigurationMapRecordMapper.selectByPrimaryKey(2L).get().getClientGroupId());
    }

    @Test
    public void testSaveSecret() {
        final ExamConfigurationMap saved = this.examConfigurationMapDAO.save(
                withId(1L, withSecret(new ExamConfigurationMap(1L, 1L, 1L, null), "newSecret", "newSecret")))
                .getOrThrow();
        assertEquals("newSecret", String.valueOf(saved.encryptSecret));
        assertNotEquals(
                "newSecret",
                String.valueOf(this.examConfigurationMapDAO.getConfigPasswordCipher(1L, 1L).getOrThrow()));
    }

    @Test
    public void testSaveSecretMismatch() {
        assertPasswordMismatch(this.examConfigurationMapDAO.save(
                withId(1L, withSecret(new ExamConfigurationMap(1L, 1L, 1L, null), "newSecret", "other"))));
        assertNull(this.examConfigurationMapDAO.byPK(1L).get().encryptSecret);
    }

    @Test
    public void testSaveRemovesSecret() {
        // without secret an existing secret is removed
        final ExamConfigurationMap saved = this.examConfigurationMapDAO.save(
                withId(3L, new ExamConfigurationMap(1L, 2L, 1L, null)))
                .getOrThrow();
        assertNull(saved.encryptSecret);
        assertNull(this.examConfigurationMapRecordMapper.selectByPrimaryKey(3L).get().getEncryptSecret());
    }

    @Test
    public void testSaveWithoutId() {
        assertIllegalArgument(this.examConfigurationMapDAO.save(new ExamConfigurationMap(1L, 1L, 1L, 11L)));
    }

    @Test
    public void testSaveNotExisting() {
        assertNotFound(this.examConfigurationMapDAO.save(withId(9999L, new ExamConfigurationMap(1L, 1L, 1L, 11L))));
        assertEquals(ALL_IDS, allIds());
    }

    // ---- dependencies -----------------------------------------------------------------------

    @Test
    public void testGetDependencies() {
        assertEquals(ids(1L, 2L, 3L, 5L), dependencyIds(EntityType.INSTITUTION, "1"));
        assertEquals(ids(4L), dependencyIds(EntityType.INSTITUTION, "2"));
        // by the owner of the exam
        assertEquals(ids(1L, 2L, 3L, 5L), dependencyIds(EntityType.USER, "user1"));
        assertEquals(ids(4L), dependencyIds(EntityType.USER, "user4"));
        assertTrue(dependencyIds(EntityType.USER, "user2").isEmpty());
        assertEquals(ids(1L, 2L, 3L, 5L), dependencyIds(EntityType.LMS_SETUP, "1"));
        assertEquals(ids(4L), dependencyIds(EntityType.LMS_SETUP, "2"));
        assertEquals(ids(1L, 2L), dependencyIds(EntityType.EXAM, "1"));
        assertEquals(ids(1L, 3L), dependencyIds(EntityType.CONFIGURATION_NODE, "1"));
        assertTrue(dependencyIds(EntityType.CONFIGURATION_NODE, "5").isEmpty());
        assertTrue(dependencyIds(EntityType.CLIENT_CONNECTION, "1").isEmpty());
    }

    @Test
    public void testGetDependenciesNames() {
        final Map<Long, EntityDependency> dependencies = this.examConfigurationMapDAO
                .getDependencies(bulkAction(BulkActionType.HARD_DELETE, EntityType.EXAM, "1", true))
                .stream()
                .collect(Collectors.toMap(d -> Long.valueOf(d.self.modelId), d -> d));

        assertEquals(new EntityKey(1L, EntityType.EXAM), dependencies.get(1L).parent);
        assertEquals(EntityType.EXAM_CONFIGURATION_MAP, dependencies.get(1L).self.entityType);
        assertEquals("Exam One / Config One", dependencies.get(1L).name);
        // HTML tags of the description are replaced by spaces
        assertEquals("Exam One /  first  config", dependencies.get(1L).description);
        assertEquals("Exam One / Config Two", dependencies.get(2L).name);
    }

    @Test
    public void testGetDependenciesOnlyForIncludedDeletion() {
        assertTrue(this.examConfigurationMapDAO
                .getDependencies(bulkAction(BulkActionType.HARD_DELETE, EntityType.EXAM, "1", false))
                .isEmpty());
        assertTrue(this.examConfigurationMapDAO
                .getDependencies(bulkAction(BulkActionType.DEACTIVATE, EntityType.EXAM, "1", true))
                .isEmpty());
        assertTrue(this.examConfigurationMapDAO
                .getDependencies(bulkAction(BulkActionType.ACTIVATE, EntityType.EXAM, "1", true))
                .isEmpty());
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Result<Collection<EntityKey>> result = this.examConfigurationMapDAO.delete(keys(2L));
        assertNoError(result);
        assertEquals(keys(2L), new HashSet<>(result.get()));

        assertEquals(ids(1L, 3L, 4L, 5L), allIds());
        // configuration node 2 is not used anymore and ready to use again
        assertEquals(ConfigurationStatus.READY_TO_USE.name(), nodeStatus(2L));
    }

    @Test
    public void testDeleteKeepsStatusOfStillUsedConfig() {
        assertNoError(this.examConfigurationMapDAO.delete(keys(1L)));
        // configuration node 1 is still used by exam 2
        assertEquals(ConfigurationStatus.IN_USE.name(), nodeStatus(1L));
    }

    @Test
    public void testDeleteEmpty() {
        assertTrue(this.examConfigurationMapDAO.delete(Collections.emptySet()).get().isEmpty());
        assertTrue(this.examConfigurationMapDAO.delete(null).get().isEmpty());
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testDeleteAllForExam() {
        final Result<Collection<EntityKey>> result = this.examConfigurationMapDAO.deleteAllForExam(1L);
        assertNoError(result);
        assertEquals(keys(1L, 2L), new HashSet<>(result.get()));

        assertEquals(ids(3L, 4L, 5L), allIds());
        assertEquals(ConfigurationStatus.READY_TO_USE.name(), nodeStatus(2L));
        assertEquals(ConfigurationStatus.IN_USE.name(), nodeStatus(1L));
        // other nodes are not changed
        assertEquals(ConfigurationStatus.IN_USE.name(), nodeStatus(3L));
    }

    @Test
    public void testDeleteAllForExamWithoutMappings() {
        final Result<Collection<EntityKey>> result = this.examConfigurationMapDAO.deleteAllForExam(4L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(ALL_IDS, allIds());
    }

    // ---- helpers ----------------------------------------------------------------------------

    private Set<Long> allMatching(final FilterMap filterMap) {
        final Result<Collection<ExamConfigurationMap>> result = this.examConfigurationMapDAO.allMatching(filterMap);
        assertNoError(result);
        return ids(result.get());
    }

    private Set<Long> dependencyIds(final EntityType sourceType, final String modelId) {
        return this.examConfigurationMapDAO
                .getDependencies(bulkAction(BulkActionType.HARD_DELETE, sourceType, modelId, true))
                .stream()
                .map(d -> Long.valueOf(d.self.modelId))
                .collect(Collectors.toSet());
    }

    private Set<Long> allIds() {
        return this.examConfigurationMapRecordMapper.select(c -> c).stream()
                .map(ExamConfigurationMapRecord::getId)
                .collect(Collectors.toSet());
    }

    private String nodeStatus(final Long nodeId) {
        return this.configurationNodeRecordMapper.selectByPrimaryKey(nodeId).get().getStatus();
    }

    private static BulkAction bulkAction(
            final BulkActionType type,
            final EntityType sourceType,
            final String modelId,
            final boolean includeMaps) {

        return new BulkAction(
                type,
                sourceType,
                Collections.singletonList(new EntityKey(modelId, sourceType)),
                includeMaps
                        ? EnumSet.of(EntityType.EXAM_CONFIGURATION_MAP)
                        : EnumSet.noneOf(EntityType.class));
    }

    private static ExamConfigurationMap withId(final Long id, final ExamConfigurationMap map) {
        return new ExamConfigurationMap(
                id, map.institutionId, map.examId, null, null, null, null, null,
                map.configurationNodeId, map.clientGroupId, map.encryptSecret, map.confirmEncryptSecret,
                null, null, null);
    }

    private static ExamConfigurationMap withSecret(
            final ExamConfigurationMap map,
            final String secret,
            final String confirm) {

        return new ExamConfigurationMap(
                map.id, map.institutionId, map.examId, null, null, null, null, null,
                map.configurationNodeId, map.clientGroupId, secret, confirm,
                null, null, null);
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static Set<EntityKey> keys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.EXAM_CONFIGURATION_MAP))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<ExamConfigurationMap> maps) {
        return maps.stream().map(m -> m.id).collect(Collectors.toSet());
    }

    private static void assertPasswordMismatch(final Result<?> result) {
        assertTrue("Expected an error result", result.hasError());
        assertTrue(
                "Expected APIMessageException but was: " + result.getError(),
                result.getError() instanceof APIMessageException);
        assertEquals(
                APIMessage.ErrorMessage.PASSWORD_MISMATCH.messageCode,
                ((APIMessageException) result.getError()).getAPIMessages().iterator().next().messageCode);
    }

    private static void assertIllegalArgument(final Result<?> result) {
        assertTrue("Expected an error result", result.hasError());
        assertTrue(
                "Expected IllegalArgumentException but was: " + result.getError(),
                result.getError() instanceof IllegalArgumentException);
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
