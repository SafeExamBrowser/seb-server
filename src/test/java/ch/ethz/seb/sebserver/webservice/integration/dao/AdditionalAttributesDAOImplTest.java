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
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.AdditionalAttributeRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.AdditionalAttributesDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.NoResourceFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.AdditionalAttributesDAOImpl;

/** Integration tests for {@link AdditionalAttributesDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the additional attribute test data is applied
 * (additional-attribute-test-data.sql):
 * <pre>
 *  id | entity_type | entity_id | name  | value
 *   1 | EXAM        | 1         | attr1 | value1
 *   2 | EXAM        | 1         | attr2 | value2
 *   3 | EXAM        | 2         | attr1 | value3
 *   4 | LMS_SETUP   | 1         | attr1 | value4
 *   5 | EXAM        | 3         | attr3 | NULL
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:additional-attribute-test-data.sql" })
public class AdditionalAttributesDAOImplTest extends DAOIntegrationTests {

    private static final String TRUNCATED_LONG_VALUE = StringUtils.repeat('x', 3997) + "...";

    @Autowired
    private AdditionalAttributesDAO additionalAttributesDAO;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testGetAdditionalAttributes() {
        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.getAdditionalAttributes(EntityType.EXAM, 1L);
        assertNoError(result);

        final Map<String, String> attributes = toMap(result.get());
        assertEquals(2, attributes.size());
        assertEquals("value1", attributes.get("attr1"));
        assertEquals("value2", attributes.get("attr2"));
        for (final AdditionalAttributeRecord rec : result.get()) {
            assertEquals(EntityType.EXAM.name(), rec.getEntityType());
            assertEquals(Long.valueOf(1L), rec.getEntityId());
        }
    }

    @Test
    public void testGetAdditionalAttributesDistinguishesEntityType() {
        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.getAdditionalAttributes(EntityType.LMS_SETUP, 1L);
        assertNoError(result);
        assertEquals(ids(4L), ids(result.get()));
    }

    @Test
    public void testGetAdditionalAttributesNone() {
        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.getAdditionalAttributes(EntityType.EXAM, 9999L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testGetAdditionalAttributesByEntityKey() {
        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.getAdditionalAttributes(new EntityKey(2L, EntityType.EXAM));
        assertNoError(result);
        assertEquals(ids(3L), ids(result.get()));
    }

    @Test
    public void testGetAdditionalAttributesByEntityKeyWithInvalidModelId() {
        final Result<Collection<AdditionalAttributeRecord>> result = this.additionalAttributesDAO
                .getAdditionalAttributes(new EntityKey("not-a-number", EntityType.EXAM));
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof NumberFormatException);
    }

    @Test
    public void testGetAdditionalAttribute() {
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM, 1L, "attr2");
        assertNoError(result);

        final AdditionalAttributeRecord rec = result.get();
        assertEquals(Long.valueOf(2L), rec.getId());
        assertEquals(EntityType.EXAM.name(), rec.getEntityType());
        assertEquals(Long.valueOf(1L), rec.getEntityId());
        assertEquals("attr2", rec.getName());
        assertEquals("value2", rec.getValue());
    }

    @Test
    public void testGetAdditionalAttributeWithNullValue() {
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM, 3L, "attr3");
        assertNoError(result);
        assertEquals(Long.valueOf(5L), result.get().getId());
        assertNull(result.get().getValue());
    }

    @Test
    public void testGetAdditionalAttributeNotFound() {
        assertNotFound(this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM, 1L, "unknown"));
        assertNotFound(this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM, 9999L, "attr1"));
        assertNotFound(this.additionalAttributesDAO.getAdditionalAttribute(EntityType.LMS_SETUP, 1L, "attr2"));
    }

    @Test
    public void testGetAdditionalAttributeOfEntityType() {
        // all attributes with a given name of all entities of a given type
        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM, "attr1");
        assertNoError(result);
        assertEquals(ids(1L, 3L), ids(result.get()));

        assertEquals(
                ids(4L),
                ids(this.additionalAttributesDAO.getAdditionalAttribute(EntityType.LMS_SETUP, "attr1").get()));
    }

    @Test
    public void testGetAdditionalAttributeOfEntityTypeNone() {
        Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM, "unknown");
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.additionalAttributesDAO.getAdditionalAttribute(EntityType.LMS_SETUP, "attr2");
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    // ---- save functions ---------------------------------------------------------------------

    @Test
    public void testSaveAdditionalAttributeNew() {
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.saveAdditionalAttribute(EntityType.EXAM, 2L, "attr2", "newValue");
        assertNoError(result);

        final AdditionalAttributeRecord rec = result.get();
        assertNotNull(rec.getId());
        assertTrue(rec.getId() > 5L);
        assertEquals(EntityType.EXAM.name(), rec.getEntityType());
        assertEquals(Long.valueOf(2L), rec.getEntityId());
        assertEquals("attr2", rec.getName());
        assertEquals("newValue", rec.getValue());

        assertEquals("newValue", valueOf(EntityType.EXAM, 2L, "attr2"));
        assertEquals(2, attributesOf(EntityType.EXAM, 2L).size());
    }

    @Test
    public void testSaveAdditionalAttributeUpdatesExisting() {
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.saveAdditionalAttribute(EntityType.EXAM, 1L, "attr1", "updated");
        assertNoError(result);

        final AdditionalAttributeRecord rec = result.get();
        assertEquals(Long.valueOf(1L), rec.getId());
        assertEquals("updated", rec.getValue());

        // no new record, other records untouched
        final Map<String, String> attributes = toMap(attributesOf(EntityType.EXAM, 1L));
        assertEquals(2, attributes.size());
        assertEquals("updated", attributes.get("attr1"));
        assertEquals("value2", attributes.get("attr2"));
        assertEquals("value3", valueOf(EntityType.EXAM, 2L, "attr1"));
        assertEquals("value4", valueOf(EntityType.LMS_SETUP, 1L, "attr1"));
    }

    @Test
    public void testSaveAdditionalAttributeUpdatesNullValue() {
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.saveAdditionalAttribute(EntityType.EXAM, 3L, "attr3", "set");
        assertNoError(result);
        assertEquals(Long.valueOf(5L), result.get().getId());
        assertEquals("set", valueOf(EntityType.EXAM, 3L, "attr3"));
    }

    @Test
    public void testSaveAdditionalAttributeEmptyValue() {
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.saveAdditionalAttribute(EntityType.EXAM, 1L, "attr1", "");
        assertNoError(result);
        assertEquals("", result.get().getValue());
        assertEquals("", valueOf(EntityType.EXAM, 1L, "attr1"));
    }

    @Test
    public void testSaveAdditionalAttributeNullValue() {
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.saveAdditionalAttribute(EntityType.EXAM, 1L, "attr1", null);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof IllegalArgumentException);

        // existing value is untouched
        assertEquals("value1", valueOf(EntityType.EXAM, 1L, "attr1"));
    }

    @Test
    public void testSaveAdditionalAttributeMaxColumnLength() {
        final String value = StringUtils.repeat('x', 4000);
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.saveAdditionalAttribute(EntityType.EXAM, 1L, "long", value);
        assertNoError(result);
        assertEquals(value, result.get().getValue());
    }

    @Test
    public void testSaveAdditionalAttributeTruncatesLongValue() {
        final Result<AdditionalAttributeRecord> result = this.additionalAttributesDAO
                .saveAdditionalAttribute(EntityType.EXAM, 1L, "long", StringUtils.repeat('x', 5000));
        assertNoError(result);
        // value column is VARCHAR(4000): truncated to 3997 chars plus "..."
        assertEquals(TRUNCATED_LONG_VALUE, result.get().getValue());
        assertEquals(TRUNCATED_LONG_VALUE, valueOf(EntityType.EXAM, 1L, "long"));
    }

    @Test
    public void testSaveAdditionalAttributeUpdateTruncatesLongValue() {
        final Result<AdditionalAttributeRecord> result = this.additionalAttributesDAO
                .saveAdditionalAttribute(EntityType.EXAM, 1L, "attr1", StringUtils.repeat('x', 5000));
        assertNoError(result);
        assertEquals(Long.valueOf(1L), result.get().getId());
        assertEquals(TRUNCATED_LONG_VALUE, valueOf(EntityType.EXAM, 1L, "attr1"));
    }

    @Test
    public void testSaveAdditionalAttributes() {
        final Map<String, String> attributes = new LinkedHashMap<>();
        attributes.put("attr1", "updated");
        attributes.put("attr3", "value5");

        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.saveAdditionalAttributes(EntityType.EXAM, 1L, attributes);
        assertNoError(result);
        assertEquals(attributes, toMap(result.get()));

        final Map<String, String> stored = toMap(attributesOf(EntityType.EXAM, 1L));
        assertEquals(3, stored.size());
        assertEquals("updated", stored.get("attr1"));
        assertEquals("value2", stored.get("attr2"));
        assertEquals("value5", stored.get("attr3"));
    }

    @Test
    public void testSaveAdditionalAttributesSkipsNullValues() {
        final Map<String, String> attributes = new HashMap<>();
        attributes.put("attr1", null);
        attributes.put("attr3", "value5");

        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.saveAdditionalAttributes(EntityType.EXAM, 1L, attributes);
        assertNoError(result);
        // failing attribute is skipped, the others are saved
        assertEquals(1, result.get().size());

        final Map<String, String> stored = toMap(attributesOf(EntityType.EXAM, 1L));
        assertEquals(3, stored.size());
        assertEquals("value1", stored.get("attr1"));
        assertEquals("value5", stored.get("attr3"));
    }

    @Test
    public void testSaveAdditionalAttributesDeleteNullValues() {
        final Map<String, String> attributes = new HashMap<>();
        attributes.put("attr1", null);
        attributes.put("attr2", "updated");

        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.saveAdditionalAttributes(EntityType.EXAM, 1L, attributes, true);
        assertNoError(result);
        assertEquals(1, result.get().size());

        final Map<String, String> stored = toMap(attributesOf(EntityType.EXAM, 1L));
        assertEquals(1, stored.size());
        assertEquals("updated", stored.get("attr2"));
        // same attribute name of other entities is untouched
        assertEquals("value3", valueOf(EntityType.EXAM, 2L, "attr1"));
        assertEquals("value4", valueOf(EntityType.LMS_SETUP, 1L, "attr1"));
    }

    @Test
    public void testSaveAdditionalAttributesEmpty() {
        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.saveAdditionalAttributes(EntityType.EXAM, 1L, new HashMap<>());
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(2, attributesOf(EntityType.EXAM, 1L).size());
    }

    // ---- init function ----------------------------------------------------------------------

    @Test
    public void testInitAdditionalAttributeNew() {
        assertTrue(this.additionalAttributesDAO.initAdditionalAttribute(EntityType.EXAM, 2L, "attr2", "init"));
        assertEquals("init", valueOf(EntityType.EXAM, 2L, "attr2"));
    }

    @Test
    public void testInitAdditionalAttributeNullValue() {
        // unlike save, init allows null values
        assertTrue(this.additionalAttributesDAO.initAdditionalAttribute(EntityType.EXAM, 2L, "attr2", null));
        assertNull(valueOf(EntityType.EXAM, 2L, "attr2"));
    }

    @Test
    public void testInitAdditionalAttributeTruncatesLongValue() {
        assertTrue(this.additionalAttributesDAO
                .initAdditionalAttribute(EntityType.EXAM, 2L, "long", StringUtils.repeat('x', 5000)));
        assertEquals(TRUNCATED_LONG_VALUE, valueOf(EntityType.EXAM, 2L, "long"));
    }

    @Test
    public void testInitAdditionalAttributeExisting() {
        assertFalse(this.additionalAttributesDAO.initAdditionalAttribute(EntityType.EXAM, 1L, "attr1", "init"));
        // existing value is not overwritten and no duplicate is created
        assertEquals("value1", valueOf(EntityType.EXAM, 1L, "attr1"));
        assertEquals(2, attributesOf(EntityType.EXAM, 1L).size());
    }

    @Test
    public void testInitAdditionalAttributeExistingWithNullValue() {
        assertFalse(this.additionalAttributesDAO.initAdditionalAttribute(EntityType.EXAM, 3L, "attr3", "init"));
        assertNull(valueOf(EntityType.EXAM, 3L, "attr3"));
    }

    // ---- delete functions -------------------------------------------------------------------

    @Test
    public void testDeleteById() {
        this.additionalAttributesDAO.delete(2L);

        assertEquals(ids(1L), ids(attributesOf(EntityType.EXAM, 1L)));
        assertNotFound(this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM, 1L, "attr2"));
    }

    @Test
    public void testDeleteByIdUnknown() {
        this.additionalAttributesDAO.delete(9999L);
        assertEquals(2, attributesOf(EntityType.EXAM, 1L).size());
    }

    @Test
    public void testDeleteByName() {
        this.additionalAttributesDAO.delete(EntityType.EXAM, 1L, "attr1");

        assertNotFound(this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM, 1L, "attr1"));
        assertEquals("value2", valueOf(EntityType.EXAM, 1L, "attr2"));
        // same attribute name of other entities is untouched
        assertEquals("value3", valueOf(EntityType.EXAM, 2L, "attr1"));
        assertEquals("value4", valueOf(EntityType.LMS_SETUP, 1L, "attr1"));
    }

    @Test
    public void testDeleteByNameUnknown() {
        this.additionalAttributesDAO.delete(EntityType.EXAM, 1L, "unknown");
        this.additionalAttributesDAO.delete(EntityType.LMS_SETUP, 1L, "attr2");
        assertEquals(2, attributesOf(EntityType.EXAM, 1L).size());
        assertEquals(1, attributesOf(EntityType.LMS_SETUP, 1L).size());
    }

    @Test
    public void testDeleteAll() {
        this.additionalAttributesDAO.deleteAll(EntityType.EXAM, 1L);

        assertTrue(attributesOf(EntityType.EXAM, 1L).isEmpty());
        // other entities are untouched
        assertEquals("value3", valueOf(EntityType.EXAM, 2L, "attr1"));
        assertEquals("value4", valueOf(EntityType.LMS_SETUP, 1L, "attr1"));
    }

    @Test
    public void testDeleteAllDistinguishesEntityType() {
        this.additionalAttributesDAO.deleteAll(EntityType.LMS_SETUP, 1L);

        assertTrue(attributesOf(EntityType.LMS_SETUP, 1L).isEmpty());
        assertEquals(2, attributesOf(EntityType.EXAM, 1L).size());
    }

    // ---- helper -----------------------------------------------------------------------------

    private Collection<AdditionalAttributeRecord> attributesOf(final EntityType type, final Long entityId) {
        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.getAdditionalAttributes(type, entityId);
        assertNoError(result);
        return result.get();
    }

    private String valueOf(final EntityType type, final Long entityId, final String name) {
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.getAdditionalAttribute(type, entityId, name);
        assertNoError(result);
        return result.get().getValue();
    }

    private static Map<String, String> toMap(final Collection<AdditionalAttributeRecord> records) {
        // HashMap based collector since values may be null
        final Map<String, String> map = new HashMap<>();
        records.forEach(rec -> map.put(rec.getName(), rec.getValue()));
        return map;
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<AdditionalAttributeRecord> records) {
        return records.stream().map(AdditionalAttributeRecord::getId).collect(Collectors.toSet());
    }

    private static void assertNotFound(final Result<?> result) {
        assertTrue("Expected an error result", result.hasError());
        assertTrue(
                "Expected NoResourceFoundException but was: " + result.getError(),
                result.getError() instanceof NoResourceFoundException);
    }

    private static void assertNoError(final Result<?> result) {
        if (result.hasError()) {
            throw new AssertionError("Unexpected error result: " + result.getError(), result.getError());
        }
    }
}
