package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.joda.time.DateTime;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class SebClientConfigRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source Table: seb_client_configuration")
    public static final SebClientConfigRecord sebClientConfigRecord = new SebClientConfigRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source field: seb_client_configuration.id")
    public static final SqlColumn<Long> id = sebClientConfigRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source field: seb_client_configuration.institution_id")
    public static final SqlColumn<Long> institutionId = sebClientConfigRecord.institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source field: seb_client_configuration.name")
    public static final SqlColumn<String> name = sebClientConfigRecord.name;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source field: seb_client_configuration.date")
    public static final SqlColumn<DateTime> date = sebClientConfigRecord.date;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source field: seb_client_configuration.client_name")
    public static final SqlColumn<String> clientName = sebClientConfigRecord.clientName;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source field: seb_client_configuration.client_secret")
    public static final SqlColumn<String> clientSecret = sebClientConfigRecord.clientSecret;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source field: seb_client_configuration.encrypt_secret")
    public static final SqlColumn<String> encryptSecret = sebClientConfigRecord.encryptSecret;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source field: seb_client_configuration.active")
    public static final SqlColumn<Integer> active = sebClientConfigRecord.active;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source field: seb_client_configuration.last_update_time")
    public static final SqlColumn<Long> lastUpdateTime = sebClientConfigRecord.lastUpdateTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source field: seb_client_configuration.last_update_user")
    public static final SqlColumn<String> lastUpdateUser = sebClientConfigRecord.lastUpdateUser;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source Table: seb_client_configuration")
    public static final class SebClientConfigRecord extends AliasableSqlTable<SebClientConfigRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> institutionId = column("institution_id", JDBCType.BIGINT).withJavaProperty("institutionId");

        public final SqlColumn<String> name = column("name", JDBCType.VARCHAR).withJavaProperty("name");

        public final SqlColumn<DateTime> date = column("date", JDBCType.TIMESTAMP, "ch.ethz.seb.sebserver.webservice.datalayer.batis.JodaTimeTypeResolver").withJavaProperty("date");

        public final SqlColumn<String> clientName = column("client_name", JDBCType.VARCHAR).withJavaProperty("clientName");

        public final SqlColumn<String> clientSecret = column("client_secret", JDBCType.VARCHAR).withJavaProperty("clientSecret");

        public final SqlColumn<String> encryptSecret = column("encrypt_secret", JDBCType.VARCHAR).withJavaProperty("encryptSecret");

        public final SqlColumn<Integer> active = column("active", JDBCType.INTEGER).withJavaProperty("active");

        public final SqlColumn<Long> lastUpdateTime = column("last_update_time", JDBCType.BIGINT).withJavaProperty("lastUpdateTime");

        public final SqlColumn<String> lastUpdateUser = column("last_update_user", JDBCType.VARCHAR).withJavaProperty("lastUpdateUser");

        public SebClientConfigRecord() {
            super("seb_client_configuration", SebClientConfigRecord::new);
        }
    }
}