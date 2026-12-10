package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ConfigurationAttributeDeprecationDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    public static final ConfigurationAttributeDeprecation configurationAttributeDeprecation = new ConfigurationAttributeDeprecation();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source field: configuration_attribute_deprecation.id")
    public static final SqlColumn<Long> id = configurationAttributeDeprecation.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source field: configuration_attribute_deprecation.configuration_attribute_id")
    public static final SqlColumn<Long> configurationAttributeId = configurationAttributeDeprecation.configurationAttributeId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    public static final class ConfigurationAttributeDeprecation extends AliasableSqlTable<ConfigurationAttributeDeprecation> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> configurationAttributeId = column("configuration_attribute_id", JDBCType.BIGINT).withJavaProperty("configurationAttributeId");

        public ConfigurationAttributeDeprecation() {
            super("configuration_attribute_deprecation", ConfigurationAttributeDeprecation::new);
        }
    }
}