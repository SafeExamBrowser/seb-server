package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ClientIndicatorRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    public static final ClientIndicatorRecord clientIndicatorRecord = new ClientIndicatorRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source field: client_indicator.id")
    public static final SqlColumn<Long> id = clientIndicatorRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source field: client_indicator.client_connection_id")
    public static final SqlColumn<Long> clientConnectionId = clientIndicatorRecord.clientConnectionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source field: client_indicator.type")
    public static final SqlColumn<Integer> type = clientIndicatorRecord.type;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source field: client_indicator.value")
    public static final SqlColumn<Long> value = clientIndicatorRecord.value;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    public static final class ClientIndicatorRecord extends AliasableSqlTable<ClientIndicatorRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> clientConnectionId = column("client_connection_id", JDBCType.BIGINT).withJavaProperty("clientConnectionId");

        public final SqlColumn<Integer> type = column("type", JDBCType.INTEGER).withJavaProperty("type");

        public final SqlColumn<Long> value = column("value", JDBCType.BIGINT).withJavaProperty("value");

        public ClientIndicatorRecord() {
            super("client_indicator", ClientIndicatorRecord::new);
        }
    }
}