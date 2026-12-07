-- Monitoring and analyze list e2e fixtures (GUI full specs 7.1-monitoring-list and 8.1-analyze-list),
-- under the shared base institution 11 ('sebserv'). Read-only.
--
-- The lists' search, filters and sort run on V305_1's exams (token 'e2e-exam-list': running and test
-- run in the monitoring list, finished and archived in the analyze list). V305_1 has fewer than five
-- of each, so these exams give each list a second page at page_size 5, and the analyze list an exam
-- whose SEB client log export has content. Builds on V305_1's conventions (owner and supporter
-- 'test-main', the inactive MOCKUP assessment tool 9102 from V240, which the exam update task skips;
-- start times around noon UTC, no two at the same time) and keeps clear of the tokens of the other
-- seeds ('e2e-exam-list', 'e2e-exam-detail', 'e2e-exam-create', 'e2e-exam-seb-',
-- 'e2e-exam-client-groups', 'e2e-exam-group-', 'e2e-exam-download-', 'e2e-exam-active-clients').
--
--   9411-9416  'e2e-monitoring-list-01'..'-06'  RUNNING   (start in the past, end far in the future)
--   9421-9426  'e2e-analyze-list-01'..'-06'     FINISHED  (start and end in the past)
--
-- 9421 has screen proctoring enabled (the analyze list offers its screen proctoring search) and one
-- closed SEB client connection (9431) with three logged events (9441-9443), which its log export
-- lists. No session task touches them: those run for running exams only.
--
-- The ids start at 9411: every 9xxx hundred is some seed's, and V304_1 uses only 9401-9403 of this
-- one, for configuration nodes.

INSERT INTO exam
(id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys,
 status, lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified,
 quiz_name, quiz_start_time, quiz_end_time, lms_available, followup_id, exclude_from_deletion)
VALUES
    (9411, 11, 9102, 'e2e-monitoring-list-quiz-01', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-monitoring-list-01', '2020-05-01 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0),
    (9412, 11, 9102, 'e2e-monitoring-list-quiz-02', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-monitoring-list-02', '2020-05-02 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0),
    (9413, 11, 9102, 'e2e-monitoring-list-quiz-03', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-monitoring-list-03', '2020-05-03 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0),
    (9414, 11, 9102, 'e2e-monitoring-list-quiz-04', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-monitoring-list-04', '2020-05-04 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0),
    (9415, 11, 9102, 'e2e-monitoring-list-quiz-05', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-monitoring-list-05', '2020-05-05 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0),
    (9416, 11, 9102, 'e2e-monitoring-list-quiz-06', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-monitoring-list-06', '2020-05-06 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0),
    (9421, 11, 9102, 'e2e-analyze-list-quiz-01', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'FINISHED', 0, 0, NULL, 1, NULL, NULL,
     'e2e-analyze-list-01', '2020-06-01 12:00:00', '2020-06-01 14:00:00', 1, NULL, 0),
    (9422, 11, 9102, 'e2e-analyze-list-quiz-02', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'FINISHED', 0, 0, NULL, 1, NULL, NULL,
     'e2e-analyze-list-02', '2020-06-02 12:00:00', '2020-06-02 14:00:00', 1, NULL, 0),
    (9423, 11, 9102, 'e2e-analyze-list-quiz-03', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'FINISHED', 0, 0, NULL, 1, NULL, NULL,
     'e2e-analyze-list-03', '2020-06-03 12:00:00', '2020-06-03 14:00:00', 1, NULL, 0),
    (9424, 11, 9102, 'e2e-analyze-list-quiz-04', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'FINISHED', 0, 0, NULL, 1, NULL, NULL,
     'e2e-analyze-list-04', '2020-06-04 12:00:00', '2020-06-04 14:00:00', 1, NULL, 0),
    (9425, 11, 9102, 'e2e-analyze-list-quiz-05', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'FINISHED', 0, 0, NULL, 1, NULL, NULL,
     'e2e-analyze-list-05', '2020-06-05 12:00:00', '2020-06-05 14:00:00', 1, NULL, 0),
    (9426, 11, 9102, 'e2e-analyze-list-quiz-06', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'FINISHED', 0, 0, NULL, 1, NULL, NULL,
     'e2e-analyze-list-06', '2020-06-06 12:00:00', '2020-06-06 14:00:00', 1, NULL, 0);

INSERT INTO additional_attributes (entity_type, entity_id, name, value)
VALUES
    ('EXAM', 9421, 'enableScreenProctoring', 'true');

INSERT INTO client_connection
(id, institution_id, exam_id, status, connection_token, exam_user_session_id, client_address,
 virtual_client_address, creation_time)
VALUES
    (9431, 11, 9421, 'CLOSED', 'e2e-analyze-export-connection', 'e2e-analyze-export-user',
     '10.5.0.1', NULL, 1591012800000);

-- client_time and server_time are epoch milliseconds: 2020-06-01 12:10, 12:20 and 12:30 UTC.
-- type: 2 INFO_LOG, 3 WARN_LOG, 4 ERROR_LOG (ClientEvent.EventType)
INSERT INTO client_event
(id, client_connection_id, type, client_time, server_time, numeric_value, text)
VALUES
    (9441, 9431, 2, 1591013400000, 1591013400000, NULL, 'e2e-analyze-export-info'),
    (9442, 9431, 3, 1591014000000, 1591014000000, NULL, 'e2e-analyze-export-warning'),
    (9443, 9431, 4, 1591014600000, 1591014600000, NULL, 'e2e-analyze-export-error');
