-- Client event test data for ClientEventDAOImplTest
-- Applied after schema-test.sql and data-test.sql (institutions and users)

INSERT INTO lms_setup VALUES
    (1, 1, 'lms1', 'MOCKUP', 'http://', null, null, null, null, null, null, null, null, 1, null, 0),
    (2, 2, 'lms2', 'MOCKUP', 'http://', null, null, null, null, null, null, null, null, 1, null, 0)
    ;

INSERT INTO exam VALUES
    (1, 1, 1, 'quiz1', 'user1', null, 'MANAGED', null, null, 'RUNNING', 0, 0, null, 1, null, null, 'quiz1', null, null, 1, null, 0),
    (2, 1, 1, 'quiz2', 'user1', null, 'MANAGED', null, null, 'RUNNING', 0, 0, null, 1, null, null, 'quiz2', null, null, 1, null, 0),
    (3, 2, 2, 'quiz3', 'user4', null, 'MANAGED', null, null, 'RUNNING', 0, 0, null, 1, null, null, 'quiz3', null, null, 1, null, 0)
    ;

-- id, institution_id, exam_id, status, connection_token, exam_user_session_id, client_address,
-- virtual_client_address, vdi, vdi_pair_token, creation_time, update_time,
-- screen_proctoring_group_id, screen_proctoring_group_update, remote_proctoring_room_id, remote_proctoring_room_update,
-- client_machine_name, client_os_name, client_version, security_check_granted, ask, client_version_granted
INSERT INTO client_connection VALUES
    (1, 1, 1, 'ACTIVE',               'token1', 'user-a',  '10.0.0.1', null, 0, null, 1000, 1001, null, 0, null, 0, null, null, null, null, null, null),
    (2, 1, 1, 'READY',                'token2', 'user-b',  '10.0.0.2', null, 0, null, 2000, 2001, null, 0, null, 0, null, null, null, null, null, null),
    (3, 1, 1, 'CLOSED',               'token3', 'user-c',  '10.0.0.3', null, 0, null, 3000, 3001, null, 0, null, 0, null, null, null, null, null, null),
    (4, 1, 2, 'ACTIVE',               'token4', 'other-x', '10.0.0.4', null, 0, null, 4000, 4001, null, 0, null, 0, null, null, null, null, null, null),
    (5, 2, 3, 'CONNECTION_REQUESTED', 'token5', 'user-d',  '10.0.0.5', null, 0, null, 5000, 5001, null, 0, null, 0, null, null, null, null, null, null)
    ;

-- id, client_connection_id, type, client_time, server_time, numeric_value, text
-- types: 1 DEBUG_LOG, 2 INFO_LOG, 3 WARN_LOG, 4 ERROR_LOG, 5 removed LAST_PING, 99 not defined
INSERT INTO client_event VALUES
    (1, 1, 2,  1000, 1100, 1.5,   'info text a'),
    (2, 1, 4,  2000, 2100, null,  'error text'),
    (3, 1, 5,  3000, 3100, null,  null),
    (4, 2, 1,  4000, 4100, 10,    'debug text'),
    (5, 4, 3,  5000, 5100, -2.25, 'warn text'),
    (6, 5, 2,  6000, 6100, null,  'info text b'),
    (7, 2, 99, 7000, 7100, null,  'strange')
    ;

-- id, client_connection_id, event_type, notification_type, value, text
-- event types: 6 NOTIFICATION (pending), 7 NOTIFICATION_CONFIRMED
-- notification types: 0 UNKNOWN, 1 LOCK_SCREEN, 2 RAISE_HAND
INSERT INTO client_notification VALUES
    (1, 1, 6, 1, 101,  '<lockscreen> lock'),
    (2, 1, 6, 2, 102,  '<raisehand> hand'),
    (3, 2, 7, 1, 103,  '<lockscreen> confirmed'),
    (4, 3, 6, 2, 104,  'closed pending'),
    (5, 4, 6, 1, 105,  'exam2 lock'),
    (6, 5, 6, 0, null, null),
    (7, 2, 6, 2, 108,  'hand 2a'),
    (8, 2, 6, 2, 108,  'hand 2b')
    ;
