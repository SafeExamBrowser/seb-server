/*
 * Copyright (c) 2026 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.integration.dao;

import static org.junit.Assert.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.joda.time.DateTime;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.Entity;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.Configuration;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationNode;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationValueRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationValueRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationRecord;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationValueRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ConfigurationDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.ConfigurationDAOImpl;

/** Integration tests for {@link ConfigurationDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * configuration-test-data.sql for the rest). Attribute 1 is attr1 (default value d1) and attribute 2 is attr2
 * (default value false).
 * <pre>
 *  node | inst | name                          | config | version | version date     | followup | values (attr1, attr2)
 *   1   | 1    | node1                         | 1      | v0      | 2024-01-15 12:00 | 0        | init1, true
 *       |      |                               | 2      | v1      | 2024-02-15 12:00 | 0        | v1-1, true
 *       |      |                               | 3      | v2      | 2024-03-15 12:00 | 0        | v2-1, true
 *       |      |                               | 4      |         |                  | 1        | current, true
 *   2   | 1    | node2                         | 5      | v0      | 2024-01-15 12:00 | 0        | n2-0
 *       |      |                               | 6      |         |                  | 1        | n2-cur
 *   3   | 2    | node3 (no history)            | 7      |         |                  | 1        | n3
 *   4   | 1    | template1 (legacy, on v0)     | 8      | v0      | 2023-06-15 12:00 | 0        | t0
 *       |      |                               | 9      |         |                  | 1        | t-cur
 *   5   | 1    | [TEMPORARY_TEMPLATE]template2 | 10     | v0      | 2023-06-15 12:00 | 0        | x
 *       |      |                               | 11     |         |                  | 1        | x
 *   6   | 1    | node6 (uses template 4)       | 12     | v0      | 2023-06-15 12:00 | 0        | n6-0
 *       |      |                               | 13     |         |                  | 1        | n6-cur, true
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:configuration-test-data.sql" })
public class ConfigurationDAOImplTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L);

    @Autowired
    private ConfigurationDAO configurationDAO;
    @Autowired
    private ConfigurationRecordMapper configurationRecordMapper;
    @Autowired
    private ConfigurationValueRecordMapper configurationValueRecordMapper;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.CONFIGURATION, this.configurationDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<Configuration> result = this.configurationDAO.byPK(2L);
        assertNoError(result);

        final Configuration config = result.get();
        assertEquals(Long.valueOf(2L), config.id);
        assertEquals(Long.valueOf(1L), config.institutionId);
        assertEquals(Long.valueOf(1L), config.configurationNodeId);
        assertEquals("v1", config.version);
        assertNotNull(config.versionDate);
        assertEquals(2024, config.versionDate.getYear());
        assertEquals(2, config.versionDate.getMonthOfYear());
        assertEquals(Boolean.FALSE, config.followup);
    }

    @Test
    public void testByPKFollowup() {
        final Configuration config = this.configurationDAO.byPK(4L).get();
        assertNull(config.version);
        assertNull(config.versionDate);
        assertEquals(Boolean.TRUE, config.followup);
    }

    @Test
    public void testByPKNotExisting() {
        assertNotFound(this.configurationDAO.byPK(9999L));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<Configuration>> result = this.configurationDAO.allOf(ids(1L, 7L, 9999L));
        assertNoError(result);
        assertEquals(ids(1L, 7L), ids(result.get()));
    }

    @Test
    public void testAllOfEmpty() {
        assertTrue(this.configurationDAO.allOf(Collections.emptySet()).get().isEmpty());
        assertTrue(this.configurationDAO.allOf(null).get().isEmpty());
    }

    @Test
    public void testAllMatchingNoFilter() {
        assertEquals(ALL_IDS, allMatching(new FilterMap()));
    }

    @Test
    public void testAllMatchingInstitution() {
        assertEquals(ids(7L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "2")));
        assertEquals(12, allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "1")).size());
    }

    @Test
    public void testAllMatchingNode() {
        assertEquals(ids(1L, 2L, 3L, 4L), allMatching(filter(Configuration.FILTER_ATTR_CONFIGURATION_NODE_ID, "1")));
        assertEquals(ids(7L), allMatching(filter(Configuration.FILTER_ATTR_CONFIGURATION_NODE_ID, "3")));
        assertTrue(allMatching(filter(Configuration.FILTER_ATTR_CONFIGURATION_NODE_ID, "9999")).isEmpty());
    }

    @Test
    public void testAllMatchingFollowup() {
        assertEquals(ids(4L, 6L, 7L, 9L, 11L, 13L), allMatching(filter(Configuration.FILTER_ATTR_FOLLOWUP, "true")));
        assertEquals(
                ids(1L, 2L, 3L, 5L, 8L, 10L, 12L),
                allMatching(filter(Configuration.FILTER_ATTR_FOLLOWUP, "false")));
    }

    @Test
    public void testAllMatchingFromDate() {
        // follow-ups have no version date and are never matched
        assertEquals(
                ids(2L, 3L),
                allMatching(filter(Configuration.FILTER_ATTR_FROM_DATE, "2024-02-01T00:00:00Z")));
        assertEquals(
                ids(1L, 2L, 3L, 5L),
                allMatching(filter(Configuration.FILTER_ATTR_FROM_DATE, "2024-01-01T00:00:00Z")));
    }

    @Test
    public void testAllMatchingCombined() {
        assertEquals(ids(1L, 2L, 3L), allMatching(new FilterMap.Builder()
                .put(Configuration.FILTER_ATTR_CONFIGURATION_NODE_ID, "1")
                .put(Configuration.FILTER_ATTR_FOLLOWUP, "false")
                .create()));
    }

    @Test
    public void testAllMatchingPredicate() {
        final Result<Collection<Configuration>> result = this.configurationDAO.allMatching(
                new FilterMap(),
                config -> "v0".equals(config.version));
        assertNoError(result);
        assertEquals(ids(1L, 5L, 8L, 10L, 12L), ids(result.get()));
    }

    @Test
    public void testGetFollowupConfiguration() {
        assertEquals(Long.valueOf(4L), this.configurationDAO.getFollowupConfiguration(1L).getOrThrow().id);
        assertEquals(Long.valueOf(7L), this.configurationDAO.getFollowupConfiguration(3L).getOrThrow().id);
        assertTrue(this.configurationDAO.getFollowupConfiguration(9999L).hasError());
        assertTrue(this.configurationDAO.getFollowupConfiguration((ConfigurationNode) null).hasError());
    }

    @Test
    public void testGetFollowupConfigurationId() {
        assertEquals(Long.valueOf(4L), this.configurationDAO.getFollowupConfigurationId(1L).getOrThrow());
        assertEquals(Long.valueOf(6L), this.configurationDAO.getFollowupConfigurationId(2L).getOrThrow());
        assertTrue(this.configurationDAO.getFollowupConfigurationId(9999L).hasError());
    }

    @Test
    public void testGetConfigurationLastStableVersion() {
        // the latest by version date that is not the follow-up
        assertEquals(Long.valueOf(3L), this.configurationDAO.getConfigurationLastStableVersion(1L).getOrThrow().id);
        assertEquals(Long.valueOf(5L), this.configurationDAO.getConfigurationLastStableVersion(2L).getOrThrow().id);
        // no history
        assertTrue(this.configurationDAO.getConfigurationLastStableVersion(3L).hasError());
        assertTrue(this.configurationDAO.getConfigurationLastStableVersion(9999L).hasError());
    }

    // ---- create / save / delete -------------------------------------------------------------

    @Test
    public void testCreateNewNotSupported() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> this.configurationDAO.createNew(new Configuration(null, 1L, 1L, "v9", null, false)));
    }

    @Test
    public void testDeleteNotSupported() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> this.configurationDAO.delete(Set.of(new EntityKey(1L, EntityType.CONFIGURATION))));
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testSave() {
        final Result<Configuration> result = this.configurationDAO.save(
                new Configuration(2L, 1L, 1L, "renamed", null, false));
        assertNoError(result);

        final Configuration saved = result.get();
        assertEquals(Long.valueOf(2L), saved.id);
        assertEquals("renamed", saved.version);
        assertEquals("renamed", this.configurationDAO.byPK(2L).get().version);
        // no new configuration is created
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testSaveInstitutionalIntegrity() {
        // node 1 belongs to institution 1
        final Result<Configuration> result = this.configurationDAO.save(
                new Configuration(2L, 2L, 1L, "renamed", null, false));
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof IllegalArgumentException);
        assertEquals("v1", this.configurationDAO.byPK(2L).get().version);
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testSaveOnlyChangesVersion() {
        // other values given are ignored
        final Configuration saved = this.configurationDAO.save(
                new Configuration(4L, 1L, 1L, "named", DateTime.now(), false))
                .getOrThrow();

        assertEquals("named", saved.version);
        assertNull(saved.versionDate);
        assertEquals(Boolean.TRUE, saved.followup);
        assertEquals(Long.valueOf(4L), this.configurationDAO.getFollowupConfigurationId(1L).getOrThrow());
    }

    @Test
    public void testSaveNotExistingConfiguration() {
        assertNotFound(this.configurationDAO.save(new Configuration(9999L, 1L, 1L, "renamed", null, false)));
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testSaveNotExistingNode() {
        // the given node must be the node of the stored configuration
        assertIntegrityViolation(this.configurationDAO.save(new Configuration(2L, 1L, 9999L, "renamed", null, false)));
        assertEquals("v1", this.configurationDAO.byPK(2L).get().version);
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testSaveConfigurationOfOtherInstitution() {
        // configuration 7 belongs to institution 2, given with institution 1 and a node of institution 1
        assertIntegrityViolation(this.configurationDAO.save(new Configuration(7L, 1L, 1L, "renamed", null, false)));
        // given with institution 1 and the right node
        assertIntegrityViolation(this.configurationDAO.save(new Configuration(7L, 1L, 3L, "renamed", null, false)));
        assertNull(this.configurationDAO.byPK(7L).get().version);
    }

    @Test
    public void testSaveConfigurationOfOtherNode() {
        // configuration 2 belongs to node 1, node 2 is of the same institution
        assertIntegrityViolation(this.configurationDAO.save(new Configuration(2L, 1L, 2L, "renamed", null, false)));
        assertEquals("v1", this.configurationDAO.byPK(2L).get().version);
    }

    @Test
    public void testSaveWithoutInstitutionOrNode() {
        // without institution
        assertIntegrityViolation(this.configurationDAO.save(new Configuration(2L, null, 1L, "renamed", null, false)));
        // without node the node of the stored configuration is used
        assertEquals(
                "renamed",
                this.configurationDAO.save(new Configuration(2L, 1L, null, "renamed", null, false))
                        .getOrThrow().version);
    }

    // ---- history ----------------------------------------------------------------------------

    @Test
    public void testSaveToHistory() {
        final long before = System.currentTimeMillis();
        final Result<Configuration> result = this.configurationDAO.saveToHistory(1L);
        assertNoError(result);

        // a new follow-up is created...
        final Configuration newFollowup = result.get();
        assertFalse(ALL_IDS.contains(newFollowup.id));
        assertEquals(Long.valueOf(1L), newFollowup.institutionId);
        assertEquals(Long.valueOf(1L), newFollowup.configurationNodeId);
        assertEquals(Boolean.TRUE, newFollowup.followup);
        assertNull(newFollowup.version);
        assertNull(newFollowup.versionDate);
        assertEquals(newFollowup.id, this.configurationDAO.getFollowupConfigurationId(1L).getOrThrow());

        // ...with the values of the former follow-up
        assertEquals(Map.of(1L, "current", 2L, "true"), values(newFollowup.id));

        // ...and the former follow-up is now the latest version in history
        final Configuration former = this.configurationDAO.byPK(4L).get();
        assertEquals(Boolean.FALSE, former.followup);
        assertEquals("v3", former.version);
        assertNotNull(former.versionDate);
        assertTrue(former.versionDate.getMillis() >= before - 1000);
        assertEquals(Map.of(1L, "current", 2L, "true"), values(4L));
        assertEquals(Long.valueOf(4L), this.configurationDAO.getConfigurationLastStableVersion(1L).getOrThrow().id);

        assertEquals(ids(1L, 2L, 3L, 4L, newFollowup.id), configIdsOfNode(1L));
    }

    @Test
    public void testSaveToHistoryNotExisting() {
        assertTrue(this.configurationDAO.saveToHistory(9999L).hasError());
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testClearHistory() {
        final Result<Configuration> result = this.configurationDAO.clearHistory(1L);
        assertNoError(result);
        assertEquals(Long.valueOf(4L), result.get().id);

        // only the last stable version and the follow-up remain, with their values
        assertEquals(ids(3L, 4L), configIdsOfNode(1L));
        assertTrue(values(1L).isEmpty());
        assertTrue(values(2L).isEmpty());
        assertEquals(Map.of(1L, "v2-1", 2L, "true"), values(3L));
        assertEquals(Map.of(1L, "current", 2L, "true"), values(4L));
        // other nodes are not affected
        assertEquals(ids(5L, 6L), configIdsOfNode(2L));
    }

    @Test
    public void testClearHistoryNothingToClear() {
        final Result<Configuration> result = this.configurationDAO.clearHistory(2L);
        assertNoError(result);
        assertEquals(Long.valueOf(6L), result.get().id);
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testClearHistoryWithoutHistory() {
        assertTrue(this.configurationDAO.clearHistory(3L).hasError());
        assertTrue(this.configurationDAO.clearHistory(9999L).hasError());
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testUndo() {
        final Result<Configuration> result = this.configurationDAO.undo(1L);
        assertNoError(result);
        assertEquals(Long.valueOf(4L), result.get().id);

        // the follow-up gets the values of the latest version in history
        assertEquals(Map.of(1L, "v2-1", 2L, "true"), values(4L));
        // the history is not changed
        assertEquals(Map.of(1L, "v2-1", 2L, "true"), values(3L));
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testUndoToInitialVersion() {
        assertNoError(this.configurationDAO.undo(2L));
        assertEquals(Map.of(1L, "n2-0"), values(6L));
    }

    @Test
    public void testUndoWithoutHistory() {
        // the only configuration is the follow-up itself, so the values stay the same
        assertNoError(this.configurationDAO.undo(3L));
        assertEquals(Map.of(1L, "n3"), values(7L));
        assertTrue(this.configurationDAO.undo(9999L).hasError());
    }

    @Test
    public void testRestoreToDefaultValues() {
        final Result<Configuration> result = this.configurationDAO.restoreToDefaultValues(1L);
        assertNoError(result);
        assertEquals(Long.valueOf(4L), result.get().id);
        assertEquals(Boolean.TRUE, result.get().followup);

        // without template the follow-up gets the default values of the attributes, not the values of v0
        assertEquals(Map.of(1L, "d1", 2L, "false"), values(4L));
        // the history is not changed
        assertEquals(Map.of(1L, "init1", 2L, "true"), values(1L));
        assertEquals(Map.of(1L, "v2-1", 2L, "true"), values(3L));
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testRestoreToDefaultValuesFromTemplate() {
        final Result<Configuration> result = this.configurationDAO.restoreToDefaultValues(6L);
        assertNoError(result);
        assertEquals(Long.valueOf(13L), result.get().id);

        // the values of the template's follow-up override the default values of the attributes,
        // attributes without template value get the default value
        assertEquals(Map.of(1L, "t-cur", 2L, "false"), values(13L));
        // the history and the template are not changed
        assertEquals(Map.of(1L, "n6-0"), values(12L));
        assertEquals(Map.of(1L, "t-cur"), values(9L));
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testRestoreToDefaultValuesByConfiguration() {
        // the configuration defines the node
        final Configuration config = this.configurationDAO.byPK(2L).get();
        assertNoError(this.configurationDAO.restoreToDefaultValues(config));
        assertEquals(Map.of(1L, "d1", 2L, "false"), values(4L));

        assertTrue(this.configurationDAO.restoreToDefaultValues((Configuration) null).hasError());
    }

    @Test
    public void testRestoreToDefaultValuesWithoutHistory() {
        // no initial version is needed anymore
        final Result<Configuration> result = this.configurationDAO.restoreToDefaultValues(3L);
        assertNoError(result);
        assertEquals(Long.valueOf(7L), result.get().id);
        assertEquals(Map.of(1L, "d1", 2L, "false"), values(7L));
    }

    @Test
    public void testRestoreToDefaultValuesNotExisting() {
        assertTrue(this.configurationDAO.restoreToDefaultValues(9999L).hasError());
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testRestoreToVersion() {
        final Result<Configuration> result = this.configurationDAO.restoreToVersion(1L, 2L);
        assertNoError(result);
        assertEquals(Long.valueOf(4L), result.get().id);

        assertEquals(Map.of(1L, "v1-1", 2L, "true"), values(4L));
        // the version in history is not changed
        assertEquals(Map.of(1L, "v1-1", 2L, "true"), values(2L));
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testRestoreToVersionOfOtherNode() {
        // configuration 5 belongs to node 2
        assertTrue(this.configurationDAO.restoreToVersion(1L, 5L).hasError());
        assertEquals(Map.of(1L, "current", 2L, "true"), values(4L));
    }

    @Test
    public void testRestoreToVersionNotExisting() {
        assertTrue(this.configurationDAO.restoreToVersion(1L, 9999L).hasError());
        assertEquals(Map.of(1L, "current", 2L, "true"), values(4L));
    }

    // ---- legacy template data ---------------------------------------------------------------

    @Test
    public void testUpdateTemplateLegacyData() {
        this.configurationDAO.updateTemplateLegacyData(4L);

        // the former follow-up is saved to history and the history is cleared
        final Set<Long> configIds = configIdsOfNode(4L);
        assertEquals(2, configIds.size());
        assertTrue(configIds.contains(9L));
        assertFalse(configIds.contains(8L));

        final Configuration stable = this.configurationDAO.byPK(9L).get();
        assertEquals("v1", stable.version);
        assertEquals(Boolean.FALSE, stable.followup);

        final Long followupId = this.configurationDAO.getFollowupConfigurationId(4L).getOrThrow();
        assertEquals(Map.of(1L, "t-cur"), values(followupId));

        // there is no v0 anymore, so a second call changes nothing
        this.configurationDAO.updateTemplateLegacyData(4L);
        assertEquals(configIds, configIdsOfNode(4L));
    }

    @Test
    public void testUpdateTemplateLegacyDataSkipped() {
        // temporary templates are no legacy data
        this.configurationDAO.updateTemplateLegacyData(5L);
        // not existing node
        this.configurationDAO.updateTemplateLegacyData(9999L);
        assertEquals(ALL_IDS, allIds());
    }

    // ---- helpers ----------------------------------------------------------------------------

    private Set<Long> allMatching(final FilterMap filterMap) {
        final Result<Collection<Configuration>> result = this.configurationDAO.allMatching(filterMap);
        assertNoError(result);
        return ids(result.get());
    }

    private Set<Long> allIds() {
        return this.configurationRecordMapper.select(c -> c).stream()
                .map(ConfigurationRecord::getId)
                .collect(Collectors.toSet());
    }

    private Set<Long> configIdsOfNode(final Long nodeId) {
        return this.configurationRecordMapper
                .select(c -> c.where(ConfigurationRecordDynamicSqlSupport.configurationNodeId, isEqualTo(nodeId)))
                .stream()
                .map(ConfigurationRecord::getId)
                .collect(Collectors.toSet());
    }

    /** The values of a configuration as map of attribute id to value */
    private Map<Long, String> values(final Long configId) {
        return this.configurationValueRecordMapper
                .select(c -> c.where(ConfigurationValueRecordDynamicSqlSupport.configurationId, isEqualTo(configId)))
                .stream()
                .collect(Collectors.toMap(
                        ConfigurationValueRecord::getConfigurationAttributeId,
                        ConfigurationValueRecord::getValue));
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<Configuration> configs) {
        return configs.stream().map(c -> c.id).collect(Collectors.toSet());
    }

    private static void assertNotFound(final Result<?> result) {
        assertTrue("Expected an error result", result.hasError());
        assertTrue(
                "Expected ResourceNotFoundException but was: " + result.getError(),
                result.getError() instanceof ResourceNotFoundException);
    }

    private static void assertIntegrityViolation(final Result<?> result) {
        assertTrue("Expected an error result", result.hasError());
        assertTrue(
                "Expected IllegalArgumentException but was: " + result.getError(),
                result.getError() instanceof IllegalArgumentException);
    }

    private static void assertNoError(final Result<?> result) {
        if (result.hasError()) {
            throw new AssertionError("Unexpected error result: " + result.getError(), result.getError());
        }
    }
}
