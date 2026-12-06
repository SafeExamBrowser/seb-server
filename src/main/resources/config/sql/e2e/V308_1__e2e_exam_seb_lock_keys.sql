-- SEB lock and SEB keys e2e fixtures (GUI full spec 6.4-exam-detail, H and I): one exam per flow,
-- on an assessment tool of their own, under the shared base institution 11 ('sebserv'). Builds on
-- V305_1's conventions (owner and supporter 'test-main', an inactive MOCKUP tool, which the exam
-- update task skips) and keeps clear of the tokens 'e2e-exam-list', 'e2e-exam-detail' and
-- 'e2e-exam-create'.
--
-- 9811 is an inactive MOCKUP assessment tool. MOCKUP supports the SEB restriction (the SEB lock):
-- MockSEBRestrictionAPI keeps it in memory, per tool, until the backend clears its LMS template cache
-- (the exam update task does that whenever an active tool fails its connection check). A tool of
-- their own keeps the lock independent of the specs that change the shared tools.
--
--   9801  SEB lock on / off   UP_COMING  on 9811
--   9802  SEB keys edit       UP_COMING  on 9811, with one browser exam key to show and replace
--
-- Neither has an exam configuration: the backend creates the default one, and the exam
-- configuration mapping to it, on the first read of the mapping (the exam detail page does that
-- read). Its config key is part of the SEB restriction the lock applies.

INSERT INTO lms_setup (id, institution_id, name, lms_type, active, integration_active)
VALUES
    (9811, 11, 'e2e-exam-seb-lock-assessment-tool', 'MOCKUP', 0, 0);

INSERT INTO exam
(id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys,
 status, lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified,
 quiz_name, quiz_start_time, quiz_end_time, lms_available, followup_id, exclude_from_deletion)
VALUES
    (9801, 11, 9811, 'e2e-exam-seb-lock-quiz', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-seb-lock', '2099-08-01 12:00:00', '2099-08-01 14:00:00', 1, NULL, 0),
    (9802, 11, 9811, 'e2e-exam-seb-keys-quiz', 'test-main', 'test-main', 'BYOD', NULL,
     'e2e-exam-seb-keys-browser-exam-key',
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-seb-keys', '2099-08-02 12:00:00', '2099-08-02 14:00:00', 1, NULL, 0);
