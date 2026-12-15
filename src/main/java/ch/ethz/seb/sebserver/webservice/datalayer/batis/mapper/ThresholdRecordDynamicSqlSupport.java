package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.math.BigDecimal;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ThresholdRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8257538+01:00", comments="Source Table: threshold")
    public static final ThresholdRecord thresholdRecord = new ThresholdRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8257538+01:00", comments="Source field: threshold.id")
    public static final SqlColumn<Long> id = thresholdRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8257538+01:00", comments="Source field: threshold.indicator_id")
    public static final SqlColumn<Long> indicatorId = thresholdRecord.indicatorId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8257538+01:00", comments="Source field: threshold.value")
    public static final SqlColumn<BigDecimal> value = thresholdRecord.value;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8257538+01:00", comments="Source field: threshold.color")
    public static final SqlColumn<String> color = thresholdRecord.color;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source field: threshold.icon")
    public static final SqlColumn<String> icon = thresholdRecord.icon;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8257538+01:00", comments="Source Table: threshold")
    public static final class ThresholdRecord extends AliasableSqlTable<ThresholdRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> indicatorId = column("indicator_id", JDBCType.BIGINT).withJavaProperty("indicatorId");

        public final SqlColumn<BigDecimal> value = column("value", JDBCType.DECIMAL).withJavaProperty("value");

        public final SqlColumn<String> color = column("color", JDBCType.VARCHAR).withJavaProperty("color");

        public final SqlColumn<String> icon = column("icon", JDBCType.VARCHAR).withJavaProperty("icon");

        public ThresholdRecord() {
            super("threshold", ThresholdRecord::new);
        }
    }
}