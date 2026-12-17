/*
 * Copyright (c) 2026 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.integration.dao;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.API.BulkActionType;
import ch.ethz.seb.sebserver.gbl.api.APIMessage.APIMessageException;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.client.ClientCredentialService;
import ch.ethz.seb.sebserver.gbl.client.ClientCredentials;
import ch.ethz.seb.sebserver.gbl.client.ProxyData;
import ch.ethz.seb.sebserver.gbl.model.Entity;
import ch.ethz.seb.sebserver.gbl.model.EntityDependency;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.institution.LmsSetup;
import ch.ethz.seb.sebserver.gbl.model.institution.LmsSetup.LmsType;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.LmsSetupRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.LmsSetupRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.impl.BulkAction;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.LmsSetupDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.NoResourceFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.LmsSetupDAOImpl;

/** Integration tests for {@link LmsSetupDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * lms-setup-test-data.sql for the LMS setups):
 * <pre>
 *  id | inst | name         | type          | active | integration | connection | update time | other
 *   1 | 1    | LMS One      | MOCKUP        | 1      | 1           | conn1      | 1000        | client name client1
 *   2 | 1    | LMS Two      | MOODLE        | 1      | 0           |            |             |
 *   3 | 1    | Inactive LMS | OPEN_EDX      | 0      | 0           | conn3      | 1000        |
 *   4 | 2    | LMS Inst2    | MOODLE_PLUGIN | 1      | 1           | conn4      | 1000        | proxy proxy.host:8080
 *   5 | 2    | Other Mockup | MOCKUP        | 1      | 0           | conn5      | 1000        |
 * </pre>
 * The URL of each setup is http://lms[id]. MOCKUP and MOODLE_PLUGIN are the types with full LMS integration. */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:lms-setup-test-data.sql" })
