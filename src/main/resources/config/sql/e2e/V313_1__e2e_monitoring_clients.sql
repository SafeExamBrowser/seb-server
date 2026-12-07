-- Monitoring clients table e2e fixtures (GUI full specs 7.3-monitoring-clients and
-- 7.4-monitoring-client-detail), under the shared base institution 11 ('sebserv'). Builds on V312_1's
-- conventions (owner and supporter 'test-main', the inactive MOCKUP assessment tool 9102 from V240,
-- which the exam update task skips; start times around noon UTC) and keeps clear of the tokens of
-- the other seeds ('e2e-exam-list', 'e2e-monitoring-list', 'e2e-analyze-list',
-- 'e2e-monitoring-overview', 'e2e-monitoring-quit-all', 'e2e-monitoring-ask', 'e2e-exam-detail',
-- 'e2e-exam-create', 'e2e-exam-seb-', 'e2e-exam-client-groups', 'e2e-exam-group-',
-- 'e2e-exam-download-', 'e2e-exam-active-clients').
--
--   9211  'e2e-monitoring-clients'       RUNNING  a client connection in every state the database
--                                                 holds, an IP range client group and a raised
--                                                 hand (read-only)
--   9212  'e2e-monitoring-bulk-actions'  RUNNING  two connections per bulk action (lock, quit,
--                                                 unlock, cancel) and one per action of the client
--                                                 detail page (lock, quit, mark cancelled); each
--                                                 spec acts on its own connections only
--
-- Rows only, no live SEB client, so nothing pings. Without a ping indicator of its own an exam gets
-- the backend's hidden one, which marks every connecting and connected client MISSING about 5 s
-- after the exam session cache loaded it (V312_1's exams). Both exams here have a LAST_PING
-- indicator without thresholds instead: it never reaches an incident, so the connections keep the
-- state they are seeded with, and the lock and quit actions stay available for them. Other effects
-- of having no SEB client:
--   - lock and quit register a SEB_FORCE_LOCK_SCREEN or SEB_QUIT instruction that no client picks
--     up, so the connections stay as they are (the specs check the instruction in the user activity
--     log);
--   - a pending lock screen or raised hand is a client_notification row (event type 6 NOTIFICATION,
--     notification type 1 LOCK_SCREEN or 2 RAISE_HAND), as if the client had sent it; unlock
--     confirms the lock screen notifications, which ends them;
--   - cancel marks the closed connections DISABLED.
--
-- The IP range group of 9211 holds the connections in 10.15.0.1-10.15.0.50 (requested, ready,
-- active-1). The client connections' ask column is the app signature key hash that SEB Server stored
-- when the client connected; every connection has one, as a connection without one would show up as
-- a key of its own in the overview.
--
-- The ids start at 9211: every 9xxx hundred is some seed's, and V302_1 uses only 9201 of this one.

INSERT INTO exam
(id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys,
 status, lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified,
 quiz_name, quiz_start_time, quiz_end_time, lms_available, followup_id, exclude_from_deletion)
VALUES
    (9211, 11, 9102, 'e2e-monitoring-clients-quiz', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-monitoring-clients', '2020-07-04 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0),
    (9212, 11, 9102, 'e2e-monitoring-bulk-actions-quiz', 'test-main', 'test-main', 'BYOD', NULL,
     NULL, 'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-monitoring-bulk-actions', '2020-07-05 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0);

-- no thresholds: a ping indicator without them never reaches an incident (Indicator.initDataMap)
INSERT INTO indicator (id, exam_id, type, name, color, icon, tags)
VALUES
    (9213, 9211, 'LAST_PING', 'e2e-monitoring-clients-ping', 'b4b4b4', NULL, NULL),
    (9214, 9212, 'LAST_PING', 'e2e-monitoring-bulk-actions-ping', 'b4b4b4', NULL, NULL);

INSERT INTO client_group (id, exam_id, name, type, color, icon, data)
VALUES
    (9215, 9211, 'e2e-monitoring-clients-room', 'IP_V4_RANGE', NULL, NULL, '10.15.0.1|10.15.0.50');

-- creation_time is epoch milliseconds: 2020-07-04 and 2020-07-05 12:00 UTC
INSERT INTO client_connection
(id, institution_id, exam_id, status, connection_token, exam_user_session_id, client_address,
 virtual_client_address, creation_time, client_os_name, client_version, ask)
VALUES
    (9221, 11, 9211, 'CONNECTION_REQUESTED', 'e2e-monitoring-clients-connection-requested',
     'e2e-monitoring-clients-requested', '10.15.0.1', NULL, 1593864000000,
     'Windows 11', '3.9.0', 'e2e-monitoring-clients-key'),
    (9222, 11, 9211, 'READY', 'e2e-monitoring-clients-connection-ready',
     'e2e-monitoring-clients-ready', '10.15.0.2', NULL, 1593864000000,
     'Windows 11', '3.9.0', 'e2e-monitoring-clients-key'),
    (9223, 11, 9211, 'ACTIVE', 'e2e-monitoring-clients-connection-active-1',
     'e2e-monitoring-clients-active-1', '10.15.0.3', NULL, 1593864000000,
     'Windows 11', '3.9.0', 'e2e-monitoring-clients-key'),
    (9224, 11, 9211, 'ACTIVE', 'e2e-monitoring-clients-connection-active-2',
     'e2e-monitoring-clients-active-2', '10.15.1.4', NULL, 1593864000000,
     'macOS 15', '3.6.0', 'e2e-monitoring-clients-key'),
    (9225, 11, 9211, 'CLOSED', 'e2e-monitoring-clients-connection-closed',
     'e2e-monitoring-clients-closed', '10.15.1.5', NULL, 1593864000000,
     'Windows 11', '3.9.0', 'e2e-monitoring-clients-key'),
    (9226, 11, 9211, 'DISABLED', 'e2e-monitoring-clients-connection-disabled',
     'e2e-monitoring-clients-disabled', '10.15.1.6', NULL, 1593864000000,
     'Windows 11', '3.9.0', 'e2e-monitoring-clients-key'),
    (9231, 11, 9212, 'ACTIVE', 'e2e-monitoring-bulk-actions-connection-lock-1',
     'e2e-monitoring-bulk-actions-lock-1', '10.16.0.1', NULL, 1593950400000,
     'Windows 11', '3.9.0', 'e2e-monitoring-bulk-actions-key'),
    (9232, 11, 9212, 'ACTIVE', 'e2e-monitoring-bulk-actions-connection-lock-2',
     'e2e-monitoring-bulk-actions-lock-2', '10.16.0.2', NULL, 1593950400000,
     'Windows 11', '3.9.0', 'e2e-monitoring-bulk-actions-key'),
    (9233, 11, 9212, 'ACTIVE', 'e2e-monitoring-bulk-actions-connection-quit-1',
     'e2e-monitoring-bulk-actions-quit-1', '10.16.0.3', NULL, 1593950400000,
     'Windows 11', '3.9.0', 'e2e-monitoring-bulk-actions-key'),
    (9234, 11, 9212, 'READY', 'e2e-monitoring-bulk-actions-connection-quit-2',
     'e2e-monitoring-bulk-actions-quit-2', '10.16.0.4', NULL, 1593950400000,
     'Windows 11', '3.9.0', 'e2e-monitoring-bulk-actions-key'),
    (9235, 11, 9212, 'ACTIVE', 'e2e-monitoring-bulk-actions-connection-unlock-1',
     'e2e-monitoring-bulk-actions-unlock-1', '10.16.0.5', NULL, 1593950400000,
     'Windows 11', '3.9.0', 'e2e-monitoring-bulk-actions-key'),
    (9236, 11, 9212, 'ACTIVE', 'e2e-monitoring-bulk-actions-connection-unlock-2',
     'e2e-monitoring-bulk-actions-unlock-2', '10.16.0.6', NULL, 1593950400000,
     'Windows 11', '3.9.0', 'e2e-monitoring-bulk-actions-key'),
    (9237, 11, 9212, 'CLOSED', 'e2e-monitoring-bulk-actions-connection-cancel-1',
     'e2e-monitoring-bulk-actions-cancel-1', '10.16.0.7', NULL, 1593950400000,
     'Windows 11', '3.9.0', 'e2e-monitoring-bulk-actions-key'),
    (9238, 11, 9212, 'CLOSED', 'e2e-monitoring-bulk-actions-connection-cancel-2',
     'e2e-monitoring-bulk-actions-cancel-2', '10.16.0.8', NULL, 1593950400000,
     'Windows 11', '3.9.0', 'e2e-monitoring-bulk-actions-key'),
    (9241, 11, 9212, 'ACTIVE', 'e2e-monitoring-bulk-actions-connection-detail-lock',
     'e2e-monitoring-bulk-actions-detail-lock', '10.16.1.1', NULL, 1593950400000,
     'Windows 11', '3.9.0', 'e2e-monitoring-bulk-actions-key'),
    (9242, 11, 9212, 'ACTIVE', 'e2e-monitoring-bulk-actions-connection-detail-quit',
     'e2e-monitoring-bulk-actions-detail-quit', '10.16.1.2', NULL, 1593950400000,
     'Windows 11', '3.9.0', 'e2e-monitoring-bulk-actions-key'),
    (9243, 11, 9212, 'CLOSED', 'e2e-monitoring-bulk-actions-connection-detail-cancel',
     'e2e-monitoring-bulk-actions-detail-cancel', '10.16.1.3', NULL, 1593950400000,
     'Windows 11', '3.9.0', 'e2e-monitoring-bulk-actions-key');

-- value is the notification's id on the client side, which a confirmation sends back to SEB
INSERT INTO client_notification (id, client_connection_id, event_type, notification_type, value, text)
VALUES
    (9251, 9224, 6, 2, 1, 'e2e-monitoring-clients-raise-hand'),
    (9252, 9235, 6, 1, 1, 'e2e-monitoring-bulk-actions-lock-screen-1'),
    (9253, 9236, 6, 1, 1, 'e2e-monitoring-bulk-actions-lock-screen-2');
