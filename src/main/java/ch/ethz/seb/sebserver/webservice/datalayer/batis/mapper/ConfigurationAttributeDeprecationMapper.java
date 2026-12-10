package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationAttributeDeprecationDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationAttributeDeprecation;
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
public interface ConfigurationAttributeDeprecationMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    BasicColumn[] selectList = BasicColumn.columnList(id, configurationAttributeId);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @Options(useGeneratedKeys=true, keyProperty="row.id", keyColumn="id")
    int insert(InsertStatementProvider<ConfigurationAttributeDeprecation> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultipleWithGeneratedKeys")
    @Options(useGeneratedKeys=true, keyProperty="records.id", keyColumn="id")
    int insertMultiple(@Param("insertStatement") String insertStatement, @Param("records") List<ConfigurationAttributeDeprecation> records);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ConfigurationAttributeDeprecationResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="configuration_attribute_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<ConfigurationAttributeDeprecation> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ConfigurationAttributeDeprecationResult")
    Optional<ConfigurationAttributeDeprecation> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, configurationAttributeDeprecation, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, configurationAttributeDeprecation, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    default int insert(ConfigurationAttributeDeprecation row) {
        return MyBatis3Utils.insert(this::insert, row, configurationAttributeDeprecation, c ->
            c.withMappedColumn(configurationAttributeId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    default int insertMultiple(Collection<ConfigurationAttributeDeprecation> records) {
        return MyBatis3Utils.insertMultipleWithGeneratedKeys(this::insertMultiple, records, configurationAttributeDeprecation, c ->
            c.withMappedColumn(configurationAttributeId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    default int insertSelective(ConfigurationAttributeDeprecation row) {
        return MyBatis3Utils.insert(this::insert, row, configurationAttributeDeprecation, c ->
            c.withMappedColumnWhenPresent(configurationAttributeId, row::getConfigurationAttributeId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    default Optional<ConfigurationAttributeDeprecation> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, configurationAttributeDeprecation, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    default List<ConfigurationAttributeDeprecation> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, configurationAttributeDeprecation, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    default List<ConfigurationAttributeDeprecation> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, configurationAttributeDeprecation, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    default Optional<ConfigurationAttributeDeprecation> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, configurationAttributeDeprecation, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    static UpdateDSL updateAllColumns(ConfigurationAttributeDeprecation row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(configurationAttributeId).equalTo(row::getConfigurationAttributeId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    static UpdateDSL updateSelectiveColumns(ConfigurationAttributeDeprecation row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(configurationAttributeId).equalToWhenPresent(row::getConfigurationAttributeId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    default int updateByPrimaryKey(ConfigurationAttributeDeprecation row) {
        return update(c ->
            c.set(configurationAttributeId).equalTo(row::getConfigurationAttributeId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8537909+01:00", comments="Source Table: configuration_attribute_deprecation")
    default int updateByPrimaryKeySelective(ConfigurationAttributeDeprecation row) {
        return update(c ->
            c.set(configurationAttributeId).equalToWhenPresent(row::getConfigurationAttributeId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(configurationAttributeDeprecation);
    }
}