public class LmsSetupDAOImplTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L, 4L, 5L);

    @Autowired
    private LmsSetupDAO lmsSetupDAO;
    @Autowired
    private LmsSetupRecordMapper lmsSetupRecordMapper;
    @Autowired
    private ClientCredentialService clientCredentialService;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.LMS_SETUP, this.lmsSetupDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<LmsSetup> result = this.lmsSetupDAO.byPK(1L);
        assertNoError(result);

        final LmsSetup lmsSetup = result.get();
        assertEquals(Long.valueOf(1L), lmsSetup.id);
        assertEquals(Long.valueOf(1L), lmsSetup.institutionId);
        assertEquals("LMS One", lmsSetup.name);
        assertEquals(LmsType.MOCKUP, lmsSetup.lmsType);
        assertEquals("http://lms1", lmsSetup.lmsApiUrl);
        assertEquals("client1", lmsSetup.lmsAuthName);
        assertNull(lmsSetup.lmsAuthSecret);
        assertNull(lmsSetup.lmsRestApiToken);
        assertNull(lmsSetup.getProxyHost());
        assertEquals(Boolean.TRUE, lmsSetup.active);
        assertEquals(Long.valueOf(1000L), lmsSetup.updateTime);
        assertEquals("conn1", lmsSetup.connectionId);
        assertEquals(Boolean.TRUE, lmsSetup.integrationActive);
    }

    @Test
    public void testByPKProxyAndInactive() {
        final LmsSetup lmsSetup = this.lmsSetupDAO.byPK(4L).getOrThrow();
        assertEquals("proxy.host", lmsSetup.getProxyHost());
        assertEquals(Integer.valueOf(8080), lmsSetup.getProxyPort());
        assertEquals("proxyUser", lmsSetup.proxyAuthUsername);
        // a secret that is not encrypted is given back as it is
        assertEquals("proxySecret", lmsSetup.proxyAuthSecret);

        final LmsSetup inactive = this.lmsSetupDAO.byPK(3L).getOrThrow();
        assertEquals(Boolean.FALSE, inactive.active);
        assertEquals(Boolean.FALSE, inactive.integrationActive);
    }

    @Test
    public void testByPKNotExisting() {
        assertNotFound(this.lmsSetupDAO.byPK(9999L));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<LmsSetup>> result = this.lmsSetupDAO.allOf(ids(1L, 4L, 9999L));
        assertNoError(result);
        assertEquals(ids(1L, 4L), ids(result.get()));
        assertTrue(this.lmsSetupDAO.allOf(Collections.emptySet()).getOrThrow().isEmpty());
        assertTrue(this.lmsSetupDAO.allOf(null).getOrThrow().isEmpty());
    }

    @Test
    public void testAll() {
        assertEquals(ALL_IDS, ids(this.lmsSetupDAO.all(null, null).getOrThrow()));
        assertEquals(ids(1L, 2L, 4L, 5L), ids(this.lmsSetupDAO.all(null, true).getOrThrow()));
        assertEquals(ids(3L), ids(this.lmsSetupDAO.all(null, false).getOrThrow()));
        assertEquals(ids(1L, 2L), ids(this.lmsSetupDAO.all(1L, true).getOrThrow()));
        assertEquals(ids(3L), ids(this.lmsSetupDAO.all(1L, false).getOrThrow()));
        assertEquals(ids(4L, 5L), ids(this.lmsSetupDAO.all(2L, true).getOrThrow()));
    }

    @Test
    public void testAllOfInstitutionWithoutActiveFilter() {
        assertEquals(ids(1L, 2L, 3L), ids(this.lmsSetupDAO.all(1L, null).getOrThrow()));
        assertEquals(ids(4L, 5L), ids(this.lmsSetupDAO.all(2L, null).getOrThrow()));
    }

    @Test
    public void testIdsOfActiveWithFullIntegration() {
        assertEquals(ids(1L, 4L), new HashSet<>(this.lmsSetupDAO.idsOfActiveWithFullIntegration(null).getOrThrow()));
        assertEquals(ids(1L), new HashSet<>(this.lmsSetupDAO.idsOfActiveWithFullIntegration(1L).getOrThrow()));
        assertEquals(ids(4L), new HashSet<>(this.lmsSetupDAO.idsOfActiveWithFullIntegration(2L).getOrThrow()));
        assertTrue(this.lmsSetupDAO.idsOfActiveWithFullIntegration(3L).getOrThrow().isEmpty());
    }

    @Test
    public void testAllIdsFullIntegration() {
        // all of a type with full integration feature, active or not
        assertEquals(ids(1L, 4L, 5L), new HashSet<>(this.lmsSetupDAO.allIdsFullIntegration().getOrThrow()));
    }

    @Test
    public void testGetLmsSetupIdByConnectionId() {
        assertEquals(Long.valueOf(4L), this.lmsSetupDAO.getLmsSetupIdByConnectionId("conn4").getOrThrow());
        assertEquals(Long.valueOf(3L), this.lmsSetupDAO.getLmsSetupIdByConnectionId("conn3").getOrThrow());

        final Result<Long> result = this.lmsSetupDAO.getLmsSetupIdByConnectionId("unknown");
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof NoResourceFoundException);
    }

    @Test
    public void testAllMatchingNoFilter() {
        assertEquals(ALL_IDS, allMatching(new FilterMap()));
    }

    @Test
    public void testAllMatchingInstitution() {
        assertEquals(ids(1L, 2L, 3L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "1")));
        assertEquals(ids(4L, 5L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "2")));
        assertTrue(allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "3")).isEmpty());
    }

    @Test
    public void testAllMatchingWithInstitutionJoin() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(FilterMap.ATTR_ADD_INSITUTION_JOIN, "true")
                .put(Entity.FILTER_ATTR_INSTITUTION, "1")
                .create();
        assertEquals(ids(1L, 2L, 3L), allMatching(filterMap));
        assertEquals(ALL_IDS, allMatching(filter(FilterMap.ATTR_ADD_INSITUTION_JOIN, "true")));
    }

    @Test
    public void testAllMatchingName() {
        assertEquals(ids(1L), allMatching(filter(Entity.FILTER_ATTR_NAME, "LMS One")));
        // name filter is a wildcard filter
        assertEquals(ids(1L, 2L, 3L, 4L), allMatching(filter(Entity.FILTER_ATTR_NAME, "LMS")));
        assertTrue(allMatching(filter(Entity.FILTER_ATTR_NAME, "Unknown")).isEmpty());
    }

    @Test
    public void testAllMatchingType() {
        assertEquals(ids(1L, 5L), allMatching(filter(LmsSetup.FILTER_ATTR_LMS_TYPE, "MOCKUP")));
        assertEquals(ids(2L), allMatching(filter(LmsSetup.FILTER_ATTR_LMS_TYPE, "MOODLE")));
        assertTrue(allMatching(filter(LmsSetup.FILTER_ATTR_LMS_TYPE, "OPEN_OLAT")).isEmpty());
    }

    @Test
    public void testAllMatchingActive() {
        assertEquals(ids(1L, 2L, 4L, 5L), allMatching(filter(Entity.FILTER_ATTR_ACTIVE, "true")));
        assertEquals(ids(3L), allMatching(filter(Entity.FILTER_ATTR_ACTIVE, "false")));
    }

    @Test
    public void testAllMatchingCombined() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(Entity.FILTER_ATTR_INSTITUTION, "2")
                .put(LmsSetup.FILTER_ATTR_LMS_TYPE, "MOCKUP")
                .put(Entity.FILTER_ATTR_ACTIVE, "true")
                .create();
        assertEquals(ids(5L), allMatching(filterMap));
    }

    @Test
    public void testAllMatchingPredicate() {
        final Result<Collection<LmsSetup>> result = this.lmsSetupDAO.allMatching(
                new FilterMap(),
                lms -> lms.integrationActive);
        assertNoError(result);
        assertEquals(ids(1L, 4L), ids(result.get()));
    }

    // ---- state checks -----------------------------------------------------------------------

    @Test
    public void testIsUpToDate() {
        assertTrue(this.lmsSetupDAO.isUpToDate(this.lmsSetupDAO.byPK(1L).getOrThrow()));
        // no update time on both sides
        assertTrue(this.lmsSetupDAO.isUpToDate(this.lmsSetupDAO.byPK(2L).getOrThrow()));

        assertFalse(this.lmsSetupDAO.isUpToDate(lmsSetup(1L, 1L, "LMS One", 999L)));
        assertFalse(this.lmsSetupDAO.isUpToDate(lmsSetup(1L, 1L, "LMS One", null)));
        assertFalse(this.lmsSetupDAO.isUpToDate(lmsSetup(2L, 1L, "LMS Two", 1000L)));
        assertFalse(this.lmsSetupDAO.isUpToDate(lmsSetup(9999L, 1L, "Unknown", 1000L)));
    }

    @Test
    public void testIsUpToDateAfterSave() {
        final LmsSetup before = this.lmsSetupDAO.byPK(1L).getOrThrow();
        final LmsSetup saved = this.lmsSetupDAO.save(before).getOrThrow();

        assertFalse(this.lmsSetupDAO.isUpToDate(before));
        assertTrue(this.lmsSetupDAO.isUpToDate(saved));
    }

    @Test
    public void testIsActive() {
        assertTrue(this.lmsSetupDAO.isActive("1"));
        assertFalse(this.lmsSetupDAO.isActive("3"));
        assertFalse(this.lmsSetupDAO.isActive("9999"));
        assertFalse(this.lmsSetupDAO.isActive(null));
        assertFalse(this.lmsSetupDAO.isActive(" "));
    }

    @Test
    public void testIsIntegrationActive() {
        assertTrue(this.lmsSetupDAO.isIntegrationActive(1L));
        assertTrue(this.lmsSetupDAO.isIntegrationActive(4L));
        assertFalse(this.lmsSetupDAO.isIntegrationActive(2L));
        assertFalse(this.lmsSetupDAO.isIntegrationActive(9999L));
    }

    // ---- createNew --------------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final long before = System.currentTimeMillis();
        final Result<LmsSetup> result = this.lmsSetupDAO.createNew(new LmsSetup(
                null, 1L, "New LMS", LmsType.MOODLE, "newClient", "newSecret", "http://new", "newToken",
                "new.proxy", 3128, "newProxyUser", "newProxySecret", true, null, null, true));
        assertNoError(result);

        final LmsSetup created = result.get();
        assertNotNull(created.id);
        assertFalse(ALL_IDS.contains(created.id));
        assertEquals(Long.valueOf(1L), created.institutionId);
        assertEquals("New LMS", created.name);
        assertEquals(LmsType.MOODLE, created.lmsType);
        assertEquals("http://new", created.lmsApiUrl);
        assertEquals("newClient", created.lmsAuthName);
        assertEquals("new.proxy", created.getProxyHost());
        assertEquals(Integer.valueOf(3128), created.getProxyPort());
        assertEquals("newProxyUser", created.proxyAuthUsername);
        // secrets are decrypted for the domain model
        assertEquals("newSecret", created.lmsAuthSecret);
        assertEquals("newToken", created.lmsRestApiToken);
        assertEquals("newProxySecret", created.proxyAuthSecret);
        // a new setup is always inactive and without integration
        assertEquals(Boolean.FALSE, created.active);
        assertEquals(Boolean.FALSE, created.integrationActive);
        assertNotNull(created.connectionId);
        assertTrue(created.updateTime >= before);

        // secrets are stored encrypted
        final LmsSetupRecord record = this.lmsSetupRecordMapper.selectByPrimaryKey(created.id).get();
        assertNotEquals("newSecret", record.getLmsClientsecret());
        assertNotEquals("newToken", record.getLmsRestApiToken());
        assertNotEquals("newProxySecret", record.getLmsProxyAuthSecret());

        assertEquals("New LMS", this.lmsSetupDAO.byPK(created.id).getOrThrow().name);
    }

    @Test
    public void testCreateNewUniqueConnectionId() {
        final LmsSetup created1 = this.lmsSetupDAO.createNew(lmsSetup(null, 1L, "New LMS 1", null)).getOrThrow();
        final LmsSetup created2 = this.lmsSetupDAO.createNew(lmsSetup(null, 1L, "New LMS 2", null)).getOrThrow();
        assertNotEquals(created1.connectionId, created2.connectionId);
        assertEquals(created2.id, this.lmsSetupDAO.getLmsSetupIdByConnectionId(created2.connectionId).getOrThrow());
    }

    @Test
    public void testCreateNewUniqueName() {
        final Result<LmsSetup> result = this.lmsSetupDAO.createNew(lmsSetup(null, 1L, "LMS One", null));
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof APIMessageException);
        assertEquals(ALL_IDS, allIds());

        // same name in another institution is allowed
        assertNoError(this.lmsSetupDAO.createNew(lmsSetup(null, 2L, "LMS One", null)));
    }

    @Test
    public void testCreateNewWithoutType() {
        final Result<LmsSetup> result = this.lmsSetupDAO.createNew(new LmsSetup(
                null, 1L, "New LMS", null, null, null, null, null, null, null, null, null, null, null, null, null));
        assertTrue(result.hasError());
        assertEquals(ALL_IDS, allIds());
    }

    // ---- save -------------------------------------------------------------------------------

    @Test
    public void testSave() {
        final long before = System.currentTimeMillis();
        final Result<LmsSetup> result = this.lmsSetupDAO.save(new LmsSetup(
                1L, 2L, "LMS One Changed", LmsType.MOODLE, "otherClient", "otherSecret", "http://other",
                "otherToken", "other.proxy", 9090, "otherProxyUser", "otherProxySecret", false, null, "otherConn",
                false));
        assertNoError(result);

        final LmsSetup saved = result.get();
        assertEquals(Long.valueOf(1L), saved.id);
        assertEquals("LMS One Changed", saved.name);
        assertEquals("http://other", saved.lmsApiUrl);
        assertEquals("otherClient", saved.lmsAuthName);
        assertEquals("otherSecret", saved.lmsAuthSecret);
        assertEquals("otherToken", saved.lmsRestApiToken);
        assertEquals("other.proxy", saved.getProxyHost());
        assertEquals(Integer.valueOf(9090), saved.getProxyPort());
        assertEquals("otherProxyUser", saved.proxyAuthUsername);
        assertEquals("otherProxySecret", saved.proxyAuthSecret);
        assertTrue(saved.updateTime >= before);

        // institution, type, active, connection id and integration are not changed by save
        assertEquals(Long.valueOf(1L), saved.institutionId);
        assertEquals(LmsType.MOCKUP, saved.lmsType);
        assertEquals(Boolean.TRUE, saved.active);
        assertEquals("conn1", saved.connectionId);
        assertEquals(Boolean.TRUE, saved.integrationActive);

        final LmsSetupRecord record = this.lmsSetupRecordMapper.selectByPrimaryKey(1L).get();
        assertNotEquals("otherSecret", record.getLmsClientsecret());
        assertEquals("LMS One Changed", this.lmsSetupDAO.byPK(1L).getOrThrow().name);
    }

    @Test
    public void testSaveClearsValues() {
        final LmsSetup saved = this.lmsSetupDAO.save(lmsSetup(4L, 2L, "LMS Inst2", null)).getOrThrow();

        assertNull(saved.lmsApiUrl);
        assertNull(saved.getProxyHost());
        assertNull(saved.getProxyPort());
        assertNull(saved.proxyAuthUsername);
        assertNull(saved.proxyAuthSecret);
    }

    @Test
    public void testSaveKeepsSecretsOfDomainModel() {
        // a secret that is saved twice from the domain model is still the same plain secret
        this.lmsSetupDAO.save(lmsSetupWithSecret(1L, "mySecret")).getOrThrow();
        final LmsSetup loaded = this.lmsSetupDAO.byPK(1L).getOrThrow();
        assertEquals("mySecret", loaded.lmsAuthSecret);

        final LmsSetup savedAgain = this.lmsSetupDAO.save(loaded).getOrThrow();
        assertEquals("mySecret", savedAgain.lmsAuthSecret);

        // an already encrypted secret is not encrypted again
        final String encrypted = this.lmsSetupRecordMapper.selectByPrimaryKey(1L).get().getLmsClientsecret();
        final LmsSetup savedEncrypted = this.lmsSetupDAO.save(lmsSetupWithSecret(1L, encrypted)).getOrThrow();
        assertEquals("mySecret", savedEncrypted.lmsAuthSecret);
        assertEquals(encrypted, this.lmsSetupRecordMapper.selectByPrimaryKey(1L).get().getLmsClientsecret());
    }

    @Test
    public void testSaveCreatesMissingConnectionId() {
        final LmsSetup saved = this.lmsSetupDAO.save(lmsSetup(2L, 1L, "LMS Two", null)).getOrThrow();
        assertNotNull(saved.connectionId);
        assertEquals(Long.valueOf(2L), this.lmsSetupDAO.getLmsSetupIdByConnectionId(saved.connectionId).getOrThrow());
    }

    @Test
    public void testSaveUniqueName() {
        final Result<LmsSetup> result = this.lmsSetupDAO.save(lmsSetup(2L, 1L, "LMS One", null));
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof APIMessageException);
        assertEquals("LMS Two", this.lmsSetupDAO.byPK(2L).getOrThrow().name);

        // same name as in another institution is allowed
        assertNoError(this.lmsSetupDAO.save(lmsSetup(2L, 1L, "LMS Inst2", null)));
    }

    @Test
    public void testSaveNotExisting() {
        assertNotFound(this.lmsSetupDAO.save(lmsSetup(9999L, 1L, "Unknown", null)));
        assertEquals(ALL_IDS, allIds());
    }

    // ---- activation -------------------------------------------------------------------------

    @Test
    public void testSetActive() {
        final Result<Collection<EntityKey>> result = this.lmsSetupDAO.setActive(keys(1L, 3L), false);
        assertNoError(result);
        assertEquals(keys(1L, 3L), new HashSet<>(result.get()));

        assertFalse(this.lmsSetupDAO.isActive("1"));
        assertFalse(this.lmsSetupDAO.isActive("3"));
        assertTrue(this.lmsSetupDAO.isActive("2"));
        assertTrue(this.lmsSetupDAO.byPK(1L).getOrThrow().updateTime > 1000L);

        this.lmsSetupDAO.setActive(keys(3L), true).getOrThrow();
        assertTrue(this.lmsSetupDAO.isActive("3"));
    }

    @Test
    public void testSetActiveEmpty() {
        assertTrue(this.lmsSetupDAO.setActive(Collections.emptySet(), false).getOrThrow().isEmpty());
        assertTrue(this.lmsSetupDAO.setActive((Set<EntityKey>) null, false).getOrThrow().isEmpty());
        assertEquals(ids(1L, 2L, 4L, 5L), ids(this.lmsSetupDAO.all(null, true).getOrThrow()));
    }

    @Test
    public void testSetIntegrationActive() {
        final Result<LmsSetup> result = this.lmsSetupDAO.setIntegrationActive(2L, true);
        assertNoError(result);
        assertEquals(Boolean.TRUE, result.get().integrationActive);
        assertNotNull(result.get().updateTime);
        assertTrue(this.lmsSetupDAO.isIntegrationActive(2L));

        assertEquals(Boolean.FALSE, this.lmsSetupDAO.setIntegrationActive(1L, false).getOrThrow().integrationActive);
        assertFalse(this.lmsSetupDAO.isIntegrationActive(1L));
    }

    @Test
    public void testSetIntegrationActiveNotExisting() {
        assertNotFound(this.lmsSetupDAO.setIntegrationActive(9999L, true));
    }

    // ---- credentials ------------------------------------------------------------------------

    @Test
    public void testGetLmsAPIAccessCredentials() {
        final LmsSetup created = this.lmsSetupDAO.createNew(new LmsSetup(
                null, 1L, "New LMS", LmsType.MOODLE, "newClient", "newSecret", "http://new", "newToken",
                null, null, null, null, null, null, null, null))
                .getOrThrow();

        final Result<ClientCredentials> result = this.lmsSetupDAO.getLmsAPIAccessCredentials(
                String.valueOf(created.id));
        assertNoError(result);

        final ClientCredentials credentials = result.get();
        assertEquals("newClient", credentials.clientIdAsString());
        // the credentials are given encrypted
        assertNotEquals("newSecret", credentials.secretAsString());
        assertEquals("newSecret",
                this.clientCredentialService.getPlainClientSecret(credentials).getOrThrow().toString());
        assertEquals("newToken",
                this.clientCredentialService.getPlainAccessToken(credentials).getOrThrow().toString());
    }

    @Test
    public void testGetLmsAPIAccessCredentialsWithoutSecret() {
        final ClientCredentials credentials = this.lmsSetupDAO.getLmsAPIAccessCredentials("1").getOrThrow();
        assertEquals("client1", credentials.clientIdAsString());
        assertFalse(credentials.hasSecret());
        assertFalse(credentials.hasAccessToken());
    }

    @Test
    public void testGetLmsAPIAccessCredentialsNotExisting() {
        assertNotFound(this.lmsSetupDAO.getLmsAPIAccessCredentials("9999"));
    }

    @Test
    public void testGetLmsAPIAccessProxyData() {
        final Result<ProxyData> result = this.lmsSetupDAO.getLmsAPIAccessProxyData("4");
        assertNoError(result);

        final ProxyData proxyData = result.get();
        assertEquals("proxy.host", proxyData.proxyName);
        assertEquals(8080, proxyData.proxyPort);
        assertEquals("proxyUser", proxyData.clientCredentials.clientIdAsString());
        assertEquals("proxySecret", proxyData.clientCredentials.secretAsString());
    }

    @Test
    public void testGetLmsAPIAccessProxyDataWithoutProxy() {
        assertTrue(this.lmsSetupDAO.getLmsAPIAccessProxyData("1").hasError());
        assertNotFound(this.lmsSetupDAO.getLmsAPIAccessProxyData("9999"));
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Result<Collection<EntityKey>> result = this.lmsSetupDAO.delete(keys(2L, 3L));
        assertNoError(result);
        assertEquals(keys(2L, 3L), new HashSet<>(result.get()));
        assertEquals(ids(1L, 4L, 5L), allIds());
    }

    @Test
    public void testDeleteEmpty() {
        assertTrue(this.lmsSetupDAO.delete(Collections.emptySet()).getOrThrow().isEmpty());
        assertTrue(this.lmsSetupDAO.delete(null).getOrThrow().isEmpty());
        assertEquals(ALL_IDS, allIds());
    }

    // ---- dependencies -----------------------------------------------------------------------

    @Test
    public void testGetDependencies() {
        assertEquals(ids(1L, 2L, 3L), dependencyIds(EntityType.INSTITUTION, "1"));
        assertEquals(ids(4L, 5L), dependencyIds(EntityType.INSTITUTION, "2"));
        assertTrue(dependencyIds(EntityType.INSTITUTION, "3").isEmpty());
        // only institutions have LMS setups as dependencies
        assertTrue(dependencyIds(EntityType.USER, "user1").isEmpty());
        assertTrue(dependencyIds(EntityType.EXAM, "1").isEmpty());
    }

    @Test
    public void testGetDependenciesNames() {
        final Map<Long, EntityDependency> dependencies = this.lmsSetupDAO
                .getDependencies(bulkAction(EntityType.INSTITUTION, "1"))
                .stream()
                .collect(Collectors.toMap(d -> Long.valueOf(d.self.modelId), d -> d));

        assertEquals(new EntityKey(1L, EntityType.INSTITUTION), dependencies.get(1L).parent);
        assertEquals(EntityType.LMS_SETUP, dependencies.get(1L).self.entityType);
        assertEquals("LMS One", dependencies.get(1L).name);
        assertEquals("http://lms1", dependencies.get(1L).description);
    }

    // ---- helpers ----------------------------------------------------------------------------

    private Set<Long> allMatching(final FilterMap filterMap) {
        final Result<Collection<LmsSetup>> result = this.lmsSetupDAO.allMatching(filterMap);
        assertNoError(result);
        return ids(result.get());
    }

    private Set<Long> dependencyIds(final EntityType sourceType, final String modelId) {
        return this.lmsSetupDAO.getDependencies(bulkAction(sourceType, modelId))
                .stream()
                .map(d -> Long.valueOf(d.self.modelId))
                .collect(Collectors.toSet());
    }

    private Set<Long> allIds() {
        return this.lmsSetupRecordMapper.select(c -> c).stream()
                .map(LmsSetupRecord::getId)
                .collect(Collectors.toSet());
    }

    private static LmsSetup lmsSetup(final Long id, final Long institutionId, final String name, final Long updateTime) {
        return new LmsSetup(
                id, institutionId, name, LmsType.MOCKUP, null, null, null, null,
                null, null, null, null, null, updateTime, null, null);
    }

    private static LmsSetup lmsSetupWithSecret(final Long id, final String secret) {
        return new LmsSetup(
                id, 1L, "LMS One", LmsType.MOCKUP, "client1", secret, "http://lms1", null,
                null, null, null, null, null, null, null, null);
    }

    private static BulkAction bulkAction(final EntityType sourceType, final String modelId) {
        return new BulkAction(
                BulkActionType.HARD_DELETE,
                sourceType,
                Collections.singletonList(new EntityKey(modelId, sourceType)),
                EnumSet.of(EntityType.LMS_SETUP));
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static Set<EntityKey> keys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.LMS_SETUP))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<LmsSetup> lmsSetups) {
        return lmsSetups.stream().map(lms -> lms.id).collect(Collectors.toSet());
    }

    private static void assertNotFound(final Result<?> result) {
        assertTrue("Expected an error result", result.hasError());
        assertTrue(
                "Expected ResourceNotFoundException but was: " + result.getError(),
                result.getError() instanceof ResourceNotFoundException);
    }

    private static void assertNoError(final Result<?> result) {
        if (result.hasError()) {
            throw new AssertionError("Unexpected error result: " + result.getError(), result.getError());
        }
    }
}
