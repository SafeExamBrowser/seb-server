-- Client connection test data for ClientConnectionDAOImplTest
-- Applied after schema-test.sql and data-test.sql (institutions and users)

INSERT INTO lms_setup VALUES
    (1, 1, 'lms1', 'MOCKUP', 'http://', null, null, null, null, null, null, null, null, 1, null, 0),
    (2, 2, 'lms2', 'MOCKUP', 'http://', null, null, null, null, null, null, null, null, 1, null, 0)
    ;

INSERT INTO exam VALUES
    (1, 1, 1, 'quiz1', 'user1', null, 'MANAGED', null, null, 'RUNNING', 0, 0, null, 1, null, null, 'quiz1', null, null, 1, null, 0),
    (2, 1, 1, 'quiz2', 'user4', null, 'MANAGED', null, null, 'RUNNING', 0, 0, null, 1, null, null, 'quiz2', null, null, 1, null, 0),
    (3, 2, 2, 'quiz3', 'user4', null, 'MANAGED', null, null, 'RUNNING', 0, 0, null, 1, null, null, 'quiz3', null, null, 1, null, 0),
    (4, 1, 1, 'quiz4', 'user1', null, 'MANAGED', null, null, 'RUNNING', 0, 0, null, 1, null, null, 'quiz4', null, null, 1, null, 0)
    ;

INSERT INTO screen_proctoring_group VALUES
    (1, 1, 'group-uuid-1', 'Group 1', 10, null, 0, null),
    (2, 1, 'group-uuid-2', 'Group 2', 10, null, 0, null),
    (3, 3, 'group-uuid-3', 'Group 3', 10, null, 0, null)
    ;

INSERT INTO remote_proctoring_room VALUES
    (1, 1, 'Room 1', 10, null, 0, null, null, null)
    ;

-- id, institution_id, exam_id, status, connection_token, exam_user_session_id, client_address,
-- virtual_client_address, vdi, vdi_pair_token, creation_time, update_time,
-- screen_proctoring_group_id, screen_proctoring_group_update, remote_proctoring_room_id, remote_proctoring_room_update,
-- client_machine_name, client_os_name, client_version, security_check_granted, ask, client_version_granted
INSERT INTO client_connection VALUES
    (1, 1, 1, 'ACTIVE',               'token1', 'user-a',  '10.0.0.1',    'vdi-client-1', 0, null, 1000, 1001, 1,    0,    1,    0,    'machine1', 'Windows 11', '3.5.0', 1,    'ask-1', 1),
    (2, 1, 1, 'ACTIVE',               'token2', 'user-b',  '10.0.0.2',    null,           0, null, 2000, 2001, null, 1,    null, 0,    'machine2', 'macOS 14',   '3.6.0', null, 'ask-2', null),
    (3, 1, 1, 'CONNECTION_REQUESTED', 'token3', 'user-c',  '10.0.0.3',    null,           0, null, 3000, 3001, null, null, null, null, null,       null,         null,    0,    'ask-1', null),
    (4, 1, 1, 'READY',                'token4', null,      '10.0.0.4',    'vdi-dup',      0, null, 4000, 4001, 2,    0,    null, 0,    null,       null,         null,    null, null,    null),
    (5, 1, 1, 'CLOSED',               'token5', 'user-a2', '192.168.1.5', 'vdi-dup',      0, null, 5000, 5001, null, 0,    null, 0,    null,       null,         null,    0,    'ask-1', null),
    (6, 1, 1, 'DISABLED',             'token6', 'user-d',  '192.168.1.6', null,           0, null, 6000, 6001, null, 0,    null, 0,    null,       null,         null,    null, null,    null),
    (7, 1, 2, 'ACTIVE',               'token7', 'user-e',  '10.0.1.7',    null,           1, 'vdi-pair', 7000, 7001, null, 1, null, 0,  null,       null,         null,    null, null,    null),
    (8, 2, 3, 'ACTIVE',               'token8', 'user-f',  '10.0.2.8',    null,           0, null, 8000, 8001, 3,    0,    null, 0,    null,       null,         null,    null, null,    null),
    (9, 2, null, 'CONNECTION_REQUESTED', 'token9', null,   '10.0.2.9',    null,           0, null, 9000, 9001, null, 0,    null, 0,    null,       null,         null,    null, null,    null)
    ;

INSERT INTO client_indicator VALUES
    (1, 1, 1, 100),
    (2, 1, 2, 200),
    (3, 2, 1, 300),
    (4, 7, 1, 400)
    ;

INSERT INTO client_event VALUES
    (1, 1, 1, 1000, 1000, 1, 'event1'),
    (2, 7, 1, 7000, 7000, 1, 'event7')
    ;

INSERT INTO client_notification VALUES
    (1, 1, 1, 1, null, 'notification1'),
    (2, 7, 1, 1, null, 'notification7')
    ;

INSERT INTO client_instruction VALUES
    (1, 1, 'token1', 'SEB_QUIT', null, 0, 1000),
    (2, 2, 'token7', 'SEB_QUIT', null, 0, 7000)
    ;
