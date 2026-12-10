/*
 * Copyright (c) 2019 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.servicelayer.dao;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

import ch.ethz.seb.sebserver.gbl.model.session.ScreenProctoringGroup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.exam.Exam;
import ch.ethz.seb.sebserver.gbl.model.session.ClientConnection;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ClientConnectionRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.BulkActionSupportDAO;

public interface ClientConnectionDAO extends
        EntityDAO<ClientConnection, ClientConnection>,
        BulkActionSupportDAO<ClientConnection> {

    Logger log = LoggerFactory.getLogger(ClientConnectionDAO.class);

    /** ClientConnection cache name */
    String CONNECTION_TOKENS_CACHE = "CONNECTION_TOKENS_CACHE";

    /** Get a list of all connection tokens of all connections (no matter what state)
     * of an exam.
     * <p>
     * Caches the resulting collection of tokens with the given examId as key
     * unless the result has no error.
     *
     * @param examId The exam identifier
     * @return list of all connection tokens of all connections (no matter what state)
     *         of an exam */
    Result<Collection<String>> getConnectionTokens(Long examId);

    void evictConnectionTokenCache(final Long examId);

    /** Get a list of all connection tokens of all connections of an exam
     * that are in state <code>ConnectionStatus.ACTIVE</code>
     *
     * @param examId The exam identifier
     * @return Result refer to the collection of connection tokens or to an error when happened */
    Result<Collection<String>> getActiveConnectionTokens(Long examId);

    boolean hasActiveSEBConnections(Long examId);

    /** Get a list of all connection tokens of all connections of an exam
     * that are in state an active state. See <code>ClientConnection</code>
     *
     * @param examId The exam identifier
     * @return Result refer to the collection of connection tokens or to an error when happened */
    Result<Collection<String>> getAllActiveConnectionTokens(Long examId);

    /** Get all inactive connection tokens from the set of given tokens.
     * This is usually used for cleanup purposes to filter a bunch of connection tokens
     * by activity. Inactive connections are in state CLOSED or DISABLED
     *
     * @param connectionTokens The set of connection tokens to filter
     * @return Result refer to all inactive connection tokens from the given set */
    Result<Collection<String>> getInactiveConnectionTokens(Set<String> connectionTokens);

    /** Get a collection of all client connections records that are not attached to a screen proctoring group
     * and needs a screen proctoring group update if yet possible
     *
     * @param examIds List of all exam ids for update
     * @return Result refer to a collection of all ClientConnection records for update or to an error when happened */
    Result<Collection<ClientConnectionRecord>> getAllForScreenProctoringUpdate(Collection<Long> examIds);

    /** Get all ClientConnection that are assigned to a defined screen proctoring collecting group.
     *
     * @param groupId The proctoring group identifier (PK)
     * @return Result refer to a collection of all ClientConnection of the group or to an error if happened */
    Result<Collection<ClientConnection>> getScreenProctoringGroupConnections(final Long groupId);

    /** This marks the specified SEB client connection as assigned to the given screen proctoring group
     * and removes the old SEB client connection form the cache
     *
     * @param connectionId The SEB client connection identifier (PK)
     * @param connectionToken the SEB client connection token
     * @param groupId the screen proctoring group identifier (PK)
     * @return Empty Result if successful or refer to an error when happened */
    Result<Void> assignToScreenProctoringGroup(Long connectionId, String connectionToken, Long groupId);

    /** This is used to clear all group assignments for all client connections of a given exam
     * screen proctoring and remote proctoring. This usually is used before group deletion for the exam
     * to avoid DB constraint violation since this groups references are constraint.
     *
     * @param examId The exam identifier for witch exam all client-connection should be cleared for group references
     * @return number of affected client connections */
    Result<Integer> clearAllGroupAssignments(Long examId);

    void markScreenProctoringApplied(Long connectionId, String connectionToken);

    /** Used to re-mark a client connection record for screen proctoring update. */
    void markForScreenProctoringUpdate(final Long id);

    /** Get a ClientConnection by connection token.
     *
     * @param connectionToken the connection token
     * @return Result refer to the ClientConnection for the specified connection token or to an error if happened */
    Result<ClientConnection> byConnectionToken(String connectionToken);

    /** Use this to check whether a single ClientConnection is up-to-date or needs a refresh.
     *
     * @param clientConnection the actual ClientConnection (from the internal cache)
     * @return Result refer to true if the given ClientConnection is up-to-date */
    Result<Boolean> isUpToDate(ClientConnection clientConnection);

    Result<Set<String>> getClientConnectionsOutOfSyc(Long examId, Set<Long> timestamps);

    /** Indicates if the client connection for given exam and connection token is
     * in a ready state to send instructions.
     *
     * @param examId the exam identifier
     * @param connectionToken the connection token
     * @return Result refer to the active connection flag or to an error when happened */
    Result<Boolean> isInInstructionStatus(Long examId, String connectionToken);

    /** Filters a set of client connection tokens to a set containing only
     * connection tokens of client connections that are in a ready state to send instructions.
     *
     * @param examId the exam identifier
     * @param connectionToken a Set of connection tokens to filter
     * @return Result refer to filtered Set of connection tokens or to an error when happened */
    Result<Set<String>> filterForInstructionStatus(Long examId, Set<String> connectionToken);

    /** Used to get the VDI paired connection if it already exists.
     *
     * @param clientName the VDI connection identifier sent by the SEB client on connect
     * @return Result refer to the relevant VDI pair connection if exists or to an error if not */
    Result<ClientConnectionRecord> getVDIPairCompanion(Long examId, String clientName);

    /** Deletes all client indicator value entries within the client_indicator table for a given exam.
     *
     * @param exam the Exam to delete all currently registered indicator value entries
     * @return Result refer to the given Exam or to an error when happened. */
    Result<Exam> deleteClientIndicatorValues(Exam exam);

    /** Get all client connection records for exam security key check.
     * Equals to all in state ACTIVE or CLOSED
     *
     * @param examId the exam identifier
     * @return Result refer to a collection of client connection records or to an error when happened */
    Result<Collection<ClientConnectionRecord>> getSecurityKeyConnectionRecords(Long examId);

    /** Get all client connection records that don't have a security access grant yet
     * and for specific exam.
     *
     * @param examId The exam identifier
     * @return Result refer to client connection records to an error when happened */
    Result<Collection<ClientConnectionRecord>> getAllActiveNotGranted(Long examId);

    /** Count all known and matching ASK hashes for a given exam.
     *
     * @param examId The exam identifier
     * @param signatureHash The signature hash the count
     * @return Result refer to the signature hash count or to result when happened */
    Result<Long> countSignatureHashes(Long examId, String signatureHash);

    /** Get all client connection records that don't have a SEB client version check yet
     * and for specific exam.
     *
     * @param examId The exam identifier
     * @return Result refer to client connection records to the error when happened */
    Result<Collection<ClientConnectionRecord>> getAllActiveNoSEBVersionCheck(Long examId);

    /** Get all client connection identifiers for an exam.
     *
     * @param examId the exam identifier
     * @return Result refer to a collection of client connection identifiers or to an error when happened */
    Result<Collection<Long>> getAllConnectionIdsForExam(Long examId);

    /** Saves the given security check status for specified client connection id
     *
     * @param connectionId the client connection identifier (PK)
     * @param checkStatus The status to save
     * @return Result refer to the given check status or to an error when happened */
    Result<Boolean> saveSecurityCheckStatus(Long connectionId, Boolean checkStatus);

    /** Saves the given SEB version check status for specified client connection id
     *
     * @param connectionId the client connection identifier (PK)
     * @param checkStatus The status to save
     * @return Result refer to the given check status or to an error when happened */
    Result<Boolean> saveSEBClientVersionCheckStatus(Long connectionId, Boolean checkStatus);

    /** Delete all client connections for a particular exam.
     *
     * @param examId the exam identifier
     * @return Result refer to the list of deleted client connections or to an error when happened */
    Result<Collection<EntityKey>> deleteAllForExam(Long examId);

    Long numberOfConnectionsOfExam(Long examId);

    Result<Collection<ClientConnectionRecord>> getAllForUserSessionNameLike(String searchName);

    /** Get all PK ids for given connection tokens and map the PK to the connection token.
     *  If there is no connection for a given connection token, the request is ignored and no PK is added to the result set.
     *  So it is possible that the result is a set of less PKs then the given set of connection tokens
     *
     * @param connectionTokens Set of connectinTokens to get the ids from
     * @param examId The exam id
     * @return Map of all ids extracted PKs from the given set of connection tokens */
    Result<Map<Long, String>> getAllIdsForConnectionTokens(Long examId, Set<String> connectionTokens);

    /** Get the total number of client connections (in any state) that are attached to the given SPS group.
     *
     * @param screenProctoringGroup The ScreenProctoringGroup to get numbers of connections for
     * @return total number of client connections (in any state) that are attached to the given SPS group. */
    long numberOfConnectionForSPSGroup(ScreenProctoringGroup screenProctoringGroup);
}
