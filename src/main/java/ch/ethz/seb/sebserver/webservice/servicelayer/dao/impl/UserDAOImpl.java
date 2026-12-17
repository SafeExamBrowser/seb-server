/*
 * Copyright (c) 2018 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.UserRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.*;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import jakarta.validation.constraints.NotNull;

import ch.ethz.seb.sebserver.gbl.Constants;
import ch.ethz.seb.sebserver.gbl.api.authorization.PrivilegeType;
import ch.ethz.seb.sebserver.gbl.model.user.*;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.*;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.EntityPrivilegeRecord;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.FeaturePrivilegeRecord;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.mybatis.dynamic.sql.dsl.SelectDSL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ch.ethz.seb.sebserver.gbl.api.API.BulkActionType;
import ch.ethz.seb.sebserver.gbl.api.APIMessage;
import ch.ethz.seb.sebserver.gbl.api.APIMessage.APIMessageException;
import ch.ethz.seb.sebserver.gbl.api.APIMessage.ErrorMessage;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.model.Domain;
import ch.ethz.seb.sebserver.gbl.model.EntityDependency;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.RoleRecord;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.UserRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.authorization.impl.SEBServerUser;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.impl.BulkAction;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.DAOLoggingSupport;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.TransactionHandler;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.UserDAO;

@Lazy
@Component
public class UserDAOImpl implements UserDAO {

    private static final Logger log = LoggerFactory.getLogger(UserDAOImpl.class);

    private static final List<String> SUPPORTER_ROLES = Arrays.asList(
            UserRole.EXAM_SUPPORTER.name(),
            UserRole.TEACHER.name()
    );

    private final UserRecordMapper userRecordMapper;
    private final RoleRecordMapper roleRecordMapper;
    private final EntityPrivilegeRecordMapper entityPrivilegeRecordMapper;
    private final FeaturePrivilegeRecordMapper featurePrivilegeRecordMapper;
    private final PasswordEncoder userPasswordEncoder;

    public UserDAOImpl(
            final UserRecordMapper userRecordMapper,
            final RoleRecordMapper roleRecordMapper,
            final EntityPrivilegeRecordMapper entityPrivilegeRecordMapper,
            final FeaturePrivilegeRecordMapper featurePrivilegeRecordMapper,
            final PasswordEncoder userPasswordEncoder) {

        this.userRecordMapper = userRecordMapper;
        this.roleRecordMapper = roleRecordMapper;
        this.entityPrivilegeRecordMapper = entityPrivilegeRecordMapper;
        this.featurePrivilegeRecordMapper = featurePrivilegeRecordMapper;
        this.userPasswordEncoder = userPasswordEncoder;
    }

    @Override
    public EntityType entityType() {
        return EntityType.USER;
    }

    @Override
    @Transactional(readOnly = true)
    public Result<UserInfo> byPK(final Long id) {
        return Result.tryCatch(() -> this.userRecordMapper.selectByPrimaryKey(id)
                .orElseThrow(() -> new ResourceNotFoundException(EntityType.USER, String.valueOf(id))))
                .flatMap(this::toDomainModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<UserInfo> byModelId(final String modelId) {
        return recordByUUID(modelId)
                .flatMap(this::toDomainModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Long> pkForModelId(final String modelId) {
        return recordByUUID(modelId)
                .map(UserRecord::getId);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<UserInfo> byUsername(final String username) {
        return recordByUsername(username)
                .flatMap(this::toDomainModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<SEBServerUser> sebServerUserByUsername(final String username) {
        return recordByUsername(username)
                .flatMap(this::sebServerUserFromRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<SEBServerUser> sebServerAdminByUsername(final String username) {
        return getSingleResource(
                username,
                this.userRecordMapper
                        .select(c -> c.where(UserRecordDynamicSqlSupport.username, isEqualTo(username))))
                                .flatMap(this::sebServerUserFromRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<UserInfo>> all(final Long institutionId, final Boolean active) {
        return Result.tryCatch(() -> {

            final List<UserRecord> records = (active != null)
                    ? this.userRecordMapper.select(c -> c
                            .where(
                                    UserRecordDynamicSqlSupport.institutionId,
                                    isEqualToWhenPresent(institutionId))
                            .and(
                                    UserRecordDynamicSqlSupport.active,
                                    isEqualToWhenPresent(BooleanUtils.toIntegerObject(active))))
                    : this.userRecordMapper.select(c -> c
                            .where(
                                    UserRecordDynamicSqlSupport.institutionId,
                                    isEqualToWhenPresent(institutionId)));

            return records.stream()
                    .map(this::toDomainModel)
                    .flatMap(DAOLoggingSupport::logAndSkipOnError)
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<UserInfo>> allMatching(final FilterMap filterMap, final Predicate<UserInfo> predicate) {
        return Result.tryCatch(() -> {
            final String userRole = filterMap.getUserRole();
            final Predicate<UserInfo> _predicate;
            if (StringUtils.isNotBlank(userRole)) {
                final Set<String> userRoles = new HashSet<>(Arrays.asList(StringUtils.split(userRole, Constants.LIST_SEPARATOR)));
                _predicate = predicate.and(ui -> userRoles.stream().anyMatch(ui.roles::contains));
            } else {
                _predicate = predicate;
            }

            // If institution is available, join with institution table
            // otherwise no join
            return this.userRecordMapper.select(c -> {
                final SelectDSL.QueryExpressionWhereBuilder sqlWhereClause =
                    (filterMap.getBoolean(FilterMap.ATTR_ADD_INSITUTION_JOIN))
                            ? c
                                    .join(InstitutionRecordDynamicSqlSupport.institutionRecord)
                                    .on(InstitutionRecordDynamicSqlSupport.id,
                                            SqlBuilder.isEqualTo(UserRecordDynamicSqlSupport.institutionId))
                                    .where(
                                            UserRecordDynamicSqlSupport.active,
                                            isEqualToWhenPresent(filterMap.getActiveAsInt()))
                            : c
                                    .where(
                                            UserRecordDynamicSqlSupport.active,
                                            isEqualToWhenPresent(filterMap.getActiveAsInt()));
                return sqlWhereClause
                    .and(
                            UserRecordDynamicSqlSupport.institutionId,
                            isEqualToWhenPresent(filterMap.getInstitutionId()))
                    .and(
                            UserRecordDynamicSqlSupport.name,
                            isLikeWhenPresent(filterMap.getName()))
                    .and(
                            UserRecordDynamicSqlSupport.surname,
                            isLikeWhenPresent(filterMap.getSurname()))
                    .and(
                            UserRecordDynamicSqlSupport.username,
                            isLikeWhenPresent(filterMap.getUserUsername()))
                    .and(
                            UserRecordDynamicSqlSupport.email,
                            isLikeWhenPresent(filterMap.getUserEmail()))
                    .and(
                            UserRecordDynamicSqlSupport.language,
                            isLikeWhenPresent(filterMap.getUserLanguage()));
            })
                    .stream()
                    .map(this::toDomainModel)
                    .flatMap(DAOLoggingSupport::logAndSkipOnError)
                    .filter(_predicate)
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional
    public Result<UserInfo> createNew(final UserMod userMod) {
        return Result.tryCatch(() -> {

            if (!userMod.newPasswordMatch()) {
                throw new APIMessageException(ErrorMessage.PASSWORD_MISMATCH);
            }

            checkUniqueUsername(userMod);
            checkUniqueMailAddress(userMod);

            final String uuid = userMod.uuid != null ? userMod.uuid : UUID.randomUUID().toString();

            final UserRecord recordToSave = new UserRecord(
                    null,
                    userMod.institutionId,
                    uuid,
                    DateTime.now(DateTimeZone.UTC),
                    userMod.name,
                    userMod.surname,
                    userMod.username,
                    this.userPasswordEncoder.encode(userMod.getNewPassword()),
                    userMod.email,
                    userMod.language.toLanguageTag(),
                    userMod.timeZone.getID(),
                    BooleanUtils.toInteger(false),
                    BooleanUtils.toInteger(userMod.hasDirectLogin()),
                    BooleanUtils.toInteger(userMod.isLocalAccount()));

            this.userRecordMapper.insert(recordToSave);
            final Long newUserPK = recordToSave.getId();
            final UserRecord newRecord = this.userRecordMapper
                    .selectByPrimaryKey(newUserPK)
                    .orElseThrow(() -> new ResourceNotFoundException(EntityType.USER, String.valueOf(newUserPK)));
            insertRolesForUser(newUserPK, userMod.roles);
            return newRecord;

        })
                .flatMap(this::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<UserInfo> changePassword(final String modelId, final CharSequence newPassword) {
        return recordByUUID(modelId)
                .map(record -> {

                    userRecordMapper.update(c -> c
                            .set(password).equalTo(this.userPasswordEncoder.encode(newPassword))
                            .where(id, isEqualTo(record::getId)));

                    return this.userRecordMapper.selectByPrimaryKey(record.getId())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    EntityType.USER,
                                    String.valueOf(record.getId())));
                })
                .flatMap(this::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<UserInfo> save(final UserInfo userInfo) {
        return recordByUUID(userInfo.uuid)
                .map(record -> {

                    checkUniqueUsername(userInfo);
                    checkUniqueMailAddress(userInfo);

                    userRecordMapper.update(c -> c
                            .set(name).equalToOrNull(userInfo.name)
                            .set(surname).equalToOrNull(userInfo.surname)
                            .set(username).equalToOrNull(userInfo.username)
                            .set(email).equalToOrNull(userInfo.email)
                            .set(language).equalTo(userInfo.language.toLanguageTag())
                            .set(timezone).equalTo(userInfo.timeZone.getID())
                            .where(id, isEqualTo(record.getId())));

                    // Check Roles If SEB_SERVER_ADMIN, keep other roles from old account
                    // If the user has no SEB_SERVER_ADMIN. change the roles
                    if (!userInfo.roles.contains(UserRole.SEB_SERVER_ADMIN.name())) {
                        updateRolesForUser(record.getId(), userInfo.roles);
                    }

                    return this.userRecordMapper.selectByPrimaryKey(record.getId())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    EntityType.USER,
                                    String.valueOf(record.getId())));
                })
                .flatMap(this::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<Collection<EntityKey>> setActive(final Set<EntityKey> all, final boolean active) {
        return Result.tryCatch(() -> {

            final List<Long> ids = extractListOfPKs(all);
            if (ids == null || ids.isEmpty()) {
                return Collections.emptyList();
            }

            userRecordMapper.update(c -> c
                    .set(UserRecordDynamicSqlSupport.active).equalTo(BooleanUtils.toIntegerObject(active))
                    .where(id, isIn(ids)));

            return this.userRecordMapper
                    .select(c -> c.where(UserRecordDynamicSqlSupport.id, isIn(ids)))
                    .stream()
                    .map(record -> new EntityKey(record.getUuid(), EntityType.USER))
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isActive(final String modelId) {
        if (StringUtils.isBlank(modelId)) {
            return false;
        }

        return this.userRecordMapper.count(c -> c
                .where(UserRecordDynamicSqlSupport.uuid, isEqualTo(modelId))
                .and(UserRecordDynamicSqlSupport.active, isEqualTo(BooleanUtils.toInteger(true)))) > 0;
    }

    @Override
    @Transactional
    public Result<Collection<EntityKey>> delete(final Set<EntityKey> all) {
        return Result.tryCatch(() -> {
            final List<Long> ids = extractListOfPKs(all);
            if (ids == null || ids.isEmpty()) {
                return Collections.emptyList();
            }

            // get all user records for later processing
            final List<UserRecord> users = this.userRecordMapper
                    .select(c -> c.where(UserRecordDynamicSqlSupport.id, isIn(ids)));
            // use the UUIDs of the existing users only, to not delete privileges of non-user keys
            final List<String> modelIds = users.stream().map(UserRecord::getUuid).toList();

            // delete assigned entity privileges
            this.entityPrivilegeRecordMapper
                    .delete(c -> c.where(EntityPrivilegeRecordDynamicSqlSupport.userUuid, isIn(modelIds)));

            // delete feature privileges
            this.featurePrivilegeRecordMapper
                    .delete(c -> c.where(FeaturePrivilegeRecordDynamicSqlSupport.userUuid, isIn(modelIds)));

            // first delete assigned user roles
            this.roleRecordMapper
                    .delete(c -> c.where(RoleRecordDynamicSqlSupport.userId, isIn(ids)));

            // then delete the user account
            this.userRecordMapper
                    .delete(c -> c.where(UserRecordDynamicSqlSupport.id, isIn(ids)));

            return users.stream()
                    .map(rec -> new EntityKey(rec.getUuid(), EntityType.USER))
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Collection<EntityKey> getAllUserRelatedData(final String uuid) {

        // TODO get

        return Collections.emptyList();
    }

    @Override
    @Transactional()
    public Result<Collection<EntityKey>> deleteAdHocAccountsForLMS(
            final String adHocTeacherIdPrefix, 
            final Long lmsSetupId) {
        
        return Result.tryCatch(() -> this.userRecordMapper
                .select(c -> c.where(
                        uuid,
                        isLike(adHocTeacherIdPrefix + Constants.PERCENTAGE)))
                .stream()
                .map(record -> new EntityKey(record.getUuid(), EntityType.USER))
                .collect(Collectors.toSet())
        )
                .flatMap(this::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<String>> getAllActiveUsersUUID() {
        return Result.tryCatch(() -> this.userRecordMapper
                .select(c -> c.where(
                        UserRecordDynamicSqlSupport.active,
                        isEqualTo(BooleanUtils.toIntegerObject(true))))
                .stream()
                .map(UserRecord::getUuid)
                .toList());
    }

    @Override
    @Transactional
    public void updateUserRoles(final Long userId, final Set<String> roleNames) {
        //final Set<String> roleNames = roles.stream().map(UserRole::getName).collect(Collectors.toSet());
        updateRolesForUser(userId, roleNames);
    }



    @Override
    @Transactional(readOnly = true)
    public boolean isValidSupporterUser(final String supporterUUID) {
        try {

            // first check if the user exists
            List<Long> ids = userRecordMapper
                    .selectIdsByExample()
                    .where(uuid, isEqualTo(supporterUUID))
                    .build()
                    .execute();

            if (ids == null || ids.isEmpty()) {
                return false;
            }

            // then check if it has SUPPORTER_ROLES role
            final long count = roleRecordMapper
                    .count(c -> c.where(RoleRecordDynamicSqlSupport.userId, isEqualTo(ids.getFirst()))
                    .and(RoleRecordDynamicSqlSupport.roleName, isIn(SUPPORTER_ROLES)));

            return count >= 1;

        } catch (Exception e) {
            log.error("Failed to check if user is a valid Exam supporter for Exam supervisor assignment, UUID: {}, cause: {}", supporterUUID, e.getMessage());
            return true;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Set<EntityDependency> getDependencies(final BulkAction bulkAction) {
        // all of institution
        if (bulkAction.sourceType == EntityType.INSTITUTION &&
                (bulkAction.type == BulkActionType.DEACTIVATE || bulkAction.type == BulkActionType.HARD_DELETE)) {

            return getDependencies(bulkAction, this::allIdsOfInstitution);
        }

        return Collections.emptySet();
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<UserInfo>> allOf(final Set<Long> pks) {
        return Result.tryCatch(() -> {

            if (pks == null || pks.isEmpty()) {
                return Collections.emptyList();
            }

            return this.userRecordMapper
                    .select(c -> c.where(UserRecordDynamicSqlSupport.id, isIn(new ArrayList<>(pks))))
                    .stream()
                    .map(this::toDomainModel)
                    .flatMap(DAOLoggingSupport::logAndSkipOnError)
                    .collect(Collectors.toList());
        });
    }

    @Override
    public Set<Long> extractPKsFromKeys(final Collection<EntityKey> keys) {
        if (keys == null || keys.isEmpty() || keys.iterator().next().entityType != EntityType.USER) {
            return UserDAO.super.extractPKsFromKeys(keys);
        } else {
            try {

                if (keys.isEmpty()) {
                    return Collections.emptySet();
                }

                final List<String> uuids = keys.stream()
                        .map(key -> key.modelId)
                        .collect(Collectors.toList());

                return new HashSet<>(this.userRecordMapper.selectIdsByExample()
                        .where(UserRecordDynamicSqlSupport.uuid, isIn(uuids))
                        .build()
                        .execute());

            } catch (final Exception e) {
                log.error("Unexpected error: ", e);
                return Collections.emptySet();
            }
        }
    }



    private void updateRolesForUser(final Long userId, @NotNull final Set<String> roles) {
        try {
            // first delete old roles
            this.roleRecordMapper
                    .delete(c -> c.where(RoleRecordDynamicSqlSupport.userId, isEqualTo(userId)));

            insertRolesForUser(userId, roles);
        } catch (Exception e) {
            log.error("Failed to update User Roles for user: {} cause: {}", userId, e.getMessage());
        }
    }



    private Result<Collection<EntityDependency>> allIdsOfInstitution(final EntityKey institutionKey) {
        return Result.tryCatch(() -> this.userRecordMapper
                .select(c -> c.where(UserRecordDynamicSqlSupport.institutionId,
                        isEqualTo(Long.valueOf(institutionKey.modelId))))
                .stream()
                .map(rec -> new EntityDependency(
                        institutionKey,
                        new EntityKey(rec.getUuid(), EntityType.USER),
                        rec.getName(),
                        rec.getSurname()))
                .collect(Collectors.toList()));
    }

    private void insertRolesForUser(final Long userId, final Set<String> roles) {
        roles.stream()
                .map(roleName -> new RoleRecord(null, userId, roleName))
                .forEach(this.roleRecordMapper::insert);
    }

    private Result<UserRecord> recordByUsername(final String username) {
        return getSingleResource(
                username,
                this.userRecordMapper
                        .select(c -> c.where(UserRecordDynamicSqlSupport.username, isEqualTo(username))));
    }

    private Result<UserRecord> recordByUUID(final String uuid) {
        return getSingleResource(
                uuid,
                this.userRecordMapper
                        .select(c -> c.where(UserRecordDynamicSqlSupport.uuid, isEqualTo(uuid))));
    }

    private List<RoleRecord> getRoles(final UserRecord record) {
        return this.roleRecordMapper
                .select(c -> c.where(RoleRecordDynamicSqlSupport.userId, isEqualTo(record.getId())));
    }

    private Result<UserInfo> toDomainModel(final UserRecord record) {

        return Result.tryCatch(() -> {

            final String uuid = record.getUuid();
            final List<RoleRecord> roles = getRoles(record);
            Set<String> userRoles = Collections.emptySet();
            if (roles != null) {
                userRoles = roles
                        .stream()
                        .map(RoleRecord::getRoleName)
                        .collect(Collectors.toSet());
            }

            String email = record.getEmail();
            if (StringUtils.isEmpty(email)) {
                email = null;
            }

            return new UserInfo(
                    uuid,
                    record.getInstitutionId(),
                    record.getCreationDate(),
                    record.getName(),
                    record.getSurname(),
                    record.getUsername(),
                    email,
                    BooleanUtils.toBooleanObject(record.getActive()),
                    BooleanUtils.toBooleanObject(record.getDirectLogin()),
                    BooleanUtils.toBooleanObject(record.getLocalAccount()),
                    Locale.forLanguageTag(record.getLanguage()),
                    DateTimeZone.forID(record.getTimezone()),
                    userRoles,
                    getEntityPrivileges(uuid),
                    getFeaturePrivileges(uuid));
        });
    }

    private Collection<FeaturePrivilege> getFeaturePrivileges(final String uuid) {
        try {

            return this.featurePrivilegeRecordMapper
                    .select(c -> c.where(FeaturePrivilegeRecordDynamicSqlSupport.userUuid, isEqualTo(uuid)))
                    .stream()
                    .map(this::toFeaturePrivilegeModel)
                    .collect(Collectors.toList());

        } catch (final Exception e) {
            log.error("Failed to load feature privileges for user: {}", uuid);
            return Collections.emptyList();
        }
    }



    private Collection<EntityPrivilege> getEntityPrivileges(final String uuid) {
        try {

            return this.entityPrivilegeRecordMapper
                    .select(c -> c.where(EntityPrivilegeRecordDynamicSqlSupport.userUuid, isEqualTo(uuid)))
                    .stream()
                    .map(this::toEntityPrivilegeModel)
                    .collect(Collectors.toList());

        } catch (final Exception e) {
            log.error("Failed to load entity privileges for user: {}", uuid);
            return Collections.emptyList();
        }
    }

    private EntityPrivilege toEntityPrivilegeModel(final EntityPrivilegeRecord record) {
        return new EntityPrivilege(
                record.getId(),
                EntityType.valueOf(record.getEntityType()),
                record.getEntityId(),
                record.getUserUuid(),
                PrivilegeType.byKey(record.getPrivilegeType()));
    }

    private FeaturePrivilege toFeaturePrivilegeModel(final FeaturePrivilegeRecord record) {
        return new FeaturePrivilege(
                record.getId(),
                record.getFeatureId(),
                record.getUserUuid());
    }

    private Result<SEBServerUser> sebServerUserFromRecord(final UserRecord record) {
        return toDomainModel(record)
                .map(userInfo -> new SEBServerUser(
                        record.getId(),
                        userInfo,
                        record.getPassword()));
    }

    private void checkUniqueUsername(final UserAccount userAccount) {
        // check same username already exists
        final long otherUsersWithSameName = this.userRecordMapper
                .count(c -> c.where(UserRecordDynamicSqlSupport.username, isEqualTo(userAccount.getUsername()))
                .and(UserRecordDynamicSqlSupport.uuid, isNotEqualToWhenPresent(userAccount.getModelId())));

        if (otherUsersWithSameName > 0) {
            throw new APIMessageException(APIMessage.fieldValidationError(
                    Domain.USER.ATTR_USERNAME,
                    "user:username:username.notunique"));
        }
    }

    private void checkUniqueMailAddress(final UserAccount userAccount) {
        if (StringUtils.isBlank(userAccount.getEmail())) {
            return;
        }

        // check same email already exists
        final long otherUsersWithSameName = this.userRecordMapper
                .count(c -> c.where(UserRecordDynamicSqlSupport.email, isEqualTo(userAccount.getEmail()))
                .and(UserRecordDynamicSqlSupport.uuid, isNotEqualToWhenPresent(userAccount.getModelId())));

        if (otherUsersWithSameName > 0) {
            throw new APIMessageException(APIMessage.fieldValidationError(
                    Domain.USER.ATTR_EMAIL,
                    "user:email:email.notunique"));
        }
    }

}
