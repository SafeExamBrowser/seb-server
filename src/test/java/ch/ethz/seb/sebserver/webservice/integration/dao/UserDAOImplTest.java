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
import static org.mybatis.dynamic.sql.SqlBuilder.isIn;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sebserver.gbl.api.API.BulkActionType;
import ch.ethz.seb.sebserver.gbl.api.APIMessage;
import ch.ethz.seb.sebserver.gbl.api.APIMessage.APIMessageException;
import ch.ethz.seb.sebserver.gbl.api.EntityType;
import ch.ethz.seb.sebserver.gbl.api.authorization.PrivilegeType;
import ch.ethz.seb.sebserver.gbl.model.Entity;
import ch.ethz.seb.sebserver.gbl.model.EntityDependency;
import ch.ethz.seb.sebserver.gbl.model.EntityKey;
import ch.ethz.seb.sebserver.gbl.model.user.EntityPrivilege;
import ch.ethz.seb.sebserver.gbl.model.user.UserInfo;
import ch.ethz.seb.sebserver.gbl.model.user.UserMod;
import ch.ethz.seb.sebserver.gbl.model.user.UserRole;
import ch.ethz.seb.sebserver.gbl.util.Result;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.EntityPrivilegeRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.EntityPrivilegeRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.FeaturePrivilegeRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.FeaturePrivilegeRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.RoleRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.RoleRecordMapper;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.EntityPrivilegeRecord;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.FeaturePrivilegeRecord;
import ch.ethz.seb.sebserver.webservice.servicelayer.authorization.impl.SEBServerUser;
import ch.ethz.seb.sebserver.webservice.servicelayer.bulkaction.impl.BulkAction;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.FilterMap;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.ResourceNotFoundException;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.UserDAO;
import ch.ethz.seb.sebserver.webservice.servicelayer.dao.impl.UserDAOImpl;

/** Integration tests for {@link UserDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the test data is applied (data-test.sql):
 * <pre>
 *  id | uuid  | inst | name                 | username        | email                | active | roles
 *   1 | user1 | 1    | SEBAdmin             | admin           | admin1@nomail.nomail | 1      | SEB_SERVER_ADMIN, INSTITUTIONAL_ADMIN,
 *                                                                                              EXAM_ADMIN, EXAM_SUPPORTER
 *   2 | user2 | 1    | Institutional1 Admin | inst1Admin      | admin2@nomail.nomail | 1      | INSTITUTIONAL_ADMIN
 *   5 | user5 | 1    | Exam Supporter       | examSupporter   | admin3@nomail.nomail | 1      | EXAM_SUPPORTER
 *   3 | user3 | 2    | Institutional2 Admin | inst2Admin      | admin4@nomail.nomail | 1      | INSTITUTIONAL_ADMIN
 *   4 | user4 | 2    | ExamAdmin1           | examAdmin1      | admin5@nomail.nomail | 1      | EXAM_ADMIN
 *   6 | user6 | 2    | Deactivated          | deactivatedUser | user1@nomail.nomail  | 0      | EXAM_SUPPORTER
 *   7 | user7 | 2    | User                 | user1           | user2@nomail.nomail  | 1      | EXAM_SUPPORTER
 *
 *  all users: surname '', language 'en', timezone 'UTC', creation date 2019-01-01, direct login and local account
 * </pre> */
@Sql(scripts = { "classpath:schema-test.sql", "classpath:data-test.sql" })
public class UserDAOImplTest extends DAOIntegrationTests {

    private static final Set<String> ALL_UUIDS = uuids("user1", "user2", "user3", "user4", "user5", "user6", "user7");
    private static final String PASSWORD = "somePassword123";

    @Autowired
    private UserDAO userDAO;
    @Autowired
    private PasswordEncoder userPasswordEncoder;
    @Autowired
    private RoleRecordMapper roleRecordMapper;
    @Autowired
    private EntityPrivilegeRecordMapper entityPrivilegeRecordMapper;
    @Autowired
    private FeaturePrivilegeRecordMapper featurePrivilegeRecordMapper;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.USER, this.userDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<UserInfo> result = this.userDAO.byPK(1L);
        assertNoError(result);

