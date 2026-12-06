-- Exam client group e2e fixtures (GUI full spec 6.4-exam-detail, J to M), under the shared base
-- institution 11 ('sebserv'). Builds on V305_1's conventions (owner and supporter 'test-main', the
-- inactive MOCKUP assessment tool 9102 from V240, which the exam update task skips) and keeps clear
-- of the tokens 'e2e-exam-list', 'e2e-exam-detail', 'e2e-exam-create' and 'e2e-exam-seb-'.
--
--   9901  add / edit / delete groups   UP_COMING  on 9102, without screen proctoring
--   9902  screen-proctored group       UP_COMING  on 9102, screen proctoring on (read-only)
--
-- 9901's groups: 9911 to edit, 9912 to delete, and 9915, which no spec changes, so a spec can tell
-- that the table has loaded before it checks that a group is gone. The add spec creates groups with
-- names no seed uses.
--
-- 9902 has screen proctoring on with a fallback group name, so its Groups box shows the
-- screen-proctored column and the fallback group row. The backend derives a group's isSPSGroup from
-- the screen_proctoring_group rows that link to it (seb_group_id), which the screen proctoring
-- server creates; 9921 stands in for that, so 9913 reads as screen-proctored and 9914 doesn't. No
-- spec saves 9902 or its groups, which would make the backend call the screen proctoring server.
--
-- A group's type values live in client_group.data, '|'-separated for the ranges.

INSERT INTO exam
(id, institution_id, lms_setup_id, external_id, owner, supporter, type, quit_password, browser_keys,
 status, lms_seb_restriction, updating, lastUpdate, active, exam_template_id, last_modified,
 quiz_name, quiz_start_time, quiz_end_time, lms_available, followup_id, exclude_from_deletion)
VALUES
    (9901, 11, 9102, 'e2e-exam-client-groups-quiz', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-client-groups', '2099-09-01 12:00:00', '2099-09-01 14:00:00', 1, NULL, 0),
    (9902, 11, 9102, 'e2e-exam-client-groups-sp-quiz', 'test-main', 'test-main', 'BYOD', NULL, NULL,
     'UP_COMING', 0, 0, NULL, 1, NULL, NULL,
     'e2e-exam-client-groups-sp', '2099-09-02 12:00:00', '2099-09-02 14:00:00', 1, NULL, 0);

INSERT INTO additional_attributes (entity_type, entity_id, name, value)
VALUES
    ('EXAM', 9902, 'enableScreenProctoring', 'true'),
    ('EXAM', 9902, 'spsCollectingStrategy', 'APPLY_SEB_GROUPS'),
    ('EXAM', 9902, 'spsCollectingGroupName', 'e2e-exam-client-groups-fallback'),
    ('EXAM', 9902, 'spsSEBGroupsSelection', '9913');

INSERT INTO client_group (id, exam_id, name, type, color, icon, data)
VALUES
    (9911, 9901, 'e2e-exam-group-edit', 'IP_V4_RANGE', NULL, NULL, '10.2.0.1|10.2.0.50'),
    (9912, 9901, 'e2e-exam-group-delete', 'NAME_ALPHABETICAL_RANGE', NULL, NULL, 'A|M'),
    (9915, 9901, 'e2e-exam-group-kept', 'CLIENT_OS', NULL, NULL, 'I_OS'),
    (9913, 9902, 'e2e-exam-group-screen-proctored', 'CLIENT_OS', NULL, NULL, 'WINDOWS'),
    (9914, 9902, 'e2e-exam-group-not-screen-proctored', 'IP_V4_RANGE', NULL, NULL,
     '10.3.0.1|10.3.0.50');

INSERT INTO screen_proctoring_group (id, exam_id, uuid, name, size, data, is_fallback, seb_group_id)
VALUES
    (9921, 9902, 'e2e-exam-group-screen-proctored-sps', 'e2e-exam-group-screen-proctored', 0, NULL,
     0, 9913);
