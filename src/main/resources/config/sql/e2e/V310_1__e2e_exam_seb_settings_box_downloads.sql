-- Exam connection download and active SEB client e2e fixtures (GUI full spec 6.4-exam-detail, N to
-- P), under the shared base institution 11 ('sebserv'). Builds on V305_1's conventions (owner and
-- supporter 'test-main', the inactive MOCKUP assessment tool 9102 from V240, which the exam update
-- task skips) and keeps clear of the tokens 'e2e-exam-list', 'e2e-exam-detail', 'e2e-exam-create',
-- 'e2e-exam-seb-', 'e2e-exam-client-groups' and 'e2e-exam-group-'.
--
--   9311  download from the dialog               UP_COMING  on 9102, no default connection
--                                                           configuration
--   9312  download of the default configuration  UP_COMING  on 9102; the spec sets its default
--   9313  active SEB clients                     UP_COMING  on 9102, two active SEB client
--                                                           connections (read-only)
--
-- The connection configurations to download aren't seeded: a download holds the configuration's
-- client credentials, which the backend stores encrypted with a secret of its installation, so a
-- seeded configuration downloads as an empty file (V230's do). The specs create theirs through the
-- REST API, and set 9312's default connection configuration, which an exam otherwise gets from its
-- exam template when it is created.
--
-- The SEB settings box counts an exam's client connections in status ACTIVE; 9321 and 9322 stand in
-- for two connected SEB clients. No session task touches them: those run for running exams only.

INSERT INTO exam
(id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys,
 status, lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified,
 quiz_name, quiz_start_time, quiz_end_time, lms_available, followup_id, exclude_from_deletion)
VALUES
    (9311, 11, 9102, 'e2e-exam-download-dialog-quiz', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-download-dialog', '2099-10-01 12:00:00', '2099-10-01 14:00:00', 1, NULL, 0),
    (9312, 11, 9102, 'e2e-exam-download-default-quiz', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-download-default', '2099-10-02 12:00:00', '2099-10-02 14:00:00', 1, NULL, 0),
    (9313, 11, 9102, 'e2e-exam-active-clients-quiz', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-active-clients', '2099-10-03 12:00:00', '2099-10-03 14:00:00', 1, NULL, 0);

INSERT INTO client_connection
(id, institution_id, exam_id, status, connection_token, exam_user_session_id, client_address,
 virtual_client_address, creation_time)
VALUES
    (9321, 11, 9313, 'ACTIVE', 'e2e-exam-active-clients-connection-1', 'e2e-exam-active-clients-user-1',
     '10.4.0.1', NULL, 1773070766921),
    (9322, 11, 9313, 'ACTIVE', 'e2e-exam-active-clients-connection-2', 'e2e-exam-active-clients-user-2',
     '10.4.0.2', NULL, 1773070766921);
