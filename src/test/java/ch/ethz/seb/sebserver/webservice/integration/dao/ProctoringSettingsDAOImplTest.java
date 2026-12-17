/*
 * Copyright (c) 2026 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.integration.dao;

import static org.junit.Assert.*;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.exam.CollectingStrategy;
import ch.ethz.seb.sebserver.gbl.model.exam.ScreenProctoringSettings;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.AdditionalAttributesDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ProctoringSettingsDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.ProctoringSettingsDAOImpl;

/** Integration tests for {@link ProctoringSettingsDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * proctoring-settings-test-data.sql for legacy settings stored as additional attributes):
 * <pre>
 *  entity          | attributes
 *  EXAM 2          | enableScreenProctoring=true, spsCollectingStrategy=EXAM, spsCollectingGroupSize=10
 *  EXAM 3          | none
 *  EXAM 4          | SCREEN_PROCTORING_SETTINGS=notEncrypted, enableScreenProctoring=true, spsCollectingGroupSize=5
 *  EXAM 5          | spsCollectingStrategy=UNKNOWN
 *  EXAM_TEMPLATE 1 | enableScreenProctoring=false, spsCollectingGroupSize=20
 * </pre>
 * The encrypted settings are stored by the tests. In the test configuration the screen proctoring service is not
 * bundled. */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:proctoring-settings-test-data.sql" })
public class ProctoringSettingsDAOImplTest extends DAOIntegrationTests {

    @Autowired
    private ProctoringSettingsDAO proctoringSettingsDAO;
    @Autowired
    private AdditionalAttributesDAO additionalAttributesDAO;

    // ---- getScreenProctoringSettings --------------------------------------------------------

    @Test
    public void testGetLegacySettings() {
        final Result<ScreenProctoringSettings> result = this.proctoringSettingsDAO
                .getScreenProctoringSettings(examKey(2L));
        assertNoError(result);

        final ScreenProctoringSettings settings = result.get();
        assertEquals(Long.valueOf(2L), settings.examId);
        assertEquals(Boolean.TRUE, settings.enableScreenProctoring);
        assertEquals(CollectingStrategy.EXAM, settings.collectingStrategy);
        assertEquals(Integer.valueOf(10), settings.collectingGroupSize);
        assertNull(settings.collectingGroupName);
        assertNull(settings.sebGroupsSelection);
        // not bundled in the test configuration
        assertFalse(settings.bundled);
        assertFalse(settings.confirmChangeStrategy);
    }

    @Test
    public void testGetLegacySettingsOfExamTemplate() {
        final ScreenProctoringSettings settings = this.proctoringSettingsDAO
                .getScreenProctoringSettings(templateKey(1L))
                .getOrThrow();

        assertEquals(Long.valueOf(1L), settings.examId);
        assertEquals(Boolean.FALSE, settings.enableScreenProctoring);
        assertEquals(CollectingStrategy.APPLY_SEB_GROUPS, settings.collectingStrategy);
        assertEquals(Integer.valueOf(20), settings.collectingGroupSize);
    }

    @Test
    public void testGetDefaultSettingsWithoutAttributes() {
        final ScreenProctoringSettings settings = this.proctoringSettingsDAO
                .getScreenProctoringSettings(examKey(3L))
                .getOrThrow();

        assertEquals(Long.valueOf(3L), settings.examId);
        assertEquals(Boolean.FALSE, settings.enableScreenProctoring);
        assertEquals(CollectingStrategy.APPLY_SEB_GROUPS, settings.collectingStrategy);
        assertEquals(Integer.valueOf(0), settings.collectingGroupSize);
        assertFalse(settings.bundled);
    }

    @Test
    public void testGetSettingsNotDecryptableFallsBackToLegacy() {
        final ScreenProctoringSettings settings = this.proctoringSettingsDAO
                .getScreenProctoringSettings(examKey(4L))
                .getOrThrow();

        assertEquals(Boolean.TRUE, settings.enableScreenProctoring);
        assertEquals(Integer.valueOf(5), settings.collectingGroupSize);
    }

    @Test
    public void testGetSettingsInvalidLegacyStrategy() {
        assertTrue(this.proctoringSettingsDAO.getScreenProctoringSettings(examKey(5L)).hasError());
    }

    @Test
    public void testGetSettingsInvalidModelId() {
        assertTrue(this.proctoringSettingsDAO
                .getScreenProctoringSettings(new EntityKey("noNumber", EntityType.EXAM))
                .hasError());
    }

