package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ScheduledDeleteInfoRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ScheduledDeleteInfoRecord;
import jakarta.annotation.Generated;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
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
public interface ScheduledDeleteInfoRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    BasicColumn[] selectList = BasicColumn.columnList(id, scheduledDeleteId, state, examUuid, deletionInfo, errorInfo);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @Options(useGeneratedKeys=true, keyProperty="row.id", keyColumn="id")
    int insert(InsertStatementProvider<ScheduledDeleteInfoRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultipleWithGeneratedKeys")
    @Options(useGeneratedKeys=true, keyProperty="records.id", keyColumn="id")
    int insertMultiple(@Param("insertStatement") String insertStatement, @Param("records") List<ScheduledDeleteInfoRecord> records);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ScheduledDeleteInfoRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="scheduled_delete_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="state", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="exam_uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="deletion_info", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="error_info", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<ScheduledDeleteInfoRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ScheduledDeleteInfoRecordResult")
    Optional<ScheduledDeleteInfoRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, scheduledDeleteInfoRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, scheduledDeleteInfoRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    default int insert(ScheduledDeleteInfoRecord row) {
        return MyBatis3Utils.insert(this::insert, row, scheduledDeleteInfoRecord, c ->
            c.withMappedColumn(scheduledDeleteId)
            .withMappedColumn(state)
            .withMappedColumn(examUuid)
            .withMappedColumn(deletionInfo)
            .withMappedColumn(errorInfo)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    default int insertMultiple(Collection<ScheduledDeleteInfoRecord> records) {
        return MyBatis3Utils.insertMultipleWithGeneratedKeys(this::insertMultiple, records, scheduledDeleteInfoRecord, c ->
            c.withMappedColumn(scheduledDeleteId)
            .withMappedColumn(state)
            .withMappedColumn(examUuid)
            .withMappedColumn(deletionInfo)
            .withMappedColumn(errorInfo)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    default int insertSelective(ScheduledDeleteInfoRecord row) {
        return MyBatis3Utils.insert(this::insert, row, scheduledDeleteInfoRecord, c ->
            c.withMappedColumnWhenPresent(scheduledDeleteId, row::getScheduledDeleteId)
            .withMappedColumnWhenPresent(state, row::getState)
            .withMappedColumnWhenPresent(examUuid, row::getExamUuid)
            .withMappedColumnWhenPresent(deletionInfo, row::getDeletionInfo)
            .withMappedColumnWhenPresent(errorInfo, row::getErrorInfo)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    default Optional<ScheduledDeleteInfoRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, scheduledDeleteInfoRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    default List<ScheduledDeleteInfoRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, scheduledDeleteInfoRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    default List<ScheduledDeleteInfoRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, scheduledDeleteInfoRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    default Optional<ScheduledDeleteInfoRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, scheduledDeleteInfoRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    static UpdateDSL updateAllColumns(ScheduledDeleteInfoRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(scheduledDeleteId).equalTo(row::getScheduledDeleteId)
                .set(state).equalTo(row::getState)
                .set(examUuid).equalTo(row::getExamUuid)
                .set(deletionInfo).equalTo(row::getDeletionInfo)
                .set(errorInfo).equalTo(row::getErrorInfo);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    static UpdateDSL updateSelectiveColumns(ScheduledDeleteInfoRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(scheduledDeleteId).equalToWhenPresent(row::getScheduledDeleteId)
                .set(state).equalToWhenPresent(row::getState)
                .set(examUuid).equalToWhenPresent(row::getExamUuid)
                .set(deletionInfo).equalToWhenPresent(row::getDeletionInfo)
                .set(errorInfo).equalToWhenPresent(row::getErrorInfo);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    default int updateByPrimaryKey(ScheduledDeleteInfoRecord row) {
        return update(c ->
            c.set(scheduledDeleteId).equalTo(row::getScheduledDeleteId)
            .set(state).equalTo(row::getState)
            .set(examUuid).equalTo(row::getExamUuid)
            .set(deletionInfo).equalTo(row::getDeletionInfo)
            .set(errorInfo).equalTo(row::getErrorInfo)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8527846+01:00", comments="Source Table: scheduled_delete_info")
    default int updateByPrimaryKeySelective(ScheduledDeleteInfoRecord row) {
        return update(c ->
            c.set(scheduledDeleteId).equalToWhenPresent(row::getScheduledDeleteId)
            .set(state).equalToWhenPresent(row::getState)
            .set(examUuid).equalToWhenPresent(row::getExamUuid)
            .set(deletionInfo).equalToWhenPresent(row::getDeletionInfo)
            .set(errorInfo).equalToWhenPresent(row::getErrorInfo)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(scheduledDeleteInfoRecord);
    }
}