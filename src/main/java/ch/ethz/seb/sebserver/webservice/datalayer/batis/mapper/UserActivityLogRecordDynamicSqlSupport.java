package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class UserActivityLogRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    public static final UserActivityLogRecord userActivityLogRecord = new UserActivityLogRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source field: user_activity_log.id")
    public static final SqlColumn<Long> id = userActivityLogRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source field: user_activity_log.user_uuid")
    public static final SqlColumn<String> userUuid = userActivityLogRecord.userUuid;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source field: user_activity_log.timestamp")
    public static final SqlColumn<Long> timestamp = userActivityLogRecord.timestamp;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source field: user_activity_log.activity_type")
    public static final SqlColumn<String> activityType = userActivityLogRecord.activityType;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source field: user_activity_log.entity_type")
    public static final SqlColumn<String> entityType = userActivityLogRecord.entityType;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source field: user_activity_log.entity_id")
    public static final SqlColumn<String> entityId = userActivityLogRecord.entityId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source field: user_activity_log.message")
    public static final SqlColumn<String> message = userActivityLogRecord.message;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    public static final class UserActivityLogRecord extends AliasableSqlTable<UserActivityLogRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<String> userUuid = column("user_uuid", JDBCType.VARCHAR).withJavaProperty("userUuid");

        public final SqlColumn<Long> timestamp = column("timestamp", JDBCType.BIGINT).withJavaProperty("timestamp");

        public final SqlColumn<String> activityType = column("activity_type", JDBCType.VARCHAR).withJavaProperty("activityType");

        public final SqlColumn<String> entityType = column("entity_type", JDBCType.VARCHAR).withJavaProperty("entityType");

        public final SqlColumn<String> entityId = column("entity_id", JDBCType.VARCHAR).withJavaProperty("entityId");

        public final SqlColumn<String> message = column("message", JDBCType.VARCHAR).withJavaProperty("message");

        public UserActivityLogRecord() {
            super("user_activity_log", UserActivityLogRecord::new);
        }
    }
}