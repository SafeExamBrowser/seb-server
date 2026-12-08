-- Monitoring overview e2e fixtures (GUI full spec 7.2-monitoring-overview), under the shared base
-- institution 11 ('sebserv'). Builds on V305_1's conventions (owner and supporter 'test-main', the
-- inactive MOCKUP assessment tool 9102 from V240, which the exam update task skips; start times
-- around noon UTC) and keeps clear of the tokens of the other seeds ('e2e-exam-list',
-- 'e2e-monitoring-list', 'e2e-analyze-list', 'e2e-exam-detail', 'e2e-exam-create', 'e2e-exam-seb-',
-- 'e2e-exam-client-groups', 'e2e-exam-group-', 'e2e-exam-download-', 'e2e-exam-active-clients').
--
--   9451  'e2e-monitoring-overview'  RUNNING  client connections in every state the database holds,
--                                             a battery and a WLAN indicator, an IP range client
--                                             group and one app signature key (read-only)
--   9452  'e2e-monitoring-quit-all'  RUNNING  two active connections; the spec quits all of them
--   9453  'e2e-monitoring-ask'       RUNNING  two app signature keys, one granted; the spec grants
--                                             the other one and removes the grant of the first
--
-- Rows only, no live SEB client: the connections never ping, so
--   - the backend's default ping indicator marks every CONNECTION_REQUESTED, READY and ACTIVE
--     connection MISSING about 5 s after the exam session cache loaded it, and from then on for
--     good; CLOSED and DISABLED connections stay as seeded;
--   - the indicators have no values, so they count no incidents or warnings;
--   - quit all registers a SEB_QUIT instruction that no client picks up, so the connections stay
--     as they are (the spec checks the instruction in the user activity log).
--
-- Overview counts of 9451 once settled: MISSING 4, CLOSED 1, DISABLED 1, total 6 (seeded:
-- CONNECTION_REQUESTED 1, READY 1, ACTIVE 2, CLOSED 1, DISABLED 1). Its client group holds the
-- connections in 10.12.0.1-10.12.0.50 (requested, ready, active-1) and counts the ready and the
-- active one (2) as its active clients: that count goes by the seeded state, not by the pings.
--
-- The client connections' ask column is the app signature key hash that SEB Server stored when the
-- client connected; a grant copies it into seb_security_key_registry. Every connection has one, as a
-- connection without one would show up as a key of its own.
--
-- The ids start at 9451: every 9xxx hundred is some seed's, and 94xx is used up to 9443 (V304_1,
-- V311_1).

INSERT INTO exam
(id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys,
 status, lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified,
 quiz_name, quiz_start_time, quiz_end_time, lms_available, followup_id, exclude_from_deletion)
VALUES
    (9451, 11, 9102, 'e2e-monitoring-overview-quiz', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-monitoring-overview', '2020-07-01 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0),
    (9452, 11, 9102, 'e2e-monitoring-quit-all-quiz', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-monitoring-quit-all', '2020-07-02 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0),
    (9453, 11, 9102, 'e2e-monitoring-ask-quiz', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'RUNNING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-monitoring-ask', '2020-07-03 12:00:00', '2099-12-31 12:00:00', 1, NULL, 0);

INSERT INTO indicator (id, exam_id, type, name, color, icon, tags)
VALUES
    (9455, 9451, 'BATTERY_STATUS', 'e2e-monitoring-overview-battery', 'b4b4b4', NULL, NULL),
    (9456, 9451, 'WLAN_STATUS', 'e2e-monitoring-overview-wlan', 'b4b4b4', NULL, NULL);

INSERT INTO threshold (id, indicator_id, value, color)
VALUES
    (9457, 9455, 25.0000, 'ff0000'),
    (9458, 9455, 50.0000, 'ffff00'),
    (9459, 9456, 25.0000, 'ff0000'),
    (9460, 9456, 50.0000, 'ffff00');

