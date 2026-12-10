package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class IndicatorRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8237522+01:00", comments="Source Table: indicator")
    public static final IndicatorRecord indicatorRecord = new IndicatorRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8237522+01:00", comments="Source field: indicator.id")
    public static final SqlColumn<Long> id = indicatorRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8237522+01:00", comments="Source field: indicator.exam_id")
    public static final SqlColumn<Long> examId = indicatorRecord.examId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source field: indicator.type")
    public static final SqlColumn<String> type = indicatorRecord.type;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source field: indicator.name")
    public static final SqlColumn<String> name = indicatorRecord.name;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source field: indicator.color")
    public static final SqlColumn<String> color = indicatorRecord.color;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source field: indicator.icon")
    public static final SqlColumn<String> icon = indicatorRecord.icon;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source field: indicator.tags")
    public static final SqlColumn<String> tags = indicatorRecord.tags;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8237522+01:00", comments="Source Table: indicator")
    public static final class IndicatorRecord extends AliasableSqlTable<IndicatorRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> examId = column("exam_id", JDBCType.BIGINT).withJavaProperty("examId");

        public final SqlColumn<String> type = column("type", JDBCType.VARCHAR).withJavaProperty("type");

        public final SqlColumn<String> name = column("name", JDBCType.VARCHAR).withJavaProperty("name");

        public final SqlColumn<String> color = column("color", JDBCType.VARCHAR).withJavaProperty("color");

        public final SqlColumn<String> icon = column("icon", JDBCType.VARCHAR).withJavaProperty("icon");

        public final SqlColumn<String> tags = column("tags", JDBCType.VARCHAR).withJavaProperty("tags");

        public IndicatorRecord() {
            super("indicator", IndicatorRecord::new);
        }
    }
}