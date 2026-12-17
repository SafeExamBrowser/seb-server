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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.Entity;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.session.ClientConnection;
import ch.ethz.seb.sebserver.gbl.model.session.ClientEvent;
import ch.ethz.seb.sebserver.gbl.model.session.ClientEvent.EventType;
import ch.ethz.seb.sebserver.gbl.model.session.ClientNotification;
import ch.ethz.seb.sebserver.gbl.model.session.ClientNotification.NotificationType;
import ch.ethz.seb.sebserver.gbl.model.session.ExtendedClientEvent;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientEventRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientNotificationRecordMapper;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ClientEventDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.NoResourceFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.ClientEventDAOImpl;

/** Integration tests for {@link ClientEventDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql for institutions and users,
 * client-event-test-data.sql for the rest):
 * <pre>
 *  connection | inst | exam | status               | session
 *   1         | 1    | 1    | ACTIVE               | user-a
 *   2         | 1    | 1    | READY                | user-b
 *   3         | 1    | 1    | CLOSED               | user-c
 *   4         | 1    | 2    | ACTIVE               | other-x
 *   5         | 2    | 3    | CONNECTION_REQUESTED | user-d
 *
 *  event | connection | type                | client time | server time | numeric | text
 *   1    | 1          | INFO_LOG            | 1000        | 1100        | 1.5     | info text a
 *   2    | 1          | ERROR_LOG           | 2000        | 2100        |         | error text
 *   3    | 1          | 5 (removed LAST_PING, never listed) | 3000 | 3100 |      |
 *   4    | 2          | DEBUG_LOG           | 4000        | 4100        | 10      | debug text
 *   5    | 4          | WARN_LOG            | 5000        | 5100        | -2.25   | warn text
 *   6    | 5          | INFO_LOG            | 6000        | 6100        |         | info text b
 *   7    | 2          | 99 (UNKNOWN)        | 7000        | 7100        |         | strange
 *
 *  notification | connection | event type             | notification type | value | text
 *   1           | 1          | NOTIFICATION           | LOCK_SCREEN       | 101   | &lt;lockscreen&gt; lock
 *   2           | 1          | NOTIFICATION           | RAISE_HAND        | 102   | &lt;raisehand&gt; hand
 *   3           | 2          | NOTIFICATION_CONFIRMED | LOCK_SCREEN       | 103   | &lt;lockscreen&gt; confirmed
 *   4           | 3          | NOTIFICATION           | RAISE_HAND        | 104   | closed pending
 *   5           | 4          | NOTIFICATION           | LOCK_SCREEN       | 105   | exam2 lock
 *   6           | 5          | NOTIFICATION           | UNKNOWN           |       |
 *   7           | 2          | NOTIFICATION           | RAISE_HAND        | 108   | hand 2a
 *   8           | 2          | NOTIFICATION           | RAISE_HAND        | 108   | hand 2b
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:data-test.sql",
        "classpath:client-event-test-data.sql" })
public class ClientEventDAOImplTest extends DAOIntegrationTests {

    /** All events except the removed LAST_PING event 3 */
    private static final Set<Long> ALL_LISTED_EVENTS = ids(1L, 2L, 4L, 5L, 6L, 7L);
    private static final Set<Long> ALL_NOTIFICATIONS = ids(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);

    @Autowired
    private ClientEventDAO clientEventDAO;
    @Autowired
    private ClientEventRecordMapper clientEventRecordMapper;
    @Autowired
    private ClientNotificationRecordMapper clientNotificationRecordMapper;

    // ---- client events: read ----------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.CLIENT_EVENT, this.clientEventDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<ClientEvent> result = this.clientEventDAO.byPK(1L);
        assertNoError(result);

        final ClientEvent event = result.get();
        assertEquals(Long.valueOf(1L), event.id);
        assertEquals(Long.valueOf(1L), event.connectionId);
        assertEquals(EventType.INFO_LOG, event.eventType);
        assertEquals(Long.valueOf(1000L), event.clientTime);
        assertEquals(Long.valueOf(1100L), event.serverTime);
        assertEquals(1.5, event.numValue, 0.0001);
        assertEquals("info text a", event.text);
        assertEquals("1", event.getModelId());
    }

    @Test
    public void testByPKNullValues() {
        final ClientEvent event = this.clientEventDAO.byPK(2L).get();
        assertEquals(EventType.ERROR_LOG, event.eventType);
        assertNull(event.numValue);

        final ClientEvent removedType = this.clientEventDAO.byPK(3L).get();
        assertNull(removedType.text);
        assertEquals(EventType.UNKNOWN, removedType.eventType);
    }

    @Test
    public void testByPKUnknownType() {
        assertEquals(EventType.UNKNOWN, this.clientEventDAO.byPK(7L).get().eventType);
    }

    @Test
    public void testByPKNegativeNumericValue() {
        assertEquals(-2.25, this.clientEventDAO.byPK(5L).get().numValue, 0.0001);
    }

    @Test
    public void testByPKNotExisting() {
        assertNotFound(this.clientEventDAO.byPK(9999L));
    }

    @Test
    public void testByModelId() {
        assertEquals("debug text", this.clientEventDAO.byModelId("4").get().text);
    }

    @Test
    public void testAllOf() {
        final Result<Collection<ClientEvent>> result = this.clientEventDAO.allOf(ids(1L, 4L, 9999L));
        assertNoError(result);
        assertEquals(ids(1L, 4L), eventIds(result.get()));
    }

    @Test
    public void testAllOfEmpty() {
        assertTrue(this.clientEventDAO.allOf(Collections.emptySet()).get().isEmpty());
        assertTrue(this.clientEventDAO.allOf(null).get().isEmpty());
    }

    // ---- client events: allMatching -----------------------------------------------------------

    @Test
    public void testAllMatchingNoFilter() {
        // the removed LAST_PING event type is never listed
        assertEquals(ALL_LISTED_EVENTS, allMatching(new FilterMap()));
    }

    @Test
    public void testAllMatchingInstitution() {
        assertEquals(ids(1L, 2L, 4L, 5L, 7L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "1")));
        assertEquals(ids(6L), allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "2")));
        assertTrue(allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "9999")).isEmpty());
    }

    @Test
    public void testAllMatchingExam() {
        assertEquals(ids(1L, 2L, 4L, 7L), allMatching(filter(ExtendedClientEvent.FILTER_ATTRIBUTE_EXAM, "1")));
        assertEquals(ids(5L), allMatching(filter(ExtendedClientEvent.FILTER_ATTRIBUTE_EXAM, "2")));
        assertEquals(ids(6L), allMatching(filter(ExtendedClientEvent.FILTER_ATTRIBUTE_EXAM, "3")));
    }

    @Test
    public void testAllMatchingSessionId() {
        assertEquals(ids(1L, 2L, 4L, 6L, 7L), allMatching(filter(ClientConnection.FILTER_ATTR_SESSION_ID, "user")));
        assertEquals(ids(5L), allMatching(filter(ClientConnection.FILTER_ATTR_SESSION_ID, "other")));
        assertTrue(allMatching(filter(ClientConnection.FILTER_ATTR_SESSION_ID, "nobody")).isEmpty());
    }

    @Test
    public void testAllMatchingConnectionId() {
        assertEquals(ids(4L, 7L), allMatching(filter(ClientEvent.FILTER_ATTR_CONNECTION_ID, "2")));
        assertEquals(ids(1L, 2L), allMatching(filter(ClientEvent.FILTER_ATTR_CONNECTION_ID, "1")));
        assertTrue(allMatching(filter(ClientEvent.FILTER_ATTR_CONNECTION_ID, "3")).isEmpty());
    }

    @Test
    public void testAllMatchingType() {
        assertEquals(ids(1L, 6L), allMatching(filter(ClientEvent.FILTER_ATTR_TYPE, EventType.INFO_LOG.name())));
        assertEquals(ids(2L), allMatching(filter(ClientEvent.FILTER_ATTR_TYPE, EventType.ERROR_LOG.name())));
        assertTrue(allMatching(filter(ClientEvent.FILTER_ATTR_TYPE, EventType.NOTIFICATION.name())).isEmpty());
        // an invalid type name is ignored
        assertEquals(ALL_LISTED_EVENTS, allMatching(filter(ClientEvent.FILTER_ATTR_TYPE, "NOT_A_TYPE")));
    }

    @Test
    public void testAllMatchingText() {
        assertEquals(ids(1L, 2L, 4L, 5L, 6L), allMatching(filter(ClientEvent.FILTER_ATTR_TEXT, "text")));
        assertEquals(ids(1L, 6L), allMatching(filter(ClientEvent.FILTER_ATTR_TEXT, "info")));
        assertTrue(allMatching(filter(ClientEvent.FILTER_ATTR_TEXT, "nothing")).isEmpty());
    }

    @Test
    public void testAllMatchingClientTime() {
        assertEquals(
                ids(4L, 5L, 6L, 7L),
                allMatching(filter(ClientEvent.FILTER_ATTR_CLIENT_TIME_FROM, time(4))));
        assertEquals(
                ids(1L, 2L),
                allMatching(filter(ClientEvent.FILTER_ATTR_CLIENT_TIME_TO, time(2))));
        assertEquals(
                ids(2L, 4L),
                allMatching(new FilterMap.Builder()
                        .put(ClientEvent.FILTER_ATTR_CLIENT_TIME_FROM, time(2))
                        .put(ClientEvent.FILTER_ATTR_CLIENT_TIME_TO, time(4))
                        .create()));
        assertEquals(
                ids(2L, 4L),
                allMatching(filter(ClientEvent.FILTER_ATTR_CLIENT_TIME_FROM_TO, time(2) + "|" + time(4))));
    }

    @Test
    public void testAllMatchingServerTime() {
        assertEquals(
                ids(5L, 6L, 7L),
                allMatching(filter(ClientEvent.FILTER_ATTR_SERVER_TIME_FROM, time(5))));
        assertEquals(
                ids(1L),
                allMatching(filter(ClientEvent.FILTER_ATTR_SERVER_TIME_TO, time(2))));
        assertEquals(
                ids(2L, 4L),
                allMatching(filter(ClientEvent.FILTER_ATTR_SERVER_TIME_FROM_TO, time(2) + "|" + time(5))));
    }

    @Test
    public void testAllMatchingCombined() {
        assertEquals(
                ids(1L),
                allMatching(new FilterMap.Builder()
                        .put(Entity.FILTER_ATTR_INSTITUTION, "1")
                        .put(ClientEvent.FILTER_ATTR_TYPE, EventType.INFO_LOG.name())
                        .create()));
        assertTrue(allMatching(new FilterMap.Builder()
                .put(Entity.FILTER_ATTR_INSTITUTION, "2")
                .put(ClientEvent.FILTER_ATTR_CONNECTION_ID, "1")
                .create()).isEmpty());
    }

    @Test
    public void testAllMatchingPredicate() {
        final Result<Collection<ClientEvent>> result = this.clientEventDAO.allMatching(
                new FilterMap(),
                event -> event.numValue != null);
        assertNoError(result);
        assertEquals(ids(1L, 4L, 5L), eventIds(result.get()));
    }

    // ---- client events: allMatchingExtended ---------------------------------------------------

    @Test
    public void testAllMatchingExtendedNoFilter() {
        assertEquals(ALL_LISTED_EVENTS, allMatchingExtended(new FilterMap()));
    }

    @Test
    public void testAllMatchingExtendedMapping() {
        final ExtendedClientEvent event = this.clientEventDAO
                .allMatchingExtended(filter(ClientEvent.FILTER_ATTR_CONNECTION_ID, "4"), e -> true)
                .getOrThrow()
                .stream()
                .collect(Collectors.toList())
                .getFirst();

        assertEquals(Long.valueOf(5L), event.id);
        assertEquals(Long.valueOf(4L), event.connectionId);
        assertEquals(EventType.WARN_LOG, event.eventType);
        assertEquals(Long.valueOf(5000L), event.clientTime);
        assertEquals(Long.valueOf(5100L), event.serverTime);
        assertEquals(-2.25, event.numValue, 0.0001);
        assertEquals("warn text", event.text);
        assertEquals(Long.valueOf(1L), event.institutionId);
        assertEquals(Long.valueOf(2L), event.examId);
        assertEquals("other-x", event.userSessionId);
    }

    @Test
    public void testAllMatchingExtendedNullValues() {
        final ExtendedClientEvent unknown = this.clientEventDAO
                .allMatchingExtended(new FilterMap(), e -> e.id == 7L)
                .getOrThrow()
                .iterator()
                .next();
        assertEquals(EventType.UNKNOWN, unknown.eventType);
        assertNull(unknown.numValue);
        assertEquals("user-b", unknown.userSessionId);
    }

    @Test
    public void testAllMatchingExtendedFilters() {
        assertEquals(ids(6L), allMatchingExtended(filter(Entity.FILTER_ATTR_INSTITUTION, "2")));
        assertEquals(ids(1L, 2L, 4L, 7L), allMatchingExtended(filter(ExtendedClientEvent.FILTER_ATTRIBUTE_EXAM, "1")));
        assertEquals(ids(5L), allMatchingExtended(filter(ClientConnection.FILTER_ATTR_SESSION_ID, "other")));
        assertEquals(ids(4L, 7L), allMatchingExtended(filter(ClientEvent.FILTER_ATTR_CONNECTION_ID, "2")));
        assertEquals(ids(1L, 6L), allMatchingExtended(filter(ClientEvent.FILTER_ATTR_TYPE, EventType.INFO_LOG.name())));
        assertEquals(ids(1L, 6L), allMatchingExtended(filter(ClientEvent.FILTER_ATTR_TEXT, "info")));
        assertEquals(
                ids(2L, 4L),
                allMatchingExtended(filter(ClientEvent.FILTER_ATTR_CLIENT_TIME_FROM_TO, time(2) + "|" + time(4))));
        assertEquals(
                ids(2L, 4L),
                allMatchingExtended(filter(ClientEvent.FILTER_ATTR_SERVER_TIME_FROM_TO, time(2) + "|" + time(5))));
    }

    @Test
    public void testAllMatchingExtendedPredicate() {
        final Result<Collection<ExtendedClientEvent>> result = this.clientEventDAO.allMatchingExtended(
                new FilterMap(),
                event -> Long.valueOf(1L).equals(event.examId) && event.numValue != null);
        assertNoError(result);
        assertEquals(ids(1L, 4L), eventIds(result.get()));
    }

    // ---- client events: create / save / delete ------------------------------------------------

    @Test
    public void testCreateNew() {
        final Result<ClientEvent> result = this.clientEventDAO.createNew(
                new ClientEvent(null, 2L, EventType.WARN_LOG, 123L, 456L, 7.5, "new event"));
        assertNoError(result);

        final ClientEvent created = result.get();
        // ClientEventRecordMapper does not read back the generated key, so the returned event has no id
        assertNull(created.id);
        assertEquals(Long.valueOf(2L), created.connectionId);
        assertEquals(EventType.WARN_LOG, created.eventType);
        assertEquals(Long.valueOf(123L), created.clientTime);
        assertEquals(Long.valueOf(456L), created.serverTime);
        assertEquals(7.5, created.numValue, 0.0001);
        assertEquals("new event", created.text);

        final ClientEvent loaded = singleNewEvent();
        assertEquals(created.connectionId, loaded.connectionId);
        assertEquals(created.eventType, loaded.eventType);
        assertEquals(created.clientTime, loaded.clientTime);
        assertEquals(created.serverTime, loaded.serverTime);
        assertEquals(7.5, loaded.numValue, 0.0001);
        assertEquals(created.text, loaded.text);
        assertEquals(
                ids(4L, 7L, loaded.id),
                allMatching(filter(ClientEvent.FILTER_ATTR_CONNECTION_ID, "2")));
    }

    @Test
    public void testCreateNewDefaults() {
        final long before = System.currentTimeMillis();
        assertNoError(this.clientEventDAO.createNew(new ClientEvent(null, 1L, null, null, null, null, null)));

        final ClientEvent loaded = singleNewEvent();
        // no type is stored as UNKNOWN, no client time as 0 and no server time as now
        assertEquals(Long.valueOf(1L), loaded.connectionId);
        assertEquals(EventType.UNKNOWN, loaded.eventType);
        assertEquals(Long.valueOf(0L), loaded.clientTime);
        assertTrue(loaded.serverTime >= before);
        assertNull(loaded.numValue);
        assertNull(loaded.text);
    }

    @Test
    public void testCreateNewTruncatesText() {
        final String longText = "t".repeat(600);
        assertNoError(this.clientEventDAO.createNew(
                new ClientEvent(null, 1L, EventType.INFO_LOG, 1L, 1L, null, longText)));

        final String text = singleNewEvent().text;
        assertEquals(512, text.length());
        assertTrue(text.endsWith("..."));
    }

    @Test
    public void testCreateNewNotExistingConnection() {
        final Result<ClientEvent> result = this.clientEventDAO.createNew(
                new ClientEvent(null, 9999L, EventType.INFO_LOG, 1L, 1L, null, "orphan"));
        assertTrue(result.hasError());
        assertTrue(this.clientEventDAO.allMatching(filter(ClientEvent.FILTER_ATTR_TEXT, "orphan")).get().isEmpty());
    }

    @Test
    public void testSaveNotSupported() {
        final ClientEvent event = this.clientEventDAO.byPK(1L).get();
        assertThrows(UnsupportedOperationException.class, () -> this.clientEventDAO.save(event));
    }

    @Test
    public void testDelete() {
        final Result<Collection<EntityKey>> result = this.clientEventDAO.delete(eventKeys(1L, 4L));
        assertNoError(result);
        assertEquals(eventKeys(1L, 4L), new HashSet<>(result.get()));

        assertNotFound(this.clientEventDAO.byPK(1L));
        assertNotFound(this.clientEventDAO.byPK(4L));
        assertEquals(ids(2L, 5L, 6L, 7L), allMatching(new FilterMap()));
        // notifications are not affected
        assertEquals(ALL_NOTIFICATIONS.size(), this.clientNotificationRecordMapper.count(c -> c));
    }

    @Test
    public void testDeleteEmpty() {
        assertTrue(this.clientEventDAO.delete(Collections.emptySet()).get().isEmpty());
        assertTrue(this.clientEventDAO.delete(null).get().isEmpty());
        assertEquals(7L, this.clientEventRecordMapper.count(c -> c));
    }

    @Test
    public void testDeleteInvalidModelId() {
        final Result<Collection<EntityKey>> result = this.clientEventDAO.delete(
                Set.of(new EntityKey("notANumber", EntityType.CLIENT_EVENT)));
        assertTrue(result.hasError());
        assertEquals(7L, this.clientEventRecordMapper.count(c -> c));
    }

    // ---- client notifications ---------------------------------------------------------------

    @Test
    public void testGetPendingNotification() {
        final Result<ClientNotification> result = this.clientEventDAO.getPendingNotification(1L);
        assertNoError(result);

        final ClientNotification notification = result.get();
        assertEquals(Long.valueOf(1L), notification.id);
        assertEquals(Long.valueOf(1L), notification.connectionId);
        assertEquals(EventType.NOTIFICATION, notification.eventType);
        assertEquals(NotificationType.LOCK_SCREEN, notification.notificationType);
        assertEquals(101.0, notification.numValue, 0.0001);
        assertEquals("<lockscreen> lock", notification.text);
        // notifications have no times stored
        assertEquals(Long.valueOf(0L), notification.clientTime);
        assertNotNull(notification.serverTime);
    }

    @Test
    public void testGetPendingNotificationNullValues() {
        final ClientNotification notification = this.clientEventDAO.getPendingNotification(6L).get();
        assertEquals(NotificationType.UNKNOWN, notification.notificationType);
        assertNull(notification.numValue);
        assertNull(notification.text);
    }

    @Test
    public void testGetPendingNotificationAlsoReturnsConfirmed() {
        // the notification is selected by PK only, without checking if it is still pending
        final ClientNotification notification = this.clientEventDAO.getPendingNotification(3L).get();
        assertEquals(EventType.NOTIFICATION_CONFIRMED, notification.eventType);
    }

    @Test
    public void testGetPendingNotificationNotExisting() {
        assertNotFound(this.clientEventDAO.getPendingNotification(9999L));
    }

    @Test
    public void testGetPendingNotificationByValue() {
        final Result<ClientNotification> result = this.clientEventDAO.getPendingNotificationByValue(1L, 102L);
        assertNoError(result);
        assertEquals(Long.valueOf(2L), result.get().id);
        assertEquals(NotificationType.RAISE_HAND, result.get().notificationType);

        assertEquals(Long.valueOf(5L), this.clientEventDAO.getPendingNotificationByValue(4L, 105L).get().id);
    }

    @Test
    public void testGetPendingNotificationByValueNotFound() {
        // value of another connection
        assertNoResourceFound(this.clientEventDAO.getPendingNotificationByValue(2L, 101L));
        // already confirmed
        assertNoResourceFound(this.clientEventDAO.getPendingNotificationByValue(2L, 103L));
        // not existing value or connection
        assertNoResourceFound(this.clientEventDAO.getPendingNotificationByValue(1L, 9999L));
        assertNoResourceFound(this.clientEventDAO.getPendingNotificationByValue(9999L, 101L));
    }

    @Test
    public void testGetPendingNotificationByValueNotUnique() {
        // notifications 7 and 8 have the same value
        assertNoResourceFound(this.clientEventDAO.getPendingNotificationByValue(2L, 108L));
    }

    @Test
    public void testGetPendingNotifications() {
        assertEquals(ids(1L, 2L), notificationIds(this.clientEventDAO.getPendingNotifications(1L)));
        // confirmed notification 3 is not pending
        assertEquals(ids(7L, 8L), notificationIds(this.clientEventDAO.getPendingNotifications(2L)));
        // the connection status is not considered here
        assertEquals(ids(4L), notificationIds(this.clientEventDAO.getPendingNotifications(3L)));
        assertTrue(notificationIds(this.clientEventDAO.getPendingNotifications(9999L)).isEmpty());
    }

    @Test
    public void testGetPendingLockScreenNotifications() {
        assertEquals(
                ids(1L, 5L),
                notificationIds(this.clientEventDAO.getPendingLockScreenNotifications(ids(1L, 2L, 3L, 4L, 5L))));
        // only a confirmed lock screen and raise hand notifications
        assertTrue(notificationIds(this.clientEventDAO.getPendingLockScreenNotifications(ids(2L, 3L))).isEmpty());
        assertTrue(notificationIds(this.clientEventDAO.getPendingLockScreenNotifications(ids(9999L))).isEmpty());
    }

    @Test
    public void testGetPendingLockScreenNotificationsEmpty() {
        assertTrue(notificationIds(this.clientEventDAO.getPendingLockScreenNotifications(Collections.emptySet()))
                .isEmpty());
        assertTrue(notificationIds(this.clientEventDAO.getPendingLockScreenNotifications(null)).isEmpty());
    }

    @Test
    public void testGetClientConnectionIdsWithPendingNotification() {
        // connection 3 is CLOSED and connection 2 has pending notifications 7 and 8
        assertEquals(ids(1L, 2L), pendingConnectionIds(1L));
        assertEquals(ids(4L), pendingConnectionIds(2L));
        assertEquals(ids(5L), pendingConnectionIds(3L));
        assertTrue(pendingConnectionIds(9999L).isEmpty());
        // without exam all exams are considered
        assertEquals(ids(1L, 2L, 4L, 5L), pendingConnectionIds(null));
    }

    @Test
    public void testGetClientConnectionIdsWithPendingNotificationAfterConfirm() {
        this.clientEventDAO.confirmPendingNotification(5L).getOrThrow();
        assertTrue(pendingConnectionIds(2L).isEmpty());
    }

    @Test
    public void testGetNotificationIdsForExam() {
        assertEquals(
                notificationKeys(1L, 2L, 3L, 4L, 7L, 8L),
                this.clientEventDAO.getNotificationIdsForExam(1L).getOrThrow());
        assertEquals(notificationKeys(5L), this.clientEventDAO.getNotificationIdsForExam(2L).getOrThrow());
        assertEquals(notificationKeys(6L), this.clientEventDAO.getNotificationIdsForExam(3L).getOrThrow());
        assertTrue(this.clientEventDAO.getNotificationIdsForExam(9999L).getOrThrow().isEmpty());
    }

    @Test
    public void testDeleteNotificationsForExam() {
        // the same as done on ExamFinishedEvent and ExamDeletionEvent in SEBClientNotificationServiceImpl
        final Result<Collection<EntityKey>> result = this.clientEventDAO
                .getNotificationIdsForExam(2L)
                .flatMap(this.clientEventDAO::deleteClientNotification);
        assertNoError(result);
        assertEquals(notificationKeys(5L), new HashSet<>(result.get()));

        assertNotFound(this.clientEventDAO.getPendingNotification(5L));
        // notifications of other exams are kept
        for (final Long id : ids(1L, 2L, 3L, 4L, 6L, 7L, 8L)) {
            assertNoError(this.clientEventDAO.getPendingNotification(id));
        }
    }

    @Test
    public void testConfirmPendingNotification() {
        final Result<ClientNotification> result = this.clientEventDAO.confirmPendingNotification(1L);
        assertNoError(result);

        final ClientNotification confirmed = result.get();
        assertEquals(Long.valueOf(1L), confirmed.id);
        assertEquals(EventType.NOTIFICATION_CONFIRMED, confirmed.eventType);
        // other values are not changed
        assertEquals(Long.valueOf(1L), confirmed.connectionId);
        assertEquals(NotificationType.LOCK_SCREEN, confirmed.notificationType);
        assertEquals(101.0, confirmed.numValue, 0.0001);
        assertEquals("<lockscreen> lock", confirmed.text);

        assertEquals(ids(2L), notificationIds(this.clientEventDAO.getPendingNotifications(1L)));
        assertNoResourceFound(this.clientEventDAO.getPendingNotificationByValue(1L, 101L));
    }

    @Test
    public void testConfirmPendingNotificationNotPending() {
        // already confirmed
        assertTrue(this.clientEventDAO.confirmPendingNotification(3L).hasError());
        assertEquals(
                EventType.NOTIFICATION_CONFIRMED,
                this.clientEventDAO.getPendingNotification(3L).get().eventType);
        // not existing
        assertTrue(this.clientEventDAO.confirmPendingNotification(9999L).hasError());
    }

    @Test
    public void testCreateNewNotification() {
        final Result<ClientNotification> result = this.clientEventDAO.createNewNotification(new ClientNotification(
                null, 2L, EventType.NOTIFICATION, 1L, 1L, 42.0, "<raisehand> new hand"));
        assertNoError(result);

        final ClientNotification created = result.get();
        assertNotNull(created.id);
        assertFalse(ALL_NOTIFICATIONS.contains(created.id));
        assertEquals(Long.valueOf(2L), created.connectionId);
        assertEquals(EventType.NOTIFICATION, created.eventType);
        // the notification type is taken from the text
        assertEquals(NotificationType.RAISE_HAND, created.notificationType);
        assertEquals(42.0, created.numValue, 0.0001);
        assertEquals("<raisehand> new hand", created.text);

        final ClientNotification loaded = this.clientEventDAO.getPendingNotification(created.id).get();
        assertEquals(created.connectionId, loaded.connectionId);
        assertEquals(created.eventType, loaded.eventType);
        assertEquals(created.notificationType, loaded.notificationType);
        assertEquals(created.text, loaded.text);
        assertEquals(created.id, this.clientEventDAO.getPendingNotificationByValue(2L, 42L).get().id);
        assertTrue(notificationIds(this.clientEventDAO.getPendingNotifications(2L)).contains(created.id));
    }

    @Test
    public void testCreateNewNotificationDefaults() {
        final ClientNotification created = this.clientEventDAO.createNewNotification(new ClientNotification(
                null, 1L, null, null, null, null, null, null))
                .getOrThrow();

        final ClientNotification loaded = this.clientEventDAO.getPendingNotification(created.id).get();
        assertEquals(EventType.UNKNOWN, loaded.eventType);
        assertEquals(NotificationType.UNKNOWN, loaded.notificationType);
        assertNull(loaded.numValue);
        assertNull(loaded.text);
        // not a pending notification
        assertFalse(notificationIds(this.clientEventDAO.getPendingNotifications(1L)).contains(created.id));
    }

    @Test
    public void testCreateNewNotificationNotExistingConnection() {
        final Result<ClientNotification> result = this.clientEventDAO.createNewNotification(new ClientNotification(
                null, 9999L, EventType.NOTIFICATION, 1L, 1L, 1.0, "<lockscreen> orphan"));
        assertTrue(result.hasError());
        assertEquals(ALL_NOTIFICATIONS.size(), this.clientNotificationRecordMapper.count(c -> c));
    }

    @Test
    public void testDeleteClientNotification() {
        final Result<Collection<EntityKey>> result = this.clientEventDAO.deleteClientNotification(
                notificationKeys(1L, 3L));
        assertNoError(result);
        assertEquals(notificationKeys(1L, 3L), new HashSet<>(result.get()));

        assertNotFound(this.clientEventDAO.getPendingNotification(1L));
        assertNotFound(this.clientEventDAO.getPendingNotification(3L));
        assertEquals(ids(2L), notificationIds(this.clientEventDAO.getPendingNotifications(1L)));
        assertEquals(ALL_NOTIFICATIONS.size() - 2, this.clientNotificationRecordMapper.count(c -> c));
        // events are not affected
        assertEquals(7L, this.clientEventRecordMapper.count(c -> c));
    }

    @Test
    public void testDeleteClientNotificationEmpty() {
        assertTrue(this.clientEventDAO.deleteClientNotification(Collections.emptySet()).get().isEmpty());
        assertTrue(this.clientEventDAO.deleteClientNotification(null).get().isEmpty());
        assertEquals(ALL_NOTIFICATIONS.size(), this.clientNotificationRecordMapper.count(c -> c));
    }

    @Test
    public void testDeleteClientNotificationInvalidModelId() {
        final Result<Collection<EntityKey>> result = this.clientEventDAO.deleteClientNotification(
                Set.of(new EntityKey("notANumber", EntityType.CLIENT_NOTIFICATION)));
        assertTrue(result.hasError());
        assertEquals(ALL_NOTIFICATIONS.size(), this.clientNotificationRecordMapper.count(c -> c));
    }

    // ---- helpers ----------------------------------------------------------------------------

    private Set<Long> allMatching(final FilterMap filterMap) {
        final Result<Collection<ClientEvent>> result = this.clientEventDAO.allMatching(filterMap);
        assertNoError(result);
        return eventIds(result.get());
    }

    private Set<Long> allMatchingExtended(final FilterMap filterMap) {
        final Result<Collection<ExtendedClientEvent>> result =
                this.clientEventDAO.allMatchingExtended(filterMap, e -> true);
        assertNoError(result);
        return eventIds(result.get());
    }

    /** Gets the single event that is not part of the test data, also with the removed LAST_PING type */
    private ClientEvent singleNewEvent() {
        final List<Long> newIds = this.clientEventRecordMapper.select(c -> c).stream()
                .map(r -> r.getId())
                .filter(id -> id > 7L)
                .toList();
        assertEquals(1, newIds.size());
        return this.clientEventDAO.byPK(newIds.getFirst()).getOrThrow();
    }

    private Set<Long> pendingConnectionIds(final Long examId) {
        final Result<Set<Long>> result = this.clientEventDAO.getClientConnectionIdsWithPendingNotification(examId);
        assertNoError(result);
        return result.get();
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    /** UTC date time string for the given seconds after epoch, as used by the time filters */
    private static String time(final int seconds) {
        return String.format("1970-01-01T00:00:%02dZ", seconds);
    }

    private static Set<EntityKey> eventKeys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.CLIENT_EVENT))
                .collect(Collectors.toSet());
    }

    private static Set<EntityKey> notificationKeys(final Long... ids) {
        return Arrays.stream(ids)
                .map(id -> new EntityKey(id, EntityType.CLIENT_NOTIFICATION))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> eventIds(final Collection<? extends ClientEvent> events) {
        return events.stream().map(e -> e.id).collect(Collectors.toSet());
    }

    private static Set<Long> notificationIds(final Result<List<ClientNotification>> result) {
        assertNoError(result);
        return eventIds(result.get());
    }

    private static void assertNotFound(final Result<?> result) {
        assertTrue("Expected an error result", result.hasError());
        assertTrue(
                "Expected ResourceNotFoundException but was: " + result.getError(),
                result.getError() instanceof ResourceNotFoundException);
    }

    private static void assertNoResourceFound(final Result<?> result) {
        assertTrue("Expected an error result", result.hasError());
        assertTrue(
                "Expected NoResourceFoundException but was: " + result.getError(),
                result.getError() instanceof NoResourceFoundException);
    }

    private static void assertNoError(final Result<?> result) {
        if (result.hasError()) {
            throw new AssertionError("Unexpected error result: " + result.getError(), result.getError());
        }
    }
}
