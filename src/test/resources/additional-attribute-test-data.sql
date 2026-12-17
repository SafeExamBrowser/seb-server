-- Additional attribute test data for AdditionalAttributesDAOImplTest
-- ids are assigned by auto increment in insertion order (1..5)
INSERT INTO `additional_attributes` (`entity_type`, `entity_id`, `name`, `value`) VALUES
    ('EXAM', 1, 'attr1', 'value1'),
    ('EXAM', 1, 'attr2', 'value2'),
    ('EXAM', 2, 'attr1', 'value3'),
    ('LMS_SETUP', 1, 'attr1', 'value4'),
    ('EXAM', 3, 'attr3', NULL);
