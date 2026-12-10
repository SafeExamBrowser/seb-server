package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ScreenProctoringGroopRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ScreenProctoringGroopRecord;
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
public interface ScreenProctoringGroopRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    BasicColumn[] selectList = BasicColumn.columnList(id, examId, uuid, name, size, data, isFallback, sebGroupId);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ScreenProctoringGroopRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ScreenProctoringGroopRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="exam_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="size", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="data", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="is_fallback", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="seb_group_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<ScreenProctoringGroopRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ScreenProctoringGroopRecordResult")
    Optional<ScreenProctoringGroopRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, screenProctoringGroopRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, screenProctoringGroopRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    default int insert(ScreenProctoringGroopRecord row) {
        return MyBatis3Utils.insert(this::insert, row, screenProctoringGroopRecord, c ->
            c.withMappedColumn(examId)
            .withMappedColumn(uuid)
            .withMappedColumn(name)
            .withMappedColumn(size)
            .withMappedColumn(data)
            .withMappedColumn(isFallback)
            .withMappedColumn(sebGroupId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    default int insertSelective(ScreenProctoringGroopRecord row) {
        return MyBatis3Utils.insert(this::insert, row, screenProctoringGroopRecord, c ->
            c.withMappedColumnWhenPresent(examId, row::getExamId)
            .withMappedColumnWhenPresent(uuid, row::getUuid)
            .withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(size, row::getSize)
            .withMappedColumnWhenPresent(data, row::getData)
            .withMappedColumnWhenPresent(isFallback, row::getIsFallback)
            .withMappedColumnWhenPresent(sebGroupId, row::getSebGroupId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    default Optional<ScreenProctoringGroopRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, screenProctoringGroopRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    default List<ScreenProctoringGroopRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, screenProctoringGroopRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    default List<ScreenProctoringGroopRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, screenProctoringGroopRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8176186+01:00", comments="Source Table: screen_proctoring_group")
    default Optional<ScreenProctoringGroopRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8186275+01:00", comments="Source Table: screen_proctoring_group")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, screenProctoringGroopRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8186275+01:00", comments="Source Table: screen_proctoring_group")
    static UpdateDSL updateAllColumns(ScreenProctoringGroopRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(examId).equalTo(row::getExamId)
                .set(uuid).equalTo(row::getUuid)
                .set(name).equalTo(row::getName)
                .set(size).equalTo(row::getSize)
                .set(data).equalTo(row::getData)
                .set(isFallback).equalTo(row::getIsFallback)
                .set(sebGroupId).equalTo(row::getSebGroupId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8186275+01:00", comments="Source Table: screen_proctoring_group")
    static UpdateDSL updateSelectiveColumns(ScreenProctoringGroopRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(examId).equalToWhenPresent(row::getExamId)
                .set(uuid).equalToWhenPresent(row::getUuid)
                .set(name).equalToWhenPresent(row::getName)
                .set(size).equalToWhenPresent(row::getSize)
                .set(data).equalToWhenPresent(row::getData)
                .set(isFallback).equalToWhenPresent(row::getIsFallback)
                .set(sebGroupId).equalToWhenPresent(row::getSebGroupId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8186275+01:00", comments="Source Table: screen_proctoring_group")
    default int updateByPrimaryKey(ScreenProctoringGroopRecord row) {
        return update(c ->
            c.set(examId).equalTo(row::getExamId)
            .set(uuid).equalTo(row::getUuid)
            .set(name).equalTo(row::getName)
            .set(size).equalTo(row::getSize)
            .set(data).equalTo(row::getData)
            .set(isFallback).equalTo(row::getIsFallback)
            .set(sebGroupId).equalTo(row::getSebGroupId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8186275+01:00", comments="Source Table: screen_proctoring_group")
    default int updateByPrimaryKeySelective(ScreenProctoringGroopRecord row) {
        return update(c ->
            c.set(examId).equalToWhenPresent(row::getExamId)
            .set(uuid).equalToWhenPresent(row::getUuid)
            .set(name).equalToWhenPresent(row::getName)
            .set(size).equalToWhenPresent(row::getSize)
            .set(data).equalToWhenPresent(row::getData)
            .set(isFallback).equalToWhenPresent(row::getIsFallback)
            .set(sebGroupId).equalToWhenPresent(row::getSebGroupId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(screenProctoringGroopRecord);
    }
}