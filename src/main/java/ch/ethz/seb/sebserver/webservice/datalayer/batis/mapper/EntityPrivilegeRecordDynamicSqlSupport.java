package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class EntityPrivilegeRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source Table: entity_privilege")
    public static final EntityPrivilegeRecord entityPrivilegeRecord = new EntityPrivilegeRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source field: entity_privilege.id")
    public static final SqlColumn<Long> id = entityPrivilegeRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source field: entity_privilege.entity_type")
    public static final SqlColumn<String> entityType = entityPrivilegeRecord.entityType;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source field: entity_privilege.entity_id")
    public static final SqlColumn<Long> entityId = entityPrivilegeRecord.entityId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source field: entity_privilege.user_uuid")
    public static final SqlColumn<String> userUuid = entityPrivilegeRecord.userUuid;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source field: entity_privilege.privilege_type")
    public static final SqlColumn<Byte> privilegeType = entityPrivilegeRecord.privilegeType;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.847783+01:00", comments="Source Table: entity_privilege")
    public static final class EntityPrivilegeRecord extends AliasableSqlTable<EntityPrivilegeRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<String> entityType = column("entity_type", JDBCType.VARCHAR).withJavaProperty("entityType");

        public final SqlColumn<Long> entityId = column("entity_id", JDBCType.BIGINT).withJavaProperty("entityId");

        public final SqlColumn<String> userUuid = column("user_uuid", JDBCType.VARCHAR).withJavaProperty("userUuid");

        public final SqlColumn<Byte> privilegeType = column("privilege_type", JDBCType.TINYINT).withJavaProperty("privilegeType");

        public EntityPrivilegeRecord() {
            super("entity_privilege", EntityPrivilegeRecord::new);
        }
    }
}