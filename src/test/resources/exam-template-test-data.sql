-- Exam template test data for ExamTemplateDAOImplTest
-- Applied after schema-test.sql and data-test.sql (institutions and users)

-- id, institution_id, template_id, owner, name, description, type, status, last_update_time, last_update_user
INSERT INTO configuration_node VALUES
    (1, 1, null, 'user1', 'Config Template', null, 'TEMPLATE', 'READY_TO_USE', null, null),
    (2, 1, null, 'user1', 'Other Template',  null, 'TEMPLATE', 'READY_TO_USE', null, null)
    ;

-- id, institution_id, configuration_template_id, name, description, exam_type, supporter, indicator_templates,
-- institutional_default, lms_integration, client_configuration_id
INSERT INTO exam_template VALUES
    (1, 1, 1,    'Template One',        'first template', 'MANAGED',   'user1,user2', null, 1, 0, null),
    (2, 1, null, 'Template Two',        null,             'BYOD',      null,          null, 0, 1, null),
    (3, 1, null, 'Template Three',      'third',          null,        null,          null, 0, 1, 5),
    (4, 2, null, 'Template Inst2',      null,             'UNDEFINED', null,          null, 1, 0, null),
    (5, 1, null, 'Template One (copy)', null,             'VDI',       null,          null, 0, 0, null)
    ;

INSERT INTO `additional_attributes` (`entity_type`, `entity_id`, `name`, `value`) VALUES
    ('EXAM_TEMPLATE', 1, 'someAttribute', 'someValue')
    ;

-- id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys, status,
-- lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified, quiz_name, quiz_start_time,
-- quiz_end_time, lms_available, followup_id, exclude_from_deletion
INSERT INTO exam VALUES
    (1, 1, null, 'manual1', 'user1', null, 'MANAGED', null, null, 'UP_COMING', 1, 0, null, 1, 1, 1000, 'Exam From Template', null, null, 1, null, 0)
    ;
