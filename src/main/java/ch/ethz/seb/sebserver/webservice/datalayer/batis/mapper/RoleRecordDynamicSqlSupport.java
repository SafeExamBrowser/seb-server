package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class RoleRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8337543+01:00", comments="Source Table: user_role")
    public static final RoleRecord roleRecord = new RoleRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8337543+01:00", comments="Source field: user_role.id")
    public static final SqlColumn<Long> id = roleRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8337543+01:00", comments="Source field: user_role.user_id")
    public static final SqlColumn<Long> userId = roleRecord.userId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8337543+01:00", comments="Source field: user_role.role_name")
    public static final SqlColumn<String> roleName = roleRecord.roleName;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8337543+01:00", comments="Source Table: user_role")
    public static final class RoleRecord extends AliasableSqlTable<RoleRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> userId = column("user_id", JDBCType.BIGINT).withJavaProperty("userId");

        public final SqlColumn<String> roleName = column("role_name", JDBCType.VARCHAR).withJavaProperty("roleName");

        public RoleRecord() {
            super("user_role", RoleRecord::new);
        }
    }
}