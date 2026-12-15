package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ScheduledDeleteRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ScheduledDeleteRecord;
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
public interface ScheduledDeleteRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    BasicColumn[] selectList = BasicColumn.columnList(id, spsId, state, deleteDueTime, scheduleTime, startTime, endTime, owner, institutionId);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8497831+01:00", comments="Source Table: scheduled_delete")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @Options(useGeneratedKeys=true, keyProperty="row.id", keyColumn="id")
    int insert(InsertStatementProvider<ScheduledDeleteRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8507857+01:00", comments="Source Table: scheduled_delete")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultipleWithGeneratedKeys")
    @Options(useGeneratedKeys=true, keyProperty="records.id", keyColumn="id")
    int insertMultiple(@Param("insertStatement") String insertStatement, @Param("records") List<ScheduledDeleteRecord> records);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8507857+01:00", comments="Source Table: scheduled_delete")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ScheduledDeleteRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="sps_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="state", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="delete_due_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="schedule_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="start_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="end_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="owner", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<ScheduledDeleteRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ScheduledDeleteRecordResult")
    Optional<ScheduledDeleteRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, scheduledDeleteRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, scheduledDeleteRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    default int insert(ScheduledDeleteRecord row) {
        return MyBatis3Utils.insert(this::insert, row, scheduledDeleteRecord, c ->
            c.withMappedColumn(spsId)
            .withMappedColumn(state)
            .withMappedColumn(deleteDueTime)
            .withMappedColumn(scheduleTime)
            .withMappedColumn(startTime)
            .withMappedColumn(endTime)
            .withMappedColumn(owner)
            .withMappedColumn(institutionId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    default int insertMultiple(Collection<ScheduledDeleteRecord> records) {
        return MyBatis3Utils.insertMultipleWithGeneratedKeys(this::insertMultiple, records, scheduledDeleteRecord, c ->
            c.withMappedColumn(spsId)
            .withMappedColumn(state)
            .withMappedColumn(deleteDueTime)
            .withMappedColumn(scheduleTime)
            .withMappedColumn(startTime)
            .withMappedColumn(endTime)
            .withMappedColumn(owner)
            .withMappedColumn(institutionId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    default int insertSelective(ScheduledDeleteRecord row) {
        return MyBatis3Utils.insert(this::insert, row, scheduledDeleteRecord, c ->
            c.withMappedColumnWhenPresent(spsId, row::getSpsId)
            .withMappedColumnWhenPresent(state, row::getState)
            .withMappedColumnWhenPresent(deleteDueTime, row::getDeleteDueTime)
            .withMappedColumnWhenPresent(scheduleTime, row::getScheduleTime)
            .withMappedColumnWhenPresent(startTime, row::getStartTime)
            .withMappedColumnWhenPresent(endTime, row::getEndTime)
            .withMappedColumnWhenPresent(owner, row::getOwner)
            .withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    default Optional<ScheduledDeleteRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, scheduledDeleteRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    default List<ScheduledDeleteRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, scheduledDeleteRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    default List<ScheduledDeleteRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, scheduledDeleteRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    default Optional<ScheduledDeleteRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, scheduledDeleteRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    static UpdateDSL updateAllColumns(ScheduledDeleteRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(spsId).equalTo(row::getSpsId)
                .set(state).equalTo(row::getState)
                .set(deleteDueTime).equalTo(row::getDeleteDueTime)
                .set(scheduleTime).equalTo(row::getScheduleTime)
                .set(startTime).equalTo(row::getStartTime)
                .set(endTime).equalTo(row::getEndTime)
                .set(owner).equalTo(row::getOwner)
                .set(institutionId).equalTo(row::getInstitutionId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    static UpdateDSL updateSelectiveColumns(ScheduledDeleteRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(spsId).equalToWhenPresent(row::getSpsId)
                .set(state).equalToWhenPresent(row::getState)
                .set(deleteDueTime).equalToWhenPresent(row::getDeleteDueTime)
                .set(scheduleTime).equalToWhenPresent(row::getScheduleTime)
                .set(startTime).equalToWhenPresent(row::getStartTime)
                .set(endTime).equalToWhenPresent(row::getEndTime)
                .set(owner).equalToWhenPresent(row::getOwner)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    default int updateByPrimaryKey(ScheduledDeleteRecord row) {
        return update(c ->
            c.set(spsId).equalTo(row::getSpsId)
            .set(state).equalTo(row::getState)
            .set(deleteDueTime).equalTo(row::getDeleteDueTime)
            .set(scheduleTime).equalTo(row::getScheduleTime)
            .set(startTime).equalTo(row::getStartTime)
            .set(endTime).equalTo(row::getEndTime)
            .set(owner).equalTo(row::getOwner)
            .set(institutionId).equalTo(row::getInstitutionId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8517853+01:00", comments="Source Table: scheduled_delete")
    default int updateByPrimaryKeySelective(ScheduledDeleteRecord row) {
        return update(c ->
            c.set(spsId).equalToWhenPresent(row::getSpsId)
            .set(state).equalToWhenPresent(row::getState)
            .set(deleteDueTime).equalToWhenPresent(row::getDeleteDueTime)
            .set(scheduleTime).equalToWhenPresent(row::getScheduleTime)
            .set(startTime).equalToWhenPresent(row::getStartTime)
            .set(endTime).equalToWhenPresent(row::getEndTime)
            .set(owner).equalToWhenPresent(row::getOwner)
            .set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(scheduledDeleteRecord);
    }
}