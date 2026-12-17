-- Indicator test data for IndicatorDAOImplTest
-- Applied after schema-test.sql and data-test.sql (institutions and users)

INSERT INTO lms_setup VALUES
    (1, 1, 'lms1', 'MOCKUP', 'http://', null, null, null, null, null, null, null, null, 1, null, 0),
    (2, 2, 'lms2', 'MOCKUP', 'http://', null, null, null, null, null, null, null, null, 1, null, 0)
    ;

-- id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys, status,
-- lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified, quiz_name, quiz_start_time,
-- quiz_end_time, lms_available, followup_id, exclude_from_deletion
INSERT INTO exam VALUES
    (1, 1, 1,    'quiz1',   'user1', null, 'MANAGED', null, null, 'UP_COMING', 1, 0, null, 1, null, 1000, 'Exam One',   null, null, 1, null, 0),
    (2, 1, null, 'manual2', 'user2', null, 'MANAGED', null, null, 'UP_COMING', 1, 0, null, 1, null, 1000, 'Exam Two',   null, null, 1, null, 0),
    (3, 2, 2,    'quiz3',   'user4', null, 'MANAGED', null, null, 'UP_COMING', 1, 0, null, 1, null, 1000, 'Exam Three', null, null, 1, null, 0),
    (4, 1, 1,    'quiz4',   'user1', null, 'MANAGED', null, null, 'UP_COMING', 1, 0, null, 1, null, 1000, 'Exam Four',  null, null, 1, null, 0)
    ;

-- id, exam_id, type, name, color, icon, tags
INSERT INTO indicator VALUES
    (1, 1, 'ERROR_COUNT',    'Errors',   'ff0000', 'errorIcon', 'tag1'),
    (2, 1, 'LAST_PING',      'Ping',     null,     null,        null),
    (3, 2, 'WARN_COUNT',     'Warnings', null,     null,        null),
    (4, 3, 'ERROR_COUNT',    'Errors',   null,     null,        null),
    (5, 3, 'BATTERY_STATUS', 'Battery',  null,     null,        null)
    ;

-- id, indicator_id, value, color, icon
INSERT INTO threshold VALUES
    (1, 1, 1.0,    '00ff00', null),
    (2, 1, 5.5,    'ff0000', 'icon5'),
    (3, 2, 1000.0, 'ffff00', null),
    (4, 4, 2.0,    'ff0000', null)
    ;
