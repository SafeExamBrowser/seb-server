package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ConfigurationNodeRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source Table: configuration_node")
    public static final ConfigurationNodeRecord configurationNodeRecord = new ConfigurationNodeRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source field: configuration_node.id")
    public static final SqlColumn<Long> id = configurationNodeRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source field: configuration_node.institution_id")
    public static final SqlColumn<Long> institutionId = configurationNodeRecord.institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source field: configuration_node.template_id")
    public static final SqlColumn<Long> templateId = configurationNodeRecord.templateId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source field: configuration_node.owner")
    public static final SqlColumn<String> owner = configurationNodeRecord.owner;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source field: configuration_node.name")
    public static final SqlColumn<String> name = configurationNodeRecord.name;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source field: configuration_node.description")
    public static final SqlColumn<String> description = configurationNodeRecord.description;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source field: configuration_node.type")
    public static final SqlColumn<String> type = configurationNodeRecord.type;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source field: configuration_node.status")
    public static final SqlColumn<String> status = configurationNodeRecord.status;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source field: configuration_node.last_update_time")
    public static final SqlColumn<Long> lastUpdateTime = configurationNodeRecord.lastUpdateTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source field: configuration_node.last_update_user")
    public static final SqlColumn<String> lastUpdateUser = configurationNodeRecord.lastUpdateUser;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source Table: configuration_node")
    public static final class ConfigurationNodeRecord extends AliasableSqlTable<ConfigurationNodeRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> institutionId = column("institution_id", JDBCType.BIGINT).withJavaProperty("institutionId");

        public final SqlColumn<Long> templateId = column("template_id", JDBCType.BIGINT).withJavaProperty("templateId");

        public final SqlColumn<String> owner = column("owner", JDBCType.VARCHAR).withJavaProperty("owner");

        public final SqlColumn<String> name = column("name", JDBCType.VARCHAR).withJavaProperty("name");

        public final SqlColumn<String> description = column("description", JDBCType.VARCHAR).withJavaProperty("description");

        public final SqlColumn<String> type = column("type", JDBCType.VARCHAR).withJavaProperty("type");

        public final SqlColumn<String> status = column("status", JDBCType.VARCHAR).withJavaProperty("status");

        public final SqlColumn<Long> lastUpdateTime = column("last_update_time", JDBCType.BIGINT).withJavaProperty("lastUpdateTime");

        public final SqlColumn<String> lastUpdateUser = column("last_update_user", JDBCType.VARCHAR).withJavaProperty("lastUpdateUser");

        public ConfigurationNodeRecord() {
            super("configuration_node", ConfigurationNodeRecord::new);
        }
    }
}