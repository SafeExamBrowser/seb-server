/*
 * Copyright (c) 2026 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.integration.dao;

import static org.junit.Assert.*;

import java.util.ArrayList;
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
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.Entity;
import ch.ethz.seb.sebserver.gbl.model.EntityDependency;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.exam.Indicator;
import ch.ethz.seb.sebserver.gbl.model.exam.Indicator.IndicatorType;
import ch.ethz.seb.sebserver.gbl.model.exam.Indicator.Threshold;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.IndicatorRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ThresholdRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.IndicatorRecord;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ThresholdRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.impl.BulkAction;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.IndicatorDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.IndicatorDAOImpl;

/** Integration tests for {@link IndicatorDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * indicator-test-data.sql for the rest):
 * <pre>
 *  exam | inst | lms | owner
 *   1   | 1    | 1   | user1
 *   2   | 1    |     | user2
 *   3   | 2    | 2   | user4
 *   4   | 1    | 1   | user1   (no indicators)
 *
 *  indicator | exam | type           | name     | thresholds
 *   1        | 1    | ERROR_COUNT    | Errors   | 1.0/00ff00, 5.5/ff0000/icon5  (color ff0000, icon errorIcon, tags tag1)
 *   2        | 1    | LAST_PING      | Ping     | 1000.0/ffff00
 *   3        | 2    | WARN_COUNT     | Warnings |
 *   4        | 3    | ERROR_COUNT    | Errors   | 2.0/ff0000
 *   5        | 3    | BATTERY_STATUS | Battery  |
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:indicator-test-data.sql" })
public class IndicatorDAOImplTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L, 4L, 5L);

    @Autowired
    private IndicatorDAO indicatorDAO;
    @Autowired
    private IndicatorRecordMapper indicatorRecordMapper;
    @Autowired
    private ThresholdRecordMapper thresholdRecordMapper;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.INDICATOR, this.indicatorDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<Indicator> result = this.indicatorDAO.byPK(1L);
        assertNoError(result);

        final Indicator indicator = result.get();
        assertEquals(Long.valueOf(1L), indicator.id);
        assertEquals(Long.valueOf(1L), indicator.examId);
        assertEquals("Errors", indicator.name);
        assertEquals(IndicatorType.ERROR_COUNT, indicator.type);
        assertEquals("ff0000", indicator.defaultColor);
        assertEquals("errorIcon", indicator.defaultIcon);
        assertEquals("tag1", indicator.tags);
        assertEquals(
                List.of("1.0|00ff00|null", "5.5|ff0000|icon5"),
                thresholds(indicator));
    }

    @Test
    public void testByPKWithoutThresholds() {
        final Indicator indicator = this.indicatorDAO.byPK(3L).getOrThrow();
        assertEquals(IndicatorType.WARN_COUNT, indicator.type);
        assertNull(indicator.defaultColor);
        assertNull(indicator.defaultIcon);
        assertNull(indicator.tags);
        assertNotNull(indicator.thresholds);
        assertTrue(indicator.thresholds.isEmpty());
    }

    @Test
    public void testByPKNotExisting() {
        assertNotFound(this.indicatorDAO.byPK(9999L));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<Indicator>> result = this.indicatorDAO.allOf(ids(1L, 4L, 9999L));
        assertNoError(result);
        assertEquals(ids(1L, 4L), ids(result.get()));
        assertTrue(this.indicatorDAO.allOf(Collections.emptySet()).getOrThrow().isEmpty());
        assertTrue(this.indicatorDAO.allOf(null).getOrThrow().isEmpty());
    }

    @Test
    public void testAllMatchingNoFilter() {
        assertEquals(ALL_IDS, allMatching(new FilterMap()));
    }

    @Test
    public void testAllMatchingInstitution() {
        assertEquals(ids(1L, 2L, 3L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "1")));
        assertEquals(ids(4L, 5L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "2")));
        assertTrue(allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "3")).isEmpty());
    }

    @Test
    public void testAllMatchingExam() {
        assertEquals(ids(1L, 2L), allMatching(filter(Indicator.FILTER_ATTR_EXAM_ID, "1")));
        assertEquals(ids(4L, 5L), allMatching(filter(Indicator.FILTER_ATTR_EXAM_ID, "3")));
        assertTrue(allMatching(filter(Indicator.FILTER_ATTR_EXAM_ID, "4")).isEmpty());
    }

    @Test
    public void testAllMatchingName() {
        assertEquals(ids(1L, 4L), allMatching(filter(Entity.FILTER_ATTR_NAME, "Errors")));
        // name filter is a wildcard filter
        assertEquals(ids(1L, 3L, 4L, 5L), allMatching(filter(Entity.FILTER_ATTR_NAME, "r")));
        assertTrue(allMatching(filter(Entity.FILTER_ATTR_NAME, "Unknown")).isEmpty());
    }

    @Test
    public void testAllMatchingCombined() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(Entity.FILTER_ATTR_INSTITUTION, "1")
                .put(Entity.FILTER_ATTR_NAME, "Errors")
                .create();
        assertEquals(ids(1L), allMatching(filterMap));
    }

    @Test
    public void testAllMatchingPredicate() {
        final Result<Collection<Indicator>> result = this.indicatorDAO.allMatching(
                new FilterMap(),
                i -> i.type == IndicatorType.ERROR_COUNT);
        assertNoError(result);
        assertEquals(ids(1L, 4L), ids(result.get()));
    }

    @Test
    public void testAllForExam() {
        assertEquals(ids(1L, 2L), ids(this.indicatorDAO.allForExam(1L).getOrThrow()));
        assertEquals(ids(3L), ids(this.indicatorDAO.allForExam(2L).getOrThrow()));
        assertTrue(this.indicatorDAO.allForExam(4L).getOrThrow().isEmpty());
        assertTrue(this.indicatorDAO.allForExam(9999L).getOrThrow().isEmpty());
    }

    // ---- createNew --------------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final Result<Indicator> result = this.indicatorDAO.createNew(new Indicator(
                null, 4L, "New Indicator", IndicatorType.WARN_COUNT, "0000ff", "newIcon", "newTag",
                List.of(new Threshold(1.0, "00ff00", null), new Threshold(3.25, "ff0000", "warnIcon"))));
        assertNoError(result);

        final Indicator created = result.get();
        assertNotNull(created.id);
        assertFalse(ALL_IDS.contains(created.id));
        assertEquals(Long.valueOf(4L), created.examId);
        assertEquals("New Indicator", created.name);
        assertEquals(IndicatorType.WARN_COUNT, created.type);
        assertEquals("0000ff", created.defaultColor);
        assertEquals("newIcon", created.defaultIcon);
        assertEquals("newTag", created.tags);
        assertEquals(List.of("1.0|00ff00|null", "3.25|ff0000|warnIcon"), thresholds(created));

        // stored
        final Indicator stored = this.indicatorDAO.byPK(created.id).getOrThrow();
        assertEquals("New Indicator", stored.name);
        assertEquals(List.of("1.0|00ff00|null", "3.25|ff0000|warnIcon"), thresholds(stored));
        assertEquals(ids(created.id), ids(this.indicatorDAO.allForExam(4L).getOrThrow()));
    }

    @Test
    public void testCreateNewSkipsIncompleteThresholds() {
        final Indicator created = this.indicatorDAO.createNew(new Indicator(
                null, 4L, "New Indicator", IndicatorType.ERROR_COUNT, null, null, null,
                List.of(
                        new Threshold(2.0, null, null),
                        new Threshold(4.0, "ff0000", null))))
                .getOrThrow();

        assertEquals(List.of("4.0|ff0000|null"), thresholds(created));
        assertEquals(1, thresholdRecords(created.id).size());
    }

    @Test
    public void testCreateNewWithoutThresholds() {
        final Indicator created = this.indicatorDAO.createNew(new Indicator(
                null, 4L, "New Indicator", IndicatorType.LAST_PING, null, null, null, null))
                .getOrThrow();

        assertTrue(created.thresholds.isEmpty());
        assertTrue(thresholdRecords(created.id).isEmpty());
    }

    @Test
    public void testCreateNewNotExistingExam() {
        final Result<Indicator> result = this.indicatorDAO.createNew(new Indicator(
                null, 9999L, "New Indicator", IndicatorType.ERROR_COUNT, null, null, null,
                List.of(new Threshold(1.0, "ff0000", null))));
        assertTrue(result.hasError());
        assertEquals(ALL_IDS, allIds());
        assertEquals(4, this.thresholdRecordMapper.select(c -> c).size());
    }

    @Test
    public void testCreateNewWithoutType() {
        final Result<Indicator> result = this.indicatorDAO.createNew(new Indicator(
                null, 4L, "New Indicator", null, null, null, null, null));
        assertTrue(result.hasError());
        assertEquals(ALL_IDS, allIds());
    }

    // ---- save -------------------------------------------------------------------------------

    @Test
    public void testSave() {
        final Result<Indicator> result = this.indicatorDAO.save(new Indicator(
                1L, 1L, "Errors Changed", IndicatorType.WARN_COUNT, "00ffff", "otherIcon", "tag2",
                List.of(new Threshold(10.0, "000000", "icon10"))));
        assertNoError(result);

        final Indicator saved = result.get();
        assertEquals(Long.valueOf(1L), saved.id);
        assertEquals(Long.valueOf(1L), saved.examId);
        assertEquals("Errors Changed", saved.name);
        assertEquals(IndicatorType.WARN_COUNT, saved.type);
        assertEquals("00ffff", saved.defaultColor);
        assertEquals("otherIcon", saved.defaultIcon);
        assertEquals("tag2", saved.tags);
        // thresholds are replaced
        assertEquals(List.of("10.0|000000|icon10"), thresholds(saved));
        assertEquals(1, thresholdRecords(1L).size());

        final Indicator stored = this.indicatorDAO.byPK(1L).getOrThrow();
        assertEquals("Errors Changed", stored.name);
        assertEquals(List.of("10.0|000000|icon10"), thresholds(stored));

        // other indicators are untouched
        assertEquals(List.of("1000.0|ffff00|null"), thresholds(this.indicatorDAO.byPK(2L).getOrThrow()));
    }

    @Test
    public void testSaveRemovesThresholds() {
        final Indicator saved = this.indicatorDAO.save(new Indicator(
                1L, 1L, "Errors", IndicatorType.ERROR_COUNT, null, null, null, Collections.emptyList()))
                .getOrThrow();

        assertTrue(saved.thresholds.isEmpty());
        assertTrue(thresholdRecords(1L).isEmpty());
    }

    @Test
    public void testSaveCannotChangeExam() {
        final Indicator saved = this.indicatorDAO.save(new Indicator(
                1L, 2L, "Errors", IndicatorType.ERROR_COUNT, null, null, null, null))
                .getOrThrow();

        assertEquals(Long.valueOf(1L), saved.examId);
        assertEquals(ids(1L, 2L), ids(this.indicatorDAO.allForExam(1L).getOrThrow()));
    }

    @Test
    public void testSaveKeepsValuesNotGiven() {
        final Indicator saved = this.indicatorDAO.save(new Indicator(
                1L, null, null, IndicatorType.ERROR_COUNT, null, null, null, null))
                .getOrThrow();

        // the update is selective, null values are not stored
        assertEquals("Errors", saved.name);
        assertEquals("ff0000", saved.defaultColor);
        assertEquals("errorIcon", saved.defaultIcon);
        assertEquals("tag1", saved.tags);
    }

    @Test
    public void testSaveKeepsTypeNotGiven() {
        final Result<Indicator> result = this.indicatorDAO.save(new Indicator(
                1L, null, "Errors Changed", null, null, null, null, null));
        assertNoError(result);

        assertEquals("Errors Changed", result.get().name);
        assertEquals(IndicatorType.ERROR_COUNT, result.get().type);
    }

    @Test
    public void testSaveSkipsIncompleteThresholds() {
        final Result<Indicator> result = this.indicatorDAO.save(new Indicator(
                1L, 1L, "Errors", IndicatorType.ERROR_COUNT, null, null, null,
                List.of(
                        new Threshold(2.0, null, null),
                        new Threshold(4.0, "ff0000", null))));
        assertNoError(result);

        // same as createNew: thresholds without color are not stored
        assertEquals(List.of("4.0|ff0000|null"), thresholds(result.get()));
        assertEquals(1, thresholdRecords(1L).size());
    }

    @Test
    public void testSaveIdNull() {
        final Result<Indicator> result = this.indicatorDAO.save(new Indicator(
                null, 1L, "Errors", IndicatorType.ERROR_COUNT, null, null, null, null));
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof IllegalArgumentException);
    }

    @Test
    public void testSaveNotExisting() {
        assertNotFound(this.indicatorDAO.save(new Indicator(
                9999L, 1L, "Errors", IndicatorType.ERROR_COUNT, null, null, null, null)));
    }

    @Test
    public void testSaveNotExistingWithThresholds() {
        assertNotFound(this.indicatorDAO.save(new Indicator(
                9999L, 1L, "Errors", IndicatorType.ERROR_COUNT, null, null, null,
                List.of(new Threshold(1.0, "ff0000", null)))));
        assertTrue(thresholdRecords(9999L).isEmpty());
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Result<Collection<EntityKey>> result = this.indicatorDAO.delete(keys(1L, 3L));
        assertNoError(result);
        assertEquals(keys(1L, 3L), new HashSet<>(result.get()));

        assertEquals(ids(2L, 4L, 5L), allIds());
        // thresholds of the deleted indicators are deleted too
        assertTrue(thresholdRecords(1L).isEmpty());
        assertEquals(1, thresholdRecords(2L).size());
        assertEquals(1, thresholdRecords(4L).size());
    }

    @Test
    public void testDeleteEmpty() {
        assertTrue(this.indicatorDAO.delete(Collections.emptySet()).getOrThrow().isEmpty());
        assertTrue(this.indicatorDAO.delete(null).getOrThrow().isEmpty());
        assertEquals(ALL_IDS, allIds());
    }

    @Test
    public void testDeleteAllForExam() {
        final Result<Collection<EntityKey>> result = this.indicatorDAO.deleteAllForExam(1L);
        assertNoError(result);
        assertEquals(keys(1L, 2L), new HashSet<>(result.get()));

        assertEquals(ids(3L, 4L, 5L), allIds());
        assertTrue(thresholdRecords(1L).isEmpty());
        assertTrue(thresholdRecords(2L).isEmpty());
        assertEquals(1, thresholdRecords(4L).size());
    }

    @Test
    public void testDeleteAllForExamWithoutIndicators() {
        assertTrue(this.indicatorDAO.deleteAllForExam(4L).getOrThrow().isEmpty());
        assertTrue(this.indicatorDAO.deleteAllForExam(9999L).getOrThrow().isEmpty());
        assertEquals(ALL_IDS, allIds());
    }

    // ---- dependencies -----------------------------------------------------------------------

    @Test
    public void testGetDependencies() {
        assertEquals(ids(1L, 2L, 3L), dependencyIds(BulkActionType.HARD_DELETE, EntityType.INSTITUTION, "1", true));
        assertEquals(ids(4L, 5L), dependencyIds(BulkActionType.HARD_DELETE, EntityType.INSTITUTION, "2", true));
        assertEquals(ids(1L, 2L), dependencyIds(BulkActionType.HARD_DELETE, EntityType.LMS_SETUP, "1", true));
        assertEquals(ids(4L, 5L), dependencyIds(BulkActionType.HARD_DELETE, EntityType.LMS_SETUP, "2", true));
        assertEquals(ids(1L, 2L), dependencyIds(BulkActionType.HARD_DELETE, EntityType.USER, "user1", true));
        assertEquals(ids(3L), dependencyIds(BulkActionType.HARD_DELETE, EntityType.USER, "user2", true));
        assertEquals(ids(4L, 5L), dependencyIds(BulkActionType.HARD_DELETE, EntityType.EXAM, "3", true));
        assertTrue(dependencyIds(BulkActionType.HARD_DELETE, EntityType.EXAM, "4", true).isEmpty());
    }

    @Test
    public void testGetDependenciesNotIncludedOrNotDelete() {
        assertTrue(dependencyIds(BulkActionType.HARD_DELETE, EntityType.INSTITUTION, "1", false).isEmpty());
        assertTrue(dependencyIds(BulkActionType.ACTIVATE, EntityType.INSTITUTION, "1", true).isEmpty());
        assertTrue(dependencyIds(BulkActionType.DEACTIVATE, EntityType.INSTITUTION, "1", true).isEmpty());
        // other source types have no indicator dependencies
        assertTrue(dependencyIds(BulkActionType.HARD_DELETE, EntityType.CONFIGURATION_NODE, "1", true).isEmpty());
    }

    @Test
    public void testGetDependenciesNames() {
        final Map<Long, EntityDependency> dependencies = this.indicatorDAO
                .getDependencies(bulkAction(BulkActionType.HARD_DELETE, EntityType.EXAM, "1", true))
                .stream()
                .collect(Collectors.toMap(d -> Long.valueOf(d.self.modelId), d -> d));

        assertEquals(new EntityKey(1L, EntityType.EXAM), dependencies.get(1L).parent);
        assertEquals(EntityType.INDICATOR, dependencies.get(1L).self.entityType);
        assertEquals("Errors", dependencies.get(1L).name);
        assertEquals("ERROR_COUNT", dependencies.get(1L).description);
    }

    // ---- helpers ----------------------------------------------------------------------------

    private Set<Long> allMatching(final FilterMap filterMap) {
        final Result<Collection<Indicator>> result = this.indicatorDAO.allMatching(filterMap);
        assertNoError(result);
        return ids(result.get());
    }

    private Set<Long> dependencyIds(
            final BulkActionType type,
            final EntityType sourceType,
            final String modelId,
            final boolean include) {

        return this.indicatorDAO.getDependencies(bulkAction(type, sourceType, modelId, include))
                .stream()
                .map(d -> Long.valueOf(d.self.modelId))
                .collect(Collectors.toSet());
    }

    private Set<Long> allIds() {
        return this.indicatorRecordMapper.select(c -> c).stream()
                .map(IndicatorRecord::getId)
                .collect(Collectors.toSet());
    }

    private List<ThresholdRecord> thresholdRecords(final Long indicatorId) {
        return this.thresholdRecordMapper.select(c -> c).stream()
                .filter(t -> indicatorId.equals(t.getIndicatorId()))
                .collect(Collectors.toList());
    }

    /** Thresholds as sorted "value|color|icon" strings (Threshold has no equals) */
    private static List<String> thresholds(final Indicator indicator) {
        final List<String> result = new ArrayList<>();
        indicator.thresholds.forEach(t -> result.add(t.value + "|" + t.color + "|" + t.icon));
        Collections.sort(result);
        return result;
    }

    private static BulkAction bulkAction(
            final BulkActionType type,
            final EntityType sourceType,
            final String modelId,
            final boolean includeIndicators) {

        return new BulkAction(
                type,
                sourceType,
                Collections.singletonList(new EntityKey(modelId, sourceType)),
                includeIndicators ? EnumSet.of(EntityType.INDICATOR) : EnumSet.noneOf(EntityType.class));
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static Set<EntityKey> keys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.INDICATOR))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<Indicator> indicators) {
        return indicators.stream().map(i -> i.id).collect(Collectors.toSet());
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