INSERT INTO client_group (id, exam_id, name, type, color, icon, data)
VALUES
    (9454, 9451, 'e2e-monitoring-overview-room', 'IP_V4_RANGE', NULL, NULL, '10.12.0.1|10.12.0.50');

-- creation_time is epoch milliseconds: 2020-07-01 12:00 UTC
INSERT INTO client_connection
(id, institution_id, exam_id, status, connection_token, exam_user_session_id, client_address,
 virtual_client_address, creation_time, client_os_name, client_version, ask)
VALUES
    (9461, 11, 9451, 'CONNECTION_REQUESTED', 'e2e-monitoring-overview-connection-requested',
     'e2e-monitoring-overview-requested', '10.12.0.1', NULL, 1593604800000,
     'Windows 11', '3.9.0', 'e2e-monitoring-overview-key'),
    (9462, 11, 9451, 'READY', 'e2e-monitoring-overview-connection-ready',
     'e2e-monitoring-overview-ready', '10.12.0.2', NULL, 1593604800000,
     'Windows 11', '3.9.0', 'e2e-monitoring-overview-key'),
    (9463, 11, 9451, 'ACTIVE', 'e2e-monitoring-overview-connection-active-1',
     'e2e-monitoring-overview-active-1', '10.12.0.3', NULL, 1593604800000,
     'Windows 11', '3.9.0', 'e2e-monitoring-overview-key'),
    (9464, 11, 9451, 'ACTIVE', 'e2e-monitoring-overview-connection-active-2',
     'e2e-monitoring-overview-active-2', '10.12.1.4', NULL, 1593604800000,
     'Windows 11', '3.9.0', 'e2e-monitoring-overview-key'),
    (9465, 11, 9451, 'CLOSED', 'e2e-monitoring-overview-connection-closed',
     'e2e-monitoring-overview-closed', '10.12.1.5', NULL, 1593604800000,
     'Windows 11', '3.9.0', 'e2e-monitoring-overview-key'),
    (9466, 11, 9451, 'DISABLED', 'e2e-monitoring-overview-connection-disabled',
     'e2e-monitoring-overview-disabled', '10.12.1.6', NULL, 1593604800000,
     'Windows 11', '3.9.0', 'e2e-monitoring-overview-key'),
    (9471, 11, 9452, 'ACTIVE', 'e2e-monitoring-quit-all-connection-1',
     'e2e-monitoring-quit-all-1', '10.13.0.1', NULL, 1593691200000,
     'Windows 11', '3.9.0', 'e2e-monitoring-quit-all-key'),
    (9472, 11, 9452, 'ACTIVE', 'e2e-monitoring-quit-all-connection-2',
     'e2e-monitoring-quit-all-2', '10.13.0.2', NULL, 1593691200000,
     'Windows 11', '3.9.0', 'e2e-monitoring-quit-all-key'),
    (9481, 11, 9453, 'ACTIVE', 'e2e-monitoring-ask-connection-1',
     'e2e-monitoring-ask-1', '10.14.0.1', NULL, 1593777600000,
     'Windows 11', '3.9.0', 'e2e-monitoring-ask-key-not-granted'),
    (9482, 11, 9453, 'ACTIVE', 'e2e-monitoring-ask-connection-2',
     'e2e-monitoring-ask-2', '10.14.0.2', NULL, 1593777600000,
     'Windows 11', '3.9.0', 'e2e-monitoring-ask-key-not-granted'),
    (9483, 11, 9453, 'ACTIVE', 'e2e-monitoring-ask-connection-3',
     'e2e-monitoring-ask-3', '10.14.0.3', NULL, 1593777600000,
     'macOS 15', '3.6.0', 'e2e-monitoring-ask-key-granted');

INSERT INTO seb_security_key_registry
(id, institution_id, key_type, key_value, tag, exam_id, exam_template_id)
VALUES
    (9486, 11, 'APP_SIGNATURE_KEY', 'e2e-monitoring-ask-key-granted', 'e2e-monitoring-ask-tag',
     9453, NULL);
