package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ClientGroupRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    public static final ClientGroupRecord clientGroupRecord = new ClientGroupRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source field: client_group.id")
    public static final SqlColumn<Long> id = clientGroupRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source field: client_group.exam_id")
    public static final SqlColumn<Long> examId = clientGroupRecord.examId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source field: client_group.name")
    public static final SqlColumn<String> name = clientGroupRecord.name;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source field: client_group.type")
    public static final SqlColumn<String> type = clientGroupRecord.type;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source field: client_group.color")
    public static final SqlColumn<String> color = clientGroupRecord.color;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source field: client_group.icon")
    public static final SqlColumn<String> icon = clientGroupRecord.icon;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source field: client_group.data")
    public static final SqlColumn<String> data = clientGroupRecord.data;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    public static final class ClientGroupRecord extends AliasableSqlTable<ClientGroupRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> examId = column("exam_id", JDBCType.BIGINT).withJavaProperty("examId");

        public final SqlColumn<String> name = column("name", JDBCType.VARCHAR).withJavaProperty("name");

        public final SqlColumn<String> type = column("type", JDBCType.VARCHAR).withJavaProperty("type");

        public final SqlColumn<String> color = column("color", JDBCType.VARCHAR).withJavaProperty("color");

        public final SqlColumn<String> icon = column("icon", JDBCType.VARCHAR).withJavaProperty("icon");

        public final SqlColumn<String> data = column("data", JDBCType.VARCHAR).withJavaProperty("data");

        public ClientGroupRecord() {
            super("client_group", ClientGroupRecord::new);
        }
    }
}