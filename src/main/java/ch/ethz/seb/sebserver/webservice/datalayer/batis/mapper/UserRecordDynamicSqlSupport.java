package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.joda.time.DateTime;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class UserRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source Table: user")
    public static final UserRecord userRecord = new UserRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source field: user.id")
    public static final SqlColumn<Long> id = userRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source field: user.institution_id")
    public static final SqlColumn<Long> institutionId = userRecord.institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source field: user.uuid")
    public static final SqlColumn<String> uuid = userRecord.uuid;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source field: user.creation_date")
    public static final SqlColumn<DateTime> creationDate = userRecord.creationDate;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source field: user.name")
    public static final SqlColumn<String> name = userRecord.name;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source field: user.surname")
    public static final SqlColumn<String> surname = userRecord.surname;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source field: user.username")
    public static final SqlColumn<String> username = userRecord.username;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source field: user.password")
    public static final SqlColumn<String> password = userRecord.password;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source field: user.email")
    public static final SqlColumn<String> email = userRecord.email;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source field: user.language")
    public static final SqlColumn<String> language = userRecord.language;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source field: user.timezone")
    public static final SqlColumn<String> timezone = userRecord.timezone;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source field: user.active")
    public static final SqlColumn<Integer> active = userRecord.active;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source field: user.direct_login")
    public static final SqlColumn<Integer> directLogin = userRecord.directLogin;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source field: user.local_account")
    public static final SqlColumn<Integer> localAccount = userRecord.localAccount;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8317546+01:00", comments="Source Table: user")
    public static final class UserRecord extends AliasableSqlTable<UserRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> institutionId = column("institution_id", JDBCType.BIGINT).withJavaProperty("institutionId");

        public final SqlColumn<String> uuid = column("uuid", JDBCType.VARCHAR).withJavaProperty("uuid");

        public final SqlColumn<DateTime> creationDate = column("creation_date", JDBCType.TIMESTAMP, "ch.ethz.seb.sebserver.webservice.datalayer.batis.JodaTimeTypeResolver").withJavaProperty("creationDate");

        public final SqlColumn<String> name = column("name", JDBCType.VARCHAR).withJavaProperty("name");

        public final SqlColumn<String> surname = column("surname", JDBCType.VARCHAR).withJavaProperty("surname");

        public final SqlColumn<String> username = column("username", JDBCType.VARCHAR).withJavaProperty("username");

        public final SqlColumn<String> password = column("password", JDBCType.VARCHAR).withJavaProperty("password");

        public final SqlColumn<String> email = column("email", JDBCType.VARCHAR).withJavaProperty("email");

        public final SqlColumn<String> language = column("language", JDBCType.VARCHAR).withJavaProperty("language");

        public final SqlColumn<String> timezone = column("timezone", JDBCType.VARCHAR).withJavaProperty("timezone");

        public final SqlColumn<Integer> active = column("active", JDBCType.INTEGER).withJavaProperty("active");

        public final SqlColumn<Integer> directLogin = column("direct_login", JDBCType.INTEGER).withJavaProperty("directLogin");

        public final SqlColumn<Integer> localAccount = column("local_account", JDBCType.INTEGER).withJavaProperty("localAccount");

        public UserRecord() {
            super("user", UserRecord::new);
        }
    }
}