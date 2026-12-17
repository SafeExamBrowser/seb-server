-- Configuration test data for ConfigurationDAOImplTest
-- Applied after schema-test.sql and data-test.sql (institutions and users)

-- id, name, type, parent_id, resources, validator, dependencies, default_value
INSERT INTO configuration_attribute VALUES
    (1, 'attr1', 'TEXT_FIELD', null, null, null, null, 'd1'),
    (2, 'attr2', 'CHECKBOX',   null, null, null, null, 'false')
    ;

-- id, institution_id, template_id, owner, name, description, type, status, last_update_time, last_update_user
INSERT INTO configuration_node VALUES
    (1, 1, null, 'user1', 'node1',                         null, 'EXAM_CONFIG', 'CONSTRUCTION', null, null),
    (2, 1, null, 'user1', 'node2',                         null, 'EXAM_CONFIG', 'CONSTRUCTION', null, null),
    (3, 2, null, 'user1', 'node3',                         null, 'EXAM_CONFIG', 'CONSTRUCTION', null, null),
    (4, 1, null, 'user1', 'template1',                     null, 'TEMPLATE',    'READY_TO_USE', null, null),
    (5, 1, null, 'user1', '[TEMPORARY_TEMPLATE]template2', null, 'TEMPLATE',    'CONSTRUCTION', null, null),
    (6, 1, 4,    'user1', 'node6',                         null, 'EXAM_CONFIG', 'CONSTRUCTION', null, null)
    ;

-- id, institution_id, configuration_node_id, version, version_date, followup
INSERT INTO configuration VALUES
    (1,  1, 1, 'v0', '2024-01-15 12:00:00', 0),
    (2,  1, 1, 'v1', '2024-02-15 12:00:00', 0),
    (3,  1, 1, 'v2', '2024-03-15 12:00:00', 0),
    (4,  1, 1, null, null,                  1),
    (5,  1, 2, 'v0', '2024-01-15 12:00:00', 0),
    (6,  1, 2, null, null,                  1),
    (7,  2, 3, null, null,                  1),
    (8,  1, 4, 'v0', '2023-06-15 12:00:00', 0),
    (9,  1, 4, null, null,                  1),
    (10, 1, 5, 'v0', '2023-06-15 12:00:00', 0),
    (11, 1, 5, null, null,                  1),
    (12, 1, 6, 'v0', '2023-06-15 12:00:00', 0),
    (13, 1, 6, null, null,                  1)
    ;

-- id, institution_id, configuration_id, configuration_attribute_id, list_index, value
INSERT INTO configuration_value VALUES
    (1,  1, 1,  1, 0, 'init1'),
    (2,  1, 1,  2, 0, 'true'),
    (3,  1, 2,  1, 0, 'v1-1'),
    (4,  1, 2,  2, 0, 'true'),
    (5,  1, 3,  1, 0, 'v2-1'),
    (6,  1, 3,  2, 0, 'true'),
    (7,  1, 4,  1, 0, 'current'),
    (8,  1, 4,  2, 0, 'true'),
    (9,  1, 5,  1, 0, 'n2-0'),
    (10, 1, 6,  1, 0, 'n2-cur'),
    (11, 2, 7,  1, 0, 'n3'),
    (12, 1, 8,  1, 0, 't0'),
    (13, 1, 9,  1, 0, 't-cur'),
    (14, 1, 10, 1, 0, 'x'),
    (15, 1, 11, 1, 0, 'x'),
    (16, 1, 12, 1, 0, 'n6-0'),
    (17, 1, 13, 1, 0, 'n6-cur'),
    (18, 1, 13, 2, 0, 'true')
    ;
