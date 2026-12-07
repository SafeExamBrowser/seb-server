-- Monitoring single connection e2e fixtures (GUI full spec 7.4-monitoring-client-detail), under the
-- shared base institution 11 ('sebserv'). Builds on V313_1's conventions (owner and supporter
-- 'test-main', the inactive MOCKUP assessment tool 9102 from V240, which the exam update task skips;
-- start times around noon UTC; a LAST_PING indicator without thresholds) and keeps clear of the
-- tokens of the other seeds ('e2e-exam-list', 'e2e-monitoring-list', 'e2e-analyze-list',
-- 'e2e-monitoring-overview', 'e2e-monitoring-quit-all', 'e2e-monitoring-ask',
-- 'e2e-monitoring-clients', 'e2e-monitoring-bulk-actions', 'e2e-exam-detail', 'e2e-exam-create',
-- 'e2e-exam-seb-', 'e2e-exam-client-groups', 'e2e-exam-group-', 'e2e-exam-download-',
-- 'e2e-exam-active-clients').
--
--   9261  'e2e-monitoring-connection'  RUNNING  three active connections with a raised hand and a
--                                               pending lock screen each:
--     9271  'e2e-monitoring-connection-detail'       in the IP range group 9263, with twelve client
--                                                    events (read-only)
--     9272  'e2e-monitoring-connection-raise-hand'   the spec confirms its raised hand
--     9273  'e2e-monitoring-connection-lock-screen'  the spec confirms (unlocks) its lock screen
--
-- Rows only, no live SEB client, so nothing pings. The LAST_PING indicator without thresholds never
-- reaches an incident, so the connections stay ACTIVE (no MISSING) and keep their notifications. A
-- pending notification is a client_notification row (event type 6 NOTIFICATION, notification type 1
-- LOCK_SCREEN or 2 RAISE_HAND), as if the client had sent it. Confirming one sets its event type to 7
-- NOTIFICATION_CONFIRMED and registers a NOTIFICATION_CONFIRM instruction that no client picks up.
--
-- The client events of 9271 are one a minute from 2020-07-06 12:01 UTC on (server time; the client
-- time is half a second earlier): 'e2e-monitoring-connection-log-01' to '-log-12', in turn an info,
-- a warning and an error log, so every third one (03, 06, 09, 12) is an error. Their numeric value
-- is their number.
--
-- The ids start at 9261: every 9xxx hundred is some seed's, and 92xx is used up to 9253 (V302_1,
-- V313_1).

INSERT INTO exam
(id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys,
 status, lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified,
 quiz_name, quiz_start_time, quiz_end_time, lms_available, followup_id, exclude_from_deletion)
VALUES
    (9261, 11, 9102, 'e2e-monitoring-connection-quiz', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-monitoring-connection', '2020-07-06 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0);

-- no thresholds: a ping indicator without them never reaches an incident (Indicator.initDataMap)
INSERT INTO indicator (id, exam_id, type, name, color, icon, tags)
VALUES
    (9262, 9261, 'LAST_PING', 'e2e-monitoring-connection-ping', 'b4b4b4', NULL, NULL);

INSERT INTO client_group (id, exam_id, name, type, color, icon, data)
VALUES
    (9263, 9261, 'e2e-monitoring-connection-room', 'IP_V4_RANGE', NULL, NULL,
     '10.17.0.1|10.17.0.50');

-- creation_time is epoch milliseconds: 2020-07-06 12:00 UTC
INSERT INTO client_connection
(id, institution_id, exam_id, status, connection_token, exam_user_session_id, client_address,
 virtual_client_address, creation_time, client_os_name, client_version, ask)
VALUES
    (9271, 11, 9261, 'ACTIVE', 'e2e-monitoring-connection-token-detail',
     'e2e-monitoring-connection-detail', '10.17.0.1', NULL, 1594036800000,
     'Windows 11', '3.9.0', 'e2e-monitoring-connection-key'),
    (9272, 11, 9261, 'ACTIVE', 'e2e-monitoring-connection-token-raise-hand',
     'e2e-monitoring-connection-raise-hand', '10.17.1.2', NULL, 1594036800000,
     'macOS 15', '3.6.0', 'e2e-monitoring-connection-key'),
    (9273, 11, 9261, 'ACTIVE', 'e2e-monitoring-connection-token-lock-screen',
     'e2e-monitoring-connection-lock-screen', '10.17.1.3', NULL, 1594036800000,
     'macOS 15', '3.6.0', 'e2e-monitoring-connection-key');

-- value is the notification's id on the client side, which a confirmation sends back to SEB
INSERT INTO client_notification (id, client_connection_id, event_type, notification_type, value, text)
VALUES
    (9274, 9271, 6, 2, 1, 'e2e-monitoring-connection-detail-raise-hand'),
    (9275, 9271, 6, 1, 2, 'e2e-monitoring-connection-detail-lock-screen'),
    (9276, 9272, 6, 2, 1, 'e2e-monitoring-connection-raise-hand-raise-hand'),
    (9277, 9272, 6, 1, 2, 'e2e-monitoring-connection-raise-hand-lock-screen'),
    (9278, 9273, 6, 2, 1, 'e2e-monitoring-connection-lock-screen-raise-hand'),
    (9279, 9273, 6, 1, 2, 'e2e-monitoring-connection-lock-screen-lock-screen');

-- type: 2 INFO_LOG, 3 WARN_LOG, 4 ERROR_LOG; client_time and server_time are epoch milliseconds
INSERT INTO client_event (id, client_connection_id, type, client_time, server_time, numeric_value, text)
VALUES
    (9281, 9271, 2, 1594036859500, 1594036860000, 1, 'e2e-monitoring-connection-log-01'),
    (9282, 9271, 3, 1594036919500, 1594036920000, 2, 'e2e-monitoring-connection-log-02'),
    (9283, 9271, 4, 1594036979500, 1594036980000, 3, 'e2e-monitoring-connection-log-03'),
    (9284, 9271, 2, 1594037039500, 1594037040000, 4, 'e2e-monitoring-connection-log-04'),
    (9285, 9271, 3, 1594037099500, 1594037100000, 5, 'e2e-monitoring-connection-log-05'),
    (9286, 9271, 4, 1594037159500, 1594037160000, 6, 'e2e-monitoring-connection-log-06'),
    (9287, 9271, 2, 1594037219500, 1594037220000, 7, 'e2e-monitoring-connection-log-07'),
    (9288, 9271, 3, 1594037279500, 1594037280000, 8, 'e2e-monitoring-connection-log-08'),
    (9289, 9271, 4, 1594037339500, 1594037340000, 9, 'e2e-monitoring-connection-log-09'),
    (9290, 9271, 2, 1594037399500, 1594037400000, 10, 'e2e-monitoring-connection-log-10'),
    (9291, 9271, 3, 1594037459500, 1594037460000, 11, 'e2e-monitoring-connection-log-11'),
    (9292, 9271, 4, 1594037519500, 1594037520000, 12, 'e2e-monitoring-connection-log-12');
