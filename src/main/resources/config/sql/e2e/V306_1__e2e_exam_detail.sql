-- Exam e2e fixtures for the GUI full spec 6.4-exam-detail: one exam per flow, so the specs that
-- change an exam never share one. Builds on V305_1's conventions (institution 11, owner and
-- supporter 'test-main', the inactive MOCKUP assessment tool 9102 from V240, which the exam update
-- task skips) and keeps clear of its search token 'e2e-exam-list'.
--
-- The times give a stable status (see V305_1): up-coming / test run start far in the future,
-- finished and archived exams are long over.
--
--   9601  read                    UP_COMING  on 9102, start URL in its additional attributes
--   9602  basic settings edit     UP_COMING  without an assessment tool (an exam with URL), so name,
--                                            URL and times are editable
--   9603  encryption password     UP_COMING  on 9102
--   9604  test run on / off       UP_COMING  on 9102
--   9605  delete                  UP_COMING  without an assessment tool
--   9606  archive                 FINISHED   on 9102
--   9607  exclude from deletion   ARCHIVED   on 9102, not excluded yet
--
-- None of them has an exam configuration: the backend creates the default one, and the exam
-- configuration mapping to it, on the first read of the mapping (the exam detail page does that
-- read), like it repairs any exam without SEB settings.

INSERT INTO exam
(id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys,
 status, lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified,
 quiz_name, quiz_start_time, quiz_end_time, lms_available, followup_id, exclude_from_deletion)
VALUES
    (9601, 11, 9102, 'e2e-exam-detail-quiz-read', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-detail-read', '2099-07-01 12:00:00', '2099-07-01 14:00:00', 1, NULL, 0),
    (9602, 11, NULL, 'e2e-exam-detail-quiz-edit', 'test-main', 'test-main', 'MANAGED', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-detail-edit', '2099-07-02 12:00:00', '2099-07-02 14:00:00', 1, NULL, 0),
    (9603, 11, 9102, 'e2e-exam-detail-quiz-encrypt', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-detail-encrypt', '2099-07-03 12:00:00', '2099-07-03 14:00:00', 1, NULL, 0),
    (9604, 11, 9102, 'e2e-exam-detail-quiz-test-run', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-detail-test-run', '2099-07-04 12:00:00', '2099-07-04 14:00:00', 1, NULL, 0),
    (9605, 11, NULL, 'e2e-exam-detail-quiz-delete', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-detail-delete', '2099-07-05 12:00:00', '2099-07-05 14:00:00', 1, NULL, 0),
    (9606, 11, 9102, 'e2e-exam-detail-quiz-archive', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'FINISHED', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-detail-archive', '2020-05-10 12:00:00', '2020-05-10 14:00:00', 1, NULL, 0),
    (9607, 11, 9102, 'e2e-exam-detail-quiz-exclude', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'ARCHIVED', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-detail-exclude', '2020-05-11 12:00:00', '2020-05-11 14:00:00', 1, NULL, 0);

-- The start URL (and, for the exam with URL, the description) live in the exam's additional
-- attributes, like the exam import and the create-with-URL flow store them.
INSERT INTO additional_attributes (entity_type, entity_id, name, value)
VALUES
    ('EXAM', 9601, 'quiz_start_url', 'https://lms.example.org/e2e-exam-detail-read'),
    ('EXAM', 9602, 'quiz_start_url', 'https://example.org/e2e-exam-detail-edit'),
    ('EXAM', 9602, 'quiz_description', 'e2e exam with URL'),
    ('EXAM', 9605, 'quiz_start_url', 'https://example.org/e2e-exam-detail-delete');
