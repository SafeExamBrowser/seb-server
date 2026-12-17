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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.Entity;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationTableValues;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationTableValues.TableValue;
import ch.ethz.seb.sebserver.gbl.model.sebconfig.ConfigurationValue;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationValueRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationValueRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationValueRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ConfigurationValueDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.NoResourceFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.ConfigurationValueDAOImpl;

/** Integration tests for {@link ConfigurationValueDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * configuration-value-test-data.sql for the rest):
 * <pre>
 *  configurations: 1 (inst 1, node 1, v0), 2 (inst 1, node 1, follow-up), 3 (inst 2, node 2, follow-up)
 *
 *  attributes (default value): 1 root1 (d1), 2 checkbox1 (false), 3 table1 TABLE with the columns
 *  5 table1.colA (true) and 4 table1.colB (b-def), 6 composite1 COMPOSITE_TABLE with the column 7 composite1.key
 *  (k-def), 8 hashedQuitPassword, 9 noValueAttr (nv-def, no values), and for the ignore SEB service policy
 *  318 sebServiceIgnore, 300 sebServicePolicy (2), 321, 322 and 303 (false)
 *
 *  values of configuration 2:
 *   1: root1 r1, 2: checkbox1 true, 9: hashedQuitPassword oldhash, 21: composite1 NULL, 10: composite1.key[0] k0
 *   table1: row 0 (5: colA true, 4: colB b0), row 1 (7: colA false, 6: colB b1), row 2 (colA missing, 8: colB b2)
 *   11: 318 true, 12: 300 1, 13: 321 true, 14: 322 true, 15: 303 true
 *  values of configuration 1: 16: root1 r1-old, 17: table1.colB[0] b-old (colA missing)
 *  values of configuration 3: 18: root1 other, 19: 318 false, 20: 300 1
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:configuration-value-test-data.sql" })
public class ConfigurationValueDAOImplTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = ids(
            1L, 2L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L, 17L, 18L, 19L, 20L, 21L);
    private static final Set<Long> TABLE_VALUE_IDS = ids(4L, 5L, 6L, 7L, 8L);

    @Autowired
    private ConfigurationValueDAO configurationValueDAO;
    @Autowired
    private ConfigurationValueRecordMapper configurationValueRecordMapper;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.CONFIGURATION_VALUE, this.configurationValueDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<ConfigurationValue> result = this.configurationValueDAO.byPK(6L);
        assertNoError(result);

        final ConfigurationValue value = result.get();
        assertEquals(Long.valueOf(6L), value.id);
        assertEquals(Long.valueOf(1L), value.institutionId);
        assertEquals(Long.valueOf(2L), value.configurationId);
        assertEquals(Long.valueOf(4L), value.attributeId);
        assertEquals(Integer.valueOf(1), value.listIndex);
        assertEquals("b1", value.value);

        assertNull(this.configurationValueDAO.byPK(21L).get().value);
    }

    @Test
    public void testByPKNotExisting() {
        assertNotFound(this.configurationValueDAO.byPK(9999L));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<ConfigurationValue>> result = this.configurationValueDAO.allOf(ids(1L, 18L, 9999L));
        assertNoError(result);
        assertEquals(ids(1L, 18L), ids(result.get()));
    }

    @Test
    public void testAllOfEmpty() {
        assertTrue(this.configurationValueDAO.allOf(Collections.emptySet()).get().isEmpty());
        assertTrue(this.configurationValueDAO.allOf(null).get().isEmpty());
    }

    @Test
    public void testAllMatching() {
        assertEquals(ALL_IDS, allMatching(new FilterMap()));
        assertEquals(ids(18L, 19L, 20L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "2")));
        assertEquals(ids(16L, 17L), allMatching(filter(ConfigurationValue.FILTER_ATTR_CONFIGURATION_ID, "1")));
        assertEquals(
                ids(1L, 16L, 18L),
                allMatching(filter(ConfigurationValue.FILTER_ATTR_CONFIGURATION_ATTRIBUTE_ID, "1")));
        assertEquals(ids(4L, 6L, 8L), allMatching(new FilterMap.Builder()
                .put(ConfigurationValue.FILTER_ATTR_CONFIGURATION_ID, "2")
                .put(ConfigurationValue.FILTER_ATTR_CONFIGURATION_ATTRIBUTE_ID, "4")
                .create()));
    }

    @Test
    public void testAllMatchingPredicate() {
        final Result<Collection<ConfigurationValue>> result = this.configurationValueDAO.allMatching(
                filter(ConfigurationValue.FILTER_ATTR_CONFIGURATION_ID, "2"),
                value -> value.listIndex > 0);
        assertNoError(result);
        assertEquals(ids(6L, 7L, 8L), ids(result.get()));
    }

    @Test
    public void testGetConfigAttributeValue() {
        assertEquals("r1", this.configurationValueDAO.getConfigAttributeValue(2L, 1L).getOrThrow());
        assertEquals("r1-old", this.configurationValueDAO.getConfigAttributeValue(1L, 1L).getOrThrow());
        // a NULL value is returned as empty string
        assertEquals("", this.configurationValueDAO.getConfigAttributeValue(2L, 6L).getOrThrow());
        // no value
        assertTrue(this.configurationValueDAO.getConfigAttributeValue(2L, 9L).hasError());
        assertTrue(this.configurationValueDAO.getConfigAttributeValue(9999L, 1L).hasError());
    }

    @Test
    public void testGetConfigAttributeValues() {
        final Result<Collection<ConfigurationValue>> result =
                this.configurationValueDAO.getConfigAttributeValues(2L, ids(1L, 2L, 9L));
        assertNoError(result);
        assertEquals(ids(1L, 2L), ids(result.get()));

        assertTrue(this.configurationValueDAO.getConfigAttributeValues(2L, Collections.emptySet()).get().isEmpty());
        assertTrue(this.configurationValueDAO.getConfigAttributeValues(2L, null).get().isEmpty());
    }

    @Test
    public void testAllRootAttributeValues() {
        final Result<Collection<ConfigurationValue>> result = this.configurationValueDAO.allRootAttributeValues(1L, 2L);
        assertNoError(result);
        // values of the table and composite columns are not included
        final Set<Long> rootValues = ids(1L, 2L, 9L, 11L, 12L, 13L, 14L, 15L, 21L);
        assertEquals(rootValues, ids(result.get()));

        // without institution
        assertEquals(rootValues, ids(this.configurationValueDAO.allRootAttributeValues(null, 2L).getOrThrow()));
        // configuration of another institution
        assertTrue(this.configurationValueDAO.allRootAttributeValues(2L, 2L).getOrThrow().isEmpty());
        assertEquals(ids(18L, 19L, 20L), ids(this.configurationValueDAO.allRootAttributeValues(2L, 3L).getOrThrow()));
    }

    // ---- createNew --------------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final Result<ConfigurationValue> result = this.configurationValueDAO.createNew(
                new ConfigurationValue(null, 1L, 2L, 9L, 0, "nv"));
        assertNoError(result);

        final ConfigurationValue created = result.get();
        assertNotNull(created.id);
        assertFalse(ALL_IDS.contains(created.id));
        assertEquals(Long.valueOf(1L), created.institutionId);
        assertEquals(Long.valueOf(2L), created.configurationId);
        assertEquals(Long.valueOf(9L), created.attributeId);
        assertEquals(Integer.valueOf(0), created.listIndex);
        assertEquals("nv", created.value);
        assertEquals("nv", this.configurationValueDAO.byPK(created.id).get().value);
    }

    @Test
    public void testCreateNewDefaultValue() {
        // without value the default value of the attribute is used
        final ConfigurationValue created = this.configurationValueDAO.createNew(
                new ConfigurationValue(null, 1L, 2L, 9L, 0, null))
                .getOrThrow();
        assertEquals("nv-def", created.value);
    }

    @Test
    public void testCreateNewTableRow() {
        final ConfigurationValue created = this.configurationValueDAO.createNew(
                new ConfigurationValue(null, 1L, 2L, 5L, 2, null))
                .getOrThrow();
        assertEquals(Integer.valueOf(2), created.listIndex);
        assertEquals("true", created.value);
    }

    @Test
    public void testCreateNewAlreadyExists() {
        assertIllegalArgument(this.configurationValueDAO.createNew(new ConfigurationValue(null, 1L, 2L, 1L, 0, "x")));
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testCreateNewNotFollowup() {
        // configuration 1 is a version in history
        assertIllegalArgument(this.configurationValueDAO.createNew(new ConfigurationValue(null, 1L, 1L, 9L, 0, "x")));
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testCreateNewWrongInstitution() {
        // configuration 3 belongs to institution 2
        assertIllegalArgument(this.configurationValueDAO.createNew(new ConfigurationValue(null, 1L, 3L, 9L, 0, "x")));
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testCreateNewNotExisting() {
        assertNotFound(this.configurationValueDAO.createNew(new ConfigurationValue(null, 1L, 2L, 9999L, 0, "x")));
        assertNotFound(this.configurationValueDAO.createNew(new ConfigurationValue(null, 1L, 9999L, 9L, 0, "x")));
        assertEquals(ALL_IDS, allIds());
    }

    // ---- save -------------------------------------------------------------------------------

    @Test
    public void testSave() {
        final Result<ConfigurationValue> result = this.configurationValueDAO.save(
                new ConfigurationValue(1L, 1L, 2L, 1L, 0, "changed"));
        assertNoError(result);
        assertEquals(Long.valueOf(1L), result.get().id);
        assertEquals("changed", result.get().value);
        assertEquals("changed", this.configurationValueDAO.byPK(1L).get().value);
    }

    @Test
    public void testSaveNullValue() {
        assertNull(this.configurationValueDAO.save(new ConfigurationValue(1L, 1L, 2L, 1L, 0, null))
                .getOrThrow().value);
    }

    @Test
    public void testSaveByProperties() {
        // without id the value is found by configuration, attribute and list index
        final ConfigurationValue saved = this.configurationValueDAO.save(
                new ConfigurationValue(null, 1L, 2L, 4L, 1, "b1-changed"))
                .getOrThrow();
        assertEquals(Long.valueOf(6L), saved.id);
        assertEquals("b1-changed", saved.value);
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testSaveMissingValue() {
        // a missing value is created
        final ConfigurationValue saved = this.configurationValueDAO.save(
                new ConfigurationValue(null, 1L, 2L, 9L, 0, "healed"))
                .getOrThrow();
        assertFalse(ALL_IDS.contains(saved.id));
        assertEquals("healed", saved.value);
        assertEquals("healed", this.configurationValueDAO.getConfigAttributeValue(2L, 9L).getOrThrow());
    }

    @Test
    public void testSaveNotFollowup() {
        assertIllegalArgument(this.configurationValueDAO.save(new ConfigurationValue(16L, 1L, 1L, 1L, 0, "changed")));
        assertEquals("r1-old", this.configurationValueDAO.byPK(16L).get().value);
    }

    @Test
    public void testSaveWrongInstitution() {
        assertIllegalArgument(this.configurationValueDAO.save(new ConfigurationValue(18L, 1L, 3L, 1L, 0, "changed")));
        assertEquals("other", this.configurationValueDAO.byPK(18L).get().value);
    }


    @Test
    public void testSaveNotExisting() {
        assertNotFound(this.configurationValueDAO.save(new ConfigurationValue(9999L, 1L, 2L, 1L, 0, "changed")));
        assertNotFound(this.configurationValueDAO.save(new ConfigurationValue(1L, 1L, 9999L, 1L, 0, "changed")));
    }

    @Test
    public void testSaveForce() {
        // also a version in history can be changed
        final Result<ConfigurationValue> result = this.configurationValueDAO.saveForce(
                new ConfigurationValue(null, 1L, 1L, 1L, 0, "forced"));
        assertNoError(result);
        assertEquals(Long.valueOf(16L), result.get().id);
        assertEquals("forced", this.configurationValueDAO.byPK(16L).get().value);
    }

    @Test
    public void testSaveForceWrongInstitution() {
        final Result<ConfigurationValue> result = this.configurationValueDAO.saveForce(
                new ConfigurationValue(null, 1L, 3L, 1L, 0, "forced"));
        assertIllegalArgument(result);
        assertEquals("other", this.configurationValueDAO.byPK(18L).get().value);
    }

    @Test
    public void testSaveQuitPassword() {
        assertNoError(this.configurationValueDAO.saveQuitPassword(2L, "newhash"));
        assertEquals("newhash", this.configurationValueDAO.byPK(9L).get().value);

        // a blank password removes the value
        assertNoError(this.configurationValueDAO.saveQuitPassword(2L, " "));
        assertNull(this.configurationValueDAO.byPK(9L).get().value);
    }

    @Test
    public void testSaveQuitPasswordWithoutValue() {
        // configuration 1 has no quit password value
        final Result<Void> result = this.configurationValueDAO.saveQuitPassword(1L, "newhash");
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof NoResourceFoundException);
        assertEquals(ALL_IDS, allIds());
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Result<Collection<EntityKey>> result = this.configurationValueDAO.delete(keys(1L, 18L));
        assertNoError(result);
        assertEquals(keys(1L, 18L), new HashSet<>(result.get()));

        final Set<Long> expected = new HashSet<>(ALL_IDS);
        expected.removeAll(ids(1L, 18L));
        assertEquals(expected, allIds());
    }

    @Test
    public void testDeleteEmpty() {
        assertTrue(this.configurationValueDAO.delete(Collections.emptySet()).get().isEmpty());
        assertEquals(ALL_IDS, allIds());
    }

    // ---- table values -----------------------------------------------------------------------

    @Test
    public void testGetTableValues() {
        final Result<ConfigurationTableValues> result = this.configurationValueDAO.getTableValues(1L, 2L, 3L);
        assertNoError(result);

        final ConfigurationTableValues table = result.get();
        assertEquals(Long.valueOf(1L), table.institutionId);
        assertEquals(Long.valueOf(2L), table.configurationId);
        assertEquals(Long.valueOf(3L), table.attributeId);
        assertEquals(
                Map.of("4:0", "b0", "5:0", "true", "4:1", "b1", "5:1", "false", "4:2", "b2"),
                tableValues(table));
    }

    @Test
    public void testGetTableValuesOtherConfigurations() {
        assertEquals(Map.of("4:0", "b-old"), tableValues(this.configurationValueDAO.getTableValues(1L, 1L, 3L)
                .getOrThrow()));
        // configuration 2 belongs to institution 1
        assertTrue(this.configurationValueDAO.getTableValues(2L, 2L, 3L).getOrThrow().values.isEmpty());
    }

    @Test
    public void testGetTableValuesNoTable() {
        // attribute 1 has no columns, so there are no table values
        final ConfigurationTableValues table = this.configurationValueDAO.getTableValues(1L, 2L, 1L).getOrThrow();
        assertTrue(table.values.isEmpty());
    }

    @Test
    public void testGetTableValuesNotExisting() {
        assertNotFound(this.configurationValueDAO.getTableValues(1L, 2L, 9999L));
    }

    @Test
    public void testGetOrderedTableValues() {
        final Result<List<List<ConfigurationValue>>> result =
                this.configurationValueDAO.getOrderedTableValues(1L, 2L, 3L, false);
        assertNoError(result);

        // rows by list index, columns by attribute name (colA, colB)
        final List<List<ConfigurationValue>> rows = result.get();
        assertEquals(3, rows.size());
        assertEquals(Arrays.asList(5L, 4L), valueIds(rows.get(0)));
        assertEquals(Arrays.asList(7L, 6L), valueIds(rows.get(1)));
        // the missing value of colA is null
        assertEquals(Arrays.asList(null, 8L), valueIds(rows.get(2)));
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testGetOrderedTableValuesFixMissingValues() {
        final List<List<ConfigurationValue>> rows =
                this.configurationValueDAO.getOrderedTableValues(1L, 2L, 3L, true).getOrThrow();

        // the missing value is created with the default value
        final ConfigurationValue created = rows.get(2).get(0);
        assertNotNull(created);
        assertFalse(ALL_IDS.contains(created.id));
        assertEquals(Long.valueOf(5L), created.attributeId);
        assertEquals(Integer.valueOf(2), created.listIndex);
        assertEquals("true", created.value);
        assertEquals("true", this.configurationValueDAO.byPK(created.id).get().value);
    }

    @Test
    public void testGetOrderedTableValuesFixMissingValuesInHistory() {
        // missing values of a version in history can not be created, the values are read anyway
        final Result<List<List<ConfigurationValue>>> result =
                this.configurationValueDAO.getOrderedTableValues(1L, 1L, 3L, true);
        assertNoError(result);
        assertEquals(1, result.get().size());
        assertEquals(Arrays.asList(null, 17L), valueIds(result.get().get(0)));
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testGetOrderedTableValuesNoTable() {
        assertTrue(this.configurationValueDAO.getOrderedTableValues(1L, 2L, 1L, false).getOrThrow().isEmpty());
        assertTrue(this.configurationValueDAO.getOrderedTableValues(1L, 2L, 9999L, false).getOrThrow().isEmpty());
    }

    @Test
    public void testGetTableSize() {
        // all columns of the table have the same number of rows
        this.configurationValueDAO.getOrderedTableValues(1L, 2L, 3L, true).getOrThrow();
        assertEquals(3, this.configurationValueDAO.getTableSize(2L, 3L));
        assertEquals(1, this.configurationValueDAO.getTableSize(2L, 6L));
        // no table
        assertEquals(0, this.configurationValueDAO.getTableSize(2L, 1L));
        assertEquals(0, this.configurationValueDAO.getTableSize(2L, 9999L));
    }

    @Test
    public void testSaveTableValues() {
        final Result<ConfigurationTableValues> result = this.configurationValueDAO.saveTableValues(
                new ConfigurationTableValues(1L, 2L, 3L, Arrays.asList(
                        new TableValue(5L, 0, "false"),
                        new TableValue(4L, 0, "new0"),
                        new TableValue(5L, 1, "true"),
                        new TableValue(4L, 1, "new1"))));
        assertNoError(result);

        // all old values of the table are replaced
        assertEquals(
                Map.of("5:0", "false", "4:0", "new0", "5:1", "true", "4:1", "new1"),
                tableValues(this.configurationValueDAO.getTableValues(1L, 2L, 3L).getOrThrow()));
        for (final Long oldId : TABLE_VALUE_IDS) {
            assertNotFound(this.configurationValueDAO.byPK(oldId));
        }
        assertEquals(2, this.configurationValueDAO.getTableSize(2L, 3L));
        // other values are not changed
        assertEquals("r1", this.configurationValueDAO.byPK(1L).get().value);
        assertEquals("b-old", this.configurationValueDAO.byPK(17L).get().value);
    }

    @Test
    public void testSaveTableValuesEmpty() {
        assertNoError(this.configurationValueDAO.saveTableValues(
                new ConfigurationTableValues(1L, 2L, 3L, Collections.emptyList())));
        assertTrue(this.configurationValueDAO.getTableValues(1L, 2L, 3L).getOrThrow().values.isEmpty());
    }

    @Test
    public void testSaveCompositeValues() {
        final Result<ConfigurationTableValues> result = this.configurationValueDAO.saveTableValues(
                new ConfigurationTableValues(1L, 2L, 6L, Arrays.asList(
                        new TableValue(7L, 0, "k0-changed"),
                        new TableValue(7L, 1, "k1"))));
        assertNoError(result);

        // existing values are updated, missing values are created
        assertEquals("k0-changed", this.configurationValueDAO.byPK(10L).get().value);
        assertEquals(
                Map.of("7:0", "k0-changed", "7:1", "k1"),
                tableValues(this.configurationValueDAO.getTableValues(1L, 2L, 6L).getOrThrow()));
    }

    @Test
    public void testSaveTableValuesInvalidColumn() {
        // attribute 1 is no column of the table, nothing is changed
        final Result<ConfigurationTableValues> result = this.configurationValueDAO.saveTableValues(
                new ConfigurationTableValues(1L, 2L, 3L, Arrays.asList(
                        new TableValue(5L, 0, "false"),
                        new TableValue(1L, 0, "invalid"))));
        assertTrue(result.hasError());
        assertEquals(TABLE_VALUE_IDS, tableValueIds(2L));
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testSaveTableValuesNotFollowup() {
        assertIllegalArgument(this.configurationValueDAO.saveTableValues(
                new ConfigurationTableValues(1L, 1L, 3L, List.of(new TableValue(4L, 0, "x")))));
        assertEquals("b-old", this.configurationValueDAO.byPK(17L).get().value);
    }

    @Test
    public void testSaveTableValuesWrongInstitution() {
        assertIllegalArgument(this.configurationValueDAO.saveTableValues(
                new ConfigurationTableValues(2L, 2L, 3L, List.of(new TableValue(4L, 0, "x")))));
        assertEquals(TABLE_VALUE_IDS, tableValueIds(2L));
    }

    // ---- default values ---------------------------------------------------------------------

    @Test
    public void testSetDefaultValues() {
        final Result<Set<EntityKey>> result = this.configurationValueDAO.setDefaultValues(1L, 2L, 1L);
        assertNoError(result);
        assertEquals(keys(1L), result.get());
        assertEquals("d1", this.configurationValueDAO.byPK(1L).get().value);
        // other configurations are not changed
        assertEquals("r1-old", this.configurationValueDAO.byPK(16L).get().value);
    }

    @Test
    public void testSetDefaultValuesOfTable() {
        final Result<Set<EntityKey>> result = this.configurationValueDAO.setDefaultValues(1L, 2L, 3L);
        assertNoError(result);
        // the table values are deleted and initialized again, there are no initial rows for this table
        assertEquals(keys(4L, 5L, 6L, 7L, 8L), result.get());
        assertTrue(tableValueIds(2L).isEmpty());
        // the table values of other configurations are not changed
        assertEquals("b-old", this.configurationValueDAO.byPK(17L).get().value);
    }

    @Test
    public void testSetDefaultValuesWithoutValue() {
        final Result<Set<EntityKey>> result = this.configurationValueDAO.setDefaultValues(1L, 2L, 9L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testSetDefaultValuesNotExisting() {
        assertNotFound(this.configurationValueDAO.setDefaultValues(1L, 2L, 9999L));
    }

    @Test
    public void testApplyIgnoreSEBService() {
        this.configurationValueDAO.applyIgnoreSEBService(1L, 2L);

        // the SEB service is ignored, so the SEB service settings get the default values
        assertEquals("2", this.configurationValueDAO.byPK(12L).get().value);
        assertEquals("false", this.configurationValueDAO.byPK(13L).get().value);
        assertEquals("false", this.configurationValueDAO.byPK(14L).get().value);
        assertEquals("false", this.configurationValueDAO.byPK(15L).get().value);
        assertEquals("true", this.configurationValueDAO.byPK(11L).get().value);
    }

    @Test
    public void testApplyIgnoreSEBServiceNotIgnored() {
        this.configurationValueDAO.applyIgnoreSEBService(2L, 3L);
        assertEquals("1", this.configurationValueDAO.byPK(20L).get().value);

        // no value for sebServiceIgnore, nothing happens
        this.configurationValueDAO.applyIgnoreSEBService(1L, 1L);
        assertEquals(ALL_IDS, allIds());
    }

    // ---- helpers ----------------------------------------------------------------------------

    private Set<Long> allMatching(final FilterMap filterMap) {
        final Result<Collection<ConfigurationValue>> result = this.configurationValueDAO.allMatching(filterMap);
        assertNoError(result);
        return ids(result.get());
    }

    private Set<Long> allIds() {
        return this.configurationValueRecordMapper.select(c -> c).stream()
                .map(ConfigurationValueRecord::getId)
                .collect(Collectors.toSet());
    }

    /** The ids of the values of table1 (columns 4 and 5) in the given configuration */
    private Set<Long> tableValueIds(final Long configId) {
        return this.configurationValueRecordMapper
                .select(c -> c.where(ConfigurationValueRecordDynamicSqlSupport.configurationId, isEqualTo(configId)))
                .stream()
                .filter(r -> r.getConfigurationAttributeId() == 4L || r.getConfigurationAttributeId() == 5L)
                .map(ConfigurationValueRecord::getId)
                .collect(Collectors.toSet());
    }

    /** The table values as map of "attributeId:listIndex" to value */
    private static Map<String, String> tableValues(final ConfigurationTableValues table) {
        final Map<String, String> result = new HashMap<>();
        table.values.forEach(v -> result.put(v.attributeId + ":" + v.listIndex, v.value));
        return result;
    }

    private static List<Long> valueIds(final List<ConfigurationValue> row) {
        return row.stream()
                .map(v -> Optional.ofNullable(v).map(value -> value.id).orElse(null))
                .collect(Collectors.toList());
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static Set<EntityKey> keys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.CONFIGURATION_VALUE))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<ConfigurationValue> values) {
        return values.stream().map(v -> v.id).collect(Collectors.toSet());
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
