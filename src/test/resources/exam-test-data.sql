-- Exam test data for ExamDAOImplTest
-- Applied after schema-test.sql and data-test.sql (institutions and users)

INSERT INTO lms_setup VALUES
    (1, 1, 'lms1', 'MOCKUP', 'http://', null, null, null, null, null, null, null, null, 1, null, 0),
    (2, 2, 'lms2', 'MOCKUP', 'http://', null, null, null, null, null, null, null, null, 1, null, 0)
    ;

-- id, institution_id, configuration_template_id, name, description, exam_type, supporter, indicator_templates,
-- institutional_default, lms_integration, client_configuration_id
INSERT INTO exam_template VALUES
    (1, 1, null, 'examTemplate1', null, null, null, null, 0, 0, null)
    ;

-- id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys, status,
-- lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified, quiz_name, quiz_start_time,
-- quiz_end_time, lms_available, followup_id, exclude_from_deletion
INSERT INTO exam VALUES
    (1,  1, 1,    'quiz1',   'user1', 'user2,user5', 'MANAGED', null, 'bek1', 'RUNNING',   1, 0, null,          1, null, 1000, 'Exam Running',  '2000-01-01 10:00:00', '2999-01-01 10:00:00', 1, null, 0),
    (2,  1, 1,    'quiz2',   'user4', null,          'BYOD',    null, null,   'UP_COMING', 1, 0, null,          1, null, null, 'Exam Upcoming', '2999-06-01 10:00:00', '2999-06-01 12:00:00', 1, null, 0),
    (3,  1, 1,    'quiz3',   'user1', null,          'MANAGED', null, null,   'FINISHED',  1, 0, null,          1, 1,    3000, 'Exam Finished', '2001-01-15 10:00:00', '2001-01-15 12:00:00', 1, null, 0),
    (4,  1, 1,    'quiz4',   'user1', null,          'MANAGED', null, null,   'ARCHIVED',  1, 0, null,          1, null, 4000, 'Exam Archived', '2001-02-15 10:00:00', '2001-02-15 12:00:00', 0, null, 1),
    (5,  2, 2,    'quiz5',   'user4', 'user4',       'VDI',     null, null,   'RUNNING',   1, 0, null,          1, null, 5000, 'Exam Inst2',    '2000-01-01 10:00:00', '2999-01-01 10:00:00', 1, null, 0),
    (6,  1, 1,    'quiz6',   'user1', null,          'MANAGED', null, null,   'RUNNING',   1, 0, null,          0, null, 6000, 'Exam Inactive', '2000-01-01 10:00:00', '2999-01-01 10:00:00', 1, null, 0),
    (7,  1, null, 'manual7', 'user1', null,          'BYOD',    null, null,   'UP_COMING', 1, 0, null,          1, null, 7000, 'Manual Exam',   '2999-06-01 08:00:00', null,                  1, 2,    0),
    (8,  1, 1,    'quiz8',   'user1', null,          'MANAGED', null, null,   'RUNNING',   1, 1, 'upd_x_1000',  1, null, 8000, 'Exam Locked',   '2000-01-01 10:00:00', '2000-01-01 12:00:00', 1, null, 0),
    (9,  1, 1,    'quiz9',   'user1', null,          'MANAGED', null, null,   'TEST_RUN',  1, 0, null,          1, null, 9000, 'Exam TestRun',  '2999-01-01 10:00:00', '2999-01-02 10:00:00', 1, null, 0),
    (10, 1, 1,    'quiz10',  'user1', null,          'MANAGED', null, null,   'UP_COMING', 1, 0, null,          1, null, null, 'Exam Late',     '2000-01-01 10:00:00', '2999-01-01 10:00:00', 1, null, 0),
    (11, 1, 1,    'quiz11',  'user1', null,          'MANAGED', null, null,   'RUNNING',   1, 0, null,          1, null, null, 'Exam Overdue',  '2000-01-01 10:00:00', '2000-01-01 12:00:00', 0, null, 0)
    ;

INSERT INTO `additional_attributes` (`entity_type`, `entity_id`, `name`, `value`) VALUES
    ('EXAM', 1, 'quiz_description',       'Running description'),
    ('EXAM', 1, 'enableScreenProctoring', 'true'),
    ('EXAM', 2, 'enableScreenProctoring', 'true'),
    ('EXAM', 5, 'enableScreenProctoring', 'false'),
    ('EXAM', 6, 'enableScreenProctoring', 'true')
    ;

-- id, institution_id, exam_id, status, connection_token, exam_user_session_id, client_address,
-- virtual_client_address, vdi, vdi_pair_token, creation_time, update_time,
-- screen_proctoring_group_id, screen_proctoring_group_update, remote_proctoring_room_id, remote_proctoring_room_update,
-- client_machine_name, client_os_name, client_version, security_check_granted, ask, client_version_granted
INSERT INTO client_connection VALUES
    (1, 1, 1,    'ACTIVE',               'token1', 'user-a', '10.0.0.1', null, 0, null, 1000, 1001, null, 0, null, 0, null, null, null, null, null, null),
    (2, 1, null, 'CONNECTION_REQUESTED', 'token2', null,     '10.0.0.2', null, 0, null, 2000, 2001, null, 0, null, 0, null, null, null, null, null, null)
    ;
