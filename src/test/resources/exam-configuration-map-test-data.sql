-- Exam configuration map test data for ExamConfigurationMapDAOImplTest
-- Applied after schema-test.sql and data-test.sql (institutions and users)

INSERT INTO lms_setup VALUES
    (1, 1, 'lms1', 'MOCKUP', 'http://', null, null, null, null, null, null, null, null, 1, null, 0),
    (2, 2, 'lms2', 'MOCKUP', 'http://', null, null, null, null, null, null, null, null, 1, null, 0)
    ;

-- id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys, status,
-- lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified, quiz_name, quiz_start_time,
-- quiz_end_time, lms_available, followup_id, exclude_from_deletion
INSERT INTO exam VALUES
    (1, 1, 1, 'quiz1', 'user1', null, 'MANAGED',  null, null, 'RUNNING',   0, 0, null, 1, null, null, 'Exam One',   '2024-06-15 10:00:00', null, 1, null, 0),
    (2, 1, 1, 'quiz2', 'user1', null, 'BYOD',     null, null, 'FINISHED',  0, 0, null, 1, null, null, 'Exam Two',   null,                  null, 1, null, 0),
    (3, 2, 2, 'quiz3', 'user4', null, 'MANAGED',  null, null, 'UP_COMING', 0, 0, null, 1, null, null, 'Exam Three', null,                  null, 1, null, 0),
    (4, 1, 1, 'quiz4', 'user1', null, 'MANAGED',  null, null, 'RUNNING',   0, 0, null, 1, null, null, 'Exam Four',  null,                  null, 1, null, 0)
    ;

-- id, institution_id, template_id, owner, name, description, type, status, last_update_time, last_update_user
INSERT INTO configuration_node VALUES
    (1, 1, null, 'user1', 'Config One',      '<p>first</p> config', 'EXAM_CONFIG', 'IN_USE',       null, null),
    (2, 1, null, 'user1', 'Config Two',      null,                  'EXAM_CONFIG', 'IN_USE',       null, null),
    (3, 1, null, 'user1', 'Config Finished', null,                  'EXAM_CONFIG', 'IN_USE',       null, null),
    (4, 2, null, 'user4', 'Config Inst2',    null,                  'EXAM_CONFIG', 'IN_USE',       null, null),
    (5, 1, null, 'user1', 'Config Unused',   null,                  'EXAM_CONFIG', 'READY_TO_USE', null, null)
    ;

-- id, institution_id, configuration_node_id, version, version_date, followup
INSERT INTO configuration VALUES
    (1, 1, 1, null, null,                  1),
    (2, 1, 1, 'v0', '2024-01-15 12:00:00', 0),
    (3, 1, 2, null, null,                  1),
    (4, 2, 4, null, null,                  1),
    (5, 1, 5, null, null,                  1)
    ;

-- id, institution_id, exam_id, configuration_node_id, encrypt_secret, client_group_id
-- the secret of map 3 is no valid cipher and is returned as it is
INSERT INTO exam_configuration_map VALUES
    (1, 1, 1, 1, null,       null),
    (2, 1, 1, 2, null,       10),
    (3, 1, 2, 1, 'cipher-3', null),
    (4, 2, 3, 4, null,       null),
    (5, 1, 2, 3, null,       null)
    ;
