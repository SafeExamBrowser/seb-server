package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientConnectionRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ClientConnectionRecord;
import jakarta.annotation.Generated;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectKey;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.type.JdbcType;
import org.mybatis.dynamic.sql.BasicColumn;
import org.mybatis.dynamic.sql.dsl.CountDSLCompleter;
import org.mybatis.dynamic.sql.dsl.DeleteDSLCompleter;
import org.mybatis.dynamic.sql.dsl.SelectDSLCompleter;
import org.mybatis.dynamic.sql.dsl.UpdateDSL;
import org.mybatis.dynamic.sql.dsl.UpdateDSLCompleter;
import org.mybatis.dynamic.sql.insert.render.InsertStatementProvider;
import org.mybatis.dynamic.sql.select.SelectDSL;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;
import org.mybatis.dynamic.sql.util.SqlProviderAdapter;
import org.mybatis.dynamic.sql.util.mybatis3.CommonCountMapper;
import org.mybatis.dynamic.sql.util.mybatis3.CommonDeleteMapper;
import org.mybatis.dynamic.sql.util.mybatis3.CommonUpdateMapper;
import org.mybatis.dynamic.sql.util.mybatis3.MyBatis3Utils;

@Mapper
public interface ClientConnectionRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8132157+01:00", comments="Source Table: client_connection")
    BasicColumn[] selectList = BasicColumn.columnList(id, institutionId, examId, status, connectionToken, examUserSessionId, clientAddress, virtualClientAddress, vdi, vdiPairToken, creationTime, updateTime, screenProctoringGroupId, screenProctoringGroupUpdate, remoteProctoringRoomId, remoteProctoringRoomUpdate, clientMachineName, clientOsName, clientVersion, securityCheckGranted, ask, clientVersionGranted);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source Table: client_connection")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ClientConnectionRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source Table: client_connection")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ClientConnectionRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="exam_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="status", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="connection_token", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="exam_user_session_id", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="client_address", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="virtual_client_address", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="vdi", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="vdi_pair_token", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="creation_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="update_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="screen_proctoring_group_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="screen_proctoring_group_update", javaType=Byte.class, jdbcType=JdbcType.TINYINT)
    @Arg(column="remote_proctoring_room_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="remote_proctoring_room_update", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="client_machine_name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="client_os_name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="client_version", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="security_check_granted", javaType=Byte.class, jdbcType=JdbcType.TINYINT)
    @Arg(column="ask", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="client_version_granted", javaType=Byte.class, jdbcType=JdbcType.TINYINT)
    List<ClientConnectionRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source Table: client_connection")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ClientConnectionRecordResult")
    Optional<ClientConnectionRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source Table: client_connection")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, clientConnectionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source Table: client_connection")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, clientConnectionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.812213+01:00", comments="Source Table: client_connection")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8132157+01:00", comments="Source Table: client_connection")
    default int insert(ClientConnectionRecord row) {
        return MyBatis3Utils.insert(this::insert, row, clientConnectionRecord, c ->
            c.withMappedColumn(institutionId)
            .withMappedColumn(examId)
            .withMappedColumn(status)
            .withMappedColumn(connectionToken)
            .withMappedColumn(examUserSessionId)
            .withMappedColumn(clientAddress)
            .withMappedColumn(virtualClientAddress)
            .withMappedColumn(vdi)
            .withMappedColumn(vdiPairToken)
            .withMappedColumn(creationTime)
            .withMappedColumn(updateTime)
            .withMappedColumn(screenProctoringGroupId)
            .withMappedColumn(screenProctoringGroupUpdate)
            .withMappedColumn(remoteProctoringRoomId)
            .withMappedColumn(remoteProctoringRoomUpdate)
            .withMappedColumn(clientMachineName)
            .withMappedColumn(clientOsName)
            .withMappedColumn(clientVersion)
            .withMappedColumn(securityCheckGranted)
            .withMappedColumn(ask)
            .withMappedColumn(clientVersionGranted)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8132157+01:00", comments="Source Table: client_connection")
    default int insertSelective(ClientConnectionRecord row) {
        return MyBatis3Utils.insert(this::insert, row, clientConnectionRecord, c ->
            c.withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
            .withMappedColumnWhenPresent(examId, row::getExamId)
            .withMappedColumnWhenPresent(status, row::getStatus)
            .withMappedColumnWhenPresent(connectionToken, row::getConnectionToken)
            .withMappedColumnWhenPresent(examUserSessionId, row::getExamUserSessionId)
            .withMappedColumnWhenPresent(clientAddress, row::getClientAddress)
            .withMappedColumnWhenPresent(virtualClientAddress, row::getVirtualClientAddress)
            .withMappedColumnWhenPresent(vdi, row::getVdi)
            .withMappedColumnWhenPresent(vdiPairToken, row::getVdiPairToken)
            .withMappedColumnWhenPresent(creationTime, row::getCreationTime)
            .withMappedColumnWhenPresent(updateTime, row::getUpdateTime)
            .withMappedColumnWhenPresent(screenProctoringGroupId, row::getScreenProctoringGroupId)
            .withMappedColumnWhenPresent(screenProctoringGroupUpdate, row::getScreenProctoringGroupUpdate)
            .withMappedColumnWhenPresent(remoteProctoringRoomId, row::getRemoteProctoringRoomId)
            .withMappedColumnWhenPresent(remoteProctoringRoomUpdate, row::getRemoteProctoringRoomUpdate)
            .withMappedColumnWhenPresent(clientMachineName, row::getClientMachineName)
            .withMappedColumnWhenPresent(clientOsName, row::getClientOsName)
            .withMappedColumnWhenPresent(clientVersion, row::getClientVersion)
            .withMappedColumnWhenPresent(securityCheckGranted, row::getSecurityCheckGranted)
            .withMappedColumnWhenPresent(ask, row::getAsk)
            .withMappedColumnWhenPresent(clientVersionGranted, row::getClientVersionGranted)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8132157+01:00", comments="Source Table: client_connection")
    default Optional<ClientConnectionRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, clientConnectionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8132157+01:00", comments="Source Table: client_connection")
    default List<ClientConnectionRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, clientConnectionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8132157+01:00", comments="Source Table: client_connection")
    default List<ClientConnectionRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, clientConnectionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8132157+01:00", comments="Source Table: client_connection")
    default Optional<ClientConnectionRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8132157+01:00", comments="Source Table: client_connection")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, clientConnectionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8132157+01:00", comments="Source Table: client_connection")
    static UpdateDSL updateAllColumns(ClientConnectionRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(institutionId).equalTo(row::getInstitutionId)
                .set(examId).equalTo(row::getExamId)
                .set(status).equalTo(row::getStatus)
                .set(connectionToken).equalTo(row::getConnectionToken)
                .set(examUserSessionId).equalTo(row::getExamUserSessionId)
                .set(clientAddress).equalTo(row::getClientAddress)
                .set(virtualClientAddress).equalTo(row::getVirtualClientAddress)
                .set(vdi).equalTo(row::getVdi)
                .set(vdiPairToken).equalTo(row::getVdiPairToken)
                .set(creationTime).equalTo(row::getCreationTime)
                .set(updateTime).equalTo(row::getUpdateTime)
                .set(screenProctoringGroupId).equalTo(row::getScreenProctoringGroupId)
                .set(screenProctoringGroupUpdate).equalTo(row::getScreenProctoringGroupUpdate)
                .set(remoteProctoringRoomId).equalTo(row::getRemoteProctoringRoomId)
                .set(remoteProctoringRoomUpdate).equalTo(row::getRemoteProctoringRoomUpdate)
                .set(clientMachineName).equalTo(row::getClientMachineName)
                .set(clientOsName).equalTo(row::getClientOsName)
                .set(clientVersion).equalTo(row::getClientVersion)
                .set(securityCheckGranted).equalTo(row::getSecurityCheckGranted)
                .set(ask).equalTo(row::getAsk)
                .set(clientVersionGranted).equalTo(row::getClientVersionGranted);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8132157+01:00", comments="Source Table: client_connection")
    static UpdateDSL updateSelectiveColumns(ClientConnectionRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId)
                .set(examId).equalToWhenPresent(row::getExamId)
                .set(status).equalToWhenPresent(row::getStatus)
                .set(connectionToken).equalToWhenPresent(row::getConnectionToken)
                .set(examUserSessionId).equalToWhenPresent(row::getExamUserSessionId)
                .set(clientAddress).equalToWhenPresent(row::getClientAddress)
                .set(virtualClientAddress).equalToWhenPresent(row::getVirtualClientAddress)
                .set(vdi).equalToWhenPresent(row::getVdi)
                .set(vdiPairToken).equalToWhenPresent(row::getVdiPairToken)
                .set(creationTime).equalToWhenPresent(row::getCreationTime)
                .set(updateTime).equalToWhenPresent(row::getUpdateTime)
                .set(screenProctoringGroupId).equalToWhenPresent(row::getScreenProctoringGroupId)
                .set(screenProctoringGroupUpdate).equalToWhenPresent(row::getScreenProctoringGroupUpdate)
                .set(remoteProctoringRoomId).equalToWhenPresent(row::getRemoteProctoringRoomId)
                .set(remoteProctoringRoomUpdate).equalToWhenPresent(row::getRemoteProctoringRoomUpdate)
                .set(clientMachineName).equalToWhenPresent(row::getClientMachineName)
                .set(clientOsName).equalToWhenPresent(row::getClientOsName)
                .set(clientVersion).equalToWhenPresent(row::getClientVersion)
                .set(securityCheckGranted).equalToWhenPresent(row::getSecurityCheckGranted)
                .set(ask).equalToWhenPresent(row::getAsk)
                .set(clientVersionGranted).equalToWhenPresent(row::getClientVersionGranted);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8132157+01:00", comments="Source Table: client_connection")
    default int updateByPrimaryKey(ClientConnectionRecord row) {
        return update(c ->
            c.set(institutionId).equalTo(row::getInstitutionId)
            .set(examId).equalTo(row::getExamId)
            .set(status).equalTo(row::getStatus)
            .set(connectionToken).equalTo(row::getConnectionToken)
            .set(examUserSessionId).equalTo(row::getExamUserSessionId)
            .set(clientAddress).equalTo(row::getClientAddress)
            .set(virtualClientAddress).equalTo(row::getVirtualClientAddress)
            .set(vdi).equalTo(row::getVdi)
            .set(vdiPairToken).equalTo(row::getVdiPairToken)
            .set(creationTime).equalTo(row::getCreationTime)
            .set(updateTime).equalTo(row::getUpdateTime)
            .set(screenProctoringGroupId).equalTo(row::getScreenProctoringGroupId)
            .set(screenProctoringGroupUpdate).equalTo(row::getScreenProctoringGroupUpdate)
            .set(remoteProctoringRoomId).equalTo(row::getRemoteProctoringRoomId)
            .set(remoteProctoringRoomUpdate).equalTo(row::getRemoteProctoringRoomUpdate)
            .set(clientMachineName).equalTo(row::getClientMachineName)
            .set(clientOsName).equalTo(row::getClientOsName)
            .set(clientVersion).equalTo(row::getClientVersion)
            .set(securityCheckGranted).equalTo(row::getSecurityCheckGranted)
            .set(ask).equalTo(row::getAsk)
            .set(clientVersionGranted).equalTo(row::getClientVersionGranted)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8132157+01:00", comments="Source Table: client_connection")
    default int updateByPrimaryKeySelective(ClientConnectionRecord row) {
        return update(c ->
            c.set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .set(examId).equalToWhenPresent(row::getExamId)
            .set(status).equalToWhenPresent(row::getStatus)
            .set(connectionToken).equalToWhenPresent(row::getConnectionToken)
            .set(examUserSessionId).equalToWhenPresent(row::getExamUserSessionId)
            .set(clientAddress).equalToWhenPresent(row::getClientAddress)
            .set(virtualClientAddress).equalToWhenPresent(row::getVirtualClientAddress)
            .set(vdi).equalToWhenPresent(row::getVdi)
            .set(vdiPairToken).equalToWhenPresent(row::getVdiPairToken)
            .set(creationTime).equalToWhenPresent(row::getCreationTime)
            .set(updateTime).equalToWhenPresent(row::getUpdateTime)
            .set(screenProctoringGroupId).equalToWhenPresent(row::getScreenProctoringGroupId)
            .set(screenProctoringGroupUpdate).equalToWhenPresent(row::getScreenProctoringGroupUpdate)
            .set(remoteProctoringRoomId).equalToWhenPresent(row::getRemoteProctoringRoomId)
            .set(remoteProctoringRoomUpdate).equalToWhenPresent(row::getRemoteProctoringRoomUpdate)
            .set(clientMachineName).equalToWhenPresent(row::getClientMachineName)
            .set(clientOsName).equalToWhenPresent(row::getClientOsName)
            .set(clientVersion).equalToWhenPresent(row::getClientVersion)
            .set(securityCheckGranted).equalToWhenPresent(row::getSecurityCheckGranted)
            .set(ask).equalToWhenPresent(row::getAsk)
            .set(clientVersionGranted).equalToWhenPresent(row::getClientVersionGranted)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(clientConnectionRecord);
    }
}