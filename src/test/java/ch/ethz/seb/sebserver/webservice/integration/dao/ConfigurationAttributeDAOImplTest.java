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
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.AttributeType;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationAttribute;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationAttributeRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationValueRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationValueRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.OrientationRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.OrientationRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationAttributeRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ConfigurationAttributeDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.ConfigurationAttributeDAOImpl;

/** Integration tests for {@link ConfigurationAttributeDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * configuration-attribute-test-data.sql for the rest):
 * <pre>
 *  id | name                 | type            | parent | value | orientation
 *   1 | root1                | TEXT_FIELD      |        | 1     | 1           (resources res1, validator val1,
 *                                                                              dependencies dep1, default def1)
 *   2 | table1               | TABLE           |        |       |
 *   3 | table1.col1          | TEXT_FIELD      | 2      | 2     | 2
 *   4 | table1.col2          | CHECKBOX        | 2      |       |
 *   5 | composite            | COMPOSITE_TABLE |        |       |
 *   6 | composite.inner      | INLINE_TABLE    | 5      |       |
 *   7 | composite.inner.leaf | INTEGER         | 6      | 3     | 3
 *   8 | checkbox1            | CHECKBOX        |        | 4     |
 *   9 | broken               | NOT_A_TYPE (invalid, skipped in lists)
 *  10 | deprecated           | TEXT_FIELD      |        | 5     | 4           (in configuration_attribute_deprecation)
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:configuration-attribute-test-data.sql" })
public class ConfigurationAttributeDAOImplTest extends DAOIntegrationTests {

    /** All attributes with a valid type, attribute 9 is skipped */
    private static final Set<Long> ALL_VALID_IDS = ids(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 10L);
    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L);

    @Autowired
    private ConfigurationAttributeDAO configurationAttributeDAO;
    @Autowired
    private ConfigurationAttributeRecordMapper configurationAttributeRecordMapper;
    @Autowired
    private ConfigurationValueRecordMapper configurationValueRecordMapper;
    @Autowired
    private OrientationRecordMapper orientationRecordMapper;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.CONFIGURATION_ATTRIBUTE, this.configurationAttributeDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<ConfigurationAttribute> result = this.configurationAttributeDAO.byPK(1L);
        assertNoError(result);

        final ConfigurationAttribute attribute = result.get();
        assertEquals(Long.valueOf(1L), attribute.id);
        assertNull(attribute.parentId);
        assertEquals("root1", attribute.name);
        assertEquals(AttributeType.TEXT_FIELD, attribute.type);
        assertEquals("res1", attribute.resources);
        assertEquals("val1", attribute.validator);
        assertEquals("dep1", attribute.dependencies);
        assertEquals("def1", attribute.defaultValue);
    }

    @Test
    public void testByPKChild() {
        final ConfigurationAttribute attribute = this.configurationAttributeDAO.byPK(4L).get();
        assertEquals(Long.valueOf(2L), attribute.parentId);
        assertEquals("table1.col2", attribute.name);
        assertEquals(AttributeType.CHECKBOX, attribute.type);
        assertNull(attribute.resources);
        assertNull(attribute.validator);
        assertNull(attribute.dependencies);
        assertEquals("true", attribute.defaultValue);
    }

    @Test
    public void testByPKInvalidType() {
        final Result<ConfigurationAttribute> result = this.configurationAttributeDAO.byPK(9L);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof IllegalArgumentException);
    }

    @Test
    public void testByPKNotExisting() {
        assertNotFound(this.configurationAttributeDAO.byPK(9999L));
    }

    @Test
    public void testByModelId() {
        assertEquals("checkbox1", this.configurationAttributeDAO.byModelId("8").get().name);
    }

    @Test
    public void testAllOf() {
        final Result<Collection<ConfigurationAttribute>> result =
                this.configurationAttributeDAO.allOf(ids(1L, 3L, 9L, 9999L));
        assertNoError(result);
        // attribute 9 is skipped because of the invalid type
        assertEquals(ids(1L, 3L), ids(result.get()));
    }

    @Test
    public void testAllOfEmpty() {
        assertTrue(this.configurationAttributeDAO.allOf(Collections.emptySet()).get().isEmpty());
        assertTrue(this.configurationAttributeDAO.allOf(null).get().isEmpty());
    }

    @Test
    public void testAllMatchingNoFilter() {
        assertEquals(ALL_VALID_IDS, allMatching(new FilterMap()));
    }

    @Test
    public void testAllMatchingParent() {
        assertEquals(ids(3L, 4L), allMatching(filter(ConfigurationAttribute.FILTER_ATTR_PARENT_ID, "2")));
        assertEquals(ids(7L), allMatching(filter(ConfigurationAttribute.FILTER_ATTR_PARENT_ID, "6")));
        assertTrue(allMatching(filter(ConfigurationAttribute.FILTER_ATTR_PARENT_ID, "1")).isEmpty());
    }

    @Test
    public void testAllMatchingType() {
        assertEquals(ids(4L, 8L), allMatching(filter(ConfigurationAttribute.FILTER_ATTR_TYPE, "CHECKBOX")));
        assertEquals(ids(1L, 3L, 10L), allMatching(filter(ConfigurationAttribute.FILTER_ATTR_TYPE, "TEXT_FIELD")));
        assertTrue(allMatching(filter(ConfigurationAttribute.FILTER_ATTR_TYPE, "SLIDER")).isEmpty());
        // matching record, but skipped because of the invalid type
        assertTrue(allMatching(filter(ConfigurationAttribute.FILTER_ATTR_TYPE, "NOT_A_TYPE")).isEmpty());
    }

    @Test
    public void testAllMatchingCombined() {
        assertEquals(ids(4L), allMatching(new FilterMap.Builder()
                .put(ConfigurationAttribute.FILTER_ATTR_PARENT_ID, "2")
                .put(ConfigurationAttribute.FILTER_ATTR_TYPE, "CHECKBOX")
                .create()));
    }

    @Test
    public void testAllMatchingPredicate() {
        final Result<Collection<ConfigurationAttribute>> result = this.configurationAttributeDAO.allMatching(
                new FilterMap(),
                attribute -> attribute.defaultValue != null);
        assertNoError(result);
        assertEquals(ids(1L, 3L, 4L, 7L, 8L), ids(result.get()));
    }

    @Test
    public void testAllChildAttributes() {
        assertEquals(ids(3L, 4L), ids(this.configurationAttributeDAO.allChildAttributes(2L).getOrThrow()));
        // only direct children
        assertEquals(ids(6L), ids(this.configurationAttributeDAO.allChildAttributes(5L).getOrThrow()));
        assertEquals(ids(7L), ids(this.configurationAttributeDAO.allChildAttributes(6L).getOrThrow()));
        assertTrue(this.configurationAttributeDAO.allChildAttributes(1L).getOrThrow().isEmpty());
        assertTrue(this.configurationAttributeDAO.allChildAttributes(9999L).getOrThrow().isEmpty());
    }

    @Test
    public void testGetAllRootAttributes() {
        final Result<Collection<ConfigurationAttribute>> result = this.configurationAttributeDAO.getAllRootAttributes();
        assertNoError(result);
        // attribute 9 is skipped because of the invalid type
        assertEquals(ids(1L, 2L, 5L, 8L, 10L), ids(result.get()));
    }

    @Test
    public void testGetAttributeIdByName() {
        assertEquals(Long.valueOf(4L), this.configurationAttributeDAO.getAttributeIdByName("table1.col2").getOrThrow());
        assertEquals(Long.valueOf(1L), this.configurationAttributeDAO.getAttributeIdByName("root1").getOrThrow());
        // the record is found even if its type is invalid
        assertEquals(Long.valueOf(9L), this.configurationAttributeDAO.getAttributeIdByName("broken").getOrThrow());
    }

    @Test
    public void testGetAttributeIdByNameNotExisting() {
        assertTrue(this.configurationAttributeDAO.getAttributeIdByName("unknown").hasError());
        // the name must match exactly ("table1" exists)
        assertTrue(this.configurationAttributeDAO.getAttributeIdByName("table").hasError());
    }

    // ---- create / save ----------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final Result<ConfigurationAttribute> result = this.configurationAttributeDAO.createNew(new ConfigurationAttribute(
                null, null, "newAttribute", AttributeType.SLIDER, "newRes", "newVal", "newDep", "50"));
        assertNoError(result);

        final ConfigurationAttribute created = result.get();
        assertNotNull(created.id);
        assertFalse(ALL_IDS.contains(created.id));
        assertNull(created.parentId);
        assertEquals("newAttribute", created.name);
        assertEquals(AttributeType.SLIDER, created.type);
        assertEquals("newRes", created.resources);
        assertEquals("newVal", created.validator);
        assertEquals("newDep", created.dependencies);
        assertEquals("50", created.defaultValue);

        final ConfigurationAttribute loaded = this.configurationAttributeDAO.byPK(created.id).get();
        assertEquals(created.name, loaded.name);
        assertEquals(created.type, loaded.type);
        assertEquals(created.resources, loaded.resources);
        assertEquals(created.validator, loaded.validator);
        assertEquals(created.dependencies, loaded.dependencies);
        assertEquals(created.defaultValue, loaded.defaultValue);
        assertTrue(ids(this.configurationAttributeDAO.getAllRootAttributes().get()).contains(created.id));
        assertEquals(created.id, this.configurationAttributeDAO.getAttributeIdByName("newAttribute").get());
    }

    @Test
    public void testCreateNewChild() {
        final ConfigurationAttribute created = this.configurationAttributeDAO.createNew(new ConfigurationAttribute(
                null, 2L, "table1.col3", AttributeType.INTEGER, null, null, null, null))
                .getOrThrow();

        assertEquals(Long.valueOf(2L), created.parentId);
        assertEquals(
                ids(3L, 4L, created.id),
                ids(this.configurationAttributeDAO.allChildAttributes(2L).getOrThrow()));
    }

    @Test
    public void testCreateNewWithoutType() {
        final Result<ConfigurationAttribute> result = this.configurationAttributeDAO.createNew(
                new ConfigurationAttribute(null, null, "noType", null, null, null, null, null));
        assertTrue(result.hasError());
        assertEquals(ALL_IDS.size(), this.configurationAttributeRecordMapper.count(c -> c));
    }

    @Test
    public void testCreateNewNotExistingParent() {
        final Result<ConfigurationAttribute> result = this.configurationAttributeDAO.createNew(
                new ConfigurationAttribute(null, 9999L, "orphan", AttributeType.TEXT_FIELD, null, null, null, null));
        assertTrue(result.hasError());
        assertEquals(ALL_IDS.size(), this.configurationAttributeRecordMapper.count(c -> c));
    }

    @Test
    public void testSave() {
        final Result<ConfigurationAttribute> result = this.configurationAttributeDAO.save(new ConfigurationAttribute(
                1L, null, "root1Changed", AttributeType.TEXT_AREA, "res2", "val2", "dep2", "def2"));
        assertNoError(result);

        final ConfigurationAttribute saved = result.get();
        assertEquals(Long.valueOf(1L), saved.id);
        assertEquals("root1Changed", saved.name);
        assertEquals(AttributeType.TEXT_AREA, saved.type);
        assertEquals("res2", saved.resources);
        assertEquals("val2", saved.validator);
        assertEquals("dep2", saved.dependencies);
        assertEquals("def2", saved.defaultValue);

        assertEquals("root1Changed", this.configurationAttributeDAO.byPK(1L).get().name);
    }

    @Test
    public void testSaveKeepsNullValues() {
        // the update is selective: values that are null are not changed
        final ConfigurationAttribute saved = this.configurationAttributeDAO.save(new ConfigurationAttribute(
                1L, null, null, null, null, null, null, "onlyDefault"))
                .getOrThrow();

        assertEquals("root1", saved.name);
        assertEquals(AttributeType.TEXT_FIELD, saved.type);
        assertEquals("res1", saved.resources);
        assertEquals("val1", saved.validator);
        assertEquals("dep1", saved.dependencies);
        assertEquals("onlyDefault", saved.defaultValue);
    }

    @Test
    public void testSaveMoveToParent() {
        final ConfigurationAttribute saved = this.configurationAttributeDAO.save(new ConfigurationAttribute(
                8L, 2L, null, null, null, null, null, null))
                .getOrThrow();

        assertEquals(Long.valueOf(2L), saved.parentId);
        assertEquals(ids(3L, 4L, 8L), ids(this.configurationAttributeDAO.allChildAttributes(2L).getOrThrow()));
    }

    @Test
    public void testSaveNotExisting() {
        assertNotFound(this.configurationAttributeDAO.save(new ConfigurationAttribute(
                9999L, null, "notExisting", AttributeType.TEXT_FIELD, null, null, null, null)));
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDeleteIsUnsupported() {
        // configuration attributes can not be deleted, only marked as deprecated
        for (final Set<EntityKey> toDelete : Arrays.asList(keys(1L), keys(2L), keys(10L), keys(9999L))) {
            assertTrue(this.configurationAttributeDAO.delete(toDelete).hasError());
        }

        // nothing is deleted, also no related values or orientations
        assertEquals(ALL_IDS, allIds());
        assertEquals(5L, this.configurationValueRecordMapper.count(c -> c));
        assertEquals(4L, this.orientationRecordMapper.count(c -> c));
        assertEquals(1L, valueCount(1L));
        assertEquals(1L, orientationCount(1L));
        assertEquals(1L, valueCount(3L));
        assertEquals(1L, valueCount(10L));
    }

    // ---- helpers ----------------------------------------------------------------------------

    private Set<Long> allMatching(final FilterMap filterMap) {
        final Result<Collection<ConfigurationAttribute>> result = this.configurationAttributeDAO.allMatching(filterMap);
        assertNoError(result);
        return ids(result.get());
    }

    private Set<Long> allIds() {
        return this.configurationAttributeRecordMapper.select(c -> c).stream()
                .map(ConfigurationAttributeRecord::getId)
                .collect(Collectors.toSet());
    }

    private long valueCount(final Long attributeId) {
        return this.configurationValueRecordMapper.count(c -> c
                .where(ConfigurationValueRecordDynamicSqlSupport.configurationAttributeId, isEqualTo(attributeId)));
    }

    private long orientationCount(final Long attributeId) {
        return this.orientationRecordMapper.count(c -> c
                .where(OrientationRecordDynamicSqlSupport.configAttributeId, isEqualTo(attributeId)));
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static Set<EntityKey> keys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.CONFIGURATION_ATTRIBUTE))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<ConfigurationAttribute> attributes) {
        return attributes.stream().map(a -> a.id).collect(Collectors.toSet());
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
