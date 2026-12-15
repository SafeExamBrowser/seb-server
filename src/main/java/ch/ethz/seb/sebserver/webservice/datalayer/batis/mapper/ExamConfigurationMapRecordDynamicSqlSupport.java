package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ExamConfigurationMapRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    public static final ExamConfigurationMapRecord examConfigurationMapRecord = new ExamConfigurationMapRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.id")
    public static final SqlColumn<Long> id = examConfigurationMapRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.institution_id")
    public static final SqlColumn<Long> institutionId = examConfigurationMapRecord.institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.exam_id")
    public static final SqlColumn<Long> examId = examConfigurationMapRecord.examId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.configuration_node_id")
    public static final SqlColumn<Long> configurationNodeId = examConfigurationMapRecord.configurationNodeId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.encrypt_secret")
    public static final SqlColumn<String> encryptSecret = examConfigurationMapRecord.encryptSecret;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source field: exam_configuration_map.client_group_id")
    public static final SqlColumn<Long> clientGroupId = examConfigurationMapRecord.clientGroupId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    public static final class ExamConfigurationMapRecord extends AliasableSqlTable<ExamConfigurationMapRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> institutionId = column("institution_id", JDBCType.BIGINT).withJavaProperty("institutionId");

        public final SqlColumn<Long> examId = column("exam_id", JDBCType.BIGINT).withJavaProperty("examId");

        public final SqlColumn<Long> configurationNodeId = column("configuration_node_id", JDBCType.BIGINT).withJavaProperty("configurationNodeId");

        public final SqlColumn<String> encryptSecret = column("encrypt_secret", JDBCType.VARCHAR).withJavaProperty("encryptSecret");

        public final SqlColumn<Long> clientGroupId = column("client_group_id", JDBCType.BIGINT).withJavaProperty("clientGroupId");

        public ExamConfigurationMapRecord() {
            super("exam_configuration_map", ExamConfigurationMapRecord::new);
        }
    }
}