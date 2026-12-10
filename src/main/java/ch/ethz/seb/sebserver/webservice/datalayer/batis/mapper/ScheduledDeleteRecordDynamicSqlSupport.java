package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ScheduledDeleteRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8497831+01:00", comments="Source Table: scheduled_delete")
    public static final ScheduledDeleteRecord scheduledDeleteRecord = new ScheduledDeleteRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8497831+01:00", comments="Source field: scheduled_delete.id")
    public static final SqlColumn<Long> id = scheduledDeleteRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8497831+01:00", comments="Source field: scheduled_delete.sps_id")
    public static final SqlColumn<Long> spsId = scheduledDeleteRecord.spsId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8497831+01:00", comments="Source field: scheduled_delete.state")
    public static final SqlColumn<String> state = scheduledDeleteRecord.state;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8497831+01:00", comments="Source field: scheduled_delete.delete_due_time")
    public static final SqlColumn<Long> deleteDueTime = scheduledDeleteRecord.deleteDueTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8497831+01:00", comments="Source field: scheduled_delete.schedule_time")
    public static final SqlColumn<Long> scheduleTime = scheduledDeleteRecord.scheduleTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8497831+01:00", comments="Source field: scheduled_delete.start_time")
    public static final SqlColumn<Long> startTime = scheduledDeleteRecord.startTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8497831+01:00", comments="Source field: scheduled_delete.end_time")
    public static final SqlColumn<Long> endTime = scheduledDeleteRecord.endTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8497831+01:00", comments="Source field: scheduled_delete.owner")
    public static final SqlColumn<String> owner = scheduledDeleteRecord.owner;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8497831+01:00", comments="Source field: scheduled_delete.institution_id")
    public static final SqlColumn<Long> institutionId = scheduledDeleteRecord.institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8497831+01:00", comments="Source Table: scheduled_delete")
    public static final class ScheduledDeleteRecord extends AliasableSqlTable<ScheduledDeleteRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> spsId = column("sps_id", JDBCType.BIGINT).withJavaProperty("spsId");

        public final SqlColumn<String> state = column("state", JDBCType.VARCHAR).withJavaProperty("state");

        public final SqlColumn<Long> deleteDueTime = column("delete_due_time", JDBCType.BIGINT).withJavaProperty("deleteDueTime");

        public final SqlColumn<Long> scheduleTime = column("schedule_time", JDBCType.BIGINT).withJavaProperty("scheduleTime");

        public final SqlColumn<Long> startTime = column("start_time", JDBCType.BIGINT).withJavaProperty("startTime");

        public final SqlColumn<Long> endTime = column("end_time", JDBCType.BIGINT).withJavaProperty("endTime");

        public final SqlColumn<String> owner = column("owner", JDBCType.VARCHAR).withJavaProperty("owner");

        public final SqlColumn<Long> institutionId = column("institution_id", JDBCType.BIGINT).withJavaProperty("institutionId");

        public ScheduledDeleteRecord() {
            super("scheduled_delete", ScheduledDeleteRecord::new);
        }
    }
}