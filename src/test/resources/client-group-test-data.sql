-- Client group test data for ClientGroupDAOImplTest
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

-- id, exam_id, name, type, color, icon, data
INSERT INTO client_group VALUES
    (1, 1, 'IP Group',      'IP_V4_RANGE',            'ff0000', 'icon1', '10.0.0.1|10.0.0.255'),
    (2, 1, 'Windows Group', 'CLIENT_OS',              '00ff00', null,    'WINDOWS'),
    (3, 1, 'Name Group',    'NAME_ALPHABETICAL_RANGE', null,    null,    'A|M'),
    (4, 2, 'Group Two',     'NONE',                    null,    null,    null),
    (5, 3, 'Mac Group',     'CLIENT_OS',               null,    null,    'MAC_OS'),
    (6, 2, 'Unknown OS',    'CLIENT_OS',               null,    null,    'NOT_AN_OS'),
    (7, 3, 'Broken',        'NOT_A_TYPE',              null,    null,    null)
    ;

-- id, exam_id, uuid, name, size, data, is_fallback, seb_group_id
-- SPS group 1 uses client group 2 of the same exam, SPS group 2 refers to client group 1 but of another exam
INSERT INTO screen_proctoring_group VALUES
    (1, 1, 'sps-uuid-1', 'SPS 1', 10, null, 0, 2),
    (2, 2, 'sps-uuid-2', 'SPS 2', 10, null, 0, 1)
    ;