    // ---- storeScreenProctoringSettings ------------------------------------------------------

    @Test
    public void testStoreAndGetSettings() {
        final ScreenProctoringSettings toStore = new ScreenProctoringSettings(
                3L, true, CollectingStrategy.APPLY_SEB_GROUPS, "groupName", 7, "1,2", true, true);

        final Result<ScreenProctoringSettings> result = this.proctoringSettingsDAO
                .storeScreenProctoringSettings(examKey(3L), toStore);
        assertNoError(result);
        assertSettings(toStore, result.get());

        final ScreenProctoringSettings loaded = this.proctoringSettingsDAO
                .getScreenProctoringSettings(examKey(3L))
                .getOrThrow();
        assertSettings(toStore, loaded);

        // settings are stored encrypted, enable flag is stored as plain attribute
        final String stored = attribute(EntityType.EXAM, 3L, ScreenProctoringSettings.ATTR_ADDITIONAL_ATTRIBUTE_STORE_NAME);
        assertNotNull(stored);
        assertFalse(stored.contains("groupName"));
        assertEquals("true", attribute(EntityType.EXAM, 3L, ScreenProctoringSettings.ATTR_ENABLE_SCREEN_PROCTORING));
        assertTrue(this.proctoringSettingsDAO.isScreenProctoringEnabled(3L));
    }

    @Test
    public void testStoreOverwritesSettings() {
        this.proctoringSettingsDAO.storeScreenProctoringSettings(
                examKey(3L),
                new ScreenProctoringSettings(3L, true, CollectingStrategy.EXAM, "first", 7, null, false, false))
                .getOrThrow();

        final ScreenProctoringSettings second = new ScreenProctoringSettings(
                3L, false, CollectingStrategy.APPLY_SEB_GROUPS, "second", 3, "5", false, false);
        this.proctoringSettingsDAO.storeScreenProctoringSettings(examKey(3L), second).getOrThrow();

        assertSettings(second, this.proctoringSettingsDAO.getScreenProctoringSettings(examKey(3L)).getOrThrow());
        assertFalse(this.proctoringSettingsDAO.isScreenProctoringEnabled(3L));
        // still only one attribute per name
        assertEquals(2, this.additionalAttributesDAO.getAdditionalAttributes(EntityType.EXAM, 3L).getOrThrow().size());
    }

    @Test
    public void testStoredSettingsReplaceLegacySettings() {
        final ScreenProctoringSettings toStore = new ScreenProctoringSettings(
                2L, true, CollectingStrategy.APPLY_SEB_GROUPS, "group", 4, null, false, false);
        this.proctoringSettingsDAO.storeScreenProctoringSettings(examKey(2L), toStore).getOrThrow();

        assertSettings(toStore, this.proctoringSettingsDAO.getScreenProctoringSettings(examKey(2L)).getOrThrow());
    }

    @Test
    public void testStoreReplacesNotDecryptableSettings() {
        final ScreenProctoringSettings toStore = new ScreenProctoringSettings(
                4L, false, CollectingStrategy.APPLY_SEB_GROUPS, "group", 4, null, false, false);
        this.proctoringSettingsDAO.storeScreenProctoringSettings(examKey(4L), toStore).getOrThrow();

        assertSettings(toStore, this.proctoringSettingsDAO.getScreenProctoringSettings(examKey(4L)).getOrThrow());
        assertFalse(this.proctoringSettingsDAO.isScreenProctoringEnabled(4L));
    }

    @Test
    public void testStoreSettingsOfExamTemplate() {
        final ScreenProctoringSettings toStore = new ScreenProctoringSettings(
                1L, true, CollectingStrategy.APPLY_SEB_GROUPS, "templateGroup", 2, null, false, false);
        this.proctoringSettingsDAO.storeScreenProctoringSettings(templateKey(1L), toStore).getOrThrow();

        assertSettings(toStore, this.proctoringSettingsDAO.getScreenProctoringSettings(templateKey(1L)).getOrThrow());
        assertEquals("true", attribute(EntityType.EXAM_TEMPLATE, 1L, ScreenProctoringSettings.ATTR_ENABLE_SCREEN_PROCTORING));
        // exam with the same id is not affected
        assertNull(attribute(EntityType.EXAM, 1L, ScreenProctoringSettings.ATTR_ADDITIONAL_ATTRIBUTE_STORE_NAME));
        assertFalse(this.proctoringSettingsDAO.isScreenProctoringEnabled(1L));
    }

