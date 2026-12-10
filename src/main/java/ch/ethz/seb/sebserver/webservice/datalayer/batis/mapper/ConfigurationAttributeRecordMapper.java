package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationAttributeRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationAttributeRecord;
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
public interface ConfigurationAttributeRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7325472+01:00", comments="Source Table: configuration_attribute")
    BasicColumn[] selectList = BasicColumn.columnList(id, name, type, parentId, resources, validator, dependencies, defaultValue);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7178908+01:00", comments="Source Table: configuration_attribute")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ConfigurationAttributeRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7221959+01:00", comments="Source Table: configuration_attribute")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ConfigurationAttributeRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="parent_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="resources", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="validator", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="dependencies", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="default_value", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<ConfigurationAttributeRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.724941+01:00", comments="Source Table: configuration_attribute")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ConfigurationAttributeRecordResult")
    Optional<ConfigurationAttributeRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7254477+01:00", comments="Source Table: configuration_attribute")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, configurationAttributeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7269736+01:00", comments="Source Table: configuration_attribute")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, configurationAttributeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7269736+01:00", comments="Source Table: configuration_attribute")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7279814+01:00", comments="Source Table: configuration_attribute")
    default int insert(ConfigurationAttributeRecord row) {
        return MyBatis3Utils.insert(this::insert, row, configurationAttributeRecord, c ->
            c.withMappedColumn(name)
            .withMappedColumn(type)
            .withMappedColumn(parentId)
            .withMappedColumn(resources)
            .withMappedColumn(validator)
            .withMappedColumn(dependencies)
            .withMappedColumn(defaultValue)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7305404+01:00", comments="Source Table: configuration_attribute")
    default int insertSelective(ConfigurationAttributeRecord row) {
        return MyBatis3Utils.insert(this::insert, row, configurationAttributeRecord, c ->
            c.withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(type, row::getType)
            .withMappedColumnWhenPresent(parentId, row::getParentId)
            .withMappedColumnWhenPresent(resources, row::getResources)
            .withMappedColumnWhenPresent(validator, row::getValidator)
            .withMappedColumnWhenPresent(dependencies, row::getDependencies)
            .withMappedColumnWhenPresent(defaultValue, row::getDefaultValue)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7325472+01:00", comments="Source Table: configuration_attribute")
    default Optional<ConfigurationAttributeRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, configurationAttributeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.733547+01:00", comments="Source Table: configuration_attribute")
    default List<ConfigurationAttributeRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, configurationAttributeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.733547+01:00", comments="Source Table: configuration_attribute")
    default List<ConfigurationAttributeRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, configurationAttributeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.734548+01:00", comments="Source Table: configuration_attribute")
    default Optional<ConfigurationAttributeRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.734548+01:00", comments="Source Table: configuration_attribute")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, configurationAttributeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7355477+01:00", comments="Source Table: configuration_attribute")
    static UpdateDSL updateAllColumns(ConfigurationAttributeRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(name).equalTo(row::getName)
                .set(type).equalTo(row::getType)
                .set(parentId).equalTo(row::getParentId)
                .set(resources).equalTo(row::getResources)
                .set(validator).equalTo(row::getValidator)
                .set(dependencies).equalTo(row::getDependencies)
                .set(defaultValue).equalTo(row::getDefaultValue);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7380342+01:00", comments="Source Table: configuration_attribute")
    static UpdateDSL updateSelectiveColumns(ConfigurationAttributeRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(name).equalToWhenPresent(row::getName)
                .set(type).equalToWhenPresent(row::getType)
                .set(parentId).equalToWhenPresent(row::getParentId)
                .set(resources).equalToWhenPresent(row::getResources)
                .set(validator).equalToWhenPresent(row::getValidator)
                .set(dependencies).equalToWhenPresent(row::getDependencies)
                .set(defaultValue).equalToWhenPresent(row::getDefaultValue);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7380342+01:00", comments="Source Table: configuration_attribute")
    default int updateByPrimaryKey(ConfigurationAttributeRecord row) {
        return update(c ->
            c.set(name).equalTo(row::getName)
            .set(type).equalTo(row::getType)
            .set(parentId).equalTo(row::getParentId)
            .set(resources).equalTo(row::getResources)
            .set(validator).equalTo(row::getValidator)
            .set(dependencies).equalTo(row::getDependencies)
            .set(defaultValue).equalTo(row::getDefaultValue)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7390323+01:00", comments="Source Table: configuration_attribute")
    default int updateByPrimaryKeySelective(ConfigurationAttributeRecord row) {
        return update(c ->
            c.set(name).equalToWhenPresent(row::getName)
            .set(type).equalToWhenPresent(row::getType)
            .set(parentId).equalToWhenPresent(row::getParentId)
            .set(resources).equalToWhenPresent(row::getResources)
            .set(validator).equalToWhenPresent(row::getValidator)
            .set(dependencies).equalToWhenPresent(row::getDependencies)
            .set(defaultValue).equalToWhenPresent(row::getDefaultValue)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(configurationAttributeRecord);
    }
}