        final UserInfo user = result.get();
        assertEquals("user1", user.uuid);
        assertEquals(Long.valueOf(1L), user.institutionId);
        assertEquals("SEBAdmin", user.name);
        assertEquals("", user.surname);
        assertEquals("admin", user.username);
        assertEquals("admin1@nomail.nomail", user.email);
        assertEquals(Boolean.TRUE, user.active);
        assertEquals(Boolean.TRUE, user.directLogin);
        assertEquals(Boolean.TRUE, user.localAccount);
        assertEquals(Locale.ENGLISH, user.language);
        assertEquals(DateTimeZone.UTC, user.timeZone);
        assertNotNull(user.creationDate);
        assertEquals(2019, user.creationDate.getYear());
        assertEquals(
                roles(UserRole.SEB_SERVER_ADMIN, UserRole.INSTITUTIONAL_ADMIN, UserRole.EXAM_ADMIN,
                        UserRole.EXAM_SUPPORTER),
                user.roles);
        assertTrue(user.entityPrivileges.isEmpty());
        assertTrue(user.featurePrivileges.isEmpty());
    }

    @Test
    public void testByPKInactive() {
        final UserInfo user = this.userDAO.byPK(6L).get();
        assertEquals("user6", user.uuid);
        assertEquals("deactivatedUser", user.username);
        assertEquals(Boolean.FALSE, user.active);
        assertFalse(user.isActive());
        assertEquals(roles(UserRole.EXAM_SUPPORTER), user.roles);
    }

    @Test
    public void testByPKNotFound() {
        assertNotFound(this.userDAO.byPK(9999L));
    }

    @Test
    public void testByPKWithPrivileges() {
        this.entityPrivilegeRecordMapper.insert(new EntityPrivilegeRecord(
                null, EntityType.EXAM.name(), 33L, "user4", PrivilegeType.WRITE.key));
        this.entityPrivilegeRecordMapper.insert(new EntityPrivilegeRecord(
                null, EntityType.EXAM_TEMPLATE.name(), 2L, "user4", PrivilegeType.READ.key));
        this.entityPrivilegeRecordMapper.insert(new EntityPrivilegeRecord(
                null, EntityType.EXAM.name(), 34L, "user3", PrivilegeType.MODIFY.key));
        this.featurePrivilegeRecordMapper.insert(new FeaturePrivilegeRecord(null, 10L, "user4"));
        this.featurePrivilegeRecordMapper.insert(new FeaturePrivilegeRecord(null, 11L, "user3"));

        final UserInfo user = this.userDAO.byPK(4L).get();

        assertEquals(
                new HashSet<>(Arrays.asList("EXAM:33:user4:w", "EXAM_TEMPLATE:2:user4:r")),
                user.entityPrivileges.stream()
                        .map(UserDAOImplTest::toString)
                        .collect(Collectors.toSet()));
        assertEquals(
                Collections.singleton(10L),
                user.featurePrivileges.stream()
                        .map(p -> p.featureId)
                        .collect(Collectors.toSet()));
        assertTrue(user.featurePrivileges.stream().allMatch(p -> "user4".equals(p.userUUID)));
    }

    @Test
    public void testByModelId() {
        final UserInfo user = this.userDAO.byModelId("user4").get();
        assertEquals("examAdmin1", user.username);
        assertEquals(Long.valueOf(2L), user.institutionId);

        // model id of a user is the UUID not the PK
        assertNotFound(this.userDAO.byModelId("4"));
        assertNotFound(this.userDAO.byModelId("unknown"));
    }

    @Test
    public void testPkForModelId() {
        assertEquals(Long.valueOf(4L), this.userDAO.pkForModelId("user4").get());
        assertEquals(Long.valueOf(7L), this.userDAO.pkForModelId("user7").get());
        assertNotFound(this.userDAO.pkForModelId("unknown"));
    }

    @Test
    public void testByUsername() {
        final UserInfo user = this.userDAO.byUsername("inst2Admin").get();
        assertEquals("user3", user.uuid);
        assertEquals(roles(UserRole.INSTITUTIONAL_ADMIN), user.roles);

        // username "user1" belongs to the user with uuid user7
        assertEquals("user7", this.userDAO.byUsername("user1").get().uuid);

        assertNotFound(this.userDAO.byUsername("unknown"));
    }

    @Test
    public void testSebServerUserByUsername() {
        final Result<SEBServerUser> result = this.userDAO.sebServerUserByUsername("admin");
        assertNoError(result);

        final SEBServerUser user = result.get();
        assertEquals(Long.valueOf(1L), user.getId());
        assertEquals("user1", user.uuid());
        assertEquals("admin", user.getUsername());
        assertEquals(Long.valueOf(1L), user.institutionId());
        assertTrue(user.getPassword().startsWith("$2a$"));
        assertTrue(user.isEnabled());
        assertTrue(user.getUserRoles().contains(UserRole.SEB_SERVER_ADMIN));

        assertNotFound(this.userDAO.sebServerUserByUsername("unknown"));
    }

    @Test
    public void testSebServerUserByUsernameInactive() {
        // the inactive user is returned but is not enabled
        final SEBServerUser user = this.userDAO.sebServerUserByUsername("deactivatedUser").get();
        assertEquals("user6", user.uuid());
        assertFalse(user.isEnabled());
    }

    @Test
    public void testSebServerAdminByUsername() {
        final SEBServerUser user = this.userDAO.sebServerAdminByUsername("inst1Admin").get();
        assertEquals(Long.valueOf(2L), user.getId());
        assertEquals("user2", user.uuid());

        assertNotFound(this.userDAO.sebServerAdminByUsername("unknown"));
    }

    @Test
    public void testIsActive() {
        // model id of a user is the UUID
        assertTrue(this.userDAO.isActive("user1"));
        assertTrue(this.userDAO.isActive("user7"));
        assertFalse(this.userDAO.isActive("user6"));
        assertFalse(this.userDAO.isActive("unknown"));
        assertFalse(this.userDAO.isActive(null));
        assertFalse(this.userDAO.isActive(" "));
    }

    @Test
    public void testAllWithoutActiveFlag() {
        assertEquals(ALL_UUIDS, uuids(all(null, null)));
        assertEquals(uuids("user1", "user2", "user5"), uuids(all(1L, null)));
        assertEquals(uuids("user3", "user4", "user6", "user7"), uuids(all(2L, null)));
        assertTrue(all(9999L, null).isEmpty());
    }

    @Test
    public void testAllActive() {
        assertEquals(uuids("user1", "user2", "user3", "user4", "user5", "user7"), uuids(all(null, true)));
        assertEquals(uuids("user6"), uuids(all(null, false)));
    }

    @Test
    public void testAllByInstitutionAndActive() {
        assertEquals(uuids("user3", "user4", "user7"), uuids(all(2L, true)));
        assertEquals(uuids("user6"), uuids(all(2L, false)));
        assertEquals(uuids("user1", "user2", "user5"), uuids(all(1L, true)));
        assertTrue(all(1L, false).isEmpty());
    }

    @Test
    public void testAllOf() {
        final Result<Collection<UserInfo>> result = this.userDAO.allOf(ids(1L, 6L, 9999L));
        assertNoError(result);
        assertEquals(uuids("user1", "user6"), uuids(result.get()));
    }

    @Test
    public void testAllOfEmptyOrNull() {
        Result<Collection<UserInfo>> result = this.userDAO.allOf(Collections.<Long> emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.userDAO.allOf(null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testAllMatchingWithoutFilter() {
        assertEquals(ALL_UUIDS, uuids(allMatching(new FilterMap())));
    }

    @Test
    public void testAllMatchingActive() {
        final FilterMap active = filter(Entity.FILTER_ATTR_ACTIVE, "true");
        assertEquals(uuids("user1", "user2", "user3", "user4", "user5", "user7"), uuids(allMatching(active)));

        final FilterMap inactive = filter(Entity.FILTER_ATTR_ACTIVE, "false");
        assertEquals(uuids("user6"), uuids(allMatching(inactive)));
    }

    @Test
    public void testAllMatchingInstitution() {
        assertEquals(
                uuids("user1", "user2", "user5"),
                uuids(allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "1"))));
        assertEquals(
                uuids("user3", "user4", "user6", "user7"),
                uuids(allMatching(filter(Entity.FILTER_ATTR_INSTITUTION, "2"))));
    }

    @Test
    public void testAllMatchingWithInstitutionJoin() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(FilterMap.ATTR_ADD_INSITUTION_JOIN, "true")
                .put(Entity.FILTER_ATTR_INSTITUTION, "2")
                .put(Entity.FILTER_ATTR_ACTIVE, "true")
                .create();
        assertEquals(uuids("user3", "user4", "user7"), uuids(allMatching(filterMap)));
    }

    @Test
    public void testAllMatchingName() {
        // name filter is a SQL wildcard (%name%)
        assertEquals(
                uuids("user1", "user2", "user3", "user4"),
                uuids(allMatching(filter(Entity.FILTER_ATTR_NAME, "Admin"))));
        assertEquals(
                uuids("user2"),
                uuids(allMatching(filter(Entity.FILTER_ATTR_NAME, "Institutional1"))));
        assertTrue(allMatching(filter(Entity.FILTER_ATTR_NAME, "unknown")).isEmpty());
    }

    @Test
    public void testAllMatchingUsername() {
        assertEquals(
                uuids("user4"),
                uuids(allMatching(filter(UserInfo.FILTER_ATTR_USER_NAME, "examAdmin"))));
        // username filter is a case-sensitive SQL wildcard (%username%)
        assertEquals(
                uuids("user2", "user3", "user4"),
                uuids(allMatching(filter(UserInfo.FILTER_ATTR_USER_NAME, "Admin"))));
        assertEquals(
                uuids("user1"),
                uuids(allMatching(filter(UserInfo.FILTER_ATTR_USER_NAME, "admin"))));
    }

    @Test
    public void testAllMatchingEmail() {
        assertEquals(
                uuids("user6", "user7"),
                uuids(allMatching(filter(UserInfo.FILTER_ATTR_EMAIL, "user"))));
        assertEquals(
                uuids("user4"),
                uuids(allMatching(filter(UserInfo.FILTER_ATTR_EMAIL, "admin5@"))));
    }

    @Test
    public void testAllMatchingLanguage() {
        assertEquals(ALL_UUIDS, uuids(allMatching(filter(UserInfo.FILTER_ATTR_LANGUAGE, "en"))));
        assertTrue(allMatching(filter(UserInfo.FILTER_ATTR_LANGUAGE, "de")).isEmpty());
    }

    @Test
    public void testAllMatchingRole() {
        assertEquals(
                uuids("user1", "user5", "user6", "user7"),
                uuids(allMatching(filter(UserInfo.FILTER_ATTR_ROLE, UserRole.EXAM_SUPPORTER.name()))));

        // a comma separated list of roles matches users with any of the roles
        assertEquals(
                uuids("user1", "user2", "user3", "user4"),
                uuids(allMatching(filter(
                        UserInfo.FILTER_ATTR_ROLE,
                        UserRole.EXAM_ADMIN.name() + "," + UserRole.INSTITUTIONAL_ADMIN.name()))));

        assertTrue(allMatching(filter(UserInfo.FILTER_ATTR_ROLE, UserRole.TEACHER.name())).isEmpty());
    }

    @Test
    public void testAllMatchingCombinedFilterAndPredicate() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(Entity.FILTER_ATTR_INSTITUTION, "2")
                .put(UserInfo.FILTER_ATTR_ROLE, UserRole.EXAM_SUPPORTER.name())
                .create();
        assertEquals(uuids("user6", "user7"), uuids(allMatching(filterMap)));

        final Result<Collection<UserInfo>> result = this.userDAO.allMatching(
                filterMap,
                UserInfo::isActive);
        assertNoError(result);
        assertEquals(uuids("user7"), uuids(result.get()));
    }

    @Test
    public void testGetAllActiveUsersUUID() {
        final Result<Collection<String>> result = this.userDAO.getAllActiveUsersUUID();
        assertNoError(result);
        assertEquals(
                uuids("user1", "user2", "user3", "user4", "user5", "user7"),
                new HashSet<>(result.get()));
    }

    @Test
    public void testIsValidSupporterUser() {
        assertTrue(this.userDAO.isValidSupporterUser("user5"));
        assertTrue(this.userDAO.isValidSupporterUser("user1"));
        assertTrue(this.userDAO.isValidSupporterUser("user6"));
        assertFalse(this.userDAO.isValidSupporterUser("user2"));
        assertFalse(this.userDAO.isValidSupporterUser("user4"));
        assertFalse(this.userDAO.isValidSupporterUser("unknown"));
    }

    @Test
    public void testIsValidSupporterUserTeacher() {
        this.userDAO.updateUserRoles(4L, roles(UserRole.TEACHER));
        assertTrue(this.userDAO.isValidSupporterUser("user4"));
    }

    @Test
    public void testGetDependencies() {
        final Set<EntityDependency> dependencies = this.userDAO.getDependencies(new BulkAction(
                BulkActionType.DEACTIVATE,
                EntityType.INSTITUTION,
                new EntityKey(1L, EntityType.INSTITUTION)));

        assertEquals(
                uuids("user1", "user2", "user5"),
                dependencies.stream().map(d -> d.self.modelId).collect(Collectors.toSet()));
        assertTrue(dependencies.stream().allMatch(d -> d.self.entityType == EntityType.USER));
        assertTrue(dependencies.stream()
                .allMatch(d -> d.parent.equals(new EntityKey(1L, EntityType.INSTITUTION))));

        assertEquals(
                4,
                this.userDAO.getDependencies(new BulkAction(
                        BulkActionType.HARD_DELETE,
                        EntityType.INSTITUTION,
                        new EntityKey(2L, EntityType.INSTITUTION))).size());
    }

    @Test
    public void testGetDependenciesOtherActions() {
        assertTrue(this.userDAO.getDependencies(new BulkAction(
                BulkActionType.ACTIVATE,
                EntityType.INSTITUTION,
                new EntityKey(1L, EntityType.INSTITUTION))).isEmpty());

        assertTrue(this.userDAO.getDependencies(new BulkAction(
                BulkActionType.DEACTIVATE,
                EntityType.LMS_SETUP,
                new EntityKey(1L, EntityType.LMS_SETUP))).isEmpty());
    }

    @Test
    public void testExtractPKsFromKeys() {
        // user keys have the UUID as model id
        assertEquals(ids(1L, 7L), this.userDAO.extractPKsFromKeys(keys("user1", "user7", "unknown")));
        assertTrue(this.userDAO.extractPKsFromKeys(Collections.emptySet()).isEmpty());
        assertTrue(this.userDAO.extractPKsFromKeys(
                Collections.singleton(new EntityKey(1L, EntityType.INSTITUTION))).isEmpty());
    }

    // ---- create / modify --------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final Result<UserInfo> result = this.userDAO.createNew(newUser(
                null, "newUser", "new@nomail.nomail", roles(UserRole.EXAM_ADMIN, UserRole.EXAM_SUPPORTER)));
        assertNoError(result);

        final UserInfo created = result.get();
        assertNotNull(created.uuid);
        assertFalse(ALL_UUIDS.contains(created.uuid));
        assertEquals(Long.valueOf(2L), created.institutionId);
        assertEquals("New", created.name);
        assertEquals("User", created.surname);
        assertEquals("newUser", created.username);
        assertEquals("new@nomail.nomail", created.email);
        assertEquals(Locale.GERMAN, created.language);
        assertEquals(DateTimeZone.forID("Europe/Zurich"), created.timeZone);
        assertEquals(Boolean.TRUE, created.directLogin);
        assertEquals(Boolean.FALSE, created.localAccount);
        assertNotNull(created.creationDate);
        assertTrue(created.creationDate.isAfter(DateTime.now(DateTimeZone.UTC).minusMinutes(5)));
        assertEquals(roles(UserRole.EXAM_ADMIN, UserRole.EXAM_SUPPORTER), created.roles);
        // a new user account is always created inactive
        assertEquals(Boolean.FALSE, created.active);

        final UserInfo loaded = this.userDAO.byModelId(created.uuid).get();
        assertEquals("newUser", loaded.username);
        assertEquals(created.roles, loaded.roles);
        assertFalse(loaded.isActive());

        // the password is stored encoded
        final SEBServerUser sebServerUser = this.userDAO.sebServerUserByUsername("newUser").get();
        assertNotEquals(PASSWORD, sebServerUser.getPassword());
        assertTrue(this.userPasswordEncoder.matches(PASSWORD, sebServerUser.getPassword()));
    }

    @Test
    public void testCreateNewWithGivenUUID() {
        final UserInfo created = this.userDAO.createNew(newUser(
                "my-uuid", "newUser", null, roles(UserRole.TEACHER))).get();
        assertEquals("my-uuid", created.uuid);
        assertNull(created.email);
        assertEquals("newUser", this.userDAO.byModelId("my-uuid").get().username);
    }

    @Test
    public void testCreateNewPasswordMismatch() {
        final UserMod userMod = new UserMod(
                null, 2L, "New", "User", "newUser", PASSWORD, "otherPassword", null,
                null, null, true, true, roles(UserRole.EXAM_ADMIN));

        assertAPIMessageError(this.userDAO.createNew(userMod), APIMessage.ErrorMessage.PASSWORD_MISMATCH);
        assertNotFound(this.userDAO.byUsername("newUser"));
    }

    @Test
    public void testCreateNewWithExistingUsername() {
        final Result<UserInfo> result = this.userDAO.createNew(newUser(
                null, "examAdmin1", "new@nomail.nomail", roles(UserRole.EXAM_ADMIN)));
        assertAPIMessageError(result, APIMessage.ErrorMessage.FIELD_VALIDATION);
        assertEquals(ALL_UUIDS, uuids(all(null, null)));
    }

    @Test
    public void testCreateNewWithExistingEmail() {
        final Result<UserInfo> result = this.userDAO.createNew(newUser(
                null, "newUser", "admin5@nomail.nomail", roles(UserRole.EXAM_ADMIN)));
        assertAPIMessageError(result, APIMessage.ErrorMessage.FIELD_VALIDATION);
        assertEquals(ALL_UUIDS, uuids(all(null, null)));
    }

    @Test
    public void testChangePassword() {
        final String oldPassword = this.userDAO.sebServerUserByUsername("examAdmin1").get().getPassword();

        final Result<UserInfo> result = this.userDAO.changePassword("user4", "newPassword123");
        assertNoError(result);
        assertEquals("user4", result.get().uuid);

        final String newPassword = this.userDAO.sebServerUserByUsername("examAdmin1").get().getPassword();
        assertNotEquals(oldPassword, newPassword);
        assertTrue(this.userPasswordEncoder.matches("newPassword123", newPassword));
    }

    @Test
    public void testChangePasswordUnknownUser() {
        assertNotFound(this.userDAO.changePassword("unknown", "newPassword123"));
    }

    @Test
    public void testSave() {
        final UserInfo user = this.userDAO.byModelId("user4").get();
        final Result<UserInfo> result = this.userDAO.save(modify(
                user, "Exam", "Admin", "examAdminRenamed", "renamed@nomail.nomail",
                roles(UserRole.EXAM_ADMIN, UserRole.TEACHER)));
        assertNoError(result);

        final UserInfo saved = result.get();
        assertEquals("user4", saved.uuid);
        assertEquals("Exam", saved.name);
        assertEquals("Admin", saved.surname);
        assertEquals("examAdminRenamed", saved.username);
        assertEquals("renamed@nomail.nomail", saved.email);
        assertEquals(Locale.GERMAN, saved.language);
        assertEquals(DateTimeZone.forID("Europe/Zurich"), saved.timeZone);
        assertEquals(roles(UserRole.EXAM_ADMIN, UserRole.TEACHER), saved.roles);
        // not changed by save
        assertEquals(Long.valueOf(2L), saved.institutionId);
        assertEquals(Boolean.TRUE, saved.active);
        assertEquals(user.creationDate, saved.creationDate);

        final UserInfo loaded = this.userDAO.byPK(4L).get();
        assertEquals("examAdminRenamed", loaded.username);
        assertEquals(roles(UserRole.EXAM_ADMIN, UserRole.TEACHER), loaded.roles);
    }

    @Test
    public void testSaveDoesNotChangeActiveFlag() {
        final UserInfo user = this.userDAO.byModelId("user6").get();
        final UserInfo saved = this.userDAO.save(new UserInfo(
                user.uuid, user.institutionId, user.creationDate, user.name, user.surname, user.username,
                user.email, true, user.directLogin, user.localAccount, user.language, user.timeZone,
                user.roles, null, null)).get();
        assertEquals(Boolean.FALSE, saved.active);
    }

    @Test
    public void testSaveDoesNotChangeRolesOfSEBServerAdmin() {
        // if the roles contains SEB_SERVER_ADMIN the roles are not changed
        final UserInfo user = this.userDAO.byModelId("user1").get();
        final UserInfo saved = this.userDAO.save(modify(
                user, "Admin", "Renamed", "admin", "admin1@nomail.nomail",
                roles(UserRole.SEB_SERVER_ADMIN))).get();

        assertEquals("Admin", saved.name);
        assertEquals(user.roles, saved.roles);
    }

    @Test
    public void testSaveWithSameUsernameAndEmail() {
        // the own username and email are not considered as duplicates
        final UserInfo user = this.userDAO.byModelId("user2").get();
        final Result<UserInfo> result = this.userDAO.save(modify(
                user, "Changed", "", user.username, user.email, user.roles));
        assertNoError(result);
        assertEquals("Changed", result.get().name);
    }

    @Test
    public void testSaveWithUsernameOfOtherUser() {
        final UserInfo user = this.userDAO.byModelId("user2").get();
        final Result<UserInfo> result = this.userDAO.save(modify(
                user, user.name, user.surname, "examAdmin1", user.email, user.roles));
        assertAPIMessageError(result, APIMessage.ErrorMessage.FIELD_VALIDATION);
        assertEquals("inst1Admin", this.userDAO.byModelId("user2").get().username);
    }

    @Test
    public void testSaveWithEmailOfOtherUser() {
        final UserInfo user = this.userDAO.byModelId("user2").get();
        final Result<UserInfo> result = this.userDAO.save(modify(
                user, user.name, user.surname, user.username, "admin5@nomail.nomail", user.roles));
        assertAPIMessageError(result, APIMessage.ErrorMessage.FIELD_VALIDATION);
        assertEquals("admin2@nomail.nomail", this.userDAO.byModelId("user2").get().email);
    }

    @Test
    public void testSaveNotExisting() {
        final UserInfo user = this.userDAO.byModelId("user2").get();
        final UserInfo unknown = new UserInfo(
                "unknown", user.institutionId, user.creationDate, "Unknown", "", "unknownUser", null,
                true, true, true, user.language, user.timeZone, user.roles, null, null);
        assertNotFound(this.userDAO.save(unknown));
    }

    @Test
    public void testUpdateUserRoles() {
        this.userDAO.updateUserRoles(2L, roles(UserRole.EXAM_ADMIN, UserRole.EXAM_SUPPORTER));
        assertEquals(
                roles(UserRole.EXAM_ADMIN, UserRole.EXAM_SUPPORTER),
                this.userDAO.byPK(2L).get().roles);

        this.userDAO.updateUserRoles(2L, Collections.emptySet());
        assertTrue(this.userDAO.byPK(2L).get().roles.isEmpty());
    }

    // ---- activation -------------------------------------------------------------------------

    @Test
    public void testSetActive() {
        final Result<Collection<EntityKey>> result = this.userDAO.setActive(keys("user6"), true);
        assertNoError(result);
        assertEquals(keys("user6"), new HashSet<>(result.get()));

        assertTrue(this.userDAO.isActive("user6"));
        assertEquals(Boolean.TRUE, this.userDAO.byModelId("user6").get().active);
        assertEquals(ALL_UUIDS, uuids(all(null, true)));
    }

    @Test
    public void testSetInactive() {
        final Result<Collection<EntityKey>> result = this.userDAO.setActive(keys("user3", "user4"), false);
        assertNoError(result);
        assertEquals(keys("user3", "user4"), new HashSet<>(result.get()));

        assertFalse(this.userDAO.isActive("user3"));
        assertFalse(this.userDAO.isActive("user4"));
        assertEquals(uuids("user7"), uuids(all(2L, true)));
    }

    @Test
    public void testSetActiveWithEntity() {
        final UserInfo user = this.userDAO.byModelId("user6").get();
        final Result<UserInfo> result = this.userDAO.setActive(user, true);
        assertNoError(result);
        assertEquals(Boolean.TRUE, result.get().active);
        assertTrue(this.userDAO.isActive("user6"));
    }

    @Test
    public void testSetActiveEmptyOrUnknown() {
        Result<Collection<EntityKey>> result = this.userDAO.setActive(Collections.emptySet(), true);
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.userDAO.setActive(keys("unknown"), true);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertFalse(this.userDAO.isActive("user6"));
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Result<Collection<EntityKey>> result = this.userDAO.delete(keys("user6", "user7"));
        assertNoError(result);
        assertEquals(keys("user6", "user7"), new HashSet<>(result.get()));

        assertNotFound(this.userDAO.byModelId("user6"));
        assertNotFound(this.userDAO.byModelId("user7"));
        assertEquals(uuids("user1", "user2", "user3", "user4", "user5"), uuids(all(null, null)));

        // the roles of the deleted users are deleted too
        assertEquals(0, this.roleRecordMapper.count(c -> c
                .where(RoleRecordDynamicSqlSupport.userId, isIn(6L, 7L))));
        assertEquals(8, this.roleRecordMapper.count(c -> c));
    }

    @Test
    public void testDeleteRemovesPrivileges() {
        this.entityPrivilegeRecordMapper.insert(new EntityPrivilegeRecord(
                null, EntityType.EXAM.name(), 33L, "user7", PrivilegeType.WRITE.key));
        this.entityPrivilegeRecordMapper.insert(new EntityPrivilegeRecord(
                null, EntityType.EXAM.name(), 33L, "user4", PrivilegeType.READ.key));
        this.featurePrivilegeRecordMapper.insert(new FeaturePrivilegeRecord(null, 10L, "user7"));
        this.featurePrivilegeRecordMapper.insert(new FeaturePrivilegeRecord(null, 10L, "user4"));

        assertNoError(this.userDAO.delete(keys("user7")));

        // privileges of the deleted user are deleted, privileges of other users are kept
        assertEquals(0, this.entityPrivilegeRecordMapper.count(c -> c
                .where(EntityPrivilegeRecordDynamicSqlSupport.userUuid, isEqualTo("user7"))));
        assertEquals(0, this.featurePrivilegeRecordMapper.count(c -> c
                .where(FeaturePrivilegeRecordDynamicSqlSupport.userUuid, isEqualTo("user7"))));
        assertEquals(1, this.entityPrivilegeRecordMapper.count(c -> c));
        assertEquals(1, this.featurePrivilegeRecordMapper.count(c -> c));

        final UserInfo user4 = this.userDAO.byModelId("user4").get();
        assertEquals(1, user4.entityPrivileges.size());
        assertEquals(1, user4.featurePrivileges.size());
    }

    @Test
    public void testDeleteEmptyOrUnknown() {
        Result<Collection<EntityKey>> result = this.userDAO.delete(Collections.emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.userDAO.delete(keys("unknown"));
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(ALL_UUIDS, uuids(all(null, null)));
    }

    @Test
    public void testDeleteAdHocAccountsForLMS() {
        final String prefix = "adHocTeacher_1_";
        final String uuid1 = this.userDAO.createNew(newUser(
                prefix + "a", "adHoc1", null, roles(UserRole.TEACHER))).get().uuid;
        final String uuid2 = this.userDAO.createNew(newUser(
                prefix + "b", "adHoc2", null, roles(UserRole.TEACHER))).get().uuid;
        final String other = this.userDAO.createNew(newUser(
                "adHocTeacher_2_a", "adHoc3", null, roles(UserRole.TEACHER))).get().uuid;

        final Result<Collection<EntityKey>> result = this.userDAO.deleteAdHocAccountsForLMS(prefix, 1L);
        assertNoError(result);
        assertEquals(keys(uuid1, uuid2), new HashSet<>(result.get()));

        assertNotFound(this.userDAO.byModelId(uuid1));
        assertNotFound(this.userDAO.byModelId(uuid2));
        assertNoError(this.userDAO.byModelId(other));
        assertTrue(uuids(all(null, null)).containsAll(ALL_UUIDS));
    }

    @Test
    public void testDeleteAdHocAccountsForLMSNoMatch() {
        final Result<Collection<EntityKey>> result = this.userDAO.deleteAdHocAccountsForLMS("noMatch_", 1L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(ALL_UUIDS, uuids(all(null, null)));
    }

    // ---- helper -----------------------------------------------------------------------------

    private Collection<UserInfo> all(final Long institutionId, final Boolean active) {
        final Result<Collection<UserInfo>> result = this.userDAO.all(institutionId, active);
        assertNoError(result);
        return result.get();
    }

    private Collection<UserInfo> allMatching(final FilterMap filterMap) {
        final Result<Collection<UserInfo>> result = this.userDAO.allMatching(filterMap);
        assertNoError(result);
        return result.get();
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static UserMod newUser(
            final String uuid,
            final String username,
            final String email,
            final Set<String> roles) {

        return new UserMod(
                uuid, 2L, "New", "User", username, PASSWORD, PASSWORD, email,
                Locale.GERMAN, DateTimeZone.forID("Europe/Zurich"), false, true, roles);
    }

    private static UserInfo modify(
            final UserInfo user,
            final String name,
            final String surname,
            final String username,
            final String email,
            final Set<String> roles) {

        return new UserInfo(
                user.uuid, user.institutionId, user.creationDate, name, surname, username, email,
                user.active, user.directLogin, user.localAccount, Locale.GERMAN,
                DateTimeZone.forID("Europe/Zurich"), roles, null, null);
    }

    private static Set<String> roles(final UserRole... roles) {
        return Arrays.stream(roles).map(UserRole::name).collect(Collectors.toSet());
    }

    private static Set<EntityKey> keys(final String... uuids) {
        return Arrays.stream(uuids)
                .map(uuid -> new EntityKey(uuid, EntityType.USER))
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<String> uuids(final String... uuids) {
        return new HashSet<>(Arrays.asList(uuids));
    }

    private static Set<String> uuids(final Collection<UserInfo> users) {
        return users.stream().map(u -> u.uuid).collect(Collectors.toSet());
    }

    private static String toString(final EntityPrivilege p) {
        return p.entityType + ":" + p.entityId + ":" + p.userUUID + ":" + p.privilegeType.code;
    }

    private static void assertAPIMessageError(final Result<?> result, final APIMessage.ErrorMessage errorMessage) {
        assertTrue("Expected an error result", result.hasError());
        assertTrue(
                "Expected APIMessageException but was: " + result.getError(),
                result.getError() instanceof APIMessageException);
        assertTrue(
                "Expected error message " + errorMessage + " but was: " + result.getError(),
                ((APIMessageException) result.getError()).getAPIMessages().stream()
                        .anyMatch(m -> errorMessage.messageCode.equals(m.messageCode)));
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
