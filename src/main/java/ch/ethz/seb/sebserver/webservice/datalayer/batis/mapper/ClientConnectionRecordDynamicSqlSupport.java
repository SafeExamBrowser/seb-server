package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ClientConnectionRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.811212+01:00", comments="Source Table: client_connection")
    public static final ClientConnectionRecord clientConnectionRecord = new ClientConnectionRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.id")
    public static final SqlColumn<Long> id = clientConnectionRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.institution_id")
    public static final SqlColumn<Long> institutionId = clientConnectionRecord.institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.exam_id")
    public static final SqlColumn<Long> examId = clientConnectionRecord.examId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.status")
    public static final SqlColumn<String> status = clientConnectionRecord.status;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.connection_token")
    public static final SqlColumn<String> connectionToken = clientConnectionRecord.connectionToken;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.exam_user_session_id")
    public static final SqlColumn<String> examUserSessionId = clientConnectionRecord.examUserSessionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.client_address")
    public static final SqlColumn<String> clientAddress = clientConnectionRecord.clientAddress;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.virtual_client_address")
    public static final SqlColumn<String> virtualClientAddress = clientConnectionRecord.virtualClientAddress;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.vdi")
    public static final SqlColumn<Integer> vdi = clientConnectionRecord.vdi;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.vdi_pair_token")
    public static final SqlColumn<String> vdiPairToken = clientConnectionRecord.vdiPairToken;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.creation_time")
    public static final SqlColumn<Long> creationTime = clientConnectionRecord.creationTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.update_time")
    public static final SqlColumn<Long> updateTime = clientConnectionRecord.updateTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.screen_proctoring_group_id")
    public static final SqlColumn<Long> screenProctoringGroupId = clientConnectionRecord.screenProctoringGroupId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.screen_proctoring_group_update")
    public static final SqlColumn<Byte> screenProctoringGroupUpdate = clientConnectionRecord.screenProctoringGroupUpdate;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.remote_proctoring_room_id")
    public static final SqlColumn<Long> remoteProctoringRoomId = clientConnectionRecord.remoteProctoringRoomId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.remote_proctoring_room_update")
    public static final SqlColumn<Integer> remoteProctoringRoomUpdate = clientConnectionRecord.remoteProctoringRoomUpdate;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.client_machine_name")
    public static final SqlColumn<String> clientMachineName = clientConnectionRecord.clientMachineName;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.client_os_name")
    public static final SqlColumn<String> clientOsName = clientConnectionRecord.clientOsName;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.client_version")
    public static final SqlColumn<String> clientVersion = clientConnectionRecord.clientVersion;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.security_check_granted")
    public static final SqlColumn<Byte> securityCheckGranted = clientConnectionRecord.securityCheckGranted;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.ask")
    public static final SqlColumn<String> ask = clientConnectionRecord.ask;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source field: client_connection.client_version_granted")
    public static final SqlColumn<Byte> clientVersionGranted = clientConnectionRecord.clientVersionGranted;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source Table: client_connection")
    public static final class ClientConnectionRecord extends AliasableSqlTable<ClientConnectionRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> institutionId = column("institution_id", JDBCType.BIGINT).withJavaProperty("institutionId");

        public final SqlColumn<Long> examId = column("exam_id", JDBCType.BIGINT).withJavaProperty("examId");

        public final SqlColumn<String> status = column("status", JDBCType.VARCHAR).withJavaProperty("status");

        public final SqlColumn<String> connectionToken = column("connection_token", JDBCType.VARCHAR).withJavaProperty("connectionToken");

        public final SqlColumn<String> examUserSessionId = column("exam_user_session_id", JDBCType.VARCHAR).withJavaProperty("examUserSessionId");

        public final SqlColumn<String> clientAddress = column("client_address", JDBCType.VARCHAR).withJavaProperty("clientAddress");

        public final SqlColumn<String> virtualClientAddress = column("virtual_client_address", JDBCType.VARCHAR).withJavaProperty("virtualClientAddress");

        public final SqlColumn<Integer> vdi = column("vdi", JDBCType.INTEGER).withJavaProperty("vdi");

        public final SqlColumn<String> vdiPairToken = column("vdi_pair_token", JDBCType.VARCHAR).withJavaProperty("vdiPairToken");

        public final SqlColumn<Long> creationTime = column("creation_time", JDBCType.BIGINT).withJavaProperty("creationTime");

        public final SqlColumn<Long> updateTime = column("update_time", JDBCType.BIGINT).withJavaProperty("updateTime");

        public final SqlColumn<Long> screenProctoringGroupId = column("screen_proctoring_group_id", JDBCType.BIGINT).withJavaProperty("screenProctoringGroupId");

        public final SqlColumn<Byte> screenProctoringGroupUpdate = column("screen_proctoring_group_update", JDBCType.TINYINT).withJavaProperty("screenProctoringGroupUpdate");

        public final SqlColumn<Long> remoteProctoringRoomId = column("remote_proctoring_room_id", JDBCType.BIGINT).withJavaProperty("remoteProctoringRoomId");

        public final SqlColumn<Integer> remoteProctoringRoomUpdate = column("remote_proctoring_room_update", JDBCType.INTEGER).withJavaProperty("remoteProctoringRoomUpdate");

        public final SqlColumn<String> clientMachineName = column("client_machine_name", JDBCType.VARCHAR).withJavaProperty("clientMachineName");

        public final SqlColumn<String> clientOsName = column("client_os_name", JDBCType.VARCHAR).withJavaProperty("clientOsName");

        public final SqlColumn<String> clientVersion = column("client_version", JDBCType.VARCHAR).withJavaProperty("clientVersion");

        public final SqlColumn<Byte> securityCheckGranted = column("security_check_granted", JDBCType.TINYINT).withJavaProperty("securityCheckGranted");

        public final SqlColumn<String> ask = column("ask", JDBCType.VARCHAR).withJavaProperty("ask");

        public final SqlColumn<Byte> clientVersionGranted = column("client_version_granted", JDBCType.TINYINT).withJavaProperty("clientVersionGranted");

        public ClientConnectionRecord() {
            super("client_connection", ClientConnectionRecord::new);
        }
    }
}