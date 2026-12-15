package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.math.BigDecimal;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ClientEventRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8186275+01:00", comments="Source Table: client_event")
    public static final ClientEventRecord clientEventRecord = new ClientEventRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source field: client_event.id")
    public static final SqlColumn<Long> id = clientEventRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source field: client_event.client_connection_id")
    public static final SqlColumn<Long> clientConnectionId = clientEventRecord.clientConnectionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source field: client_event.type")
    public static final SqlColumn<Integer> type = clientEventRecord.type;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source field: client_event.client_time")
    public static final SqlColumn<Long> clientTime = clientEventRecord.clientTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source field: client_event.server_time")
    public static final SqlColumn<Long> serverTime = clientEventRecord.serverTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source field: client_event.numeric_value")
    public static final SqlColumn<BigDecimal> numericValue = clientEventRecord.numericValue;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source field: client_event.text")
    public static final SqlColumn<String> text = clientEventRecord.text;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8186275+01:00", comments="Source Table: client_event")
    public static final class ClientEventRecord extends AliasableSqlTable<ClientEventRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> clientConnectionId = column("client_connection_id", JDBCType.BIGINT).withJavaProperty("clientConnectionId");

        public final SqlColumn<Integer> type = column("type", JDBCType.INTEGER).withJavaProperty("type");

        public final SqlColumn<Long> clientTime = column("client_time", JDBCType.BIGINT).withJavaProperty("clientTime");

        public final SqlColumn<Long> serverTime = column("server_time", JDBCType.BIGINT).withJavaProperty("serverTime");

        public final SqlColumn<BigDecimal> numericValue = column("numeric_value", JDBCType.DECIMAL).withJavaProperty("numericValue");

        public final SqlColumn<String> text = column("text", JDBCType.VARCHAR).withJavaProperty("text");

        public ClientEventRecord() {
            super("client_event", ClientEventRecord::new);
        }
    }
}