package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.joda.time.DateTime;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ConfigurationRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.797009+01:00", comments="Source Table: configuration")
    public static final ConfigurationRecord configurationRecord = new ConfigurationRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source field: configuration.id")
    public static final SqlColumn<Long> id = configurationRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source field: configuration.institution_id")
    public static final SqlColumn<Long> institutionId = configurationRecord.institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source field: configuration.configuration_node_id")
    public static final SqlColumn<Long> configurationNodeId = configurationRecord.configurationNodeId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source field: configuration.version")
    public static final SqlColumn<String> version = configurationRecord.version;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source field: configuration.version_date")
    public static final SqlColumn<DateTime> versionDate = configurationRecord.versionDate;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source field: configuration.followup")
    public static final SqlColumn<Integer> followup = configurationRecord.followup;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source Table: configuration")
    public static final class ConfigurationRecord extends AliasableSqlTable<ConfigurationRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> institutionId = column("institution_id", JDBCType.BIGINT).withJavaProperty("institutionId");

        public final SqlColumn<Long> configurationNodeId = column("configuration_node_id", JDBCType.BIGINT).withJavaProperty("configurationNodeId");

        public final SqlColumn<String> version = column("version", JDBCType.VARCHAR).withJavaProperty("version");

        public final SqlColumn<DateTime> versionDate = column("version_date", JDBCType.TIMESTAMP, "ch.ethz.seb.sebserver.webservice.datalayer.batis.JodaTimeTypeResolver").withJavaProperty("versionDate");

        public final SqlColumn<Integer> followup = column("followup", JDBCType.INTEGER).withJavaProperty("followup");

        public ConfigurationRecord() {
            super("configuration", ConfigurationRecord::new);
        }
    }
}