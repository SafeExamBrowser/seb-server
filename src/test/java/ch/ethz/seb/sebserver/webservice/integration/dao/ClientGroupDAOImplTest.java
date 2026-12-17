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

import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.API.BulkActionType;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.Entity;
import ch.ethz.seb.sebserver.gbl.model.EntityDependency;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.exam.ClientGroup;
import ch.ethz.seb.sebserver.gbl.model.exam.ClientGroupData.ClientGroupType;
import ch.ethz.seb.sebserver.gbl.model.exam.ClientGroupData.ClientOS;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientGroupRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ClientGroupRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.impl.BulkAction;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ClientGroupDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.ClientGroupDAOImpl;

/** Integration tests for {@link ClientGroupDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * client-group-test-data.sql for the rest):
 * <pre>
 *  exams: 1 (inst 1, lms 1, owner user1), 2 (inst 1, lms 1, owner user4), 3 (inst 2, lms 2, owner user4),
 *         4 (inst 1, lms 1, owner user1, no groups)
 *
 *  id | exam | name          | type                    | color  | icon  | data
 *   1 | 1    | IP Group      | IP_V4_RANGE             | ff0000 | icon1 | 10.0.0.1|10.0.0.255
 *   2 | 1    | Windows Group | CLIENT_OS               | 00ff00 |       | WINDOWS  (used by SPS group 1 of exam 1)
 *   3 | 1    | Name Group    | NAME_ALPHABETICAL_RANGE |        |       | A|M
 *   4 | 2    | Group Two     | NONE                    |        |       |
 *   5 | 3    | Mac Group     | CLIENT_OS               |        |       | MAC_OS
 *   6 | 2    | Unknown OS    | CLIENT_OS               |        |       | NOT_AN_OS
 *   7 | 3    | Broken        | NOT_A_TYPE (invalid, skipped in lists)
 *
 *  SPS group 2 of exam 2 refers to client group 1 of exam 1, so client group 1 is no SPS group
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:client-group-test-data.sql" })
public class ClientGroupDAOImplTest extends DAOIntegrationTests {

    /** All valid groups, group 7 has an invalid type and is skipped */
    private static final Set<Long> ALL_VALID_IDS = ids(1L, 2L, 3L, 4L, 5L, 6L);

    @Autowired
    private ClientGroupDAO clientGroupDAO;
    @Autowired
    private ClientGroupRecordMapper clientGroupRecordMapper;

    @Before
    public void clearClientGroupCache() {
        // the cache is not reset with the database between tests
        for (long examId = 1; examId <= 4; examId++) {
            this.clientGroupDAO.evictCacheForExam(examId);
        }
    }

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.CLIENT_GROUP, this.clientGroupDAO.entityType());
    }

    @Test
    public void testByPKIpRange() {
        final Result<ClientGroup> result = this.clientGroupDAO.byPK(1L);
        assertNoError(result);

        final ClientGroup group = result.get();
        assertEquals(Long.valueOf(1L), group.id);
        assertEquals(Long.valueOf(1L), group.examId);
        assertEquals("IP Group", group.name);
        assertEquals(ClientGroupType.IP_V4_RANGE, group.type);
        assertEquals("ff0000", group.color);
        assertEquals("icon1", group.icon);
        assertEquals("10.0.0.1", group.ipRangeStart);
        assertEquals("10.0.0.255", group.ipRangeEnd);
        assertEquals(ClientOS.NONE, group.clientOS);
        assertNull(group.nameRangeStartLetter);
        assertNull(group.nameRangeEndLetter);
        assertEquals("10.0.0.1|10.0.0.255", group.getData());
        // the SPS group referring to this group belongs to another exam
        assertEquals(Boolean.FALSE, group.isSPSGroup);
    }

    @Test
    public void testByPKClientOS() {
        final ClientGroup group = this.clientGroupDAO.byPK(2L).get();
        assertEquals(ClientGroupType.CLIENT_OS, group.type);
        assertEquals(ClientOS.WINDOWS, group.clientOS);
        assertNull(group.ipRangeStart);
        assertNull(group.icon);
        assertEquals(Boolean.TRUE, group.isSPSGroup);
    }

    @Test
    public void testByPKNameRange() {
        final ClientGroup group = this.clientGroupDAO.byPK(3L).get();
        assertEquals(ClientGroupType.NAME_ALPHABETICAL_RANGE, group.type);
        assertEquals("A", group.nameRangeStartLetter);
        assertEquals("M", group.nameRangeEndLetter);
        assertNull(group.color);
        assertEquals(Boolean.FALSE, group.isSPSGroup);
    }

    @Test
    public void testByPKNoneAndUnknownOS() {
        final ClientGroup none = this.clientGroupDAO.byPK(4L).get();
        assertEquals(ClientGroupType.NONE, none.type);
        assertEquals("", none.getData());

        assertEquals(ClientOS.NONE, this.clientGroupDAO.byPK(6L).get().clientOS);
    }

    @Test
    public void testByPKInvalidType() {
        final Result<ClientGroup> result = this.clientGroupDAO.byPK(7L);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof IllegalArgumentException);
    }

    @Test
    public void testByPKNotExisting() {
        assertNotFound(this.clientGroupDAO.byPK(9999L));
    }

    @Test
    public void testByModelId() {
        assertEquals("Mac Group", this.clientGroupDAO.byModelId("5").get().name);
    }

    @Test
    public void testAllOf() {
        final Result<Collection<ClientGroup>> result = this.clientGroupDAO.allOf(ids(1L, 5L, 7L, 9999L));
        assertNoError(result);
        // group 7 is skipped because of the invalid type
        assertEquals(ids(1L, 5L), ids(result.get()));
    }

    @Test
    public void testAllOfEmpty() {
        assertTrue(this.clientGroupDAO.allOf(Collections.emptySet()).get().isEmpty());
        assertTrue(this.clientGroupDAO.allOf(null).get().isEmpty());
    }

    // ---- allMatching ------------------------------------------------------------------------

    @Test
    public void testAllMatchingNoFilter() {
        assertEquals(ALL_VALID_IDS, allMatching(new FilterMap()));
    }

    @Test
    public void testAllMatchingInstitution() {
        assertEquals(ids(1L, 2L, 3L, 4L, 6L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "1")));
        assertEquals(ids(5L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "2")));
        assertTrue(allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "9999")).isEmpty());
    }

    @Test
    public void testAllMatchingExam() {
        assertEquals(ids(1L, 2L, 3L), allMatching(filter(ClientGroup.FILTER_ATTR_EXAM_ID, "1")));
        assertEquals(ids(4L, 6L), allMatching(filter(ClientGroup.FILTER_ATTR_EXAM_ID, "2")));
        assertTrue(allMatching(filter(ClientGroup.FILTER_ATTR_EXAM_ID, "4")).isEmpty());
    }

    @Test
    public void testAllMatchingName() {
        assertEquals(ids(1L), allMatching(filter(Entity.FILTER_ATTR_NAME, "IP Group")));
        assertEquals(ids(6L), allMatching(filter(Entity.FILTER_ATTR_NAME, "Unknown")));
        // the name filter matches any part of the name
        assertEquals(ids(1L, 2L, 3L, 4L, 5L), allMatching(filter(Entity.FILTER_ATTR_NAME, "Group")));
        assertEquals(ids(2L), allMatching(filter(Entity.FILTER_ATTR_NAME, "Windows")));
        assertEquals(ids(4L), allMatching(filter(Entity.FILTER_ATTR_NAME, "Two")));
        assertTrue(allMatching(filter(Entity.FILTER_ATTR_NAME, "Nothing")).isEmpty());
    }

    @Test
    public void testAllMatchingCombined() {
        assertEquals(ids(4L), allMatching(new FilterMap.Builder()
                .put(Entity.FILTER_ATTR_INSTITUTION, "1")
                .put(ClientGroup.FILTER_ATTR_EXAM_ID, "2")
                .put(Entity.FILTER_ATTR_NAME, "Group Two")
                .create()));
        assertTrue(allMatching(new FilterMap.Builder()
                .put(Entity.FILTER_ATTR_INSTITUTION, "2")
                .put(ClientGroup.FILTER_ATTR_EXAM_ID, "1")
                .create()).isEmpty());
    }

    @Test
    public void testAllMatchingPredicate() {
        final Result<Collection<ClientGroup>> result = this.clientGroupDAO.allMatching(
                new FilterMap(),
                group -> group.type == ClientGroupType.CLIENT_OS);
        assertNoError(result);
        assertEquals(ids(2L, 5L, 6L), ids(result.get()));
    }

    // ---- allForExam -------------------------------------------------------------------------

    @Test
    public void testAllForExam() {
        final Result<Collection<ClientGroup>> result = this.clientGroupDAO.allForExam(1L);
        assertNoError(result);
        // sorted by id
        assertEquals(
                Arrays.asList(1L, 2L, 3L),
                result.get().stream().map(g -> g.id).collect(Collectors.toList()));

        assertEquals(ids(4L, 6L), ids(this.clientGroupDAO.allForExam(2L).get()));
        // group 7 is skipped because of the invalid type
        assertEquals(ids(5L), ids(this.clientGroupDAO.allForExam(3L).get()));
        assertTrue(this.clientGroupDAO.allForExam(4L).get().isEmpty());
        assertTrue(this.clientGroupDAO.allForExam(9999L).get().isEmpty());
    }

    @Test
    public void testAllForExamIsCached() {
        assertEquals(3, this.clientGroupDAO.allForExam(1L).get().size());

        this.clientGroupDAO.createNew(ipGroup(null, 1L, "Cached Group")).getOrThrow();
        // cached result until the cache is evicted
        assertEquals(3, this.clientGroupDAO.allForExam(1L).get().size());

        this.clientGroupDAO.evictCacheForExam(1L);
        assertEquals(4, this.clientGroupDAO.allForExam(1L).get().size());
    }

    // ---- create / save ----------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final Result<ClientGroup> result = this.clientGroupDAO.createNew(new ClientGroup(
                null, 4L, "New IP Group", ClientGroupType.IP_V4_RANGE, "0000ff", "newIcon",
                "192.168.0.1", "192.168.0.10", null, null, null, null));
        assertNoError(result);

        final ClientGroup created = result.get();
        assertNotNull(created.id);
        assertFalse(ids(1L, 2L, 3L, 4L, 5L, 6L, 7L).contains(created.id));
        assertEquals(Long.valueOf(4L), created.examId);
        assertEquals("New IP Group", created.name);
        assertEquals(ClientGroupType.IP_V4_RANGE, created.type);
        assertEquals("0000ff", created.color);
        assertEquals("newIcon", created.icon);
        assertEquals("192.168.0.1", created.ipRangeStart);
        assertEquals("192.168.0.10", created.ipRangeEnd);
        assertEquals(Boolean.FALSE, created.isSPSGroup);

        final ClientGroup loaded = this.clientGroupDAO.byPK(created.id).get();
        assertEquals(created.name, loaded.name);
        assertEquals(created.type, loaded.type);
        assertEquals(created.color, loaded.color);
        assertEquals(created.icon, loaded.icon);
        assertEquals(created.getData(), loaded.getData());
        assertEquals(ids(created.id), ids(this.clientGroupDAO.allForExam(4L).get()));
    }

    @Test
    public void testCreateNewTypes() {
        final ClientGroup os = this.clientGroupDAO.createNew(new ClientGroup(
                null, 4L, "New OS Group", ClientGroupType.CLIENT_OS, null, null,
                null, null, ClientOS.I_OS_OR_IPAD_OS, null, null, null))
                .getOrThrow();
        assertEquals(ClientOS.I_OS_OR_IPAD_OS, this.clientGroupDAO.byPK(os.id).get().clientOS);

        final ClientGroup names = this.clientGroupDAO.createNew(new ClientGroup(
                null, 4L, "New Name Group", ClientGroupType.NAME_ALPHABETICAL_RANGE, null, null,
                null, null, null, "N", "Z", null))
                .getOrThrow();
        final ClientGroup loadedNames = this.clientGroupDAO.byPK(names.id).get();
        assertEquals("N", loadedNames.nameRangeStartLetter);
        assertEquals("Z", loadedNames.nameRangeEndLetter);

        // no type is stored as NONE with empty data
        final ClientGroup none = this.clientGroupDAO.createNew(new ClientGroup(
                null, 4L, "New None Group", null, null, null, null, null, null, null, null, null))
                .getOrThrow();
        assertEquals(ClientGroupType.NONE, this.clientGroupDAO.byPK(none.id).get().type);
        assertEquals("", this.clientGroupRecordMapper.selectByPrimaryKey(none.id).get().getData());
    }

    @Test
    public void testCreateNewMissingName() {
        final Result<ClientGroup> result = this.clientGroupDAO.createNew(ipGroup(null, 4L, null));
        assertTrue(result.hasError());
        assertTrue(this.clientGroupDAO.allForExam(4L).get().isEmpty());
    }

    @Test
    public void testCreateNewNotExistingExam() {
        final Result<ClientGroup> result = this.clientGroupDAO.createNew(ipGroup(null, 9999L, "Orphan"));
        assertTrue(result.hasError());
        assertEquals(7L, this.clientGroupRecordMapper.count(c -> c));
    }

    @Test
    public void testSave() {
        final Result<ClientGroup> result = this.clientGroupDAO.save(new ClientGroup(
                1L, 1L, "Changed Group", ClientGroupType.CLIENT_OS, "123456", "changedIcon",
                null, null, ClientOS.MAC_OS, null, null, null));
        assertNoError(result);

        final ClientGroup saved = result.get();
        assertEquals(Long.valueOf(1L), saved.id);
        assertEquals(Long.valueOf(1L), saved.examId);
        assertEquals("Changed Group", saved.name);
        assertEquals(ClientGroupType.CLIENT_OS, saved.type);
        assertEquals("123456", saved.color);
        assertEquals("changedIcon", saved.icon);
        assertEquals(ClientOS.MAC_OS, saved.clientOS);
        assertNull(saved.ipRangeStart);
        assertEquals("MAC_OS", this.clientGroupRecordMapper.selectByPrimaryKey(1L).get().getData());

        final ClientGroup loaded = this.clientGroupDAO.byPK(1L).get();
        assertEquals("Changed Group", loaded.name);
        assertEquals(ClientOS.MAC_OS, loaded.clientOS);
    }

    @Test
    public void testSaveKeepsNullValues() {
        // the update is selective: values that are null are not changed
        final ClientGroup saved = this.clientGroupDAO.save(new ClientGroup(
                1L, 1L, null, ClientGroupType.IP_V4_RANGE, null, null,
                "10.1.1.1", "10.1.1.2", null, null, null, null))
                .getOrThrow();

        assertEquals("IP Group", saved.name);
        assertEquals("ff0000", saved.color);
        assertEquals("icon1", saved.icon);
        assertEquals("10.1.1.1", saved.ipRangeStart);
        assertEquals("10.1.1.2", saved.ipRangeEnd);
    }

    @Test
    public void testSaveNotExisting() {
        assertNotFound(this.clientGroupDAO.save(ipGroup(9999L, 1L, "Not Existing")));
    }

    // ---- dependencies -----------------------------------------------------------------------

    @Test
    public void testGetDependencies() {
        assertEquals(ids(1L, 2L, 3L, 4L, 6L), dependencyIds(EntityType.INSTITUTION, "1"));
        // dependencies are read from the records, so group 7 with the invalid type is included
        assertEquals(ids(5L, 7L), dependencyIds(EntityType.INSTITUTION, "2"));
        assertEquals(ids(1L, 2L, 3L, 4L, 6L), dependencyIds(EntityType.LMS_SETUP, "1"));
        assertEquals(ids(5L, 7L), dependencyIds(EntityType.LMS_SETUP, "2"));
        assertEquals(ids(1L, 2L, 3L), dependencyIds(EntityType.USER, "user1"));
        assertEquals(ids(4L, 5L, 6L, 7L), dependencyIds(EntityType.USER, "user4"));
        assertEquals(ids(1L, 2L, 3L), dependencyIds(EntityType.EXAM, "1"));
        assertTrue(dependencyIds(EntityType.EXAM, "4").isEmpty());
        assertTrue(dependencyIds(EntityType.SEB_CLIENT_CONFIGURATION, "1").isEmpty());
    }

    @Test
    public void testGetDependenciesNames() {
        final Map<Long, EntityDependency> dependencies = this.clientGroupDAO
                .getDependencies(hardDelete(EntityType.EXAM, "1", true))
                .stream()
                .collect(Collectors.toMap(d -> Long.valueOf(d.self.modelId), d -> d));

        assertEquals(new EntityKey(1L, EntityType.EXAM), dependencies.get(1L).parent);
        assertEquals(EntityType.CLIENT_GROUP, dependencies.get(1L).self.entityType);
        assertEquals("IP Group", dependencies.get(1L).name);
        assertEquals("IP_V4_RANGE", dependencies.get(1L).description);
        assertEquals("Windows Group", dependencies.get(2L).name);
        assertEquals("CLIENT_OS", dependencies.get(2L).description);
    }

    @Test
    public void testGetDependenciesOnlyForIncludedDeletion() {
        assertTrue(this.clientGroupDAO.getDependencies(hardDelete(EntityType.EXAM, "1", false)).isEmpty());
        for (final BulkActionType type : EnumSet.of(BulkActionType.ACTIVATE, BulkActionType.DEACTIVATE)) {
            assertTrue(this.clientGroupDAO.getDependencies(new BulkAction(
                    type,
                    EntityType.EXAM,
                    Collections.singletonList(new EntityKey(1L, EntityType.EXAM)),
                    EnumSet.of(EntityType.CLIENT_GROUP))).isEmpty());
        }
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Result<Collection<EntityKey>> result = this.clientGroupDAO.delete(keys(1L, 4L));
        assertNoError(result);
        assertEquals(keys(1L, 4L), new HashSet<>(result.get()));

        assertNotFound(this.clientGroupDAO.byPK(1L));
        assertNotFound(this.clientGroupDAO.byPK(4L));
        assertEquals(ids(2L, 3L, 5L, 6L), allMatching(new FilterMap()));
    }

    @Test
    public void testDeleteEmpty() {
        assertTrue(this.clientGroupDAO.delete(Collections.emptySet()).get().isEmpty());
        assertTrue(this.clientGroupDAO.delete(null).get().isEmpty());
        assertEquals(7L, this.clientGroupRecordMapper.count(c -> c));
    }

    @Test
    public void testDeleteAllForExam() {
        final Result<Collection<EntityKey>> result = this.clientGroupDAO.deleteAllForExam(1L);
        assertNoError(result);
        assertEquals(keys(1L, 2L, 3L), new HashSet<>(result.get()));

        assertEquals(ids(4L, 5L, 6L), allMatching(new FilterMap()));
        assertEquals(4L, this.clientGroupRecordMapper.count(c -> c));
    }

    @Test
    public void testDeleteAllForExamWithInvalidGroup() {
        // the group with the invalid type is deleted as well
        assertEquals(keys(5L, 7L), new HashSet<>(this.clientGroupDAO.deleteAllForExam(3L).getOrThrow()));
        final List<Long> remaining = this.clientGroupRecordMapper.select(c -> c).stream()
                .map(ClientGroupRecord::getId)
                .collect(Collectors.toList());
        assertEquals(ids(1L, 2L, 3L, 4L, 6L), new HashSet<>(remaining));
    }

    @Test
    public void testDeleteAllForExamWithoutGroups() {
        final Result<Collection<EntityKey>> result = this.clientGroupDAO.deleteAllForExam(4L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(7L, this.clientGroupRecordMapper.count(c -> c));
    }

    // ---- helpers ----------------------------------------------------------------------------

    private Set<Long> allMatching(final FilterMap filterMap) {
        final Result<Collection<ClientGroup>> result = this.clientGroupDAO.allMatching(filterMap);
        assertNoError(result);
        return ids(result.get());
    }

    private Set<Long> dependencyIds(final EntityType sourceType, final String modelId) {
        return this.clientGroupDAO.getDependencies(hardDelete(sourceType, modelId, true))
                .stream()
                .map(d -> Long.valueOf(d.self.modelId))
                .collect(Collectors.toSet());
    }

    private static BulkAction hardDelete(
            final EntityType sourceType,
            final String modelId,
            final boolean includeClientGroups) {

        return new BulkAction(
                BulkActionType.HARD_DELETE,
                sourceType,
                Collections.singletonList(new EntityKey(modelId, sourceType)),
                includeClientGroups
                        ? EnumSet.of(EntityType.CLIENT_GROUP)
                        : EnumSet.noneOf(EntityType.class));
    }

    private static ClientGroup ipGroup(final Long id, final Long examId, final String name) {
        return new ClientGroup(
                id, examId, name, ClientGroupType.IP_V4_RANGE, null, null,
                "10.0.0.1", "10.0.0.2", null, null, null, null);
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static Set<EntityKey> keys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.CLIENT_GROUP))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<ClientGroup> groups) {
        return groups.stream().map(g -> g.id).collect(Collectors.toSet());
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
