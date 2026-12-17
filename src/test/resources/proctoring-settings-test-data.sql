-- Proctoring settings test data for ProctoringSettingsDAOImplTest
-- Applied after schema-test.sql and data-test.sql (institutions and users)
-- The encrypted settings (SCREEN_PROCTORING_SETTINGS) are stored by the tests, here are only legacy settings

INSERT INTO `additional_attributes` (`entity_type`, `entity_id`, `name`, `value`) VALUES
    -- exam 2: legacy settings, enabled
    ('EXAM', 2, 'enableScreenProctoring', 'true'),
    ('EXAM', 2, 'spsCollectingStrategy', 'EXAM'),
    ('EXAM', 2, 'spsCollectingGroupSize', '10'),
    -- exam 4: settings that can not be decrypted and legacy settings
    ('EXAM', 4, 'SCREEN_PROCTORING_SETTINGS', 'notEncrypted'),
    ('EXAM', 4, 'enableScreenProctoring', 'true'),
    ('EXAM', 4, 'spsCollectingGroupSize', '5'),
    -- exam 5: invalid legacy collecting strategy
    ('EXAM', 5, 'spsCollectingStrategy', 'UNKNOWN'),
    -- exam template 1: legacy settings, disabled
    ('EXAM_TEMPLATE', 1, 'enableScreenProctoring', 'false'),
    ('EXAM_TEMPLATE', 1, 'spsCollectingGroupSize', '20')
    ;
