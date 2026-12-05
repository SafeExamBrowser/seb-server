-- Tolerant reads e2e fixture (GUI full spec 12.1-tolerant-reads): an exam template as an older GUI
-- left it, with data today's validation refuses. SEB Server runs at many institutions with data like
-- this, so the GUI has to read it and let the user fix it instead of breaking.
-- Under the shared base institution 11 ('sebserv'), named 'e2e-tolerant-reads-*' to keep clear of
-- the other specs' search tokens, with id 9171 (step 17) clear of the 98xx the next exam step seeds.
--
--   9171  an indicator named 'Wi', shorter than today's minimum of three characters: the template
--         opens and shows it, and its edit form only saves a valid name
--
-- Only the detail page reads indicators, so no list or wizard sees the old data. The indicators are
-- the template's indicator_templates column (a JSON list, as ExamTemplateDAOImpl stores them), with
-- colours without '#', like the backend stores them. An indicator type the new GUI doesn't offer
-- (LAST_PING of the old GUI) wouldn't do: ExamTemplateService.filterLegacyData drops it before the
-- GUI sees it.

INSERT INTO exam_template
(id, institution_id, configuration_template_id, name, description, exam_type, supporter, indicator_templates, institutional_default, lms_integration, client_configuration_id)
VALUES
    (9171, 11, NULL, 'e2e-tolerant-reads-old-indicator-name', 'Exam template with an indicator name an older GUI allowed', 'BYOD', 'test-main',
     '[{"id":1,"examTemplateId":9171,"name":"Wi","type":"WLAN_STATUS","color":"b4b4b4","thresholds":[{"value":25.0,"color":"ff0000"},{"value":50.0,"color":"00ff00"}]}]',
     0, 0, NULL);
