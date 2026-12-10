package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class SecurityKeyRegistryRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    public static final SecurityKeyRegistryRecord securityKeyRegistryRecord = new SecurityKeyRegistryRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source field: seb_security_key_registry.id")
    public static final SqlColumn<Long> id = securityKeyRegistryRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source field: seb_security_key_registry.institution_id")
    public static final SqlColumn<Long> institutionId = securityKeyRegistryRecord.institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source field: seb_security_key_registry.key_type")
    public static final SqlColumn<String> keyType = securityKeyRegistryRecord.keyType;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source field: seb_security_key_registry.key_value")
    public static final SqlColumn<String> keyValue = securityKeyRegistryRecord.keyValue;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source field: seb_security_key_registry.tag")
    public static final SqlColumn<String> tag = securityKeyRegistryRecord.tag;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source field: seb_security_key_registry.exam_id")
    public static final SqlColumn<Long> examId = securityKeyRegistryRecord.examId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source field: seb_security_key_registry.exam_template_id")
    public static final SqlColumn<Long> examTemplateId = securityKeyRegistryRecord.examTemplateId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    public static final class SecurityKeyRegistryRecord extends AliasableSqlTable<SecurityKeyRegistryRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> institutionId = column("institution_id", JDBCType.BIGINT).withJavaProperty("institutionId");

        public final SqlColumn<String> keyType = column("key_type", JDBCType.VARCHAR).withJavaProperty("keyType");

        public final SqlColumn<String> keyValue = column("key_value", JDBCType.VARCHAR).withJavaProperty("keyValue");

        public final SqlColumn<String> tag = column("tag", JDBCType.VARCHAR).withJavaProperty("tag");

        public final SqlColumn<Long> examId = column("exam_id", JDBCType.BIGINT).withJavaProperty("examId");

        public final SqlColumn<Long> examTemplateId = column("exam_template_id", JDBCType.BIGINT).withJavaProperty("examTemplateId");

        public SecurityKeyRegistryRecord() {
            super("seb_security_key_registry", SecurityKeyRegistryRecord::new);
        }
    }
}