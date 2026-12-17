-- Configuration node test data for ConfigurationNodeDAOImplTest
-- Applied after schema-test.sql and data-test.sql (institutions and users)

-- id, name, type, parent_id, resources, validator, dependencies, default_value
INSERT INTO configuration_attribute VALUES
    (1, 'attr1', 'TEXT_FIELD', null, null, null, null, 'd1'),
    (2, 'attr2', 'CHECKBOX',   null, null, null, null, 'false')
    ;

-- id, institution_id, template_id, owner, name, description, type, status, last_update_time, last_update_user
INSERT INTO configuration_node VALUES
    (1, 1, null, 'user1', 'Config One',               'first exam config', 'EXAM_CONFIG', 'CONSTRUCTION', 1000, 'user1'),
    (2, 1, 4,    'user2', 'Config Two',               'uses template',     'EXAM_CONFIG', 'READY_TO_USE', 2000, null),
    (3, 1, null, 'user1', 'Archived Config',          null,                'EXAM_CONFIG', 'ARCHIVED',     3000, null),
    (4, 1, 0,    'user1', 'Template One',             'a template',        'TEMPLATE',    'READY_TO_USE', 4000, null),
    (5, 2, null, 'user4', 'Config Inst2',             null,                'EXAM_CONFIG', 'IN_USE',       5000, null),
    (6, 1, null, 'user1', '[TEMPORARY_TEMPLATE]tmp1', null,                'TEMPLATE',    'CONSTRUCTION', 6000, null)
    ;

-- id, institution_id, configuration_node_id, version, version_date, followup
INSERT INTO configuration VALUES
    (1, 1, 1, 'v0', '2024-01-15 12:00:00', 0),
    (2, 1, 1, null, null,                  1),
    (3, 1, 2, 'v0', '2024-01-15 12:00:00', 0),
    (4, 1, 2, null, null,                  1),
    (5, 1, 4, 'v0', '2024-01-15 12:00:00', 0),
    (6, 1, 4, null, null,                  1),
    (7, 2, 5, null, null,                  1),
    (8, 1, 6, null, null,                  1)
    ;

-- id, institution_id, configuration_id, configuration_attribute_id, list_index, value
INSERT INTO configuration_value VALUES
    (1, 1, 1, 1, 0, 'n1-0'),
    (2, 1, 2, 1, 0, 'n1-cur'),
    (3, 1, 2, 2, 0, 'true'),
    (4, 1, 4, 1, 0, 'n2-cur'),
    (5, 1, 6, 1, 0, 't-cur'),
    (6, 1, 5, 1, 0, 't-0'),
    (7, 2, 7, 1, 0, 'n5')
    ;

-- id, name, columns, position, template_id
INSERT INTO view VALUES
    (1, 'templateView', 12, 1, 4),
    (2, 'baseView',     12, 1, null)
    ;

-- id, config_attribute_id, template_id, view_id, group_id, x_position, y_position, width, height, title
INSERT INTO orientation VALUES
    (1, 1, 4,    1, null, 0, 0, 1, 1, null),
    (2, 1, null, 2, null, 0, 0, 1, 1, null)
    ;

-- id, institution_id, configuration_template_id, name, description, exam_type, supporter, indicator_templates,
-- institutional_default, lms_integration, client_configuration_id
INSERT INTO exam_template VALUES
    (1, 1, 4, 'examTemplate1', null, null, null, null, 0, 0, null)
    ;
