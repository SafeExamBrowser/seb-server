package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ClientNotificationRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    public static final ClientNotificationRecord clientNotificationRecord = new ClientNotificationRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source field: client_notification.id")
    public static final SqlColumn<Long> id = clientNotificationRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source field: client_notification.client_connection_id")
    public static final SqlColumn<Long> clientConnectionId = clientNotificationRecord.clientConnectionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source field: client_notification.event_type")
    public static final SqlColumn<Integer> eventType = clientNotificationRecord.eventType;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source field: client_notification.notification_type")
    public static final SqlColumn<Integer> notificationType = clientNotificationRecord.notificationType;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source field: client_notification.value")
    public static final SqlColumn<Long> value = clientNotificationRecord.value;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source field: client_notification.text")
    public static final SqlColumn<String> text = clientNotificationRecord.text;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    public static final class ClientNotificationRecord extends AliasableSqlTable<ClientNotificationRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> clientConnectionId = column("client_connection_id", JDBCType.BIGINT).withJavaProperty("clientConnectionId");

        public final SqlColumn<Integer> eventType = column("event_type", JDBCType.INTEGER).withJavaProperty("eventType");

        public final SqlColumn<Integer> notificationType = column("notification_type", JDBCType.INTEGER).withJavaProperty("notificationType");

        public final SqlColumn<Long> value = column("value", JDBCType.BIGINT).withJavaProperty("value");

        public final SqlColumn<String> text = column("text", JDBCType.VARCHAR).withJavaProperty("text");

        public ClientNotificationRecord() {
            super("client_notification", ClientNotificationRecord::new);
        }
    }
}