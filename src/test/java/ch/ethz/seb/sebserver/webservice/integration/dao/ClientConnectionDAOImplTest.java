/*
 * Copyright (c) 2026 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.integration.dao;

import static org.junit.Assert.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.API.BulkActionType;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.Entity;
import ch.ethz.seb.sebserver.gbl.model.EntityDependency;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.exam.Exam;
import ch.ethz.seb.sebserver.gbl.model.session.ClientConnection;
import ch.ethz.seb.sebserver.gbl.model.session.ClientConnection.ConnectionStatus;
import ch.ethz.seb.sebserver.gbl.model.session.ScreenProctoringGroup;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientEventRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientEventRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientIndicatorRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientIndicatorRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientInstructionRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientInstructionRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientNotificationRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientNotificationRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ClientConnectionRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.impl.BulkAction;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ClientConnectionDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.ClientConnectionDAOImpl;

/** Integration tests for {@link ClientConnectionDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * client-connection-test-data.sql for the rest):
 * <pre>
 *  exams: 1 (inst 1, lms 1, owner user1), 2 (inst 1, lms 1, owner user4), 3 (inst 2, lms 2, owner user4),
 *         4 (inst 1, lms 1, owner user1, no connections)
 *  screen proctoring groups: 1 (exam 1), 2 (exam 1), 3 (exam 3)
 *
 *  id | inst | exam | status               | token  | session | address     | virtual      | update | sps group / update
 *   1 | 1    | 1    | ACTIVE               | token1 | user-a  | 10.0.0.1    | vdi-client-1 | 1001   | 1 / 0 (room 1)
 *   2 | 1    | 1    | ACTIVE               | token2 | user-b  | 10.0.0.2    |              | 2001   |   / 1
 *   3 | 1    | 1    | CONNECTION_REQUESTED | token3 | user-c  | 10.0.0.3    |              | 3001   |   / NULL
 *   4 | 1    | 1    | READY                | token4 |         | 10.0.0.4    | vdi-dup      | 4001   | 2 / 0
 *   5 | 1    | 1    | CLOSED               | token5 | user-a2 | 192.168.1.5 | vdi-dup      | 5001   |   / 0
 *   6 | 1    | 1    | DISABLED             | token6 | user-d  | 192.168.1.6 |              | 6001   |   / 0
 *   7 | 1    | 2    | ACTIVE               | token7 | user-e  | 10.0.1.7    |              | 7001   |   / 1
 *   8 | 2    | 3    | ACTIVE               | token8 | user-f  | 10.0.2.8    |              | 8001   | 3 / 0
 *   9 | 2    |      | CONNECTION_REQUESTED | token9 |         | 10.0.2.9    |              | 9001   |   / 0
 *
 *  id | security check granted | ask   | client version | client version granted
 *   1 | 1                      | ask-1 | 3.5.0          | 1
 *   2 | NULL                   | ask-2 | 3.6.0          | NULL
 *   3 | 0                      | ask-1 |                | NULL
 *   5 | 0                      | ask-1 |                | NULL
 *
 *  related data: indicators (1, 1, 2, 7), events (1, 7), notifications (1, 7), instructions (token1, token7)
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:client-connection-test-data.sql" })
public class ClientConnectionDAOImplTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
    private static final Set<Long> EXAM_1_IDS = ids(1L, 2L, 3L, 4L, 5L, 6L);

    @Autowired
    private ClientConnectionDAO clientConnectionDAO;
    @Autowired
    private ClientIndicatorRecordMapper clientIndicatorRecordMapper;
    @Autowired
    private ClientEventRecordMapper clientEventRecordMapper;
    @Autowired
    private ClientNotificationRecordMapper clientNotificationRecordMapper;
    @Autowired
    private ClientInstructionRecordMapper clientInstructionRecordMapper;

    @Before
    public void clearConnectionTokenCache() {
        // the cache is not reset with the database between tests
        for (long examId = 1; examId <= 4; examId++) {
            this.clientConnectionDAO.evictConnectionTokenCache(examId);
        }
    }

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.CLIENT_CONNECTION, this.clientConnectionDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<ClientConnection> result = this.clientConnectionDAO.byPK(1L);
        assertNoError(result);

        final ClientConnection cc = result.get();
        assertEquals(Long.valueOf(1L), cc.id);
        assertEquals(Long.valueOf(1L), cc.institutionId);
        assertEquals(Long.valueOf(1L), cc.examId);
        assertEquals(ConnectionStatus.ACTIVE, cc.status);
        assertEquals("token1", cc.connectionToken);
        assertEquals("user-a", cc.userSessionId);
        assertEquals("10.0.0.1", cc.clientAddress);
        // the SEB client user id is stored in the virtual_client_address column
        assertEquals("vdi-client-1", cc.sebClientUserId);
        assertEquals(Boolean.FALSE, cc.vdi);
        assertNull(cc.vdiPairToken);
        assertEquals(Long.valueOf(1000L), cc.creationTime);
        assertEquals(Long.valueOf(1001L), cc.updateTime);
        assertEquals(Long.valueOf(1L), cc.screenProctoringGroupId);
        assertEquals(Boolean.FALSE, cc.screenProctoringGroupUpdate);
        assertEquals(Long.valueOf(1L), cc.remoteProctoringRoomId);
        assertEquals(Boolean.FALSE, cc.remoteProctoringRoomUpdate);
        assertEquals("machine1", cc.sebMachineName);
        assertEquals("Windows 11", cc.sebOSName);
        assertEquals("3.5.0", cc.sebVersion);
        assertEquals(Boolean.TRUE, cc.securityCheckGranted);
        assertEquals("ask-1", cc.ask);
        assertEquals(Boolean.TRUE, cc.clientVersionGranted);
    }

    @Test
    public void testByPKWithNullValues() {
        final ClientConnection cc = this.clientConnectionDAO.byPK(3L).get();
        assertEquals(ConnectionStatus.CONNECTION_REQUESTED, cc.status);
        assertNull(cc.screenProctoringGroupId);
        // NULL update flags are mapped to false
        assertEquals(Boolean.FALSE, cc.screenProctoringGroupUpdate);
        assertEquals(Boolean.FALSE, cc.remoteProctoringRoomUpdate);
        assertEquals(Boolean.FALSE, cc.securityCheckGranted);
        assertNull(cc.clientVersionGranted);
        assertNull(cc.sebVersion);
        assertNull(this.clientConnectionDAO.byPK(2L).get().securityCheckGranted);
    }

    @Test
    public void testByPKVdi() {
        final ClientConnection cc = this.clientConnectionDAO.byPK(7L).get();
        assertEquals(Boolean.TRUE, cc.vdi);
        assertEquals("vdi-pair", cc.vdiPairToken);
        assertEquals(Boolean.TRUE, cc.screenProctoringGroupUpdate);
    }

    @Test
    public void testByPKWithoutExam() {
        final ClientConnection cc = this.clientConnectionDAO.byPK(9L).get();
        assertNull(cc.examId);
        assertNull(cc.userSessionId);
    }

    @Test
    public void testByPKNotFound() {
        assertNotFound(this.clientConnectionDAO.byPK(9999L));
    }

    @Test
    public void testByConnectionToken() {
        final Result<ClientConnection> result = this.clientConnectionDAO.byConnectionToken("token8");
        assertNoError(result);
        assertEquals(Long.valueOf(8L), result.get().id);
        assertEquals(Long.valueOf(2L), result.get().institutionId);

        assertNotFound(this.clientConnectionDAO.byConnectionToken("unknown"));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<ClientConnection>> result = this.clientConnectionDAO.allOf(ids(1L, 8L, 9999L));
        assertNoError(result);
        assertEquals(ids(1L, 8L), ids(result.get()));
    }

    @Test
    public void testAllOfEmptyOrNull() {
        Result<Collection<ClientConnection>> result = this.clientConnectionDAO.allOf(Collections.<Long> emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.clientConnectionDAO.allOf(null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    // ---- allMatching ------------------------------------------------------------------------

    @Test
    public void testAllMatchingWithoutFilter() {
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap())));
    }

    @Test
    public void testAllMatchingInstitution() {
        assertEquals(ids(8L, 9L), ids(allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "2"))));
    }

    @Test
    public void testAllMatchingWithInstitutionJoin() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(FilterMap.ATTR_ADD_INSITUTION_JOIN, "true")
                .put(Entity.FILTER_ATTR_INSTITUTION, "1")
                .create();
        assertEquals(ids(1L, 2L, 3L, 4L, 5L, 6L, 7L), ids(allMatching(filterMap)));
    }

    @Test
    public void testAllMatchingExam() {
        assertEquals(EXAM_1_IDS, ids(allMatching(filter(ClientConnection.FILTER_ATTR_EXAM_ID, "1"))));
        assertEquals(ids(7L), ids(allMatching(filter(ClientConnection.FILTER_ATTR_EXAM_ID, "2"))));
        assertTrue(allMatching(filter(ClientConnection.FILTER_ATTR_EXAM_ID, "4")).isEmpty());
    }

    @Test
    public void testAllMatchingStatus() {
        assertEquals(
                ids(1L, 2L, 7L, 8L),
                ids(allMatching(filter(ClientConnection.FILTER_ATTR_STATUS, ConnectionStatus.ACTIVE.name()))));
        assertEquals(
                ids(3L, 9L),
                ids(allMatching(filter(
                        ClientConnection.FILTER_ATTR_STATUS,
                        ConnectionStatus.CONNECTION_REQUESTED.name()))));
    }

    @Test
    public void testAllMatchingSessionId() {
        // session id filter is a SQL wildcard (%session%)
        assertEquals(ids(1L, 5L), ids(allMatching(filter(ClientConnection.FILTER_ATTR_SESSION_ID, "user-a"))));
        assertEquals(ids(2L), ids(allMatching(filter(ClientConnection.FILTER_ATTR_SESSION_ID, "user-b"))));
    }

    @Test
    public void testAllMatchingIPAddress() {
        assertEquals(ids(5L, 6L), ids(allMatching(filter(ClientConnection.FILTER_ATTR_IP_STRING, "192.168"))));
        assertEquals(ids(8L, 9L), ids(allMatching(filter(ClientConnection.FILTER_ATTR_IP_STRING, "10.0.2."))));
    }

    @Test
    public void testAllMatchingTokenList() {
        assertEquals(
                ids(1L, 7L),
                ids(allMatching(filter(ClientConnection.FILTER_ATTR_TOKEN_LIST, "token1,token7,unknown"))));
    }

    @Test
    public void testAllMatchingInfo() {
        // info filter matches client version, OS name or client address
        assertEquals(ids(1L), ids(allMatching(filter(ClientConnection.FILTER_ATTR_INFO, "3.5"))));
        assertEquals(ids(2L), ids(allMatching(filter(ClientConnection.FILTER_ATTR_INFO, "macOS"))));
        assertEquals(ids(6L), ids(allMatching(filter(ClientConnection.FILTER_ATTR_INFO, "192.168.1.6"))));
        assertEquals(ids(1L, 2L, 3L, 4L), ids(allMatching(filter(ClientConnection.FILTER_ATTR_INFO, "10.0.0."))));
        assertTrue(allMatching(filter(ClientConnection.FILTER_ATTR_INFO, "unknown")).isEmpty());
    }

    @Test
    public void testAllMatchingCombinedFilterAndPredicate() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(ClientConnection.FILTER_ATTR_EXAM_ID, "1")
                .put(ClientConnection.FILTER_ATTR_STATUS, ConnectionStatus.ACTIVE.name())
                .create();
        assertEquals(ids(1L, 2L), ids(allMatching(filterMap)));

        final Result<Collection<ClientConnection>> result = this.clientConnectionDAO.allMatching(
                filterMap,
                cc -> Boolean.TRUE.equals(cc.securityCheckGranted));
        assertNoError(result);
        assertEquals(ids(1L), ids(result.get()));
    }

    // ---- connection tokens ------------------------------------------------------------------

    @Test
    public void testGetConnectionTokens() {
        assertEquals(
                tokens("token1", "token2", "token3", "token4", "token5", "token6"),
                new HashSet<>(this.clientConnectionDAO.getConnectionTokens(1L).get()));
        assertEquals(tokens("token8"), new HashSet<>(this.clientConnectionDAO.getConnectionTokens(3L).get()));
        assertTrue(this.clientConnectionDAO.getConnectionTokens(4L).get().isEmpty());
    }

    @Test
    public void testGetConnectionTokensIsCached() {
        assertEquals(6, this.clientConnectionDAO.getConnectionTokens(1L).get().size());

        this.clientConnectionDAO.createNew(newConnection("newToken", 1L)).getOrThrow();
        // cached result until the cache is evicted
        assertEquals(6, this.clientConnectionDAO.getConnectionTokens(1L).get().size());

        this.clientConnectionDAO.evictConnectionTokenCache(1L);
        assertEquals(7, this.clientConnectionDAO.getConnectionTokens(1L).get().size());
        assertTrue(this.clientConnectionDAO.getConnectionTokens(1L).get().contains("newToken"));
    }

    @Test
    public void testGetActiveConnectionTokens() {
        assertEquals(
                tokens("token1", "token2"),
                new HashSet<>(this.clientConnectionDAO.getActiveConnectionTokens(1L).get()));
        assertTrue(this.clientConnectionDAO.getActiveConnectionTokens(4L).get().isEmpty());
    }

    @Test
    public void testGetAllActiveConnectionTokens() {
        // ACTIVE, READY and CONNECTION_REQUESTED
        assertEquals(
                tokens("token1", "token2", "token3", "token4"),
                new HashSet<>(this.clientConnectionDAO.getAllActiveConnectionTokens(1L).get()));
        assertEquals(
                tokens("token7"),
                new HashSet<>(this.clientConnectionDAO.getAllActiveConnectionTokens(2L).get()));
    }

    @Test
    public void testHasActiveSEBConnections() {
        assertTrue(this.clientConnectionDAO.hasActiveSEBConnections(1L));
        assertTrue(this.clientConnectionDAO.hasActiveSEBConnections(3L));
        assertFalse(this.clientConnectionDAO.hasActiveSEBConnections(4L));
        assertFalse(this.clientConnectionDAO.hasActiveSEBConnections(9999L));
    }

    @Test
    public void testGetInactiveConnectionTokens() {
        final Result<Collection<String>> result = this.clientConnectionDAO.getInactiveConnectionTokens(
                tokens("token1", "token3", "token4", "token5", "token6", "unknown"));
        assertNoError(result);
        assertEquals(tokens("token5", "token6"), new HashSet<>(result.get()));
    }

    @Test
    public void testGetInactiveConnectionTokensEmptyOrNull() {
        assertTrue(this.clientConnectionDAO.getInactiveConnectionTokens(Collections.emptySet()).get().isEmpty());
        assertTrue(this.clientConnectionDAO.getInactiveConnectionTokens(null).get().isEmpty());
    }

    @Test
    public void testGetAllIdsForConnectionTokens() {
        final Result<Map<Long, String>> result = this.clientConnectionDAO.getAllIdsForConnectionTokens(
                1L,
                tokens("token1", "token2", "token7", "unknown"));
        assertNoError(result);

        final Map<Long, String> expected = new HashMap<>();
        expected.put(1L, "token1");
        expected.put(2L, "token2");
        assertEquals(expected, result.get());

        assertTrue(this.clientConnectionDAO.getAllIdsForConnectionTokens(1L, Collections.emptySet()).get().isEmpty());
        assertTrue(this.clientConnectionDAO.getAllIdsForConnectionTokens(1L, null).get().isEmpty());
    }

    // ---- exam related -----------------------------------------------------------------------

    @Test
    public void testGetAllConnectionIdsForExam() {
        assertEquals(EXAM_1_IDS, new HashSet<>(this.clientConnectionDAO.getAllConnectionIdsForExam(1L).get()));
        assertTrue(this.clientConnectionDAO.getAllConnectionIdsForExam(4L).get().isEmpty());
    }

    @Test
    public void testNumberOfConnectionsOfExam() {
        assertEquals(Long.valueOf(6L), this.clientConnectionDAO.numberOfConnectionsOfExam(1L));
        assertEquals(Long.valueOf(1L), this.clientConnectionDAO.numberOfConnectionsOfExam(2L));
        assertEquals(Long.valueOf(0L), this.clientConnectionDAO.numberOfConnectionsOfExam(4L));
    }

    @Test
    public void testGetSecurityKeyConnectionRecords() {
        assertEquals(EXAM_1_IDS, recordIds(this.clientConnectionDAO.getSecurityKeyConnectionRecords(1L)));
        assertTrue(this.clientConnectionDAO.getSecurityKeyConnectionRecords(4L).get().isEmpty());
    }

    @Test
    public void testGetAllActiveNotGranted() {
        // connecting or active, security check not granted (0 or NULL) and with an ASK
        assertEquals(ids(2L, 3L), recordIds(this.clientConnectionDAO.getAllActiveNotGranted(1L)));
        assertTrue(this.clientConnectionDAO.getAllActiveNotGranted(2L).get().isEmpty());
    }

    @Test
    public void testCountSignatureHashes() {
        // connection 5 has the same ASK but is CLOSED
        assertEquals(Long.valueOf(2L), this.clientConnectionDAO.countSignatureHashes(1L, "ask-1").get());
        assertEquals(Long.valueOf(1L), this.clientConnectionDAO.countSignatureHashes(1L, "ask-2").get());
        assertEquals(Long.valueOf(0L), this.clientConnectionDAO.countSignatureHashes(1L, "unknown").get());
        assertEquals(Long.valueOf(0L), this.clientConnectionDAO.countSignatureHashes(2L, "ask-1").get());
    }

    @Test
    public void testGetAllActiveNoSEBVersionCheck() {
        // ACTIVE, with client version and without version check result
        assertEquals(ids(2L), recordIds(this.clientConnectionDAO.getAllActiveNoSEBVersionCheck(1L)));
        assertTrue(this.clientConnectionDAO.getAllActiveNoSEBVersionCheck(2L).get().isEmpty());
    }

    @Test
    public void testGetAllForUserSessionNameLike() {
        assertEquals(ids(1L, 5L), recordIds(this.clientConnectionDAO.getAllForUserSessionNameLike("user-a")));
        assertEquals(
                ids(1L, 2L, 3L, 5L, 6L, 7L, 8L),
                recordIds(this.clientConnectionDAO.getAllForUserSessionNameLike("user")));
        assertTrue(this.clientConnectionDAO.getAllForUserSessionNameLike("unknown").get().isEmpty());
    }

    @Test
    public void testGetVDIPairCompanion() {
        final Result<ClientConnectionRecord> result =
                this.clientConnectionDAO.getVDIPairCompanion(1L, "vdi-client-1");
        assertNoError(result);
        assertEquals(Long.valueOf(1L), result.get().getId());

        assertNotFound(this.clientConnectionDAO.getVDIPairCompanion(1L, "unknown"));
        assertNotFound(this.clientConnectionDAO.getVDIPairCompanion(2L, "vdi-client-1"));
        // more than one match is not a valid companion
        assertNotFound(this.clientConnectionDAO.getVDIPairCompanion(1L, "vdi-dup"));
    }

    // ---- instruction and sync status --------------------------------------------------------

    @Test
    public void testIsInInstructionStatus() {
        assertTrue(this.clientConnectionDAO.isInInstructionStatus(1L, "token1").get());
        assertTrue(this.clientConnectionDAO.isInInstructionStatus(1L, "token3").get());
        assertFalse(this.clientConnectionDAO.isInInstructionStatus(1L, "token4").get());
        assertFalse(this.clientConnectionDAO.isInInstructionStatus(1L, "token5").get());
        assertFalse(this.clientConnectionDAO.isInInstructionStatus(1L, "token7").get());
        assertFalse(this.clientConnectionDAO.isInInstructionStatus(1L, "unknown").get());
    }

    @Test
    public void testFilterForInstructionStatus() {
        final Result<Set<String>> result = this.clientConnectionDAO.filterForInstructionStatus(
                1L,
                tokens("token1", "token3", "token4", "token5", "token7"));
        assertNoError(result);
        // ACTIVE, READY and CONNECTION_REQUESTED of the given exam
        assertEquals(tokens("token1", "token3", "token4"), result.get());
    }

    @Test
    public void testFilterForInstructionStatusEmptyOrNull() {
        assertTrue(this.clientConnectionDAO.filterForInstructionStatus(1L, Collections.emptySet()).hasError());
        assertTrue(this.clientConnectionDAO.filterForInstructionStatus(1L, null).hasError());
    }

    @Test
    public void testIsUpToDate() {
        final ClientConnection cc = this.clientConnectionDAO.byPK(1L).get();
        assertTrue(this.clientConnectionDAO.isUpToDate(cc).get());

        this.clientConnectionDAO.saveSecurityCheckStatus(1L, false).getOrThrow();

        assertFalse(this.clientConnectionDAO.isUpToDate(cc).get());
        assertTrue(this.clientConnectionDAO.isUpToDate(this.clientConnectionDAO.byPK(1L).get()).get());
    }

    @Test
    public void testGetClientConnectionsOutOfSync() {
        final Result<Set<String>> result = this.clientConnectionDAO.getClientConnectionsOutOfSyc(
                1L,
                ids(1001L, 2001L, 9999L));
        assertNoError(result);
        assertEquals(tokens("token3", "token4", "token5", "token6"), result.get());

        assertTrue(this.clientConnectionDAO.getClientConnectionsOutOfSyc(4L, ids(1L)).get().isEmpty());
    }

    // ---- screen proctoring ------------------------------------------------------------------

    @Test
    public void testGetAllForScreenProctoringUpdate() {
        // screen proctoring update flag set (NULL is not considered)
        assertEquals(
                ids(2L, 7L),
                recordIds(this.clientConnectionDAO.getAllForScreenProctoringUpdate(Arrays.asList(1L, 2L))));
        assertEquals(
                ids(2L),
                recordIds(this.clientConnectionDAO.getAllForScreenProctoringUpdate(Collections.singletonList(1L))));
        assertTrue(this.clientConnectionDAO.getAllForScreenProctoringUpdate(Collections.emptyList()).get().isEmpty());
        assertTrue(this.clientConnectionDAO.getAllForScreenProctoringUpdate(null).get().isEmpty());
    }

    @Test
    public void testGetScreenProctoringGroupConnections() {
        assertEquals(ids(1L), ids(this.clientConnectionDAO.getScreenProctoringGroupConnections(1L).get()));
        assertEquals(ids(4L), ids(this.clientConnectionDAO.getScreenProctoringGroupConnections(2L).get()));
        assertTrue(this.clientConnectionDAO.getScreenProctoringGroupConnections(9999L).get().isEmpty());
    }

    @Test
    public void testAssignToScreenProctoringGroup() {
        assertNoError(this.clientConnectionDAO.assignToScreenProctoringGroup(2L, "token2", 1L));

        final ClientConnection cc = this.clientConnectionDAO.byPK(2L).get();
        assertEquals(Long.valueOf(1L), cc.screenProctoringGroupId);
        // assignment resets the update flag
        assertEquals(Boolean.FALSE, cc.screenProctoringGroupUpdate);
        assertEquals(ids(1L, 2L), ids(this.clientConnectionDAO.getScreenProctoringGroupConnections(1L).get()));
    }

    @Test
    public void testAssignToScreenProctoringGroupNull() {
        assertNoError(this.clientConnectionDAO.assignToScreenProctoringGroup(1L, "token1", null));
        assertNull(this.clientConnectionDAO.byPK(1L).get().screenProctoringGroupId);
    }

    @Test
    public void testClearAllGroupAssignments() {
        final Result<Integer> result = this.clientConnectionDAO.clearAllGroupAssignments(1L);
        assertNoError(result);
        assertEquals(Integer.valueOf(6), result.get());

        for (final Long id : EXAM_1_IDS) {
            final ClientConnection cc = this.clientConnectionDAO.byPK(id).get();
            assertNull(cc.screenProctoringGroupId);
            assertNull(cc.remoteProctoringRoomId);
        }
        // other exams are untouched
        assertEquals(Long.valueOf(3L), this.clientConnectionDAO.byPK(8L).get().screenProctoringGroupId);
    }

    @Test
    public void testMarkForScreenProctoringUpdateAndApplied() {
        this.clientConnectionDAO.markForScreenProctoringUpdate(1L);
        assertEquals(Boolean.TRUE, this.clientConnectionDAO.byPK(1L).get().screenProctoringGroupUpdate);
        assertEquals(
                ids(1L, 2L),
                recordIds(this.clientConnectionDAO.getAllForScreenProctoringUpdate(Collections.singletonList(1L))));

        this.clientConnectionDAO.markScreenProctoringApplied(1L, "token1");
        assertEquals(Boolean.FALSE, this.clientConnectionDAO.byPK(1L).get().screenProctoringGroupUpdate);
        assertEquals(
                ids(2L),
                recordIds(this.clientConnectionDAO.getAllForScreenProctoringUpdate(Collections.singletonList(1L))));
    }

    @Test
    public void testNumberOfConnectionForSPSGroup() {
        assertEquals(1L, this.clientConnectionDAO.numberOfConnectionForSPSGroup(spsGroup(1L, 1L)));
        assertEquals(1L, this.clientConnectionDAO.numberOfConnectionForSPSGroup(spsGroup(2L, 1L)));
        assertEquals(1L, this.clientConnectionDAO.numberOfConnectionForSPSGroup(spsGroup(3L, 3L)));
        // group and exam must match
        assertEquals(0L, this.clientConnectionDAO.numberOfConnectionForSPSGroup(spsGroup(1L, 2L)));
    }

    // ---- create / save ----------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final long before = System.currentTimeMillis();
        final Result<ClientConnection> result = this.clientConnectionDAO.createNew(new ClientConnection(
                null, 1L, 2L, ConnectionStatus.ACTIVE, "newToken", "new-user", "10.1.1.1",
                "Linux", "newMachine", "3.7.0", "seb-user-id", true, "pairToken",
                null, null, 1L, true, null, true, true, "new-ask", false));
        assertNoError(result);

        final ClientConnection cc = result.get();
        assertNotNull(cc.id);
        assertFalse(ALL_IDS.contains(cc.id));
        assertEquals(Long.valueOf(1L), cc.institutionId);
        assertEquals(Long.valueOf(2L), cc.examId);
        // a new connection always starts with CONNECTION_REQUESTED
        assertEquals(ConnectionStatus.CONNECTION_REQUESTED, cc.status);
        assertEquals("newToken", cc.connectionToken);
        assertEquals("new-user", cc.userSessionId);
        assertEquals("10.1.1.1", cc.clientAddress);
        assertEquals("Linux", cc.sebOSName);
        assertEquals("newMachine", cc.sebMachineName);
        assertEquals("3.7.0", cc.sebVersion);
        assertEquals("seb-user-id", cc.sebClientUserId);
        assertEquals(Boolean.TRUE, cc.vdi);
        assertEquals("pairToken", cc.vdiPairToken);
        assertTrue(cc.creationTime >= before);
        assertNotNull(cc.updateTime);
        assertEquals(Long.valueOf(1L), cc.screenProctoringGroupId);
        // update flags are not taken from the given data
        assertEquals(Boolean.FALSE, cc.screenProctoringGroupUpdate);
        assertEquals(Boolean.FALSE, cc.remoteProctoringRoomUpdate);
        assertEquals(Boolean.TRUE, cc.securityCheckGranted);
        assertEquals("new-ask", cc.ask);
        assertEquals(Boolean.FALSE, cc.clientVersionGranted);

        final ClientConnection loaded = this.clientConnectionDAO.byConnectionToken("newToken").get();
        assertEquals(cc.id, loaded.id);
        assertEquals("seb-user-id", loaded.sebClientUserId);
        assertEquals(cc.creationTime, loaded.creationTime);
    }

    @Test
    public void testSave() {
        final ClientConnection cc = this.clientConnectionDAO.byPK(2L).get();
        final Result<ClientConnection> result = this.clientConnectionDAO.save(new ClientConnection(
                cc.id, 2L, 1L, ConnectionStatus.CLOSED, "otherToken", "changed-user", "10.9.9.9",
                "Linux", "changedMachine", "3.8.0", "changed-seb-user", false, null,
                99L, null, 1L, null, null, null, true, "changed-ask", true));
        assertNoError(result);

        final ClientConnection saved = result.get();
        assertEquals(ConnectionStatus.CLOSED, saved.status);
        assertEquals("changed-user", saved.userSessionId);
        assertEquals("10.9.9.9", saved.clientAddress);
        assertEquals("Linux", saved.sebOSName);
        assertEquals("changedMachine", saved.sebMachineName);
        assertEquals("3.8.0", saved.sebVersion);
        assertEquals("changed-seb-user", saved.sebClientUserId);
        assertEquals(Boolean.TRUE, saved.securityCheckGranted);
        assertEquals("changed-ask", saved.ask);
        assertEquals(Boolean.TRUE, saved.clientVersionGranted);
        assertNotEquals(cc.updateTime, saved.updateTime);

        // not changed by save
        assertEquals(Long.valueOf(1L), saved.institutionId);
        assertEquals("token2", saved.connectionToken);
        assertEquals(cc.creationTime, saved.creationTime);
        assertNull(saved.screenProctoringGroupId);
        // the update flag is only set by save, never reset
        assertEquals(Boolean.TRUE, saved.screenProctoringGroupUpdate);
    }

    @Test
    public void testSaveSetsUpdateFlags() {
        final ClientConnection cc = this.clientConnectionDAO.byPK(1L).get();
        final ClientConnection saved = this.clientConnectionDAO.save(new ClientConnection(
                cc.id, null, cc.examId, null, null, cc.userSessionId, cc.clientAddress,
                cc.sebOSName, cc.sebMachineName, cc.sebVersion, cc.sebClientUserId, cc.vdi, cc.vdiPairToken,
                null, null, null, true, null, true, cc.securityCheckGranted, cc.ask, cc.clientVersionGranted))
                .get();

        assertEquals(Boolean.TRUE, saved.screenProctoringGroupUpdate);
        assertEquals(Boolean.TRUE, saved.remoteProctoringRoomUpdate);
        // null status is not saved
        assertEquals(ConnectionStatus.ACTIVE, saved.status);
        assertEquals(Long.valueOf(1L), saved.screenProctoringGroupId);
        assertEquals(Long.valueOf(1L), saved.remoteProctoringRoomId);
    }

    @Test
    public void testSaveNotExisting() {
        assertNotFound(this.clientConnectionDAO.save(new ClientConnection(
                9999L, 1L, 1L, ConnectionStatus.ACTIVE, "x", "x", "10.0.0.1",
                null, null, null, null, false, null, null, null, null, null, null, null, null, null, null)));
    }

    @Test
    public void testCreateNewAndSaveTruncateClientInfo() {
        // values that fit the column are stored as given
        final String fits = "m".repeat(255);
        final ClientConnection created = this.clientConnectionDAO.createNew(new ClientConnection(
                null, 1L, 1L, null, "truncToken", null, "10.1.1.1",
                fits, fits, fits, null, false, null, null, null, null, null, null, null, null, null, null))
                .getOrThrow();
        assertEquals(fits, created.sebOSName);
        assertEquals(fits, created.sebMachineName);
        assertEquals(fits, created.sebVersion);

        // longer values are truncated to 255 characters including the "..." suffix
        final String tooLong = "a".repeat(300);
        final String truncated = "a".repeat(252) + "...";
        final ClientConnection saved = this.clientConnectionDAO.save(new ClientConnection(
                created.id, null, 1L, null, null, null, "10.1.1.1",
                tooLong, tooLong, tooLong, null, false, null, null, null, null, null, null, null, null, null, null))
                .getOrThrow();
        assertEquals(truncated, saved.sebOSName);
        assertEquals(truncated, saved.sebMachineName);
        assertEquals(truncated, saved.sebVersion);

        final ClientConnection createdTooLong = this.clientConnectionDAO.createNew(new ClientConnection(
                null, 1L, 1L, null, "truncToken2", null, "10.1.1.1",
                tooLong, tooLong, tooLong, null, false, null, null, null, null, null, null, null, null, null, null))
                .getOrThrow();
        assertEquals(truncated, createdTooLong.sebOSName);
        assertEquals(truncated, createdTooLong.sebMachineName);
        assertEquals(truncated, createdTooLong.sebVersion);
    }

    @Test
    public void testSaveSecurityCheckStatus() {
        final Result<Boolean> result = this.clientConnectionDAO.saveSecurityCheckStatus(2L, true);
        assertNoError(result);
        assertEquals(Boolean.TRUE, result.get());

        final ClientConnection cc = this.clientConnectionDAO.byPK(2L).get();
        assertEquals(Boolean.TRUE, cc.securityCheckGranted);
        assertNotEquals(Long.valueOf(2001L), cc.updateTime);
        assertEquals(ids(3L), recordIds(this.clientConnectionDAO.getAllActiveNotGranted(1L)));

        assertNoError(this.clientConnectionDAO.saveSecurityCheckStatus(1L, false));
        assertEquals(Boolean.FALSE, this.clientConnectionDAO.byPK(1L).get().securityCheckGranted);

        // null is treated as not granted: returns false and stores NULL
        final Result<Boolean> nullResult = this.clientConnectionDAO.saveSecurityCheckStatus(1L, null);
        assertNoError(nullResult);
        assertEquals(Boolean.FALSE, nullResult.get());
        assertNull(this.clientConnectionDAO.byPK(1L).get().securityCheckGranted);
    }

    @Test
    public void testSaveSEBClientVersionCheckStatus() {
        final Result<Boolean> result = this.clientConnectionDAO.saveSEBClientVersionCheckStatus(2L, false);
        assertNoError(result);
        assertEquals(Boolean.FALSE, result.get());

        final ClientConnection cc = this.clientConnectionDAO.byPK(2L).get();
        assertEquals(Boolean.FALSE, cc.clientVersionGranted);
        assertNotEquals(Long.valueOf(2001L), cc.updateTime);
        assertTrue(this.clientConnectionDAO.getAllActiveNoSEBVersionCheck(1L).get().isEmpty());

        assertNoError(this.clientConnectionDAO.saveSEBClientVersionCheckStatus(1L, false));
        assertEquals(Boolean.FALSE, this.clientConnectionDAO.byPK(1L).get().clientVersionGranted);

        // null is treated as not granted: returns false and stores NULL
        final Result<Boolean> nullResult = this.clientConnectionDAO.saveSEBClientVersionCheckStatus(1L, null);
        assertNoError(nullResult);
        assertEquals(Boolean.FALSE, nullResult.get());
        assertNull(this.clientConnectionDAO.byPK(1L).get().clientVersionGranted);
    }

    // ---- dependencies -----------------------------------------------------------------------

    @Test
    public void testGetDependencies() {
        assertEquals(ids(8L, 9L), dependencyIds(EntityType.INSTITUTION, "2"));
        assertEquals(ids(8L), dependencyIds(EntityType.LMS_SETUP, "2"));
        assertEquals(ids(1L, 2L, 3L, 4L, 5L, 6L, 7L), dependencyIds(EntityType.LMS_SETUP, "1"));
        assertEquals(ids(7L, 8L), dependencyIds(EntityType.USER, "user4"));
        assertEquals(EXAM_1_IDS, dependencyIds(EntityType.EXAM, "1"));
        assertTrue(dependencyIds(EntityType.EXAM, "4").isEmpty());
        assertTrue(dependencyIds(EntityType.SEB_CLIENT_CONFIGURATION, "1").isEmpty());
    }

    @Test
    public void testGetDependenciesNames() {
        final Map<Long, EntityDependency> dependencies = this.clientConnectionDAO
                .getDependencies(hardDelete(EntityType.EXAM, "1", true))
                .stream()
                .collect(Collectors.toMap(d -> Long.valueOf(d.self.modelId), d -> d));

        assertEquals(new EntityKey(1L, EntityType.EXAM), dependencies.get(1L).parent);
        assertEquals(EntityType.CLIENT_CONNECTION, dependencies.get(1L).self.entityType);
        assertEquals("user-a", dependencies.get(1L).name);
        assertEquals("10.0.0.1", dependencies.get(1L).description);
        // without session id the connection token is used as name
        assertEquals("token4", dependencies.get(4L).name);
    }

    @Test
    public void testGetDependenciesOnlyForIncludedDeletion() {
        assertTrue(this.clientConnectionDAO.getDependencies(hardDelete(EntityType.EXAM, "1", false)).isEmpty());
        assertTrue(this.clientConnectionDAO.getDependencies(new BulkAction(
                BulkActionType.DEACTIVATE,
                EntityType.EXAM,
                Collections.singletonList(new EntityKey(1L, EntityType.EXAM)),
                EnumSet.of(EntityType.CLIENT_CONNECTION))).isEmpty());
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Result<Collection<EntityKey>> result = this.clientConnectionDAO.delete(keys(1L, 7L));
        assertNoError(result);
        assertEquals(keys(1L, 7L), new HashSet<>(result.get()));

        assertNotFound(this.clientConnectionDAO.byPK(1L));
        assertNotFound(this.clientConnectionDAO.byPK(7L));
        assertEquals(ids(2L, 3L, 4L, 5L, 6L, 8L, 9L), ids(allMatching(new FilterMap())));

        // all related data is deleted too
        assertNoRelatedData(1L, "token1");
        assertNoRelatedData(7L, "token7");
        // related data of other connections is kept
        assertEquals(1, this.clientIndicatorRecordMapper.count(c -> c));
        assertEquals(1, this.clientIndicatorRecordMapper.count(c -> c
                .where(ClientIndicatorRecordDynamicSqlSupport.clientConnectionId, isEqualTo(2L))));
    }

    @Test
    public void testDeleteEvictsConnectionTokenCache() {
        assertEquals(6, this.clientConnectionDAO.getConnectionTokens(1L).get().size());

        assertNoError(this.clientConnectionDAO.delete(keys(1L)));

        final Collection<String> tokens = this.clientConnectionDAO.getConnectionTokens(1L).get();
        assertEquals(5, tokens.size());
        assertFalse(tokens.contains("token1"));
    }

    @Test
    public void testDeleteEmptyOrOtherType() {
        Result<Collection<EntityKey>> result = this.clientConnectionDAO.delete(Collections.emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.clientConnectionDAO.delete(Collections.singleton(new EntityKey(1L, EntityType.EXAM)));
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap())));
    }

    @Test
    public void testDeleteAllForExam() {
        final Result<Collection<EntityKey>> result = this.clientConnectionDAO.deleteAllForExam(1L);
        assertNoError(result);
        assertEquals(keys(1L, 2L, 3L, 4L, 5L, 6L), new HashSet<>(result.get()));

        assertEquals(ids(7L, 8L, 9L), ids(allMatching(new FilterMap())));
        assertNoRelatedData(1L, "token1");
        assertNoRelatedData(2L, "token2");
        // related data of other exams is kept
        assertEquals(1, this.clientIndicatorRecordMapper.count(c -> c));
        assertEquals(1, this.clientEventRecordMapper.count(c -> c));
        assertEquals(1, this.clientNotificationRecordMapper.count(c -> c));
        assertEquals(1, this.clientInstructionRecordMapper.count(c -> c));
    }

    @Test
    public void testDeleteAllForExamEvictsConnectionTokenCache() {
        assertEquals(6, this.clientConnectionDAO.getConnectionTokens(1L).get().size());

        assertNoError(this.clientConnectionDAO.deleteAllForExam(1L));

        assertTrue(this.clientConnectionDAO.getConnectionTokens(1L).get().isEmpty());
    }

    @Test
    public void testDeleteAllForExamWithoutConnections() {
        final Result<Collection<EntityKey>> result = this.clientConnectionDAO.deleteAllForExam(4L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap())));
    }

    @Test
    public void testDeleteClientIndicatorValues() {
        final Exam exam = exam(1L);
        final Result<Exam> result = this.clientConnectionDAO.deleteClientIndicatorValues(exam);
        assertNoError(result);
        assertSame(exam, result.get());

        // only the indicators of the exam's connections are deleted, the connections are kept
        assertEquals(0, this.clientIndicatorRecordMapper.count(c -> c
                .where(ClientIndicatorRecordDynamicSqlSupport.clientConnectionId, isEqualTo(1L))));
        assertEquals(0, this.clientIndicatorRecordMapper.count(c -> c
                .where(ClientIndicatorRecordDynamicSqlSupport.clientConnectionId, isEqualTo(2L))));
        assertEquals(1, this.clientIndicatorRecordMapper.count(c -> c));
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap())));
        assertEquals(2, this.clientEventRecordMapper.count(c -> c));
    }

    @Test
    public void testDeleteClientIndicatorValuesWithoutConnectionsOrId() {
        assertNoError(this.clientConnectionDAO.deleteClientIndicatorValues(exam(4L)));
        assertEquals(4, this.clientIndicatorRecordMapper.count(c -> c));

        final Result<Exam> result = this.clientConnectionDAO.deleteClientIndicatorValues(exam(null));
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof IllegalArgumentException);
    }

    // ---- helper -----------------------------------------------------------------------------

    private Collection<ClientConnection> allMatching(final FilterMap filterMap) {
        final Result<Collection<ClientConnection>> result = this.clientConnectionDAO.allMatching(filterMap);
        assertNoError(result);
        return result.get();
    }

    private Set<Long> dependencyIds(final EntityType sourceType, final String modelId) {
        return this.clientConnectionDAO.getDependencies(hardDelete(sourceType, modelId, true))
                .stream()
                .map(d -> Long.valueOf(d.self.modelId))
                .collect(Collectors.toSet());
    }

    private void assertNoRelatedData(final Long connectionId, final String connectionToken) {
        assertEquals(0, this.clientIndicatorRecordMapper.count(c -> c
                .where(ClientIndicatorRecordDynamicSqlSupport.clientConnectionId, isEqualTo(connectionId))));
        assertEquals(0, this.clientEventRecordMapper.count(c -> c
                .where(ClientEventRecordDynamicSqlSupport.clientConnectionId, isEqualTo(connectionId))));
        assertEquals(0, this.clientNotificationRecordMapper.count(c -> c
                .where(ClientNotificationRecordDynamicSqlSupport.clientConnectionId, isEqualTo(connectionId))));
        assertEquals(0, this.clientInstructionRecordMapper.count(c -> c
                .where(ClientInstructionRecordDynamicSqlSupport.connectionToken, isEqualTo(connectionToken))));
    }

    private static BulkAction hardDelete(
            final EntityType sourceType,
            final String modelId,
            final boolean includeConnections) {

        return new BulkAction(
                BulkActionType.HARD_DELETE,
                sourceType,
                Collections.singletonList(new EntityKey(modelId, sourceType)),
                includeConnections
                        ? EnumSet.of(EntityType.CLIENT_CONNECTION)
                        : EnumSet.noneOf(EntityType.class));
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static ClientConnection newConnection(final String token, final Long examId) {
        return new ClientConnection(
                null, 1L, examId, null, token, null, "10.1.1.1",
                null, null, null, null, false, null, null, null, null, null, null, null, null, null, null);
    }

    private static ScreenProctoringGroup spsGroup(final Long id, final Long examId) {
        return new ScreenProctoringGroup(id, examId, "uuid", "name", 10, null, false, null);
    }

    private static Exam exam(final Long id) {
        return new Exam(
                id, 1L, 1L, "quiz", true, "quiz", null, null, Exam.ExamType.MANAGED, "user1", null,
                Exam.ExamStatus.RUNNING, null, false, null, true, null, null, null, null, false, null);
    }

    private static Set<EntityKey> keys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.CLIENT_CONNECTION))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<ClientConnection> connections) {
        return connections.stream().map(cc -> cc.id).collect(Collectors.toSet());
    }

    private static Set<Long> recordIds(final Result<Collection<ClientConnectionRecord>> result) {
        assertNoError(result);
        return result.get().stream().map(ClientConnectionRecord::getId).collect(Collectors.toSet());
    }

    private static Set<String> tokens(final String... tokens) {
        return new HashSet<>(Arrays.asList(tokens));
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
