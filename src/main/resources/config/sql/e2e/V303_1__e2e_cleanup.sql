-- Row action e2e fixtures (GUI full specs 4.5 connection configuration and 5.4 assessment tool
-- row actions). Rows of their own under the shared base institution 11 ('sebserv'), so the
-- read-only 'e2e-getall-…' fixtures of V230 / V240 are never mutated.
--
-- Each spec gets one row to delete and one to deactivate; the connection configurations also
-- get one to activate. The rows to delete are inactive, because the backend refuses to delete
-- an active assessment tool. Activating an assessment tool tests its LMS connection, which needs
-- encrypted client credentials, so the spec creates that tool through the REST API instead.

INSERT INTO seb_client_configuration
(id, institution_id, name, date, client_name, client_secret, encrypt_secret, active, last_update_time, last_update_user)
VALUES
    (9011, 11, 'e2e-cleanup-connection-config-delete', NOW(), 'e2e-client', 'e2e-secret', NULL, 0, 1773070766921, 'test-main'),
    (9012, 11, 'e2e-cleanup-connection-config-deactivate', NOW(), 'e2e-client', 'e2e-secret', NULL, 1, 1773070766921, 'test-main'),
    (9013, 11, 'e2e-cleanup-connection-config-activate', NOW(), 'e2e-client', 'e2e-secret', NULL, 0, 1773070766921, 'test-main');

-- `integration_active` is INT(1) NOT NULL with no default (see V240).
INSERT INTO lms_setup (id, institution_id, name, lms_type, active, integration_active)
VALUES
    (9111, 11, 'e2e-cleanup-assessment-tool-delete', 'MOCKUP', 0, 0),
    (9112, 11, 'e2e-cleanup-assessment-tool-deactivate', 'MOCKUP', 1, 0);
