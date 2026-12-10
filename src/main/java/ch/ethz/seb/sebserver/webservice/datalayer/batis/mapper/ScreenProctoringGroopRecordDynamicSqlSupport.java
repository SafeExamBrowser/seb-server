package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ScreenProctoringGroopRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    public static final ScreenProctoringGroopRecord screenProctoringGroopRecord = new ScreenProctoringGroopRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source field: screen_proctoring_group.id")
    public static final SqlColumn<Long> id = screenProctoringGroopRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source field: screen_proctoring_group.exam_id")
    public static final SqlColumn<Long> examId = screenProctoringGroopRecord.examId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source field: screen_proctoring_group.uuid")
    public static final SqlColumn<String> uuid = screenProctoringGroopRecord.uuid;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source field: screen_proctoring_group.name")
    public static final SqlColumn<String> name = screenProctoringGroopRecord.name;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source field: screen_proctoring_group.size")
    public static final SqlColumn<Integer> size = screenProctoringGroopRecord.size;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source field: screen_proctoring_group.data")
    public static final SqlColumn<String> data = screenProctoringGroopRecord.data;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source field: screen_proctoring_group.is_fallback")
    public static final SqlColumn<Integer> isFallback = screenProctoringGroopRecord.isFallback;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source field: screen_proctoring_group.seb_group_id")
    public static final SqlColumn<Long> sebGroupId = screenProctoringGroopRecord.sebGroupId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    public static final class ScreenProctoringGroopRecord extends AliasableSqlTable<ScreenProctoringGroopRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> examId = column("exam_id", JDBCType.BIGINT).withJavaProperty("examId");

        public final SqlColumn<String> uuid = column("uuid", JDBCType.VARCHAR).withJavaProperty("uuid");

        public final SqlColumn<String> name = column("name", JDBCType.VARCHAR).withJavaProperty("name");

        public final SqlColumn<Integer> size = column("size", JDBCType.INTEGER).withJavaProperty("size");

        public final SqlColumn<String> data = column("data", JDBCType.VARCHAR).withJavaProperty("data");

        public final SqlColumn<Integer> isFallback = column("is_fallback", JDBCType.INTEGER).withJavaProperty("isFallback");

        public final SqlColumn<Long> sebGroupId = column("seb_group_id", JDBCType.BIGINT).withJavaProperty("sebGroupId");

        public ScreenProctoringGroopRecord() {
            super("screen_proctoring_group", ScreenProctoringGroopRecord::new);
        }
    }
}