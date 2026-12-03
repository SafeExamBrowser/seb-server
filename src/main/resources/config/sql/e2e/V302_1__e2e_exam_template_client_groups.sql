-- Exam template client group e2e fixtures (GUI full spec 3.2-exam-template-client-groups).
-- A template of its own under the shared base institution 11 ('sebserv'), not the one
-- 3.1-exam-template-create creates, with one client group the spec edits and one it deletes.
--
-- The groups are the template's CLIENT_GROUP_TEMPLATES additional attribute (a JSON list, as
-- ExamTemplateDAOImpl stores them). The configuration template is left NULL: the backend creates
-- one on the first GET (ExamTemplateService.prepareForV3). The screen proctoring settings are
-- stored encrypted, so the spec enables them through the REST API instead of here.

INSERT INTO exam_template
(id, institution_id, configuration_template_id, name, description, exam_type, supporter, indicator_templates, institutional_default, lms_integration, client_configuration_id)
VALUES
    (9201, 11, NULL, 'e2e-template-client-groups', 'Exam template for the client group e2e spec', 'BYOD', 'test-main', NULL, 0, 0, NULL);

INSERT INTO additional_attributes (entity_type, entity_id, name, value)
VALUES
    ('EXAM_TEMPLATE', 9201, 'CLIENT_GROUP_TEMPLATES',
     '[{"id":1,"examTemplateId":9201,"name":"e2e-group-edit","type":"IP_V4_RANGE","ipRangeStart":"10.0.0.1","ipRangeEnd":"10.0.0.50","screenProctoringEnabled":false},{"id":2,"examTemplateId":9201,"name":"e2e-group-delete","type":"NAME_ALPHABETICAL_RANGE","nameRangeStartLetter":"A","nameRangeEndLetter":"M","screenProctoringEnabled":false}]');
