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
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.API.BulkActionType;
import ch.ethz.seb.sebserver.gbl.api.APIMessage;
import ch.ethz.seb.sebserver.gbl.api.APIMessage.FieldValidationException;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.Entity;
import ch.ethz.seb.sebserver.gbl.model.EntityDependency;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigCreationInfo;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.Configuration;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationNode;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationNode.ConfigurationStatus;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationNode.ConfigurationType;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationNodeRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationValueRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationValueRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamTemplateRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.OrientationRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ViewRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationNodeRecord;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationRecord;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationValueRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.impl.BulkAction;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ConfigurationNodeDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.ConfigurationNodeDAOImpl;

/** Integration tests for {@link ConfigurationNodeDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * configuration-node-test-data.sql for the rest). Attribute 1 is attr1 (default value d1) and attribute 2 is attr2
 * (default value false).
 * <pre>
 *  node | inst | template | owner | name                     | type        | status       | configs (values)
 *   1   | 1    |          | user1 | Config One               | EXAM_CONFIG | CONSTRUCTION | 1 v0 (n1-0), 2 follow-up (n1-cur, true)
 *   2   | 1    | 4        | user2 | Config Two               | EXAM_CONFIG | READY_TO_USE | 3 v0, 4 follow-up (n2-cur)
 *   3   | 1    |          | user1 | Archived Config          | EXAM_CONFIG | ARCHIVED     |
 *   4   | 1    | 0        | user1 | Template One             | TEMPLATE    | READY_TO_USE | 5 v0 (t-0), 6 follow-up (t-cur)
 *   5   | 2    |          | user4 | Config Inst2             | EXAM_CONFIG | IN_USE       | 7 follow-up (n5)
 *   6   | 1    |          | user1 | [TEMPORARY_TEMPLATE]tmp1 | TEMPLATE    | CONSTRUCTION | 8 follow-up
 *
 *  descriptions: 1 "first exam config", 2 "uses template", 4 "a template"
 *  node 1 was last updated by user1 at 1000, the others by nobody
 *  view 1 and orientation 1 belong to template 4, view 2 and orientation 2 to no template
 *  exam template 1 uses configuration template 4
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:configuration-node-test-data.sql" })
public class ConfigurationNodeDAOImplTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L, 4L, 5L, 6L);
    private static final Set<Long> ALL_CONFIG_IDS = ids(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);

    @Autowired
    private ConfigurationNodeDAO configurationNodeDAO;
    @Autowired
    private ConfigurationNodeRecordMapper configurationNodeRecordMapper;
    @Autowired
    private ConfigurationRecordMapper configurationRecordMapper;
    @Autowired
    private ConfigurationValueRecordMapper configurationValueRecordMapper;
    @Autowired
    private ViewRecordMapper viewRecordMapper;
    @Autowired
    private OrientationRecordMapper orientationRecordMapper;
    @Autowired
    private ExamTemplateRecordMapper examTemplateRecordMapper;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.CONFIGURATION_NODE, this.configurationNodeDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<ConfigurationNode> result = this.configurationNodeDAO.byPK(1L);
        assertNoError(result);

        final ConfigurationNode node = result.get();
        assertEquals(Long.valueOf(1L), node.id);
        assertEquals(Long.valueOf(1L), node.institutionId);
        // no template (NULL) is the default template
        assertEquals(ConfigurationNode.DEFAULT_TEMPLATE_ID, node.templateId);
        assertEquals("Config One", node.name);
        assertEquals("first exam config", node.description);
        assertEquals(ConfigurationType.EXAM_CONFIG, node.type);
        assertEquals("user1", node.owner);
        assertEquals(ConfigurationStatus.CONSTRUCTION, node.status);
        assertEquals(1000L, node.lastUpdateTime.getMillis());
        assertEquals("user1", node.lastUpdateUser);
        // username (name surname) of the last update user
        assertEquals("admin (SEBAdmin )", node.lastUpdateUserName);
    }

    @Test
    public void testByPKWithTemplate() {
        final ConfigurationNode node = this.configurationNodeDAO.byPK(2L).get();
        assertEquals(Long.valueOf(4L), node.templateId);
        assertEquals(ConfigurationStatus.READY_TO_USE, node.status);
        assertNull(node.lastUpdateUser);
        assertNull(node.lastUpdateUserName);

        final ConfigurationNode template = this.configurationNodeDAO.byPK(4L).get();
        assertEquals(ConfigurationType.TEMPLATE, template.type);
        assertEquals(Long.valueOf(0L), template.templateId);
    }

    @Test
    public void testByPKNotExisting() {
        assertNotFound(this.configurationNodeDAO.byPK(9999L));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<ConfigurationNode>> result = this.configurationNodeDAO.allOf(ids(1L, 3L, 5L, 9999L));
        assertNoError(result);
        // archived nodes are included here
        assertEquals(ids(1L, 3L, 5L), ids(result.get()));
    }

    @Test
    public void testAllOfEmpty() {
        assertTrue(this.configurationNodeDAO.allOf(Collections.emptySet()).get().isEmpty());
        assertTrue(this.configurationNodeDAO.allOf(null).get().isEmpty());
    }

    // ---- allMatching ------------------------------------------------------------------------

    @Test
    public void testAllMatchingNoFilter() {
        // archived nodes are excluded without status filter
        assertEquals(ids(1L, 2L, 4L, 5L, 6L), allMatching(new FilterMap()));
    }

    @Test
    public void testAllMatchingInstitution() {
        assertEquals(ids(1L, 2L, 4L, 6L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "1")));
        assertEquals(ids(5L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "2")));
        assertTrue(allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "9999")).isEmpty());
    }

    @Test
    public void testAllMatchingInstitutionJoin() {
        assertEquals(ids(1L, 2L, 4L, 6L), allMatching(new FilterMap.Builder()
                .put(FilterMap.ATTR_ADD_INSITUTION_JOIN, "true")
                .put(Entity.FILTER_ATTR_INSTITUTION, "1")
                .create()));
        assertEquals(ids(1L, 2L, 4L, 5L, 6L), allMatching(filter(FilterMap.ATTR_ADD_INSITUTION_JOIN, "true")));
    }

    @Test
    public void testAllMatchingName() {
        // "Archived Config" is archived
        assertEquals(ids(1L, 2L, 5L), allMatching(filter(Entity.FILTER_ATTR_NAME, "Config")));
        assertEquals(ids(4L), allMatching(filter(Entity.FILTER_ATTR_NAME, "Template One")));
        assertTrue(allMatching(filter(Entity.FILTER_ATTR_NAME, "Nothing")).isEmpty());
    }

    @Test
    public void testAllMatchingDescription() {
        assertEquals(ids(2L, 4L), allMatching(filter(ConfigurationNode.FILTER_ATTR_DESCRIPTION, "template")));
        assertEquals(ids(1L), allMatching(filter(ConfigurationNode.FILTER_ATTR_DESCRIPTION, "exam")));
    }

    @Test
    public void testAllMatchingType() {
        assertEquals(
                ids(4L, 6L),
                allMatching(filter(ConfigurationNode.FILTER_ATTR_TYPE, ConfigurationType.TEMPLATE.name())));
        assertEquals(
                ids(1L, 2L, 5L),
                allMatching(filter(ConfigurationNode.FILTER_ATTR_TYPE, ConfigurationType.EXAM_CONFIG.name())));
    }

    @Test
    public void testAllMatchingTemplate() {
        assertEquals(ids(2L), allMatching(filter(ConfigurationNode.FILTER_ATTR_TEMPLATE_ID, "4")));
        assertEquals(ids(4L), allMatching(filter(ConfigurationNode.FILTER_ATTR_TEMPLATE_ID, "0")));
    }

    @Test
    public void testAllMatchingStatus() {
        assertEquals(
                ids(3L),
                allMatching(filter(ConfigurationNode.FILTER_ATTR_STATUS, ConfigurationStatus.ARCHIVED.name())));
        assertEquals(
                ids(5L),
                allMatching(filter(ConfigurationNode.FILTER_ATTR_STATUS, ConfigurationStatus.IN_USE.name())));
        assertEquals(
                ids(1L, 6L),
                allMatching(filter(ConfigurationNode.FILTER_ATTR_STATUS, ConfigurationStatus.CONSTRUCTION.name())));
    }

    @Test
    public void testAllMatchingCombined() {
        assertEquals(ids(1L), allMatching(new FilterMap.Builder()
                .put(Entity.FILTER_ATTR_INSTITUTION, "1")
                .put(ConfigurationNode.FILTER_ATTR_TYPE, ConfigurationType.EXAM_CONFIG.name())
                .put(ConfigurationNode.FILTER_ATTR_STATUS, ConfigurationStatus.CONSTRUCTION.name())
                .create()));
    }

    @Test
    public void testAllMatchingPredicate() {
        final Result<Collection<ConfigurationNode>> result = this.configurationNodeDAO.allMatching(
                new FilterMap(),
                node -> "user1".equals(node.owner));
        assertNoError(result);
        assertEquals(ids(1L, 4L, 6L), ids(result.get()));
    }

    @Test
    public void testGetAllTemporary() {
        final Result<Collection<ConfigurationNodeRecord>> result = this.configurationNodeDAO.getAllTemporary();
        assertNoError(result);
        assertEquals(
                ids(6L),
                result.get().stream().map(ConfigurationNodeRecord::getId).collect(Collectors.toSet()));
    }

    // ---- createNew --------------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final Result<ConfigurationNode> result = this.configurationNodeDAO.createNew(newNode(
                1L, null, "New Config", ConfigurationType.EXAM_CONFIG));
        assertNoError(result);

        final ConfigurationNode created = result.get();
        assertNotNull(created.id);
        assertFalse(ALL_IDS.contains(created.id));
        assertEquals(Long.valueOf(1L), created.institutionId);
        assertEquals(ConfigurationNode.DEFAULT_TEMPLATE_ID, created.templateId);
        assertEquals("New Config", created.name);
        assertEquals("new description", created.description);
        assertEquals(ConfigurationType.EXAM_CONFIG, created.type);
        assertEquals("user2", created.owner);
        // a new node always starts in construction if no status is given
        assertEquals(ConfigurationStatus.CONSTRUCTION, created.status);
        assertNotNull(created.lastUpdateTime);
        // without logged-in user the anonymous user is set
        assertNotNull(created.lastUpdateUser);

        final ConfigurationNode loaded = this.configurationNodeDAO.byPK(created.id).get();
        assertEquals(created.name, loaded.name);
        assertEquals(created.owner, loaded.owner);
        assertEquals(created.type, loaded.type);

        // an initial version v0 and a follow-up are created with the default values of the attributes
        final List<ConfigurationRecord> configs = configsOfNode(created.id);
        assertEquals(2, configs.size());
        final ConfigurationRecord initial = configs.stream().filter(c -> c.getFollowup() == 0).findFirst().get();
        final ConfigurationRecord followup = configs.stream().filter(c -> c.getFollowup() == 1).findFirst().get();
        assertEquals("v0", initial.getVersion());
        assertNotNull(initial.getVersionDate());
        assertNull(followup.getVersion());
        assertEquals(Map.of(1L, "d1", 2L, "false"), values(initial.getId()));
        assertEquals(Map.of(1L, "d1", 2L, "false"), values(followup.getId()));
    }

    @Test
    public void testCreateNewWithTemplate() {
        final ConfigurationNode created = this.configurationNodeDAO.createNew(newNode(
                1L, 4L, "From Template", ConfigurationType.EXAM_CONFIG))
                .getOrThrow();

        assertEquals(Long.valueOf(4L), created.templateId);
        // the values of the template's follow-up override the default values
        final ConfigurationRecord followup = configsOfNode(created.id).stream()
                .filter(c -> c.getFollowup() == 1)
                .findFirst()
                .get();
        assertEquals(Map.of(1L, "t-cur", 2L, "false"), values(followup.getId()));
    }

    @Test
    public void testCreateNewWithStatus() {
        final ConfigurationNode created = this.configurationNodeDAO.createNew(new ConfigurationNode(
                null, 1L, null, "Ready Config", null, ConfigurationType.EXAM_CONFIG, "user1",
                ConfigurationStatus.READY_TO_USE, null, null, null))
                .getOrThrow();
        assertEquals(ConfigurationStatus.READY_TO_USE, created.status);
    }

    @Test
    public void testCreateNewNameNotUnique() {
        // same name, type and institution as node 1
        final Result<ConfigurationNode> result = this.configurationNodeDAO.createNew(newNode(
                1L, null, "Config One", ConfigurationType.EXAM_CONFIG));
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof FieldValidationException);
        assertEquals(ALL_IDS, allIds());
        assertEquals(ALL_CONFIG_IDS, allConfigIds());
    }

    @Test
    public void testCreateNewSameNameOtherTypeOrInstitution() {
        assertNoError(this.configurationNodeDAO.createNew(newNode(
                1L, null, "Config One", ConfigurationType.TEMPLATE)));
        assertNoError(this.configurationNodeDAO.createNew(newNode(
                2L, null, "Config One", ConfigurationType.EXAM_CONFIG)));
        assertEquals(ALL_IDS.size() + 2, allIds().size());
    }

    @Test
    public void testCreateNewWithoutType() {
        // the model uses EXAM_CONFIG if no type is given
        final ConfigurationNode created = this.configurationNodeDAO.createNew(newNode(
                1L, null, "No Type", null))
                .getOrThrow();
        assertEquals(ConfigurationType.EXAM_CONFIG, created.type);
        assertEquals(ConfigurationType.EXAM_CONFIG, this.configurationNodeDAO.byPK(created.id).get().type);
    }

    // ---- save -------------------------------------------------------------------------------

    @Test
    public void testSave() {
        final Result<ConfigurationNode> result = this.configurationNodeDAO.save(new ConfigurationNode(
                1L, 1L, null, "Config One Changed", "changed description", ConfigurationType.EXAM_CONFIG, "user1",
                ConfigurationStatus.READY_TO_USE, null, null, null));
        assertNoError(result);

        final ConfigurationNode saved = result.get();
        assertEquals("Config One Changed", saved.name);
        assertEquals("changed description", saved.description);
        assertEquals(ConfigurationStatus.READY_TO_USE, saved.status);
        assertTrue(saved.lastUpdateTime.getMillis() > 1000L);
        // without logged-in user the last update user is not changed
        assertEquals("user1", saved.lastUpdateUser);

        assertEquals("Config One Changed", this.configurationNodeDAO.byPK(1L).get().name);
    }

    @Test
    public void testSaveDoesNotChangeFixedValues() {
        final ConfigurationNode saved = this.configurationNodeDAO.save(new ConfigurationNode(
                2L, 2L, 9L, "Config Two", "uses template", ConfigurationType.EXAM_CONFIG, "user4",
                ConfigurationStatus.READY_TO_USE, null, null, null))
                .getOrThrow();

        // institution, template, type and owner are not changed by save
        assertEquals(Long.valueOf(1L), saved.institutionId);
        assertEquals(Long.valueOf(4L), saved.templateId);
        assertEquals(ConfigurationType.EXAM_CONFIG, saved.type);
        assertEquals("user2", saved.owner);
    }

    @Test
    public void testSaveWithoutStatusKeepsStatus() {
        final ConfigurationNode saved = this.configurationNodeDAO.save(new ConfigurationNode(
                2L, 1L, 4L, "Config Two", null, ConfigurationType.EXAM_CONFIG, "user2",
                null, null, null, null))
                .getOrThrow();

        assertEquals(ConfigurationStatus.READY_TO_USE, saved.status);
        // a description that is not given is not changed
        assertEquals("uses template", saved.description);
    }

    @Test
    public void testSaveNameNotUnique() {
        final Result<ConfigurationNode> result = this.configurationNodeDAO.save(new ConfigurationNode(
                1L, 1L, null, "Config Two", null, ConfigurationType.EXAM_CONFIG, "user1",
                ConfigurationStatus.CONSTRUCTION, null, null, null));
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof FieldValidationException);
        assertEquals("Config One", this.configurationNodeDAO.byPK(1L).get().name);
    }

    @Test
    public void testSaveNameOfOtherType() {
        // "Template One" is a TEMPLATE, node 1 is an EXAM_CONFIG
        final ConfigurationNode saved = this.configurationNodeDAO.save(new ConfigurationNode(
                1L, 1L, null, "Template One", null, ConfigurationType.EXAM_CONFIG, "user1",
                ConfigurationStatus.CONSTRUCTION, null, null, null))
                .getOrThrow();
        assertEquals("Template One", saved.name);
    }

    @Test
    public void testSaveNotExisting() {
        assertNotFound(this.configurationNodeDAO.save(new ConfigurationNode(
                9999L, 1L, null, "Not Existing", null, ConfigurationType.EXAM_CONFIG, "user1",
                ConfigurationStatus.CONSTRUCTION, null, null, null)));
        assertEquals(ALL_IDS, allIds());
    }

    // ---- createCopy -------------------------------------------------------------------------

    @Test
    public void testCreateCopyWithHistory() {
        final Result<ConfigurationNode> result = this.configurationNodeDAO.createCopy(
                1L,
                "user2",
                new ConfigCreationInfo(1L, "Copy With History", "copy", true, ConfigurationType.EXAM_CONFIG));
        assertNoError(result);

        final ConfigurationNode copy = result.get();
        assertFalse(ALL_IDS.contains(copy.id));
        assertEquals(Long.valueOf(1L), copy.institutionId);
        assertEquals("Copy With History", copy.name);
        assertEquals("copy", copy.description);
        assertEquals("user2", copy.owner);
        assertEquals(ConfigurationType.EXAM_CONFIG, copy.type);
        assertEquals(ConfigurationStatus.CONSTRUCTION, copy.status);

        // all configurations are copied with their values
        final List<ConfigurationRecord> configs = configsOfNode(copy.id);
        assertEquals(2, configs.size());
        final ConfigurationRecord initial = configs.stream().filter(c -> c.getFollowup() == 0).findFirst().get();
        final ConfigurationRecord followup = configs.stream().filter(c -> c.getFollowup() == 1).findFirst().get();
        assertEquals("v0", initial.getVersion());
        assertEquals(Map.of(1L, "n1-0"), values(initial.getId()));
        assertEquals(Map.of(1L, "n1-cur", 2L, "true"), values(followup.getId()));
        // the source is not changed
        assertEquals(ids(1L, 2L), configIdsOfNode(1L));
    }

    @Test
    public void testCreateCopyWithoutHistory() {
        final ConfigurationNode copy = this.configurationNodeDAO.createCopy(
                1L,
                null,
                new ConfigCreationInfo(2L, "Copy Without History", null, false, ConfigurationType.EXAM_CONFIG))
                .getOrThrow();

        // without new owner the owner of the source is used
        assertEquals("user2", copy.owner);
        assertEquals(Long.valueOf(4L), copy.templateId);

        // a first version and a follow-up with the values of the source's follow-up
        final List<ConfigurationRecord> configs = configsOfNode(copy.id);
        assertEquals(2, configs.size());
        for (final ConfigurationRecord config : configs) {
            assertEquals(Map.of(1L, "n2-cur"), values(config.getId()));
        }
    }

    @Test
    public void testCreateCopyAsTemplate() {
        final ConfigurationNode copy = this.configurationNodeDAO.createCopy(
                1L,
                "user1",
                new ConfigCreationInfo(1L, "Copy As Template", null, false, ConfigurationType.TEMPLATE))
                .getOrThrow();
        assertEquals(ConfigurationType.TEMPLATE, copy.type);
    }

    @Test
    public void testCreateCopyExistingName() {
        // the name already exists, so the current date is added to the name
        final ConfigurationNode copy = this.configurationNodeDAO.createCopy(
                1L,
                "user1",
                new ConfigCreationInfo(1L, "Config Two", null, false, ConfigurationType.EXAM_CONFIG))
                .getOrThrow();
        assertTrue(copy.name.startsWith("Config Two "));
        assertTrue(copy.name.length() > "Config Two ".length());
    }

    @Test
    public void testCreateCopyOfOtherInstitution() {
        // node 5 belongs to institution 2
        final Result<ConfigurationNode> result = this.configurationNodeDAO.createCopy(
                1L,
                "user1",
                new ConfigCreationInfo(5L, "Stolen Copy", null, true, ConfigurationType.EXAM_CONFIG));
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof IllegalArgumentException);
        assertEquals(ALL_IDS, allIds());
        assertEquals(ALL_CONFIG_IDS, allConfigIds());
    }

    @Test
    public void testCreateCopyNotExisting() {
        assertNotFound(this.configurationNodeDAO.createCopy(
                1L,
                "user1",
                new ConfigCreationInfo(9999L, "Copy", null, true, ConfigurationType.EXAM_CONFIG)));
        assertEquals(ALL_IDS, allIds());
    }

    // ---- updateConfigurationTemplate / updateNodeModificationSettings -----------------------

    @Test
    public void testUpdateConfigurationTemplate() {
        final Result<ConfigurationNode> result = this.configurationNodeDAO.updateConfigurationTemplate(
                4L, "Template Renamed", "new template description");
        assertNoError(result);

        final ConfigurationNode updated = result.get();
        assertEquals("Template Renamed", updated.name);
        assertEquals("new template description", updated.description);
        assertTrue(updated.lastUpdateTime.getMillis() > 4000L);
        // other values are not changed
        assertEquals(ConfigurationType.TEMPLATE, updated.type);
        assertEquals(ConfigurationStatus.READY_TO_USE, updated.status);
    }

    @Test
    public void testUpdateConfigurationTemplateKeepsNullValues() {
        final ConfigurationNode updated = this.configurationNodeDAO.updateConfigurationTemplate(4L, null, null)
                .getOrThrow();
        assertEquals("Template One", updated.name);
        assertEquals("a template", updated.description);
    }

    @Test
    public void testUpdateConfigurationTemplateNotATemplate() {
        final Result<ConfigurationNode> result = this.configurationNodeDAO.updateConfigurationTemplate(
                1L, "Renamed", null);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof APIMessage.APIMessageException);
        assertEquals("Config One", this.configurationNodeDAO.byPK(1L).get().name);
    }

    @Test
    public void testUpdateConfigurationTemplateNotExisting() {
        assertNotFound(this.configurationNodeDAO.updateConfigurationTemplate(9999L, "Renamed", null));
    }

    @Test
    public void testUpdateNodeModificationSettings() {
        final Configuration config = new Configuration(2L, 1L, 1L, null, null, true);
        assertSame(config, this.configurationNodeDAO.updateNodeModificationSettings(config));

        final ConfigurationNode node = this.configurationNodeDAO.byPK(1L).get();
        assertTrue(node.lastUpdateTime.getMillis() > 1000L);
        // without logged-in user the last update user is not changed
        assertEquals("user1", node.lastUpdateUser);
        // other nodes are not changed
        assertEquals(2000L, this.configurationNodeDAO.byPK(2L).get().lastUpdateTime.getMillis());
    }

    @Test
    public void testUpdateNodeModificationSettingsNotExisting() {
        final Configuration config = new Configuration(9999L, 1L, 9999L, null, null, true);
        assertSame(config, this.configurationNodeDAO.updateNodeModificationSettings(config));
    }

    // ---- dependencies -----------------------------------------------------------------------

    @Test
    public void testGetDependencies() {
        // archived nodes are included
        assertEquals(ids(1L, 2L, 3L, 4L, 6L), dependencyIds(BulkActionType.HARD_DELETE, EntityType.INSTITUTION, "1"));
        assertEquals(ids(5L), dependencyIds(BulkActionType.HARD_DELETE, EntityType.INSTITUTION, "2"));
        assertEquals(ids(1L, 2L, 3L, 4L, 6L), dependencyIds(BulkActionType.DEACTIVATE, EntityType.INSTITUTION, "1"));
        // by owner, only for hard delete
        assertEquals(ids(1L, 3L, 4L, 6L), dependencyIds(BulkActionType.HARD_DELETE, EntityType.USER, "user1"));
        assertTrue(dependencyIds(BulkActionType.DEACTIVATE, EntityType.USER, "user1").isEmpty());
        // other source types
        assertTrue(dependencyIds(BulkActionType.HARD_DELETE, EntityType.EXAM, "1").isEmpty());
    }

    @Test
    public void testGetDependenciesNames() {
        final Map<Long, EntityDependency> dependencies = this.configurationNodeDAO
                .getDependencies(bulkAction(BulkActionType.HARD_DELETE, EntityType.INSTITUTION, "1", true))
                .stream()
                .collect(Collectors.toMap(d -> Long.valueOf(d.self.modelId), d -> d));

        assertEquals(new EntityKey(1L, EntityType.INSTITUTION), dependencies.get(1L).parent);
        assertEquals(EntityType.CONFIGURATION_NODE, dependencies.get(1L).self.entityType);
        assertEquals("Config One", dependencies.get(1L).name);
        assertEquals("first exam config", dependencies.get(1L).description);
    }

    @Test
    public void testGetDependenciesNotIncluded() {
        assertTrue(this.configurationNodeDAO
                .getDependencies(bulkAction(BulkActionType.HARD_DELETE, EntityType.INSTITUTION, "1", false))
                .isEmpty());
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Result<Collection<EntityKey>> result = this.configurationNodeDAO.delete(keys(1L));
        assertNoError(result);
        assertEquals(keys(1L), new HashSet<>(result.get()));

        assertNotFound(this.configurationNodeDAO.byPK(1L));
        // the configurations and values of the node are deleted as well
        assertTrue(configIdsOfNode(1L).isEmpty());
        assertTrue(values(1L).isEmpty());
        assertTrue(values(2L).isEmpty());
        // others are kept
        assertEquals(ids(2L, 3L, 4L, 5L, 6L), allIds());
        assertEquals(ids(3L, 4L, 5L, 6L, 7L, 8L), allConfigIds());
        // views and orientations are only deleted with templates
        assertEquals(2L, this.viewRecordMapper.count(c -> c));
        assertEquals(2L, this.orientationRecordMapper.count(c -> c));
    }

    @Test
    public void testDeleteWithoutConfigurations() {
        assertEquals(keys(3L), new HashSet<>(this.configurationNodeDAO.delete(keys(3L)).getOrThrow()));
        assertEquals(ids(1L, 2L, 4L, 5L, 6L), allIds());
        assertEquals(ALL_CONFIG_IDS, allConfigIds());
    }

    @Test
    public void testDeleteTemplate() {
        final Result<Collection<EntityKey>> result = this.configurationNodeDAO.delete(keys(4L));
        assertNoError(result);
        assertEquals(keys(4L), new HashSet<>(result.get()));

        assertEquals(ids(1L, 2L, 3L, 5L, 6L), allIds());
        assertTrue(configIdsOfNode(4L).isEmpty());

        // the views and orientations of the template are deleted
        assertFalse(this.viewRecordMapper.selectByPrimaryKey(1L).isPresent());
        assertFalse(this.orientationRecordMapper.selectByPrimaryKey(1L).isPresent());
        assertTrue(this.viewRecordMapper.selectByPrimaryKey(2L).isPresent());
        assertTrue(this.orientationRecordMapper.selectByPrimaryKey(2L).isPresent());

        // the node using the template refers to the default template now
        final ConfigurationNode node2 = this.configurationNodeDAO.byPK(2L).get();
        assertEquals(ConfigurationNode.DEFAULT_TEMPLATE_ID, node2.templateId);
        assertTrue(node2.lastUpdateTime.getMillis() > 2000L);
        // its configurations are kept
        assertEquals(ids(3L, 4L), configIdsOfNode(2L));

        // the exam template does not refer to the template anymore
        assertNull(this.examTemplateRecordMapper.selectByPrimaryKey(1L).get().getConfigurationTemplateId());
    }

    @Test
    public void testDeleteEmpty() {
        assertTrue(this.configurationNodeDAO.delete(Collections.emptySet()).get().isEmpty());
        assertTrue(this.configurationNodeDAO.delete(null).get().isEmpty());
        assertEquals(ALL_IDS, allIds());
    }

    // ---- helpers ----------------------------------------------------------------------------

    private Set<Long> allMatching(final FilterMap filterMap) {
        final Result<Collection<ConfigurationNode>> result = this.configurationNodeDAO.allMatching(filterMap);
        assertNoError(result);
        return ids(result.get());
    }

    private Set<Long> dependencyIds(
            final BulkActionType type,
            final EntityType sourceType,
            final String modelId) {

        return this.configurationNodeDAO.getDependencies(bulkAction(type, sourceType, modelId, true))
                .stream()
                .map(d -> Long.valueOf(d.self.modelId))
                .collect(Collectors.toSet());
    }

    private Set<Long> allIds() {
        return this.configurationNodeRecordMapper.select(c -> c).stream()
                .map(ConfigurationNodeRecord::getId)
                .collect(Collectors.toSet());
    }

    private Set<Long> allConfigIds() {
        return this.configurationRecordMapper.select(c -> c).stream()
                .map(ConfigurationRecord::getId)
                .collect(Collectors.toSet());
    }

    private List<ConfigurationRecord> configsOfNode(final Long nodeId) {
        return this.configurationRecordMapper
                .select(c -> c.where(ConfigurationRecordDynamicSqlSupport.configurationNodeId, isEqualTo(nodeId)));
    }

    private Set<Long> configIdsOfNode(final Long nodeId) {
        return configsOfNode(nodeId).stream().map(ConfigurationRecord::getId).collect(Collectors.toSet());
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

    private static BulkAction bulkAction(
            final BulkActionType type,
            final EntityType sourceType,
            final String modelId,
            final boolean includeNodes) {

        return new BulkAction(
                type,
                sourceType,
                Collections.singletonList(new EntityKey(modelId, sourceType)),
                includeNodes
                        ? EnumSet.of(EntityType.CONFIGURATION_NODE)
                        : EnumSet.noneOf(EntityType.class));
    }

    private static ConfigurationNode newNode(
            final Long institutionId,
            final Long templateId,
            final String name,
            final ConfigurationType type) {

        return new ConfigurationNode(
                null, institutionId, templateId, name, "new description", type, "user2",
                null, null, null, null);
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static Set<EntityKey> keys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.CONFIGURATION_NODE))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<ConfigurationNode> nodes) {
        return nodes.stream().map(n -> n.id).collect(Collectors.toSet());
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
