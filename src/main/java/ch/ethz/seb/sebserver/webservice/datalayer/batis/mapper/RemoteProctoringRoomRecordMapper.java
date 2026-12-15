package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.RemoteProctoringRoomRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.RemoteProctoringRoomRecord;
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
public interface RemoteProctoringRoomRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8152155+01:00", comments="Source Table: remote_proctoring_room")
    BasicColumn[] selectList = BasicColumn.columnList(id, examId, name, size, subject, townhallRoom, breakOutConnections, joinKey, roomData);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8152155+01:00", comments="Source Table: remote_proctoring_room")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<RemoteProctoringRoomRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8152155+01:00", comments="Source Table: remote_proctoring_room")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="RemoteProctoringRoomRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="exam_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="size", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="subject", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="townhall_room", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="break_out_connections", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="join_key", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="room_data", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<RemoteProctoringRoomRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8152155+01:00", comments="Source Table: remote_proctoring_room")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("RemoteProctoringRoomRecordResult")
    Optional<RemoteProctoringRoomRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8152155+01:00", comments="Source Table: remote_proctoring_room")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, remoteProctoringRoomRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8152155+01:00", comments="Source Table: remote_proctoring_room")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, remoteProctoringRoomRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8152155+01:00", comments="Source Table: remote_proctoring_room")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8152155+01:00", comments="Source Table: remote_proctoring_room")
    default int insert(RemoteProctoringRoomRecord row) {
        return MyBatis3Utils.insert(this::insert, row, remoteProctoringRoomRecord, c ->
            c.withMappedColumn(examId)
            .withMappedColumn(name)
            .withMappedColumn(size)
            .withMappedColumn(subject)
            .withMappedColumn(townhallRoom)
            .withMappedColumn(breakOutConnections)
            .withMappedColumn(joinKey)
            .withMappedColumn(roomData)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8152155+01:00", comments="Source Table: remote_proctoring_room")
    default int insertSelective(RemoteProctoringRoomRecord row) {
        return MyBatis3Utils.insert(this::insert, row, remoteProctoringRoomRecord, c ->
            c.withMappedColumnWhenPresent(examId, row::getExamId)
            .withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(size, row::getSize)
            .withMappedColumnWhenPresent(subject, row::getSubject)
            .withMappedColumnWhenPresent(townhallRoom, row::getTownhallRoom)
            .withMappedColumnWhenPresent(breakOutConnections, row::getBreakOutConnections)
            .withMappedColumnWhenPresent(joinKey, row::getJoinKey)
            .withMappedColumnWhenPresent(roomData, row::getRoomData)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8152155+01:00", comments="Source Table: remote_proctoring_room")
    default Optional<RemoteProctoringRoomRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, remoteProctoringRoomRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8162149+01:00", comments="Source Table: remote_proctoring_room")
    default List<RemoteProctoringRoomRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, remoteProctoringRoomRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8162149+01:00", comments="Source Table: remote_proctoring_room")
    default List<RemoteProctoringRoomRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, remoteProctoringRoomRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8162149+01:00", comments="Source Table: remote_proctoring_room")
    default Optional<RemoteProctoringRoomRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8162149+01:00", comments="Source Table: remote_proctoring_room")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, remoteProctoringRoomRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8162149+01:00", comments="Source Table: remote_proctoring_room")
    static UpdateDSL updateAllColumns(RemoteProctoringRoomRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(examId).equalTo(row::getExamId)
                .set(name).equalTo(row::getName)
                .set(size).equalTo(row::getSize)
                .set(subject).equalTo(row::getSubject)
                .set(townhallRoom).equalTo(row::getTownhallRoom)
                .set(breakOutConnections).equalTo(row::getBreakOutConnections)
                .set(joinKey).equalTo(row::getJoinKey)
                .set(roomData).equalTo(row::getRoomData);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8162149+01:00", comments="Source Table: remote_proctoring_room")
    static UpdateDSL updateSelectiveColumns(RemoteProctoringRoomRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(examId).equalToWhenPresent(row::getExamId)
                .set(name).equalToWhenPresent(row::getName)
                .set(size).equalToWhenPresent(row::getSize)
                .set(subject).equalToWhenPresent(row::getSubject)
                .set(townhallRoom).equalToWhenPresent(row::getTownhallRoom)
                .set(breakOutConnections).equalToWhenPresent(row::getBreakOutConnections)
                .set(joinKey).equalToWhenPresent(row::getJoinKey)
                .set(roomData).equalToWhenPresent(row::getRoomData);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8162149+01:00", comments="Source Table: remote_proctoring_room")
    default int updateByPrimaryKey(RemoteProctoringRoomRecord row) {
        return update(c ->
            c.set(examId).equalTo(row::getExamId)
            .set(name).equalTo(row::getName)
            .set(size).equalTo(row::getSize)
            .set(subject).equalTo(row::getSubject)
            .set(townhallRoom).equalTo(row::getTownhallRoom)
            .set(breakOutConnections).equalTo(row::getBreakOutConnections)
            .set(joinKey).equalTo(row::getJoinKey)
            .set(roomData).equalTo(row::getRoomData)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8162149+01:00", comments="Source Table: remote_proctoring_room")
    default int updateByPrimaryKeySelective(RemoteProctoringRoomRecord row) {
        return update(c ->
            c.set(examId).equalToWhenPresent(row::getExamId)
            .set(name).equalToWhenPresent(row::getName)
            .set(size).equalToWhenPresent(row::getSize)
            .set(subject).equalToWhenPresent(row::getSubject)
            .set(townhallRoom).equalToWhenPresent(row::getTownhallRoom)
            .set(breakOutConnections).equalToWhenPresent(row::getBreakOutConnections)
            .set(joinKey).equalToWhenPresent(row::getJoinKey)
            .set(roomData).equalToWhenPresent(row::getRoomData)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(remoteProctoringRoomRecord);
    }
}