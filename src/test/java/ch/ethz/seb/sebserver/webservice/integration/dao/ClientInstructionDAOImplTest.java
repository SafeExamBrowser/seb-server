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
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import com.fasterxml.jackson.core.type.TypeReference;

import ch.ethz.seb.sebserver.gbl.api.API;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.api.JSONMapper;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.session.ClientInstruction.InstructionType;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientInstructionRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ClientInstructionRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ClientInstructionDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.ClientInstructionDAOImpl;

/** Integration tests for {@link ClientInstructionDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * client-instruction-test-data.sql for the rest):
 * <pre>
 *  connections: token1 (exam 1), token2 (exam 1), token3 (exam 2)
 *
 *  id | exam | token  | type                  | attributes | needs confirmation | timestamp
 *   1 | 1    | token1 | SEB_QUIT              |            | 0                  | 1000
 *   2 | 1    | token2 | SEB_QUIT              | {"a":"b"}  | 1                  | 2000
 *   3 | 2    | token3 | SEB_FORCE_LOCK_SCREEN |            | 0                  | 3000
 * </pre>
 * All instructions of the test data are older than one minute and so not active. Tests that need active
 * instructions insert them with a current timestamp. */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:client-instruction-test-data.sql" })
public class ClientInstructionDAOImplTest extends DAOIntegrationTests {

    private static final Set<Long> DATA_IDS = ids(1L, 2L, 3L);

    @Autowired
    private ClientInstructionDAO clientInstructionDAO;
    @Autowired
    private ClientInstructionRecordMapper clientInstructionRecordMapper;
    @Autowired
    private JSONMapper jsonMapper;

    // ---- getAllActive -----------------------------------------------------------------------

