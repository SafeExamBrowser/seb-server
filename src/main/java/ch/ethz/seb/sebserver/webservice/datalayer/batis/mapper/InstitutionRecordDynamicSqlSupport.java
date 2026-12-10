package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class InstitutionRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    public static final InstitutionRecord institutionRecord = new InstitutionRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source field: institution.id")
    public static final SqlColumn<Long> id = institutionRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source field: institution.name")
    public static final SqlColumn<String> name = institutionRecord.name;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source field: institution.url_suffix")
    public static final SqlColumn<String> urlSuffix = institutionRecord.urlSuffix;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source field: institution.theme_name")
    public static final SqlColumn<String> themeName = institutionRecord.themeName;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source field: institution.active")
    public static final SqlColumn<Integer> active = institutionRecord.active;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source field: institution.logo_image")
    public static final SqlColumn<String> logoImage = institutionRecord.logoImage;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    public static final class InstitutionRecord extends AliasableSqlTable<InstitutionRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<String> name = column("name", JDBCType.VARCHAR).withJavaProperty("name");

        public final SqlColumn<String> urlSuffix = column("url_suffix", JDBCType.VARCHAR).withJavaProperty("urlSuffix");

        public final SqlColumn<String> themeName = column("theme_name", JDBCType.VARCHAR).withJavaProperty("themeName");

        public final SqlColumn<Integer> active = column("active", JDBCType.INTEGER).withJavaProperty("active");

        public final SqlColumn<String> logoImage = column("logo_image", JDBCType.CLOB).withJavaProperty("logoImage");

        public InstitutionRecord() {
            super("institution", InstitutionRecord::new);
        }
    }
}