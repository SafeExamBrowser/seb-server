package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.BatchActionRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.BatchActionRecord;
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
public interface BatchActionRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    BasicColumn[] selectList = BasicColumn.columnList(id, institutionId, owner, actionType, attributes, sourceIds, successful, lastUpdate, processorId);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8417849+01:00", comments="Source Table: batch_action")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<BatchActionRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8417849+01:00", comments="Source Table: batch_action")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="BatchActionRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="owner", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="action_type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="attributes", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="source_ids", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="successful", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="last_update", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="processor_id", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<BatchActionRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("BatchActionRecordResult")
    Optional<BatchActionRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, batchActionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, batchActionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    default int insert(BatchActionRecord row) {
        return MyBatis3Utils.insert(this::insert, row, batchActionRecord, c ->
            c.withMappedColumn(institutionId)
            .withMappedColumn(owner)
            .withMappedColumn(actionType)
            .withMappedColumn(attributes)
            .withMappedColumn(sourceIds)
            .withMappedColumn(successful)
            .withMappedColumn(lastUpdate)
            .withMappedColumn(processorId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    default int insertSelective(BatchActionRecord row) {
        return MyBatis3Utils.insert(this::insert, row, batchActionRecord, c ->
            c.withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
            .withMappedColumnWhenPresent(owner, row::getOwner)
            .withMappedColumnWhenPresent(actionType, row::getActionType)
            .withMappedColumnWhenPresent(attributes, row::getAttributes)
            .withMappedColumnWhenPresent(sourceIds, row::getSourceIds)
            .withMappedColumnWhenPresent(successful, row::getSuccessful)
            .withMappedColumnWhenPresent(lastUpdate, row::getLastUpdate)
            .withMappedColumnWhenPresent(processorId, row::getProcessorId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    default Optional<BatchActionRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, batchActionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    default List<BatchActionRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, batchActionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    default List<BatchActionRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, batchActionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    default Optional<BatchActionRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, batchActionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    static UpdateDSL updateAllColumns(BatchActionRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(institutionId).equalTo(row::getInstitutionId)
                .set(owner).equalTo(row::getOwner)
                .set(actionType).equalTo(row::getActionType)
                .set(attributes).equalTo(row::getAttributes)
                .set(sourceIds).equalTo(row::getSourceIds)
                .set(successful).equalTo(row::getSuccessful)
                .set(lastUpdate).equalTo(row::getLastUpdate)
                .set(processorId).equalTo(row::getProcessorId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    static UpdateDSL updateSelectiveColumns(BatchActionRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId)
                .set(owner).equalToWhenPresent(row::getOwner)
                .set(actionType).equalToWhenPresent(row::getActionType)
                .set(attributes).equalToWhenPresent(row::getAttributes)
                .set(sourceIds).equalToWhenPresent(row::getSourceIds)
                .set(successful).equalToWhenPresent(row::getSuccessful)
                .set(lastUpdate).equalToWhenPresent(row::getLastUpdate)
                .set(processorId).equalToWhenPresent(row::getProcessorId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    default int updateByPrimaryKey(BatchActionRecord row) {
        return update(c ->
            c.set(institutionId).equalTo(row::getInstitutionId)
            .set(owner).equalTo(row::getOwner)
            .set(actionType).equalTo(row::getActionType)
            .set(attributes).equalTo(row::getAttributes)
            .set(sourceIds).equalTo(row::getSourceIds)
            .set(successful).equalTo(row::getSuccessful)
            .set(lastUpdate).equalTo(row::getLastUpdate)
            .set(processorId).equalTo(row::getProcessorId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8427838+01:00", comments="Source Table: batch_action")
    default int updateByPrimaryKeySelective(BatchActionRecord row) {
        return update(c ->
            c.set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .set(owner).equalToWhenPresent(row::getOwner)
            .set(actionType).equalToWhenPresent(row::getActionType)
            .set(attributes).equalToWhenPresent(row::getAttributes)
            .set(sourceIds).equalToWhenPresent(row::getSourceIds)
            .set(successful).equalToWhenPresent(row::getSuccessful)
            .set(lastUpdate).equalToWhenPresent(row::getLastUpdate)
            .set(processorId).equalToWhenPresent(row::getProcessorId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(batchActionRecord);
    }
}