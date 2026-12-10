package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.AdditionalAttributeRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.AdditionalAttributeRecord;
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
public interface AdditionalAttributeRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    BasicColumn[] selectList = BasicColumn.columnList(id, entityType, entityId, name, value);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<AdditionalAttributeRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="AdditionalAttributeRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="entity_type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="entity_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="value", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<AdditionalAttributeRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("AdditionalAttributeRecordResult")
    Optional<AdditionalAttributeRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, additionalAttributeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, additionalAttributeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    default int insert(AdditionalAttributeRecord row) {
        return MyBatis3Utils.insert(this::insert, row, additionalAttributeRecord, c ->
            c.withMappedColumn(entityType)
            .withMappedColumn(entityId)
            .withMappedColumn(name)
            .withMappedColumn(value)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    default int insertSelective(AdditionalAttributeRecord row) {
        return MyBatis3Utils.insert(this::insert, row, additionalAttributeRecord, c ->
            c.withMappedColumnWhenPresent(entityType, row::getEntityType)
            .withMappedColumnWhenPresent(entityId, row::getEntityId)
            .withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(value, row::getValue)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    default Optional<AdditionalAttributeRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, additionalAttributeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    default List<AdditionalAttributeRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, additionalAttributeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    default List<AdditionalAttributeRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, additionalAttributeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    default Optional<AdditionalAttributeRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, additionalAttributeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    static UpdateDSL updateAllColumns(AdditionalAttributeRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(entityType).equalTo(row::getEntityType)
                .set(entityId).equalTo(row::getEntityId)
                .set(name).equalTo(row::getName)
                .set(value).equalTo(row::getValue);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    static UpdateDSL updateSelectiveColumns(AdditionalAttributeRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(entityType).equalToWhenPresent(row::getEntityType)
                .set(entityId).equalToWhenPresent(row::getEntityId)
                .set(name).equalToWhenPresent(row::getName)
                .set(value).equalToWhenPresent(row::getValue);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    default int updateByPrimaryKey(AdditionalAttributeRecord row) {
        return update(c ->
            c.set(entityType).equalTo(row::getEntityType)
            .set(entityId).equalTo(row::getEntityId)
            .set(name).equalTo(row::getName)
            .set(value).equalTo(row::getValue)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.835754+01:00", comments="Source Table: additional_attributes")
    default int updateByPrimaryKeySelective(AdditionalAttributeRecord row) {
        return update(c ->
            c.set(entityType).equalToWhenPresent(row::getEntityType)
            .set(entityId).equalToWhenPresent(row::getEntityId)
            .set(name).equalToWhenPresent(row::getName)
            .set(value).equalToWhenPresent(row::getValue)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(additionalAttributeRecord);
    }
}