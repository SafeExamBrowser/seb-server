package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientInstructionRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ClientInstructionRecord;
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
public interface ClientInstructionRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8227445+01:00", comments="Source Table: client_instruction")
    BasicColumn[] selectList = BasicColumn.columnList(id, examId, connectionToken, type, attributes, needsConfirmation, timestamp);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8216266+01:00", comments="Source Table: client_instruction")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ClientInstructionRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8216266+01:00", comments="Source Table: client_instruction")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ClientInstructionRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="exam_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="connection_token", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="attributes", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="needs_confirmation", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="timestamp", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<ClientInstructionRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8216266+01:00", comments="Source Table: client_instruction")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ClientInstructionRecordResult")
    Optional<ClientInstructionRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8216266+01:00", comments="Source Table: client_instruction")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, clientInstructionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8227445+01:00", comments="Source Table: client_instruction")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, clientInstructionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8227445+01:00", comments="Source Table: client_instruction")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8227445+01:00", comments="Source Table: client_instruction")
    default int insert(ClientInstructionRecord row) {
        return MyBatis3Utils.insert(this::insert, row, clientInstructionRecord, c ->
            c.withMappedColumn(examId)
            .withMappedColumn(connectionToken)
            .withMappedColumn(type)
            .withMappedColumn(attributes)
            .withMappedColumn(needsConfirmation)
            .withMappedColumn(timestamp)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8227445+01:00", comments="Source Table: client_instruction")
    default int insertSelective(ClientInstructionRecord row) {
        return MyBatis3Utils.insert(this::insert, row, clientInstructionRecord, c ->
            c.withMappedColumnWhenPresent(examId, row::getExamId)
            .withMappedColumnWhenPresent(connectionToken, row::getConnectionToken)
            .withMappedColumnWhenPresent(type, row::getType)
            .withMappedColumnWhenPresent(attributes, row::getAttributes)
            .withMappedColumnWhenPresent(needsConfirmation, row::getNeedsConfirmation)
            .withMappedColumnWhenPresent(timestamp, row::getTimestamp)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8227445+01:00", comments="Source Table: client_instruction")
    default Optional<ClientInstructionRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, clientInstructionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8227445+01:00", comments="Source Table: client_instruction")
    default List<ClientInstructionRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, clientInstructionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8227445+01:00", comments="Source Table: client_instruction")
    default List<ClientInstructionRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, clientInstructionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8227445+01:00", comments="Source Table: client_instruction")
    default Optional<ClientInstructionRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8227445+01:00", comments="Source Table: client_instruction")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, clientInstructionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8227445+01:00", comments="Source Table: client_instruction")
    static UpdateDSL updateAllColumns(ClientInstructionRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(examId).equalTo(row::getExamId)
                .set(connectionToken).equalTo(row::getConnectionToken)
                .set(type).equalTo(row::getType)
                .set(attributes).equalTo(row::getAttributes)
                .set(needsConfirmation).equalTo(row::getNeedsConfirmation)
                .set(timestamp).equalTo(row::getTimestamp);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8237522+01:00", comments="Source Table: client_instruction")
    static UpdateDSL updateSelectiveColumns(ClientInstructionRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(examId).equalToWhenPresent(row::getExamId)
                .set(connectionToken).equalToWhenPresent(row::getConnectionToken)
                .set(type).equalToWhenPresent(row::getType)
                .set(attributes).equalToWhenPresent(row::getAttributes)
                .set(needsConfirmation).equalToWhenPresent(row::getNeedsConfirmation)
                .set(timestamp).equalToWhenPresent(row::getTimestamp);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8237522+01:00", comments="Source Table: client_instruction")
    default int updateByPrimaryKey(ClientInstructionRecord row) {
        return update(c ->
            c.set(examId).equalTo(row::getExamId)
            .set(connectionToken).equalTo(row::getConnectionToken)
            .set(type).equalTo(row::getType)
            .set(attributes).equalTo(row::getAttributes)
            .set(needsConfirmation).equalTo(row::getNeedsConfirmation)
            .set(timestamp).equalTo(row::getTimestamp)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8237522+01:00", comments="Source Table: client_instruction")
    default int updateByPrimaryKeySelective(ClientInstructionRecord row) {
        return update(c ->
            c.set(examId).equalToWhenPresent(row::getExamId)
            .set(connectionToken).equalToWhenPresent(row::getConnectionToken)
            .set(type).equalToWhenPresent(row::getType)
            .set(attributes).equalToWhenPresent(row::getAttributes)
            .set(needsConfirmation).equalToWhenPresent(row::getNeedsConfirmation)
            .set(timestamp).equalToWhenPresent(row::getTimestamp)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(clientInstructionRecord);
    }
}