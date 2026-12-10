package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class AdditionalAttributeRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    public static final AdditionalAttributeRecord additionalAttributeRecord = new AdditionalAttributeRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source field: additional_attributes.id")
    public static final SqlColumn<Long> id = additionalAttributeRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source field: additional_attributes.entity_type")
    public static final SqlColumn<String> entityType = additionalAttributeRecord.entityType;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source field: additional_attributes.entity_id")
    public static final SqlColumn<Long> entityId = additionalAttributeRecord.entityId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source field: additional_attributes.name")
    public static final SqlColumn<String> name = additionalAttributeRecord.name;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source field: additional_attributes.value")
    public static final SqlColumn<String> value = additionalAttributeRecord.value;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    public static final class AdditionalAttributeRecord extends AliasableSqlTable<AdditionalAttributeRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<String> entityType = column("entity_type", JDBCType.VARCHAR).withJavaProperty("entityType");

        public final SqlColumn<Long> entityId = column("entity_id", JDBCType.BIGINT).withJavaProperty("entityId");

        public final SqlColumn<String> name = column("name", JDBCType.VARCHAR).withJavaProperty("name");

        public final SqlColumn<String> value = column("value", JDBCType.VARCHAR).withJavaProperty("value");

        public AdditionalAttributeRecord() {
            super("additional_attributes", AdditionalAttributeRecord::new);
        }
    }
}