-- Exam create e2e fixtures (GUI full specs 6.2-exam-prepare and 6.3-exam-prepare-url): an
-- assessment tool and an exam template of their own under the shared base institution 11
-- ('sebserv'), so the created exams don't depend on the tools and templates other specs change.
--
-- 9711 is an active MOCKUP assessment tool. It offers the MockCourseAccessAPI quizzes, and no seed
-- imports any of them (the quiz list hides the quizzes a tool has already imported). The mockup only
-- checks that the tool has a client name (stored in plain text, unlike the secret); without one its
-- quiz lookup finds nothing.
--
-- 9701 is a MANAGED template, so a created exam shows the template's type and not a default, with
-- the supporter test-main and two client groups. The wizard preselects both; a spec deselects one to
-- check that only the chosen groups are created for the exam. The groups are the template's
-- CLIENT_GROUP_TEMPLATES additional attribute (a JSON list, as ExamTemplateDAOImpl stores them); the
-- exam create picks them by these ids. The configuration template is left NULL: the exam gets an
-- exam configuration with the default SEB settings.

INSERT INTO lms_setup (id, institution_id, name, lms_type, lms_clientname, active, integration_active)
VALUES
    (9711, 11, 'e2e-exam-create-assessment-tool', 'MOCKUP', 'e2e-client', 1, 0);

INSERT INTO exam_template
(id, institution_id, configuration_template_id, name, description, exam_type, supporter, indicator_templates, institutional_default, lms_integration, client_configuration_id)
VALUES
    (9701, 11, NULL, 'e2e-exam-create-template', 'Exam template for the exam create e2e specs', 'MANAGED', 'test-main', NULL, 0, 0, NULL);

INSERT INTO additional_attributes (entity_type, entity_id, name, value)
VALUES
    ('EXAM_TEMPLATE', 9701, 'CLIENT_GROUP_TEMPLATES',
     '[{"id":1,"examTemplateId":9701,"name":"e2e-exam-create-group-os","type":"CLIENT_OS","clientOS":"WINDOWS","screenProctoringEnabled":false},{"id":2,"examTemplateId":9701,"name":"e2e-exam-create-group-ip","type":"IP_V4_RANGE","ipRangeStart":"10.1.0.1","ipRangeEnd":"10.1.0.50","screenProctoringEnabled":false}]');
