-- Configuration attribute test data for ConfigurationAttributeDAOImplTest
-- Applied after schema-test.sql and data-test.sql (institutions and users)

-- id, institution_id, template_id, owner, name, description, type, status, last_update_time, last_update_user
INSERT INTO configuration_node VALUES
    (1, 1, null, 'user1', 'node1', null, 'EXAM_CONFIG', 'CONSTRUCTION', null, null)
    ;

-- id, institution_id, configuration_node_id, version, version_date, followup
INSERT INTO configuration VALUES
    (1, 1, 1, null, null, 0)
    ;

-- id, name, columns, position, template_id
INSERT INTO view VALUES
    (1, 'view1', 12, 1, null)
    ;

-- id, name, type, parent_id, resources, validator, dependencies, default_value
INSERT INTO configuration_attribute VALUES
    (1,  'root1',                'TEXT_FIELD',      null, 'res1', 'val1', 'dep1', 'def1'),
    (2,  'table1',               'TABLE',           null, null,   null,   null,   null),
    (3,  'table1.col1',          'TEXT_FIELD',      2,    null,   null,   null,   'c1'),
    (4,  'table1.col2',          'CHECKBOX',        2,    null,   null,   null,   'true'),
    (5,  'composite',            'COMPOSITE_TABLE', null, null,   null,   null,   null),
    (6,  'composite.inner',      'INLINE_TABLE',    5,    null,   null,   null,   null),
    (7,  'composite.inner.leaf', 'INTEGER',         6,    null,   null,   null,   '0'),
    (8,  'checkbox1',            'CHECKBOX',        null, null,   null,   null,   'false'),
    (9,  'broken',               'NOT_A_TYPE',      null, null,   null,   null,   null),
    (10, 'deprecated',           'TEXT_FIELD',      null, null,   null,   null,   null)
    ;

-- id, configuration_attribute_id
INSERT INTO configuration_attribute_deprecation VALUES
    (1, 10)
    ;

-- id, institution_id, configuration_id, configuration_attribute_id, list_index, value
INSERT INTO configuration_value VALUES
    (1, 1, 1, 1,  0, 'v1'),
    (2, 1, 1, 3,  0, 'c'),
    (3, 1, 1, 7,  0, '5'),
    (4, 1, 1, 8,  0, 'true'),
    (5, 1, 1, 10, 0, 'x')
    ;

-- id, config_attribute_id, template_id, view_id, group_id, x_position, y_position, width, height, title
INSERT INTO orientation VALUES
    (1, 1,  null, 1, null, 0, 0, 1, 1, null),
    (2, 3,  null, 1, null, 0, 1, 1, 1, null),
    (3, 7,  null, 1, null, 0, 2, 1, 1, null),
    (4, 10, null, 1, null, 0, 3, 1, 1, null)
    ;
