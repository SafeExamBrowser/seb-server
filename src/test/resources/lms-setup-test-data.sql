-- LMS setup test data for LmsSetupDAOImplTest
-- Applied after schema-test.sql and data-test.sql (institutions and users)

-- id, institution_id, name, lms_type, lms_url, lms_clientname, lms_clientsecret, lms_rest_api_token,
-- lms_proxy_host, lms_proxy_port, lms_proxy_auth_username, lms_proxy_auth_secret, update_time, active,
-- connection_id, integration_active
INSERT INTO lms_setup VALUES
    (1, 1, 'LMS One',      'MOCKUP',        'http://lms1', 'client1', null, null, null,         null, null,        null,          1000, 1, 'conn1', 1),
    (2, 1, 'LMS Two',      'MOODLE',        'http://lms2', null,      null, null, null,         null, null,        null,          null, 1, null,    0),
    (3, 1, 'Inactive LMS', 'OPEN_EDX',      'http://lms3', null,      null, null, null,         null, null,        null,          1000, 0, 'conn3', 0),
    (4, 2, 'LMS Inst2',    'MOODLE_PLUGIN', 'http://lms4', null,      null, null, 'proxy.host', 8080, 'proxyUser', 'proxySecret', 1000, 1, 'conn4', 1),
    (5, 2, 'Other Mockup', 'MOCKUP',        'http://lms5', null,      null, null, null,         null, null,        null,          1000, 1, 'conn5', 0)
    ;
