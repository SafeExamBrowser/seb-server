package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class CertificateRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8387575+01:00", comments="Source Table: certificate")
    public static final CertificateRecord certificateRecord = new CertificateRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8387575+01:00", comments="Source field: certificate.id")
    public static final SqlColumn<Long> id = certificateRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8387575+01:00", comments="Source field: certificate.institution_id")
    public static final SqlColumn<Long> institutionId = certificateRecord.institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8387575+01:00", comments="Source field: certificate.aliases")
    public static final SqlColumn<String> aliases = certificateRecord.aliases;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8387575+01:00", comments="Source field: certificate.cert_store")
    public static final SqlColumn<byte[]> certStore = certificateRecord.certStore;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8387575+01:00", comments="Source Table: certificate")
    public static final class CertificateRecord extends AliasableSqlTable<CertificateRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> institutionId = column("institution_id", JDBCType.BIGINT).withJavaProperty("institutionId");

        public final SqlColumn<String> aliases = column("aliases", JDBCType.VARCHAR).withJavaProperty("aliases");

        public final SqlColumn<byte[]> certStore = column("cert_store", JDBCType.BLOB).withJavaProperty("certStore");

        public CertificateRecord() {
            super("certificate", CertificateRecord::new);
        }
    }
}