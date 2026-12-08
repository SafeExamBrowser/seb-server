-- Exam e2e fixtures (GUI full specs 6.1-exam-list and 9.1-archive-list): the exam seed later slices
-- build on. Read-only: specs that change an exam add exams of their own.
--
-- All exams belong to the shared base institution 11 ('sebserv') and share the search token
-- 'e2e-exam-list', so a search for it lists exactly these rows (11 of them: more than one page at
-- page_size 5).
--
-- They sit on the inactive MOCKUP assessment tool 9102 from V240. The exam update task skips the
-- exams of an inactive LMS setup, so it never rewrites their quiz data or LMS availability.
--
-- The times give a stable status: the exam update task leaves an exam alone while its status
-- matches its times (up-coming / test run: start far in the future; running: start in the past,
-- end far in the future; finished: both in the past; archived exams are never updated). Start times
-- are around noon UTC, so the start-date filter finds them on the same calendar day in every
-- practical time zone, and no two exams start at the same time.
--
--   9501, 9502, 9511  UP_COMING  (9501 and 9511 start on 2099-06-15, 9502 the day after)
--   9503              TEST_RUN
--   9504, 9505        RUNNING
--   9506, 9507        FINISHED
--   9508, 9509        ARCHIVED   (9508 is excluded from deletion)
--   9510              FINISHED, inactive: the exam list asks for active exams only, the archive list
--                     lists it

INSERT INTO exam
(id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys,
 status, lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified,
 quiz_name, quiz_start_time, quiz_end_time, lms_available, followup_id, exclude_from_deletion)
VALUES
    (9501, 11, 9102, 'e2e-exam-list-quiz-01', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-list-01', '2099-06-15 12:00:00', '2099-06-15 14:00:00', 1, NULL, 0),
    (9502, 11, 9102, 'e2e-exam-list-quiz-02', 'test-main', 'test-main', 'MANAGED', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-list-02', '2099-06-16 12:00:00', '2099-06-16 14:00:00', 1, NULL, 0),
    (9503, 11, 9102, 'e2e-exam-list-quiz-03', 'test-main', 'test-main', 'VDI', NULL, NULL,
     'TEST_RUN', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-list-03', '2099-06-17 12:00:00', '2099-06-17 14:00:00', 1, NULL, 0),
    (9504, 11, 9102, 'e2e-exam-list-quiz-04', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-list-04', '2020-01-10 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0),
    (9505, 11, 9102, 'e2e-exam-list-quiz-05', 'test-main', 'test-main', 'UNDEFINED', NULL, NULL,
     'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-list-05', '2020-01-11 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0),
    (9506, 11, 9102, 'e2e-exam-list-quiz-06', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'FINISHED', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-list-06', '2020-02-10 12:00:00', '2020-02-10 14:00:00', 1, NULL, 0),
    (9507, 11, 9102, 'e2e-exam-list-quiz-07', 'test-main', 'test-main', 'MANAGED', NULL, NULL,
     'FINISHED', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-list-07', '2020-02-11 12:00:00', '2020-02-11 14:00:00', 1, NULL, 0),
    (9508, 11, 9102, 'e2e-exam-list-quiz-08', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'ARCHIVED', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-list-08', '2020-03-10 12:00:00', '2020-03-10 14:00:00', 1, NULL, 1),
    (9509, 11, 9102, 'e2e-exam-list-quiz-09', 'test-main', 'test-main', 'VDI', NULL, NULL,
     'ARCHIVED', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-list-09', '2020-03-11 12:00:00', '2020-03-11 14:00:00', 1, NULL, 0),
    (9510, 11, 9102, 'e2e-exam-list-quiz-10', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'FINISHED', 0, 0, NULL, 0, NULL, NULL,
     'e2e-exam-list-10', '2020-04-10 12:00:00', '2020-04-10 14:00:00', 1, NULL, 0),
    (9511, 11, 9102, 'e2e-exam-list-quiz-11', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-list-11', '2099-06-15 13:00:00', '2099-06-15 15:00:00', 1, NULL, 0);