    @Test
    public void testGetAllActiveNoneActive() {
        final Result<Collection<ClientInstructionRecord>> result = this.clientInstructionDAO.getAllActive();
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testGetAllActive() {
        final long now = System.currentTimeMillis();
        final Long recent1 = insertRecord(1L, "token1", now - 10_000);
        final Long recent3 = insertRecord(2L, "token3", now - 30_000);
        insertRecord(1L, "token2", now - 120_000);

        final Result<Collection<ClientInstructionRecord>> result = this.clientInstructionDAO.getAllActive();
        assertNoError(result);
        assertEquals(ids(recent1, recent3), recordIds(result.get()));
    }

    @Test
    public void testGetAllActiveForConnection() {
        final long now = System.currentTimeMillis();
        final Long recent1 = insertRecord(1L, "token1", now - 10_000);
        final Long recent1b = insertRecord(1L, "token1", now - 20_000);
        insertRecord(2L, "token3", now - 10_000);
        insertRecord(1L, "token2", now - 120_000);

        assertEquals(ids(recent1, recent1b), activeIds("token1"));
        // only old instructions
        assertTrue(activeIds("token2").isEmpty());
        assertTrue(activeIds("unknown").isEmpty());
    }

    // ---- insert -----------------------------------------------------------------------------

    @Test
    public void testInsert() {
        final long before = System.currentTimeMillis();
        final Result<ClientInstructionRecord> result = this.clientInstructionDAO.insert(
                1L, InstructionType.SEB_QUIT, "{\"key\":\"value\"}", "token1", false);
        assertNoError(result);
        final long after = System.currentTimeMillis();

        final ClientInstructionRecord record = result.get();
        assertNotNull(record.getId());
        assertFalse(DATA_IDS.contains(record.getId()));
        assertEquals(Long.valueOf(1L), record.getExamId());
        assertEquals("token1", record.getConnectionToken());
        assertEquals(InstructionType.SEB_QUIT.name(), record.getType());
        // attributes are stored as given without confirmation
        assertEquals("{\"key\":\"value\"}", record.getAttributes());
        assertEquals(Integer.valueOf(0), record.getNeedsConfirmation());
        assertTrue(record.getTimestamp() >= before && record.getTimestamp() <= after);

        final ClientInstructionRecord stored = this.clientInstructionRecordMapper
                .selectByPrimaryKey(record.getId())
                .orElseThrow();
        assertEquals(record.getConnectionToken(), stored.getConnectionToken());
        assertEquals(record.getType(), stored.getType());
        assertEquals(record.getAttributes(), stored.getAttributes());
        assertEquals(record.getNeedsConfirmation(), stored.getNeedsConfirmation());
        assertEquals(record.getTimestamp(), stored.getTimestamp());

        // a new instruction is active
        assertEquals(ids(record.getId()), activeIds("token1"));
    }

    @Test
    public void testInsertWithoutAttributes() {
        final ClientInstructionRecord record = this.clientInstructionDAO.insert(
                2L, InstructionType.SEB_FORCE_LOCK_SCREEN, null, "token3", false)
                .getOrThrow();

        assertNull(record.getAttributes());
        assertNull(stored(record.getId()).getAttributes());
    }

    @Test
    public void testInsertNeedsConfirmation() {
        final Result<ClientInstructionRecord> result = this.clientInstructionDAO.insert(
                1L, InstructionType.SEB_PROCTORING, "{\"key\":\"value\"}", "token2", true);
        assertNoError(result);

        final ClientInstructionRecord record = result.get();
        assertNotNull(record.getId());
        assertEquals(Integer.valueOf(1), record.getNeedsConfirmation());
        assertEquals(InstructionType.SEB_PROCTORING.name(), record.getType());
        assertEquals("token2", record.getConnectionToken());
        assertNotNull(record.getTimestamp());

        // the confirmation number (the instruction id) is added to the attributes
        final Map<String, String> attributes = attributes(record);
        assertEquals(2, attributes.size());
        assertEquals("value", attributes.get("key"));
        assertEquals(String.valueOf(record.getId()), attributes.get(API.EXAM_API_PING_INSTRUCTION_CONFIRM));

        assertEquals(record.getAttributes(), stored(record.getId()).getAttributes());
    }

    @Test
    public void testInsertNeedsConfirmationWithoutAttributes() {
        for (final String noAttributes : Arrays.asList(null, "", "  ")) {
            final ClientInstructionRecord record = this.clientInstructionDAO.insert(
                    1L, InstructionType.SEB_QUIT, noAttributes, "token1", true)
                    .getOrThrow();

            final Map<String, String> attributes = attributes(record);
            assertEquals(1, attributes.size());
            assertEquals(String.valueOf(record.getId()), attributes.get(API.EXAM_API_PING_INSTRUCTION_CONFIRM));
        }
    }

    @Test
    public void testInsertNeedsConfirmationInvalidAttributes() {
        final Result<ClientInstructionRecord> result = this.clientInstructionDAO.insert(
                1L, InstructionType.SEB_QUIT, "not json", "token1", true);
        assertTrue(result.hasError());
        // nothing is stored when the instruction could not be completed
        assertEquals(DATA_IDS, allIds());
    }

    @Test
    public void testInsertWithoutType() {
        final Result<ClientInstructionRecord> result = this.clientInstructionDAO.insert(
                1L, null, null, "token1", false);
        assertTrue(result.hasError());
        assertEquals(DATA_IDS, allIds());
    }

    @Test
    public void testInsertNotExistingConnectionOrExam() {
        assertTrue(this.clientInstructionDAO.insert(1L, InstructionType.SEB_QUIT, null, "unknown", false)
                .hasError());
        assertTrue(this.clientInstructionDAO.insert(9999L, InstructionType.SEB_QUIT, null, "token1", false)
                .hasError());
        assertEquals(DATA_IDS, allIds());
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDeleteAllInactive() {
        final Result<Collection<EntityKey>> result = this.clientInstructionDAO.deleteAllInactive(2000L);
        assertNoError(result);
        // the given timestamp is included
        assertEquals(keys(1L, 2L), new HashSet<>(result.get()));
        assertEquals(ids(3L), allIds());
    }

    @Test
    public void testDeleteAllInactiveKeepsNewer() {
        final long now = System.currentTimeMillis();
        final Long recent = insertRecord(1L, "token1", now);

        final Result<Collection<EntityKey>> result = this.clientInstructionDAO.deleteAllInactive(now - 60_000);
        assertNoError(result);
        assertEquals(keys(1L, 2L, 3L), new HashSet<>(result.get()));
        assertEquals(ids(recent), allIds());
    }

    @Test
    public void testDeleteAllInactiveNothingToDelete() {
        final Result<Collection<EntityKey>> result = this.clientInstructionDAO.deleteAllInactive(999L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(DATA_IDS, allIds());
    }

    @Test
    public void testDelete() {
        assertNoError(this.clientInstructionDAO.delete(2L));
        assertEquals(ids(1L, 3L), allIds());
    }

    @Test
    public void testDeleteNotExisting() {
        // deleting a not existing instruction is no error
        assertNoError(this.clientInstructionDAO.delete(9999L));
        assertEquals(DATA_IDS, allIds());
    }

    // ---- helpers ----------------------------------------------------------------------------

    private Long insertRecord(final Long examId, final String connectionToken, final long timestamp) {
        final ClientInstructionRecord record = new ClientInstructionRecord(
                null, examId, connectionToken, InstructionType.SEB_QUIT.name(), null, 0, timestamp);
        this.clientInstructionRecordMapper.insert(record);
        return record.getId();
    }

    private ClientInstructionRecord stored(final Long id) {
        return this.clientInstructionRecordMapper.selectByPrimaryKey(id).orElseThrow();
    }

    private Set<Long> activeIds(final String connectionToken) {
        final Result<Collection<ClientInstructionRecord>> result =
                this.clientInstructionDAO.getAllActive(connectionToken);
        assertNoError(result);
        return recordIds(result.get());
    }

    private Set<Long> allIds() {
        return recordIds(this.clientInstructionRecordMapper.select(c -> c));
    }

    private Map<String, String> attributes(final ClientInstructionRecord record) {
        try {
            return this.jsonMapper.readValue(record.getAttributes(), new TypeReference<Map<String, String>>() {
            });
        } catch (final Exception e) {
            throw new AssertionError("Attributes are not valid JSON: " + record.getAttributes(), e);
        }
    }

    private static Set<Long> recordIds(final Collection<ClientInstructionRecord> records) {
        return records.stream().map(ClientInstructionRecord::getId).collect(Collectors.toSet());
    }

    private static Set<EntityKey> keys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.CLIENT_INSTRUCTION))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static void assertNoError(final Result<?> result) {
        if (result.hasError()) {
            throw new AssertionError("Unexpected error result: " + result.getError(), result.getError());
        }
    }
}
