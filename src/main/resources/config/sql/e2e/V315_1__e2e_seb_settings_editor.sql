-- SEB settings editor e2e fixtures (GUI full spec 13.1-seb-settings-editor), under the shared base
-- institution 11 ('sebserv'): one exam template or exam per flow, so the specs that change SEB
-- settings never share one. Builds on V304_1 (templates) and V306_1 / V310_1 (exams: owner and
-- supporter 'test-main', the inactive MOCKUP assessment tool 9102 from V240, which the exam update
-- task skips). The names share the token 'e2e-settings-editor', which no other seed or spec uses.
--
--   9293  template  changes on two tabs, published
--   9294  template  a change, undone
--   9295  template  a change published, then another one undone
--   9296  template  a URL filter rule added, published, deleted, published
--   9297  exam      changes on two tabs and a URL filter rule added, published, the rule deleted,
--                   published                               UP_COMING  on 9102
--   9298  exam      a change, undone                        UP_COMING  on 9102
--
-- Their SEB settings aren't seeded: the values are a big aggregate (one row per SEB setting), so the
-- backend creates them with SEB's default values. A template gets its configuration template on the
-- first GET of the template (ExamTemplateService.prepareForV3), an exam its exam configuration on
-- the first read of its configuration mapping (the exam detail page does that read).

INSERT INTO exam_template
(id, institution_id, configuration_template_id, name, description, exam_type, supporter, indicator_templates, institutional_default, lms_integration, client_configuration_id)
VALUES
    (9293, 11, NULL, 'e2e-settings-editor-template-publish', 'Exam template for the SEB settings editor e2e spec', 'BYOD', 'test-main', NULL, 0, 0, NULL),
    (9294, 11, NULL, 'e2e-settings-editor-template-undo', 'Exam template for the SEB settings editor e2e spec', 'BYOD', 'test-main', NULL, 0, 0, NULL),
    (9295, 11, NULL, 'e2e-settings-editor-template-publish-undo', 'Exam template for the SEB settings editor e2e spec', 'BYOD', 'test-main', NULL, 0, 0, NULL),
    (9296, 11, NULL, 'e2e-settings-editor-template-rules', 'Exam template for the SEB settings editor e2e spec', 'BYOD', 'test-main', NULL, 0, 0, NULL);

INSERT INTO exam
(id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys,
 status, lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified,
 quiz_name, quiz_start_time, quiz_end_time, lms_available, followup_id, exclude_from_deletion)
VALUES
    (9297, 11, 9102, 'e2e-settings-editor-exam-publish-quiz', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-settings-editor-exam-publish', '2099-11-01 12:00:00', '2099-11-01 14:00:00', 1, NULL, 0),
    (9298, 11, 9102, 'e2e-settings-editor-exam-undo-quiz', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-settings-editor-exam-undo', '2099-11-02 12:00:00', '2099-11-02 14:00:00', 1, NULL, 0);
