-- Client instruction test data for ClientInstructionDAOImplTest
-- Applied after schema-test.sql and data-test.sql (institutions and users)

INSERT INTO lms_setup VALUES
    (1, 1, 'lms1', 'MOCKUP', 'http://', null, null, null, null, null, null, null, null, 1, null, 0)
    ;

INSERT INTO exam VALUES
    (1, 1, 1, 'quiz1', 'user1', null, 'MANAGED', null, null, 'RUNNING', 0, 0, null, 1, null, null, 'quiz1', null, null, 1, null, 0),
    (2, 1, 1, 'quiz2', 'user1', null, 'MANAGED', null, null, 'RUNNING', 0, 0, null, 1, null, null, 'quiz2', null, null, 1, null, 0)
    ;

-- id, institution_id, exam_id, status, connection_token, exam_user_session_id, client_address,
-- virtual_client_address, vdi, vdi_pair_token, creation_time, update_time,
-- screen_proctoring_group_id, screen_proctoring_group_update, remote_proctoring_room_id, remote_proctoring_room_update,
-- client_machine_name, client_os_name, client_version, security_check_granted, ask, client_version_granted
INSERT INTO client_connection VALUES
    (1, 1, 1, 'ACTIVE', 'token1', 'user-a', '10.0.0.1', null, 0, null, 1000, 1001, null, 0, null, 0, null, null, null, null, null, null),
    (2, 1, 1, 'ACTIVE', 'token2', 'user-b', '10.0.0.2', null, 0, null, 2000, 2001, null, 0, null, 0, null, null, null, null, null, null),
    (3, 1, 2, 'ACTIVE', 'token3', 'user-c', '10.0.0.3', null, 0, null, 3000, 3001, null, 0, null, 0, null, null, null, null, null, null)
    ;

-- id, exam_id, connection_token, type, attributes, needs_confirmation, timestamp
-- all with old timestamps, so none of them is active
INSERT INTO client_instruction VALUES
    (1, 1, 'token1', 'SEB_QUIT',              null,          0, 1000),
    (2, 1, 'token2', 'SEB_QUIT',              '{"a":"b"}',   1, 2000),
    (3, 2, 'token3', 'SEB_FORCE_LOCK_SCREEN', null,          0, 3000)
    ;
