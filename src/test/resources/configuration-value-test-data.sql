-- Configuration value test data for ConfigurationValueDAOImplTest
-- Applied after schema-test.sql and data-test.sql (institutions and users)

-- id, name, type, parent_id, resources, validator, dependencies, default_value
INSERT INTO configuration_attribute VALUES
    (1,   'root1',                     'TEXT_FIELD',        null, null, null, null, 'd1'),
    (2,   'checkbox1',                 'CHECKBOX',          null, null, null, null, 'false'),
    (3,   'table1',                    'TABLE',             null, null, null, null, null),
    (4,   'table1.colB',               'TEXT_FIELD',        3,    null, null, null, 'b-def'),
    (5,   'table1.colA',               'CHECKBOX',          3,    null, null, null, 'true'),
    (6,   'composite1',                'COMPOSITE_TABLE',   null, null, null, null, null),
    (7,   'composite1.key',            'TEXT_FIELD',        6,    null, null, null, 'k-def'),
    (8,   'hashedQuitPassword',        'TEXT_FIELD',        null, null, null, null, null),
    (9,   'noValueAttr',               'TEXT_FIELD',        null, null, null, null, 'nv-def'),
    (300, 'sebServicePolicy',          'SINGLE_SELECTION',  null, null, null, null, '2'),
    (303, 'allowScreenSharing',        'CHECKBOX',          null, null, null, null, 'false'),
    (318, 'sebServiceIgnore',          'CHECKBOX',          null, null, null, null, 'true'),
    (321, 'enableWindowsUpdate',       'CHECKBOX',          null, null, null, null, 'false'),
    (322, 'enableChromeNotifications', 'CHECKBOX',          null, null, null, null, 'false')
    ;

-- id, institution_id, template_id, owner, name, description, type, status, last_update_time, last_update_user
INSERT INTO configuration_node VALUES
    (1, 1, null, 'user1', 'node1', null, 'EXAM_CONFIG', 'CONSTRUCTION', null, null),
    (2, 2, null, 'user4', 'node2', null, 'EXAM_CONFIG', 'CONSTRUCTION', null, null)
    ;

-- id, institution_id, configuration_node_id, version, version_date, followup
INSERT INTO configuration VALUES
    (1, 1, 1, 'v0', '2024-01-15 12:00:00', 0),
    (2, 1, 1, null, null,                  1),
    (3, 2, 2, null, null,                  1)
    ;

-- id, institution_id, configuration_id, configuration_attribute_id, list_index, value
INSERT INTO configuration_value VALUES
    (1,  1, 2, 1,   0, 'r1'),
    (2,  1, 2, 2,   0, 'true'),
    (4,  1, 2, 4,   0, 'b0'),
    (5,  1, 2, 5,   0, 'true'),
    (6,  1, 2, 4,   1, 'b1'),
    (7,  1, 2, 5,   1, 'false'),
    (8,  1, 2, 4,   2, 'b2'),
    (9,  1, 2, 8,   0, 'oldhash'),
    (10, 1, 2, 7,   0, 'k0'),
    (11, 1, 2, 318, 0, 'true'),
    (12, 1, 2, 300, 0, '1'),
    (13, 1, 2, 321, 0, 'true'),
    (14, 1, 2, 322, 0, 'true'),
    (15, 1, 2, 303, 0, 'true'),
    (16, 1, 1, 1,   0, 'r1-old'),
    (17, 1, 1, 4,   0, 'b-old'),
    (18, 2, 3, 1,   0, 'other'),
    (19, 2, 3, 318, 0, 'false'),
    (20, 2, 3, 300, 0, '1'),
    (21, 1, 2, 6,   0, null)
    ;
