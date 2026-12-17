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
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.APIMessage.FieldValidationException;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.Entity;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.institution.Institution;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.InstitutionDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.InstitutionDAOImpl;

/** Integration tests for {@link InstitutionDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql):
 * <pre>
 *  id | name         | url_suffix | logo_image | theme_name | active
 *   1 | Institution1 | inst1      | NULL       | NULL       | 1
 *   2 | Institution2 | inst2      | AAA        | NULL       | 1
 *   3 | Institution3 | inst3      | NULL       | NULL       | 0
 * </pre> */
@Sql(scripts = { "classpath:schema-test.sql", "classpath:data-test.sql" })
public class InstitutionDAOImplTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L);

    @Autowired
    private InstitutionDAO institutionDAO;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.INSTITUTION, this.institutionDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<Institution> result = this.institutionDAO.byPK(2L);
        assertNoError(result);

        final Institution institution = result.get();
        assertEquals(Long.valueOf(2L), institution.id);
        assertEquals("Institution2", institution.name);
        assertEquals("AAA", institution.logoImage);
        assertNull(institution.themeName);
        assertEquals(Boolean.TRUE, institution.active);
        assertTrue(institution.isActive());
    }

    @Test
    public void testByPKInactive() {
        final Institution institution = this.institutionDAO.byPK(3L).get();
        assertEquals("Institution3", institution.name);
        assertNull(institution.logoImage);
        assertEquals(Boolean.FALSE, institution.active);
        assertFalse(institution.isActive());
    }

    @Test
    public void testByPKNotFound() {
        assertNotFound(this.institutionDAO.byPK(9999L));
    }

    @Test
    public void testByModelId() {
        assertEquals("Institution1", this.institutionDAO.byModelId("1").get().name);
        assertNotFound(this.institutionDAO.byModelId("9999"));
        assertTrue(this.institutionDAO.byModelId("not-a-number").hasError());
    }

    @Test
    public void testIsActive() {
        assertTrue(this.institutionDAO.isActive("1"));
        assertTrue(this.institutionDAO.isActive("2"));
        assertFalse(this.institutionDAO.isActive("3"));
        assertFalse(this.institutionDAO.isActive("9999"));
        assertFalse(this.institutionDAO.isActive(null));
        assertFalse(this.institutionDAO.isActive(" "));
    }

    @Test
    public void testAllWithoutActiveFlag() {
        // without active flag active and inactive institutions are returned, filtered by institutionId if given
        assertEquals(ALL_IDS, ids(all(null, null)));
        assertEquals(ids(1L), ids(all(1L, null)));
        assertEquals(ids(3L), ids(all(3L, null)));
        assertTrue(all(9999L, null).isEmpty());
    }

    @Test
    public void testAllActive() {
        assertEquals(ids(1L, 2L), ids(all(null, true)));
        assertEquals(ids(3L), ids(all(null, false)));
    }

    @Test
    public void testAllByInstitutionAndActive() {
        assertEquals(ids(1L), ids(all(1L, true)));
        assertTrue(all(1L, false).isEmpty());
        assertEquals(ids(3L), ids(all(3L, false)));
        assertTrue(all(9999L, true).isEmpty());
    }

    @Test
    public void testAllOf() {
        final Result<Collection<Institution>> result = this.institutionDAO.allOf(ids(1L, 3L, 9999L));
        assertNoError(result);
        assertEquals(ids(1L, 3L), ids(result.get()));
    }

    @Test
    public void testAllOfEmptyOrNull() {
        Result<Collection<Institution>> result = this.institutionDAO.allOf(Collections.<Long> emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.institutionDAO.allOf(null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testAllMatchingWithoutFilter() {
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap())));
    }

    @Test
    public void testAllMatchingActive() {
        final FilterMap active = new FilterMap.Builder().put(Entity.FILTER_ATTR_ACTIVE, "true").create();
        assertEquals(ids(1L, 2L), ids(allMatching(active)));

        final FilterMap inactive = new FilterMap.Builder().put(Entity.FILTER_ATTR_ACTIVE, "false").create();
        assertEquals(ids(3L), ids(allMatching(inactive)));
    }

    @Test
    public void testAllMatchingName() {
        // name filter is a SQL wildcard (%name%)
        FilterMap filterMap = new FilterMap.Builder().put(Entity.FILTER_ATTR_NAME, "Institution").create();
        assertEquals(ALL_IDS, ids(allMatching(filterMap)));

        filterMap = new FilterMap.Builder().put(Entity.FILTER_ATTR_NAME, "tion2").create();
        assertEquals(ids(2L), ids(allMatching(filterMap)));

        filterMap = new FilterMap.Builder().put(Entity.FILTER_ATTR_NAME, "unknown").create();
        assertTrue(allMatching(filterMap).isEmpty());
    }

    @Test
    public void testAllMatchingUrlSuffix() {
        FilterMap filterMap = new FilterMap.Builder().put(Entity.FILTER_ATTR_URL_SUFFIX, "inst3").create();
        assertEquals(ids(3L), ids(allMatching(filterMap)));

        filterMap = new FilterMap.Builder().put(Entity.FILTER_ATTR_URL_SUFFIX, "inst").create();
        assertEquals(ALL_IDS, ids(allMatching(filterMap)));
    }

    @Test
    public void testAllMatchingCombinedFilter() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(Entity.FILTER_ATTR_ACTIVE, "true")
                .put(Entity.FILTER_ATTR_NAME, "Institution")
                .put(Entity.FILTER_ATTR_URL_SUFFIX, "inst1")
                .create();
        assertEquals(ids(1L), ids(allMatching(filterMap)));
    }

    @Test
    public void testAllMatchingWithPredicate() {
        final Result<Collection<Institution>> result = this.institutionDAO.allMatching(
                new FilterMap(),
                inst -> inst.logoImage != null);
        assertNoError(result);
        assertEquals(ids(2L), ids(result.get()));
    }

    @Test
    public void testGetDependencies() {
        // Institution is the top most entity and has no dependencies
        assertTrue(this.institutionDAO.getDependencies(null).isEmpty());
    }

    // ---- create / save ----------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final Result<Institution> result = this.institutionDAO.createNew(
                new Institution(null, "New Institution", "logo", "theme", true));
        assertNoError(result);

        final Institution created = result.get();
        assertNotNull(created.id);
        assertFalse(ALL_IDS.contains(created.id));
        assertEquals("New Institution", created.name);
        assertEquals("logo", created.logoImage);
        assertEquals("theme", created.themeName);
        // a new institution is always created inactive
        assertEquals(Boolean.FALSE, created.active);

        final Institution loaded = this.institutionDAO.byPK(created.id).get();
        assertEquals("New Institution", loaded.name);
        assertEquals("logo", loaded.logoImage);
        assertEquals("theme", loaded.themeName);
        assertEquals(Boolean.FALSE, loaded.active);
        assertFalse(this.institutionDAO.isActive(String.valueOf(created.id)));
    }

    @Test
    public void testCreateNewWithExistingName() {
        final Result<Institution> result = this.institutionDAO.createNew(
                new Institution(null, "Institution1", null, null, null));
        assertNameNotUnique(result);
        assertEquals(ALL_IDS, ids(all(null, null)));
    }

    @Test
    public void testSave() {
        final Result<Institution> result = this.institutionDAO.save(
                new Institution(1L, "Institution1 Renamed", "newLogo", "newTheme", null));
        assertNoError(result);

        final Institution saved = result.get();
        assertEquals(Long.valueOf(1L), saved.id);
        assertEquals("Institution1 Renamed", saved.name);
        assertEquals("newLogo", saved.logoImage);
        assertEquals("newTheme", saved.themeName);
        // active flag is not changed by save
        assertEquals(Boolean.TRUE, saved.active);

        final Institution loaded = this.institutionDAO.byPK(1L).get();
        assertEquals("Institution1 Renamed", loaded.name);
        assertEquals("newLogo", loaded.logoImage);
        assertEquals("newTheme", loaded.themeName);
    }

    @Test
    public void testSaveDoesNotChangeActiveFlag() {
        final Institution saved = this.institutionDAO.save(
                new Institution(3L, "Institution3", null, null, true)).get();
        assertEquals(Boolean.FALSE, saved.active);
        assertFalse(this.institutionDAO.isActive("3"));
    }

    @Test
    public void testSaveKeepsUnsetValues() {
        // save is selective: null values do not overwrite existing values
        final Institution saved = this.institutionDAO.save(
                new Institution(2L, "Institution2", null, "theme", null)).get();
        assertEquals("AAA", saved.logoImage);
        assertEquals("theme", saved.themeName);
    }

    @Test
    public void testSaveWithSameName() {
        // the own name is not considered as duplicate
        final Result<Institution> result = this.institutionDAO.save(
                new Institution(2L, "Institution2", null, "theme", null));
        assertNoError(result);
        assertEquals("Institution2", result.get().name);
    }

    @Test
    public void testSaveWithNameOfOtherInstitution() {
        final Result<Institution> result = this.institutionDAO.save(
                new Institution(2L, "Institution1", null, null, null));
        assertNameNotUnique(result);
        assertEquals("Institution2", this.institutionDAO.byPK(2L).get().name);
    }

    @Test
    public void testSaveNotExisting() {
        assertNotFound(this.institutionDAO.save(new Institution(9999L, "Unknown", null, null, null)));
    }

    // ---- activation -------------------------------------------------------------------------

    @Test
    public void testSetActive() {
        final Result<Collection<EntityKey>> result = this.institutionDAO.setActive(keys(3L), true);
        assertNoError(result);
        assertEquals(new HashSet<>(keys(3L)), new HashSet<>(result.get()));

        assertTrue(this.institutionDAO.isActive("3"));
        assertEquals(Boolean.TRUE, this.institutionDAO.byPK(3L).get().active);
        assertEquals(ALL_IDS, ids(all(null, true)));
    }

    @Test
    public void testSetInactive() {
        final Result<Collection<EntityKey>> result = this.institutionDAO.setActive(keys(1L, 2L), false);
        assertNoError(result);
        assertEquals(new HashSet<>(keys(1L, 2L)), new HashSet<>(result.get()));

        assertFalse(this.institutionDAO.isActive("1"));
        assertFalse(this.institutionDAO.isActive("2"));
        assertTrue(all(null, true).isEmpty());
    }

    @Test
    public void testSetActiveWithEntity() {
        final Institution institution = this.institutionDAO.byPK(3L).get();
        final Result<Institution> result = this.institutionDAO.setActive(institution, true);
        assertNoError(result);
        assertEquals(Boolean.TRUE, result.get().active);
        assertTrue(this.institutionDAO.isActive("3"));
    }

    @Test
    public void testSetActiveEmptyOrOtherType() {
        Result<Collection<EntityKey>> result = this.institutionDAO.setActive(Collections.emptySet(), true);
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        // keys of other entity types are ignored
        result = this.institutionDAO.setActive(
                Collections.singleton(new EntityKey(3L, EntityType.USER)),
                true);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertFalse(this.institutionDAO.isActive("3"));
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Institution created = this.institutionDAO.createNew(
                new Institution(null, "To Delete", null, null, null)).get();

        final Result<Collection<EntityKey>> result = this.institutionDAO.delete(keys(created.id));
        assertNoError(result);
        assertEquals(keys(created.id), new HashSet<>(result.get()));

        assertNotFound(this.institutionDAO.byPK(created.id));
        assertEquals(ALL_IDS, ids(all(null, null)));
    }

    @Test
    public void testDeleteEmptyOrOtherType() {
        Result<Collection<EntityKey>> result = this.institutionDAO.delete(Collections.emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        // keys of other entity types are ignored
        result = this.institutionDAO.delete(Collections.singleton(new EntityKey(3L, EntityType.USER)));
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(ALL_IDS, ids(all(null, null)));
    }

    // ---- helper -----------------------------------------------------------------------------

    private Collection<Institution> all(final Long institutionId, final Boolean active) {
        final Result<Collection<Institution>> result = this.institutionDAO.all(institutionId, active);
        assertNoError(result);
        return result.get();
    }

    private Collection<Institution> allMatching(final FilterMap filterMap) {
        final Result<Collection<Institution>> result = this.institutionDAO.allMatching(filterMap);
        assertNoError(result);
        return result.get();
    }

    private static Set<EntityKey> keys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.INSTITUTION))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<Institution> institutions) {
        return institutions.stream().map(i -> i.id).collect(Collectors.toSet());
    }

    private static void assertNameNotUnique(final Result<?> result) {
        assertTrue("Expected an error result", result.hasError());
        assertTrue(
                "Expected FieldValidationException but was: " + result.getError(),
                result.getError() instanceof FieldValidationException);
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
