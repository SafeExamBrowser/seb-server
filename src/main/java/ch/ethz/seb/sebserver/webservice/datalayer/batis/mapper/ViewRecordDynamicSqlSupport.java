package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ViewRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7900094+01:00", comments="Source Table: view")
    public static final ViewRecord viewRecord = new ViewRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7900094+01:00", comments="Source field: view.id")
    public static final SqlColumn<Long> id = viewRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7900094+01:00", comments="Source field: view.name")
    public static final SqlColumn<String> name = viewRecord.name;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7900094+01:00", comments="Source field: view.columns")
    public static final SqlColumn<Integer> columns = viewRecord.columns;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7900094+01:00", comments="Source field: view.position")
    public static final SqlColumn<Integer> position = viewRecord.position;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7900094+01:00", comments="Source field: view.template_id")
    public static final SqlColumn<Long> templateId = viewRecord.templateId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7900094+01:00", comments="Source Table: view")
    public static final class ViewRecord extends AliasableSqlTable<ViewRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<String> name = column("name", JDBCType.VARCHAR).withJavaProperty("name");

        public final SqlColumn<Integer> columns = column("columns", JDBCType.INTEGER).withJavaProperty("columns");

        public final SqlColumn<Integer> position = column("position", JDBCType.INTEGER).withJavaProperty("position");

        public final SqlColumn<Long> templateId = column("template_id", JDBCType.BIGINT).withJavaProperty("templateId");

        public ViewRecord() {
            super("view", ViewRecord::new);
        }
    }
}