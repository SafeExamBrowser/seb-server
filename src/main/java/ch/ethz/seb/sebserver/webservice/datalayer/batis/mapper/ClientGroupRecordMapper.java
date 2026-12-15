package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientGroupRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ClientGroupRecord;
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
public interface ClientGroupRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    BasicColumn[] selectList = BasicColumn.columnList(id, examId, name, type, color, icon, data);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ClientGroupRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ClientGroupRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="exam_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="color", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="icon", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="data", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<ClientGroupRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ClientGroupRecordResult")
    Optional<ClientGroupRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, clientGroupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, clientGroupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    default int insert(ClientGroupRecord row) {
        return MyBatis3Utils.insert(this::insert, row, clientGroupRecord, c ->
            c.withMappedColumn(examId)
            .withMappedColumn(name)
            .withMappedColumn(type)
            .withMappedColumn(color)
            .withMappedColumn(icon)
            .withMappedColumn(data)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    default int insertSelective(ClientGroupRecord row) {
        return MyBatis3Utils.insert(this::insert, row, clientGroupRecord, c ->
            c.withMappedColumnWhenPresent(examId, row::getExamId)
            .withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(type, row::getType)
            .withMappedColumnWhenPresent(color, row::getColor)
            .withMappedColumnWhenPresent(icon, row::getIcon)
            .withMappedColumnWhenPresent(data, row::getData)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    default Optional<ClientGroupRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, clientGroupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    default List<ClientGroupRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, clientGroupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    default List<ClientGroupRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, clientGroupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    default Optional<ClientGroupRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, clientGroupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    static UpdateDSL updateAllColumns(ClientGroupRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(examId).equalTo(row::getExamId)
                .set(name).equalTo(row::getName)
                .set(type).equalTo(row::getType)
                .set(color).equalTo(row::getColor)
                .set(icon).equalTo(row::getIcon)
                .set(data).equalTo(row::getData);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    static UpdateDSL updateSelectiveColumns(ClientGroupRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(examId).equalToWhenPresent(row::getExamId)
                .set(name).equalToWhenPresent(row::getName)
                .set(type).equalToWhenPresent(row::getType)
                .set(color).equalToWhenPresent(row::getColor)
                .set(icon).equalToWhenPresent(row::getIcon)
                .set(data).equalToWhenPresent(row::getData);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    default int updateByPrimaryKey(ClientGroupRecord row) {
        return update(c ->
            c.set(examId).equalTo(row::getExamId)
            .set(name).equalTo(row::getName)
            .set(type).equalTo(row::getType)
            .set(color).equalTo(row::getColor)
            .set(icon).equalTo(row::getIcon)
            .set(data).equalTo(row::getData)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8457827+01:00", comments="Source Table: client_group")
    default int updateByPrimaryKeySelective(ClientGroupRecord row) {
        return update(c ->
            c.set(examId).equalToWhenPresent(row::getExamId)
            .set(name).equalToWhenPresent(row::getName)
            .set(type).equalToWhenPresent(row::getType)
            .set(color).equalToWhenPresent(row::getColor)
            .set(icon).equalToWhenPresent(row::getIcon)
            .set(data).equalToWhenPresent(row::getData)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(clientGroupRecord);
    }
}