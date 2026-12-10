package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class LmsSetupRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    public static final LmsSetupRecord lmsSetupRecord = new LmsSetupRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.id")
    public static final SqlColumn<Long> id = lmsSetupRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.institution_id")
    public static final SqlColumn<Long> institutionId = lmsSetupRecord.institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.name")
    public static final SqlColumn<String> name = lmsSetupRecord.name;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.lms_type")
    public static final SqlColumn<String> lmsType = lmsSetupRecord.lmsType;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.lms_url")
    public static final SqlColumn<String> lmsUrl = lmsSetupRecord.lmsUrl;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.lms_clientname")
    public static final SqlColumn<String> lmsClientname = lmsSetupRecord.lmsClientname;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.lms_clientsecret")
    public static final SqlColumn<String> lmsClientsecret = lmsSetupRecord.lmsClientsecret;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.lms_rest_api_token")
    public static final SqlColumn<String> lmsRestApiToken = lmsSetupRecord.lmsRestApiToken;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.lms_proxy_host")
    public static final SqlColumn<String> lmsProxyHost = lmsSetupRecord.lmsProxyHost;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.lms_proxy_port")
    public static final SqlColumn<Integer> lmsProxyPort = lmsSetupRecord.lmsProxyPort;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.lms_proxy_auth_username")
    public static final SqlColumn<String> lmsProxyAuthUsername = lmsSetupRecord.lmsProxyAuthUsername;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.lms_proxy_auth_secret")
    public static final SqlColumn<String> lmsProxyAuthSecret = lmsSetupRecord.lmsProxyAuthSecret;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.update_time")
    public static final SqlColumn<Long> updateTime = lmsSetupRecord.updateTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.active")
    public static final SqlColumn<Integer> active = lmsSetupRecord.active;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.connection_id")
    public static final SqlColumn<String> connectionId = lmsSetupRecord.connectionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source field: lms_setup.integration_active")
    public static final SqlColumn<Integer> integrationActive = lmsSetupRecord.integrationActive;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    public static final class LmsSetupRecord extends AliasableSqlTable<LmsSetupRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> institutionId = column("institution_id", JDBCType.BIGINT).withJavaProperty("institutionId");

        public final SqlColumn<String> name = column("name", JDBCType.VARCHAR).withJavaProperty("name");

        public final SqlColumn<String> lmsType = column("lms_type", JDBCType.VARCHAR).withJavaProperty("lmsType");

        public final SqlColumn<String> lmsUrl = column("lms_url", JDBCType.VARCHAR).withJavaProperty("lmsUrl");

        public final SqlColumn<String> lmsClientname = column("lms_clientname", JDBCType.VARCHAR).withJavaProperty("lmsClientname");

        public final SqlColumn<String> lmsClientsecret = column("lms_clientsecret", JDBCType.VARCHAR).withJavaProperty("lmsClientsecret");

        public final SqlColumn<String> lmsRestApiToken = column("lms_rest_api_token", JDBCType.VARCHAR).withJavaProperty("lmsRestApiToken");

        public final SqlColumn<String> lmsProxyHost = column("lms_proxy_host", JDBCType.VARCHAR).withJavaProperty("lmsProxyHost");

        public final SqlColumn<Integer> lmsProxyPort = column("lms_proxy_port", JDBCType.INTEGER).withJavaProperty("lmsProxyPort");

        public final SqlColumn<String> lmsProxyAuthUsername = column("lms_proxy_auth_username", JDBCType.VARCHAR).withJavaProperty("lmsProxyAuthUsername");

        public final SqlColumn<String> lmsProxyAuthSecret = column("lms_proxy_auth_secret", JDBCType.VARCHAR).withJavaProperty("lmsProxyAuthSecret");

        public final SqlColumn<Long> updateTime = column("update_time", JDBCType.BIGINT).withJavaProperty("updateTime");

        public final SqlColumn<Integer> active = column("active", JDBCType.INTEGER).withJavaProperty("active");

        public final SqlColumn<String> connectionId = column("connection_id", JDBCType.VARCHAR).withJavaProperty("connectionId");

        public final SqlColumn<Integer> integrationActive = column("integration_active", JDBCType.INTEGER).withJavaProperty("integrationActive");

        public LmsSetupRecord() {
            super("lms_setup", LmsSetupRecord::new);
        }
    }
}