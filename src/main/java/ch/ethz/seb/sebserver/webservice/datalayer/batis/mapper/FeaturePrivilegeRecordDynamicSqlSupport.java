package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class FeaturePrivilegeRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    public static final FeaturePrivilegeRecord featurePrivilegeRecord = new FeaturePrivilegeRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source field: feature_privilege.id")
    public static final SqlColumn<Long> id = featurePrivilegeRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source field: feature_privilege.feature_id")
    public static final SqlColumn<Long> featureId = featurePrivilegeRecord.featureId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source field: feature_privilege.user_uuid")
    public static final SqlColumn<String> userUuid = featurePrivilegeRecord.userUuid;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    public static final class FeaturePrivilegeRecord extends AliasableSqlTable<FeaturePrivilegeRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> featureId = column("feature_id", JDBCType.BIGINT).withJavaProperty("featureId");

        public final SqlColumn<String> userUuid = column("user_uuid", JDBCType.VARCHAR).withJavaProperty("userUuid");

        public FeaturePrivilegeRecord() {
            super("feature_privilege", FeaturePrivilegeRecord::new);
        }
    }
}