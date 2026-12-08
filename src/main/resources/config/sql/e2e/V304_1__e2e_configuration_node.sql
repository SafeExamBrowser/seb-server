-- Configuration node e2e fixtures (GUI full spec 3.3-exam-template-seb-settings): exam templates of
-- their own under the shared base institution 11 ('sebserv'), one per flow of the template's SEB
-- settings box, so the specs don't depend on each other's order:
--   9401 read-only: the box shows the configuration template, the settings download as plain XML;
--   9402 import of a SEB settings file;
--   9403 import of a password protected SEB settings file.
--
-- The configuration templates are left NULL: their values are a big aggregate (one row per SEB
-- setting), so the backend creates each one, with its default values, on the first GET of the exam
-- template (ExamTemplateService.prepareForV3), named after the exam template.

INSERT INTO exam_template
(id, institution_id, configuration_template_id, name, description, exam_type, supporter, indicator_templates, institutional_default, lms_integration, client_configuration_id)
VALUES
    (9401, 11, NULL, 'e2e-template-seb-settings', 'Exam template for the SEB settings box e2e spec', 'BYOD', 'test-main', NULL, 0, 0, NULL),
    (9402, 11, NULL, 'e2e-template-seb-settings-import', 'Exam template for the SEB settings import e2e spec', 'BYOD', 'test-main', NULL, 0, 0, NULL),
    (9403, 11, NULL, 'e2e-template-seb-settings-import-pw', 'Exam template for the password protected SEB settings import e2e spec', 'BYOD', 'test-main', NULL, 0, 0, NULL);