    @Test
    public void testStoreSettingsInvalidModelId() {
        final Result<ScreenProctoringSettings> result = this.proctoringSettingsDAO.storeScreenProctoringSettings(
                new EntityKey("noNumber", EntityType.EXAM),
                new ScreenProctoringSettings(3L, true, CollectingStrategy.EXAM, null, 1, null, false, false));
        assertTrue(result.hasError());
    }

    // ---- enable / disable -------------------------------------------------------------------

    @Test
    public void testIsScreenProctoringEnabled() {
        assertTrue(this.proctoringSettingsDAO.isScreenProctoringEnabled(2L));
        assertTrue(this.proctoringSettingsDAO.isScreenProctoringEnabled(4L));
        assertFalse(this.proctoringSettingsDAO.isScreenProctoringEnabled(3L));
        assertFalse(this.proctoringSettingsDAO.isScreenProctoringEnabled(5L));
        assertFalse(this.proctoringSettingsDAO.isScreenProctoringEnabled(9999L));
        // only for exams
        assertFalse(this.proctoringSettingsDAO.isScreenProctoringEnabled(1L));
    }

    @Test
    public void testDisableScreenProctoringLegacy() {
        this.proctoringSettingsDAO.disableScreenProctoring(2L);

        assertFalse(this.proctoringSettingsDAO.isScreenProctoringEnabled(2L));
        assertEquals(
                Boolean.FALSE,
                this.proctoringSettingsDAO.getScreenProctoringSettings(examKey(2L)).getOrThrow().enableScreenProctoring);
    }

    @Test
    public void testDisableScreenProctoringWithoutAttributes() {
        this.proctoringSettingsDAO.disableScreenProctoring(3L);

        assertFalse(this.proctoringSettingsDAO.isScreenProctoringEnabled(3L));
        assertEquals("false", attribute(EntityType.EXAM, 3L, ScreenProctoringSettings.ATTR_ENABLE_SCREEN_PROCTORING));
    }

    @Test
    public void testDisableScreenProctoringStoredSettings() {
        this.proctoringSettingsDAO.storeScreenProctoringSettings(
                examKey(3L),
                new ScreenProctoringSettings(3L, true, CollectingStrategy.APPLY_SEB_GROUPS, "group", 4, null, false, false))
                .getOrThrow();

        this.proctoringSettingsDAO.disableScreenProctoring(3L);

        assertFalse(this.proctoringSettingsDAO.isScreenProctoringEnabled(3L));
        // the settings must show screen proctoring disabled too, the other settings are kept
        final ScreenProctoringSettings settings = this.proctoringSettingsDAO
                .getScreenProctoringSettings(examKey(3L))
                .getOrThrow();
        assertEquals(Boolean.FALSE, settings.enableScreenProctoring);
        assertEquals("group", settings.collectingGroupName);
        assertEquals(Integer.valueOf(4), settings.collectingGroupSize);
    }

    // ---- helpers ----------------------------------------------------------------------------

    private String attribute(final EntityType type, final Long id, final String name) {
        return this.additionalAttributesDAO.getAdditionalAttribute(type, id, name)
                .map(rec -> rec.getValue())
                .getOr(null);
    }

    private static EntityKey examKey(final Long id) {
        return new EntityKey(id, EntityType.EXAM);
    }

    private static EntityKey templateKey(final Long id) {
        return new EntityKey(id, EntityType.EXAM_TEMPLATE);
    }

    /** ScreenProctoringSettings.equals only compares the exam id */
    private static void assertSettings(final ScreenProctoringSettings expected, final ScreenProctoringSettings actual) {
        assertEquals(expected.examId, actual.examId);
        assertEquals(expected.enableScreenProctoring, actual.enableScreenProctoring);
        assertEquals(expected.collectingStrategy, actual.collectingStrategy);
        assertEquals(expected.collectingGroupName, actual.collectingGroupName);
        assertEquals(expected.collectingGroupSize, actual.collectingGroupSize);
        assertEquals(expected.sebGroupsSelection, actual.sebGroupsSelection);
        assertEquals(expected.bundled, actual.bundled);
        assertEquals(expected.confirmChangeStrategy, actual.confirmChangeStrategy);
    }

    private static void assertNoError(final Result<?> result) {
        if (result.hasError()) {
            throw new AssertionError("Unexpected error result: " + result.getError(), result.getError());
        }
    }
}
