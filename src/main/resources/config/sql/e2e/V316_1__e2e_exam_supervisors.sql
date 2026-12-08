-- Exam e2e fixture for the GUI full spec 6.4-exam-detail's supervisors edit (issue 16): its own exam,
-- so no other spec changes it. Follows V306_1 (institution 11, owner 'test-main', a far future time
-- for a stable UP_COMING status, no exam configuration, keeps clear of 'e2e-exam-list').
--
--   9608  supervisors edit  UP_COMING  without an assessment tool (an exam with URL), supervised by
--                                      'test-main' only; the spec adds 'create-tests' (V200)

INSERT INTO exam
(id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys,
 status, lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified,
 quiz_name, quiz_start_time, quiz_end_time, lms_available, followup_id, exclude_from_deletion)
VALUES
    (9608, 11, NULL, 'e2e-exam-detail-quiz-supervisors', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-detail-supervisors', '2099-07-08 12:00:00', '2099-07-08 14:00:00', 1, NULL, 0);

INSERT INTO additional_attributes (entity_type, entity_id, name, value)
VALUES
    ('EXAM', 9608, 'quiz_start_url', 'https://example.org/e2e-exam-detail-supervisors');
