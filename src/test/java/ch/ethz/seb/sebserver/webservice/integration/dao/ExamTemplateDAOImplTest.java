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

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.API.BulkActionType;
import ch.ethz.seb.sebserver.gbl.api.APIMessage.FieldValidationException;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.Entity;
import ch.ethz.seb.sebserver.gbl.model.EntityDependency;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.exam.ClientGroupData.ClientGroupType;
import ch.ethz.seb.sebserver.gbl.model.exam.ClientGroupData.ClientOS;
import ch.ethz.seb.sebserver.gbl.model.exam.ClientGroupTemplate;
import ch.ethz.seb.sebserver.gbl.model.exam.Exam.ExamType;
import ch.ethz.seb.sebserver.gbl.model.exam.ExamTemplate;
import ch.ethz.seb.sebserver.gbl.model.exam.Indicator.IndicatorType;
import ch.ethz.seb.sebserver.gbl.model.exam.Indicator.Threshold;
import ch.ethz.seb.sebserver.gbl.model.exam.IndicatorTemplate;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamTemplateRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.AdditionalAttributeRecord;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ExamTemplateRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.impl.BulkAction;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.AdditionalAttributesDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ExamTemplateDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.ExamTemplateDAOImpl;

/** Integration tests for {@link ExamTemplateDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * exam-template-test-data.sql for the rest):
 * <pre>
 *  id | inst | config template | name                | type      | supporter   | default | lms integration
 *   1 | 1    | 1               | Template One        | MANAGED   | user1,user2 | 1       | 0  (description "first template")
 *   2 | 1    |                 | Template Two        | BYOD      |             | 0       | 1
 *   3 | 1    |                 | Template Three      | NULL      |             | 0       | 1  (client configuration 5)
 *   4 | 2    |                 | Template Inst2      | UNDEFINED |             | 1       | 0
 *   5 | 1    |                 | Template One (copy) | VDI       |             | 0       | 0
 *
 *  additional attribute someAttribute of template 1, exam 1 uses template 1
 *  indicator and client group templates are created by the tests
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:exam-template-test-data.sql" })
public class ExamTemplateDAOImplTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L, 4L, 5L);

    @Autowired
    private ExamTemplateDAO examTemplateDAO;
    @Autowired
    private ExamTemplateRecordMapper examTemplateRecordMapper;
    @Autowired
    private ExamRecordMapper examRecordMapper;
    @Autowired
    private AdditionalAttributesDAO additionalAttributesDAO;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.EXAM_TEMPLATE, this.examTemplateDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<ExamTemplate> result = this.examTemplateDAO.byPK(1L);
        assertNoError(result);

        final ExamTemplate template = result.get();
        assertEquals(Long.valueOf(1L), template.id);
        assertEquals(Long.valueOf(1L), template.institutionId);
        assertEquals("Template One", template.name);
        assertEquals("first template", template.description);
        assertEquals(ExamType.MANAGED, template.examType);
        assertEquals(List.of("user1", "user2"), List.copyOf(template.supporter));
        assertEquals(Long.valueOf(1L), template.configTemplateId);
        assertEquals(Boolean.TRUE, template.institutionalDefault);
        assertEquals(Boolean.FALSE, template.lmsIntegration);
        assertNull(template.clientConfigurationId);
        // indicator templates are stored with the template, the rest is added later if needed
        assertTrue(template.indicatorTemplates.isEmpty());
        assertTrue(template.clientGroupTemplates.isEmpty());
        assertTrue(template.examAttributes.isEmpty());
    }

    @Test
    public void testByPKOtherValues() {
        final ExamTemplate template = this.examTemplateDAO.byPK(3L).get();
        // no exam type is UNDEFINED
        assertEquals(ExamType.UNDEFINED, template.examType);
        assertEquals(Long.valueOf(5L), template.clientConfigurationId);
        assertEquals(Boolean.TRUE, template.lmsIntegration);
        assertNull(template.configTemplateId);
        // no supporter is null here (not an empty list as for exams)
        assertNull(template.supporter);
    }

    @Test
    public void testByPKNotExisting() {
        assertNotFound(this.examTemplateDAO.byPK(9999L));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<ExamTemplate>> result = this.examTemplateDAO.allOf(ids(1L, 4L, 9999L));
        assertNoError(result);
        assertEquals(ids(1L, 4L), ids(result.get()));
        assertTrue(this.examTemplateDAO.allOf(Collections.emptySet()).get().isEmpty());
        assertTrue(this.examTemplateDAO.allOf(null).get().isEmpty());
    }

    @Test
    public void testGetAllIds() {
        assertEquals(ALL_IDS, new HashSet<>(this.examTemplateDAO.getAllIds().getOrThrow()));
    }

    @Test
    public void testAllMatching() {
        assertEquals(ALL_IDS, allMatching(new FilterMap()));
        assertEquals(ids(4L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "2")));
        assertEquals(ids(1L, 2L, 3L, 5L), allMatching(new FilterMap.Builder()
                .put(FilterMap.ATTR_ADD_INSITUTION_JOIN, "true")
                .put(Entity.FILTER_ATTR_INSTITUTION, "1")
                .create()));
    }

    @Test
    public void testAllMatchingExamType() {
        assertEquals(ids(1L), allMatching(filter(ExamTemplate.FILTER_ATTR_EXAM_TYPE, ExamType.MANAGED.name())));
        // UNDEFINED finds also templates without exam type
        assertEquals(ids(3L, 4L), allMatching(filter(ExamTemplate.FILTER_ATTR_EXAM_TYPE, ExamType.UNDEFINED.name())));
        assertEquals(ids(2L, 5L), allMatching(filter(ExamTemplate.FILTER_ATTR_EXAM_TYPE, "BYOD,VDI")));
        assertEquals(ids(2L, 3L, 4L), allMatching(filter(ExamTemplate.FILTER_ATTR_EXAM_TYPE, "UNDEFINED,BYOD")));
    }

    @Test
    public void testAllMatchingName() {
        assertEquals(ids(1L, 5L), allMatching(filter(ExamTemplate.FILTER_ATTR_NAME, "Template One")));
        assertEquals(ids(5L), allMatching(filter(ExamTemplate.FILTER_ATTR_NAME, "copy")));
        assertTrue(allMatching(filter(ExamTemplate.FILTER_ATTR_NAME, "Nothing")).isEmpty());
    }

    @Test
    public void testAllMatchingPredicate() {
        final Result<Collection<ExamTemplate>> result = this.examTemplateDAO.allMatching(
                new FilterMap(),
                t -> t.lmsIntegration);
        assertNoError(result);
        assertEquals(ids(2L, 3L), ids(result.get()));
    }

    @Test
    public void testGetInstitutionalDefault() {
        assertEquals(Long.valueOf(1L), this.examTemplateDAO.getInstitutionalDefault(1L).getOrThrow().id);
        assertEquals(Long.valueOf(4L), this.examTemplateDAO.getInstitutionalDefault(2L).getOrThrow().id);
        assertNotFound(this.examTemplateDAO.getInstitutionalDefault(9999L));
    }

    @Test
    public void testGetAllForLMSIntegration() {
        assertEquals(ids(2L, 3L), ids(this.examTemplateDAO.getAllForLMSIntegration(1L).getOrThrow()));
        assertTrue(this.examTemplateDAO.getAllForLMSIntegration(2L).getOrThrow().isEmpty());
    }

    @Test
    public void testHasAnyExamTemplateWithConfigTemplate() {
        assertTrue(this.examTemplateDAO.hasAnyExamTemplateWithConfigTemplate(1L));
        assertFalse(this.examTemplateDAO.hasAnyExamTemplateWithConfigTemplate(2L));
    }

    @Test
    public void testGetCopyName() {
        // "Template One (copy)" already exists
        assertEquals("Template One (copy 2)", this.examTemplateDAO.getCopyName(this.examTemplateDAO.byPK(1L).get()));
        assertEquals("Template Two (copy)", this.examTemplateDAO.getCopyName(this.examTemplateDAO.byPK(2L).get()));
    }

    // ---- createNew --------------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final Result<ExamTemplate> result = this.examTemplateDAO.createNew(new ExamTemplate(
                null, 1L, "New Template", "new description", ExamType.BYOD, List.of("user5"), 2L,
                false, true, 7L,
                List.of(indicator(null, null, "Errors"), indicator(null, null, "Warnings")),
                null, null));
        assertNoError(result);

        final ExamTemplate created = result.get();
        assertNotNull(created.id);
        assertFalse(ALL_IDS.contains(created.id));
        assertEquals(Long.valueOf(1L), created.institutionId);
        assertEquals("New Template", created.name);
        assertEquals("new description", created.description);
        assertEquals(ExamType.BYOD, created.examType);
        assertEquals(List.of("user5"), List.copyOf(created.supporter));
        assertEquals(Long.valueOf(2L), created.configTemplateId);
        assertEquals(Boolean.FALSE, created.institutionalDefault);
        assertEquals(Boolean.TRUE, created.lmsIntegration);
        assertEquals(Long.valueOf(7L), created.clientConfigurationId);

        // the indicator templates are created with new ids
        final Map<String, Long> indicators = this.examTemplateDAO.byPK(created.id).get().indicatorTemplates
                .stream()
                .collect(Collectors.toMap(i -> i.name, i -> i.id));
        assertEquals(Map.of("Errors", 0L, "Warnings", 1L), indicators);
    }

    @Test
    public void testCreateNewWithoutExamType() {
        final ExamTemplate created = this.examTemplateDAO.createNew(newTemplate(1L, "No Type", false))
                .getOrThrow();
        assertEquals(ExamType.UNDEFINED, created.examType);
        assertEquals(ExamType.UNDEFINED.name(), this.examTemplateRecordMapper.selectByPrimaryKey(created.id).get()
                .getExamType());
    }

    @Test
    public void testCreateNewInstitutionalDefault() {
        final ExamTemplate created = this.examTemplateDAO.createNew(newTemplate(1L, "New Default", true))
                .getOrThrow();

        // the new default replaces the old one of the institution
        assertEquals(created.id, this.examTemplateDAO.getInstitutionalDefault(1L).getOrThrow().id);
        assertEquals(Boolean.FALSE, this.examTemplateDAO.byPK(1L).get().institutionalDefault);
        // the default of another institution is not changed
        assertEquals(Boolean.TRUE, this.examTemplateDAO.byPK(4L).get().institutionalDefault);
    }

    @Test
    public void testCreateNewNameNotUnique() {
        final Result<ExamTemplate> result = this.examTemplateDAO.createNew(newTemplate(1L, "Template Two", true));
        assertTrue(result.getError() instanceof FieldValidationException);
        assertEquals(ALL_IDS, allIds());
        // the default is not changed
        assertEquals(Boolean.TRUE, this.examTemplateDAO.byPK(1L).get().institutionalDefault);

        // the same name in another institution
        assertNoError(this.examTemplateDAO.createNew(newTemplate(2L, "Template Two", false)));
    }

    // ---- save -------------------------------------------------------------------------------

    @Test
    public void testSave() {
        final ExamTemplate data = new ExamTemplate(
                2L, 1L, "Template Two Changed", "changed", ExamType.VDI, List.of("user1"), 2L,
                false, false, 8L, null, null, Map.of("attr", "value"));
        final Result<ExamTemplate> result = this.examTemplateDAO.save(data);
        assertNoError(result);

        final ExamTemplate saved = this.examTemplateDAO.byPK(2L).get();
        assertEquals("Template Two Changed", saved.name);
        assertEquals("changed", saved.description);
        assertEquals(ExamType.VDI, saved.examType);
        assertEquals(List.of("user1"), List.copyOf(saved.supporter));
        assertEquals(Long.valueOf(2L), saved.configTemplateId);
        assertEquals(Boolean.FALSE, saved.lmsIntegration);
        assertEquals(Long.valueOf(8L), saved.clientConfigurationId);
        // the exam attributes are stored as additional attributes
        assertEquals(
                "value",
                this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM_TEMPLATE, 2L, "attr")
                        .getOrThrow().getValue());
    }

    @Test
    public void testSaveKeepsValuesNotGiven() {
        final ExamTemplate data = new ExamTemplate(
                1L, 1L, "Template One", null, null, null, null,
                true, false, null, null, null, null);
        assertNoError(this.examTemplateDAO.save(data));

        final ExamTemplate saved = this.examTemplateDAO.byPK(1L).get();
        // configuration template, exam type and client configuration are only changed when given
        assertEquals(Long.valueOf(1L), saved.configTemplateId);
        assertEquals(ExamType.MANAGED, saved.examType);
        // description and supporter are always set
        assertNull(saved.description);
        assertNull(saved.supporter);
        assertEquals(Boolean.TRUE, saved.institutionalDefault);
    }

    @Test
    public void testSaveInstitutionalDefault() {
        assertNoError(this.examTemplateDAO.save(new ExamTemplate(
                2L, 1L, "Template Two", null, ExamType.BYOD, null, null, true, true, null, null, null, null)));

        assertEquals(Long.valueOf(2L), this.examTemplateDAO.getInstitutionalDefault(1L).getOrThrow().id);
        assertEquals(Boolean.FALSE, this.examTemplateDAO.byPK(1L).get().institutionalDefault);
        assertEquals(Boolean.TRUE, this.examTemplateDAO.byPK(4L).get().institutionalDefault);
    }

    @Test
    public void testSaveNameNotUnique() {
        final Result<ExamTemplate> result = this.examTemplateDAO.save(new ExamTemplate(
                2L, 1L, "Template One", null, ExamType.BYOD, null, null, false, true, null, null, null, null));
        assertTrue(result.getError() instanceof FieldValidationException);
        assertEquals("Template Two", this.examTemplateDAO.byPK(2L).get().name);
    }

    @Test
    public void testSaveWithoutId() {
        assertTrue(this.examTemplateDAO.save(newTemplate(1L, "x", false)).getError()
                instanceof IllegalArgumentException);
    }

    @Test
    public void testSaveNotExisting() {
        assertNotFound(this.examTemplateDAO.save(new ExamTemplate(
                9999L, 1L, "Not Existing", null, ExamType.BYOD, null, null, false, false, null, null, null, null)));
        assertEquals(ALL_IDS, allIds());
    }

    // ---- indicator templates ----------------------------------------------------------------

    @Test
    public void testCreateNewIndicatorTemplate() {
        final IndicatorTemplate first = this.examTemplateDAO
                .createNewIndicatorTemplate(indicator(null, 2L, "Errors"))
                .getOrThrow();
        assertEquals(Long.valueOf(0L), first.id);
        assertEquals(Long.valueOf(2L), first.examTemplateId);

        final IndicatorTemplate second = this.examTemplateDAO
                .createNewIndicatorTemplate(indicator(null, 2L, "Warnings"))
                .getOrThrow();
        assertEquals(Long.valueOf(1L), second.id);

        final Collection<IndicatorTemplate> stored = this.examTemplateDAO.byPK(2L).get().indicatorTemplates;
        assertEquals(Set.of("Errors", "Warnings"), stored.stream().map(i -> i.name).collect(Collectors.toSet()));
        final IndicatorTemplate storedFirst = stored.stream().filter(i -> i.id == 0L).findFirst().get();
        assertEquals(IndicatorType.ERROR_COUNT, storedFirst.type);
        assertEquals("ff0000", storedFirst.defaultColor);
        assertEquals(1, storedFirst.thresholds.size());
    }

    @Test
    public void testCreateNewIndicatorTemplateNameNotUnique() {
        this.examTemplateDAO.createNewIndicatorTemplate(indicator(null, 2L, "Errors")).getOrThrow();
        final Result<IndicatorTemplate> result =
                this.examTemplateDAO.createNewIndicatorTemplate(indicator(null, 2L, "Errors"));
        assertTrue(result.getError() instanceof FieldValidationException);
        assertEquals(1, this.examTemplateDAO.byPK(2L).get().indicatorTemplates.size());
    }

    @Test
    public void testCreateNewIndicatorTemplateNotExistingTemplate() {
        assertNotFound(this.examTemplateDAO.createNewIndicatorTemplate(indicator(null, 9999L, "Errors")));
    }

    @Test
    public void testSaveIndicatorTemplate() {
        this.examTemplateDAO.createNewIndicatorTemplate(indicator(null, 2L, "Errors")).getOrThrow();
        this.examTemplateDAO.createNewIndicatorTemplate(indicator(null, 2L, "Warnings")).getOrThrow();

        // the same name with other values
        final IndicatorTemplate changed = new IndicatorTemplate(
                0L, 2L, "Errors", IndicatorType.WARN_COUNT, "00ff00", "icon", "tag", List.of());
        assertNoError(this.examTemplateDAO.saveIndicatorTemplate(changed));

        final IndicatorTemplate stored = this.examTemplateDAO.byPK(2L).get().indicatorTemplates
                .stream().filter(i -> i.id == 0L).findFirst().get();
        assertEquals(IndicatorType.WARN_COUNT, stored.type);
        assertEquals("00ff00", stored.defaultColor);
        assertEquals("icon", stored.defaultIcon);
        assertEquals("tag", stored.tags);
        assertTrue(stored.thresholds.isEmpty());

        // the name of another indicator template
        final Result<IndicatorTemplate> result = this.examTemplateDAO.saveIndicatorTemplate(
                new IndicatorTemplate(0L, 2L, "Warnings", IndicatorType.WARN_COUNT, null, null, null, null));
        assertTrue(result.getError() instanceof FieldValidationException);
        assertEquals(2, this.examTemplateDAO.byPK(2L).get().indicatorTemplates.size());
    }

    @Test
    public void testDeleteIndicatorTemplate() {
        this.examTemplateDAO.createNewIndicatorTemplate(indicator(null, 2L, "Errors")).getOrThrow();
        this.examTemplateDAO.createNewIndicatorTemplate(indicator(null, 2L, "Warnings")).getOrThrow();

        final Result<EntityKey> result = this.examTemplateDAO.deleteIndicatorTemplate("2", "0");
        assertNoError(result);
        assertEquals(new EntityKey("0", EntityType.INDICATOR), result.get());
        assertEquals(
                List.of("Warnings"),
                this.examTemplateDAO.byPK(2L).get().indicatorTemplates.stream().map(i -> i.name).toList());

        // the last indicator template
        assertNoError(this.examTemplateDAO.deleteIndicatorTemplate("2", "1"));
        assertTrue(this.examTemplateDAO.byPK(2L).get().indicatorTemplates.isEmpty());
        // a new indicator template gets id 0 again
        assertEquals(Long.valueOf(0L), this.examTemplateDAO
                .createNewIndicatorTemplate(indicator(null, 2L, "New")).getOrThrow().id);
    }

    @Test
    public void testDeleteIndicatorTemplateNotExisting() {
        assertNotFound(this.examTemplateDAO.deleteIndicatorTemplate("9999", "0"));
        assertTrue(this.examTemplateDAO.deleteIndicatorTemplate("notANumber", "0").hasError());
    }

    // ---- client group templates -------------------------------------------------------------

    @Test
    public void testCreateNewClientGroupTemplate() {
        final ClientGroupTemplate first = this.examTemplateDAO
                .createNewClientGroupTemplate(ipGroup(null, 2L, "IP Group"))
                .getOrThrow();
        assertEquals(Long.valueOf(0L), first.id);

        final ClientGroupTemplate second = this.examTemplateDAO
                .createNewClientGroupTemplate(osGroup(null, 2L, "OS Group"))
                .getOrThrow();
        assertEquals(Long.valueOf(1L), second.id);

        final Map<Long, ClientGroupTemplate> stored = clientGroupTemplates(2L);
        assertEquals(Set.of(0L, 1L), stored.keySet());
        assertEquals("IP Group", stored.get(0L).name);
        assertEquals(ClientGroupType.IP_V4_RANGE, stored.get(0L).type);
        assertEquals("10.0.0.1", stored.get(0L).ipRangeStart);
        assertEquals(ClientOS.WINDOWS, stored.get(1L).clientOS);
    }

    @Test
    public void testCreateNewClientGroupTemplateNameNotUnique() {
        this.examTemplateDAO.createNewClientGroupTemplate(ipGroup(null, 2L, "Group")).getOrThrow();
        final Result<ClientGroupTemplate> result =
                this.examTemplateDAO.createNewClientGroupTemplate(osGroup(null, 2L, "Group"));
        assertTrue(result.getError() instanceof FieldValidationException);
        assertEquals(1, clientGroupTemplates(2L).size());
    }

    @Test
    public void testCreateNewClientGroupTemplateNotExistingTemplate() {
        assertNotFound(this.examTemplateDAO.createNewClientGroupTemplate(ipGroup(null, 9999L, "Group")));
    }

    @Test
    public void testGetClientGroupTemplatesEmpty() {
        assertTrue(this.examTemplateDAO.getClientGroupTemplates(1L).getOrThrow().isEmpty());
        assertTrue(this.examTemplateDAO.getClientGroupTemplates(9999L).getOrThrow().isEmpty());
    }

    @Test
    public void testSaveClientGroupTemplate() {
        this.examTemplateDAO.createNewClientGroupTemplate(ipGroup(null, 2L, "IP Group")).getOrThrow();
        this.examTemplateDAO.createNewClientGroupTemplate(osGroup(null, 2L, "OS Group")).getOrThrow();

        assertNoError(this.examTemplateDAO.saveClientGroupTemplate(osGroup(0L, 2L, "IP Group Changed")));
        final Map<Long, ClientGroupTemplate> stored = clientGroupTemplates(2L);
        assertEquals("IP Group Changed", stored.get(0L).name);
        assertEquals(ClientGroupType.CLIENT_OS, stored.get(0L).type);

        // the name of another client group template
        final Result<ClientGroupTemplate> result =
                this.examTemplateDAO.saveClientGroupTemplate(ipGroup(0L, 2L, "OS Group"));
        assertTrue(result.getError() instanceof FieldValidationException);
        assertEquals("IP Group Changed", clientGroupTemplates(2L).get(0L).name);
    }

    @Test
    public void testDeleteClientGroupTemplate() {
        this.examTemplateDAO.createNewClientGroupTemplate(ipGroup(null, 2L, "IP Group")).getOrThrow();
        this.examTemplateDAO.createNewClientGroupTemplate(osGroup(null, 2L, "OS Group")).getOrThrow();

        final Result<EntityKey> result = this.examTemplateDAO.deleteClientGroupTemplate("2", "0");
        assertNoError(result);
        assertEquals(new EntityKey("0", EntityType.CLIENT_GROUP), result.get());
        assertEquals(Set.of(1L), clientGroupTemplates(2L).keySet());

        assertNoError(this.examTemplateDAO.deleteClientGroupTemplate("2", "1"));
        assertTrue(clientGroupTemplates(2L).isEmpty());
    }

    // ---- dependencies -----------------------------------------------------------------------

    @Test
    public void testGetDependencies() {
        assertEquals(ids(1L, 2L, 3L, 5L), dependencyIds(EntityType.INSTITUTION, "1", true));
        assertEquals(ids(4L), dependencyIds(EntityType.INSTITUTION, "2", true));
        assertTrue(dependencyIds(EntityType.USER, "user1", true).isEmpty());
        // the included dependency types are not checked here, the bulk action service filters them
        assertEquals(ids(1L, 2L, 3L, 5L), dependencyIds(EntityType.INSTITUTION, "1", false));
    }

    @Test
    public void testGetDependenciesNames() {
        final Map<Long, EntityDependency> dependencies = this.examTemplateDAO
                .getDependencies(bulkAction(EntityType.INSTITUTION, "1", true))
                .stream()
                .collect(Collectors.toMap(d -> Long.valueOf(d.self.modelId), d -> d));

        assertEquals(new EntityKey(1L, EntityType.INSTITUTION), dependencies.get(1L).parent);
        assertEquals(EntityType.EXAM_TEMPLATE, dependencies.get(1L).self.entityType);
        assertEquals("Template One", dependencies.get(1L).name);
        assertEquals("first template", dependencies.get(1L).description);
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Result<Collection<EntityKey>> result = this.examTemplateDAO.delete(keys(1L));
        assertNoError(result);
        assertEquals(keys(1L), new HashSet<>(result.get()));

        assertEquals(ids(2L, 3L, 4L, 5L), allIds());
        // the additional attributes are deleted
        assertTrue(this.additionalAttributesDAO.getAdditionalAttributes(EntityType.EXAM_TEMPLATE, 1L)
                .getOrThrow().isEmpty());
        // the exam does not refer to the template anymore
        assertNull(this.examRecordMapper.selectByPrimaryKey(1L).get().getExamTemplateId());
    }

    @Test
    public void testDeleteEmpty() {
        assertTrue(this.examTemplateDAO.delete(Collections.emptySet()).getOrThrow().isEmpty());
        assertTrue(this.examTemplateDAO.delete(null).getOrThrow().isEmpty());
        assertEquals(ALL_IDS, allIds());
    }

    // ---- helpers ----------------------------------------------------------------------------

    private Set<Long> allMatching(final FilterMap filterMap) {
        final Result<Collection<ExamTemplate>> result = this.examTemplateDAO.allMatching(filterMap);
        assertNoError(result);
        return ids(result.get());
    }

    private Set<Long> dependencyIds(final EntityType sourceType, final String modelId, final boolean include) {
        return this.examTemplateDAO.getDependencies(bulkAction(sourceType, modelId, include))
                .stream()
                .map(d -> Long.valueOf(d.self.modelId))
                .collect(Collectors.toSet());
    }

    private Set<Long> allIds() {
        return this.examTemplateRecordMapper.select(c -> c).stream()
                .map(ExamTemplateRecord::getId)
                .collect(Collectors.toSet());
    }

    private Map<Long, ClientGroupTemplate> clientGroupTemplates(final Long examTemplateId) {
        return this.examTemplateDAO.getClientGroupTemplates(examTemplateId)
                .getOrThrow()
                .stream()
                .collect(Collectors.toMap(t -> t.id, t -> t));
    }

    private static BulkAction bulkAction(
            final EntityType sourceType,
            final String modelId,
            final boolean includeTemplates) {

        return new BulkAction(
                BulkActionType.HARD_DELETE,
                sourceType,
                Collections.singletonList(new EntityKey(modelId, sourceType)),
                includeTemplates ? EnumSet.of(EntityType.EXAM_TEMPLATE) : EnumSet.noneOf(EntityType.class));
    }

    private static ExamTemplate newTemplate(final Long institutionId, final String name, final boolean isDefault) {
        return new ExamTemplate(
                null, institutionId, name, null, null, null, null, isDefault, false, null, null, null, null);
    }

    private static IndicatorTemplate indicator(final Long id, final Long examTemplateId, final String name) {
        return new IndicatorTemplate(
                id, examTemplateId, name, IndicatorType.ERROR_COUNT, "ff0000", null, null,
                List.of(new Threshold(1.0, "ff0000", null)));
    }

    private static ClientGroupTemplate ipGroup(final Long id, final Long examTemplateId, final String name) {
        return new ClientGroupTemplate(
                id, examTemplateId, name, ClientGroupType.IP_V4_RANGE, null, null,
                "10.0.0.1", "10.0.0.9", null, null, null, false);
    }

    private static ClientGroupTemplate osGroup(final Long id, final Long examTemplateId, final String name) {
        return new ClientGroupTemplate(
                id, examTemplateId, name, ClientGroupType.CLIENT_OS, null, null,
                null, null, ClientOS.WINDOWS, null, null, false);
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static Set<EntityKey> keys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.EXAM_TEMPLATE))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<ExamTemplate> templates) {
        return templates.stream().map(t -> t.id).collect(Collectors.toSet());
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
