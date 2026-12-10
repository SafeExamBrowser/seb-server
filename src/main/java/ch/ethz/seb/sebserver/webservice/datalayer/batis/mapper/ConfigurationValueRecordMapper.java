package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationValueRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationValueRecord;
import jakarta.annotation.Generated;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Mapper;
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
import org.mybatis.dynamic.sql.select.SelectDSL;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;
import org.mybatis.dynamic.sql.util.SqlProviderAdapter;
import org.mybatis.dynamic.sql.util.mybatis3.CommonCountMapper;
import org.mybatis.dynamic.sql.util.mybatis3.CommonDeleteMapper;
import org.mybatis.dynamic.sql.util.mybatis3.CommonInsertMapper;
import org.mybatis.dynamic.sql.util.mybatis3.CommonUpdateMapper;
import org.mybatis.dynamic.sql.util.mybatis3.MyBatis3Utils;

@Mapper
public interface ConfigurationValueRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonInsertMapper<ConfigurationValueRecord>, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7870125+01:00", comments="Source Table: configuration_value")
    BasicColumn[] selectList = BasicColumn.columnList(id, institutionId, configurationId, configurationAttributeId, listIndex, value);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7840117+01:00", comments="Source Table: configuration_value")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ConfigurationValueRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="configuration_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="configuration_attribute_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="list_index", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="value", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<ConfigurationValueRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7850101+01:00", comments="Source Table: configuration_value")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ConfigurationValueRecordResult")
    Optional<ConfigurationValueRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7850101+01:00", comments="Source Table: configuration_value")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, configurationValueRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7850101+01:00", comments="Source Table: configuration_value")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, configurationValueRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7850101+01:00", comments="Source Table: configuration_value")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7850101+01:00", comments="Source Table: configuration_value")
    default int insert(ConfigurationValueRecord row) {
        return MyBatis3Utils.insert(this::insert, row, configurationValueRecord, c ->
            c.withMappedColumn(id)
            .withMappedColumn(institutionId)
            .withMappedColumn(configurationId)
            .withMappedColumn(configurationAttributeId)
            .withMappedColumn(listIndex)
            .withMappedColumn(value)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7860125+01:00", comments="Source Table: configuration_value")
    default int insertMultiple(Collection<ConfigurationValueRecord> records) {
        return MyBatis3Utils.insertMultiple(this::insertMultiple, records, configurationValueRecord, c ->
            c.withMappedColumn(id)
            .withMappedColumn(institutionId)
            .withMappedColumn(configurationId)
            .withMappedColumn(configurationAttributeId)
            .withMappedColumn(listIndex)
            .withMappedColumn(value)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7860125+01:00", comments="Source Table: configuration_value")
    default int insertSelective(ConfigurationValueRecord row) {
        return MyBatis3Utils.insert(this::insert, row, configurationValueRecord, c ->
            c.withMappedColumnWhenPresent(id, row::getId)
            .withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
            .withMappedColumnWhenPresent(configurationId, row::getConfigurationId)
            .withMappedColumnWhenPresent(configurationAttributeId, row::getConfigurationAttributeId)
            .withMappedColumnWhenPresent(listIndex, row::getListIndex)
            .withMappedColumnWhenPresent(value, row::getValue)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7870125+01:00", comments="Source Table: configuration_value")
    default Optional<ConfigurationValueRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, configurationValueRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7870125+01:00", comments="Source Table: configuration_value")
    default List<ConfigurationValueRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, configurationValueRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7870125+01:00", comments="Source Table: configuration_value")
    default List<ConfigurationValueRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, configurationValueRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7870125+01:00", comments="Source Table: configuration_value")
    default Optional<ConfigurationValueRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7870125+01:00", comments="Source Table: configuration_value")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, configurationValueRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7870125+01:00", comments="Source Table: configuration_value")
    static UpdateDSL updateAllColumns(ConfigurationValueRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(institutionId).equalTo(row::getInstitutionId)
                .set(configurationId).equalTo(row::getConfigurationId)
                .set(configurationAttributeId).equalTo(row::getConfigurationAttributeId)
                .set(listIndex).equalTo(row::getListIndex)
                .set(value).equalTo(row::getValue);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7870125+01:00", comments="Source Table: configuration_value")
    static UpdateDSL updateSelectiveColumns(ConfigurationValueRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId)
                .set(configurationId).equalToWhenPresent(row::getConfigurationId)
                .set(configurationAttributeId).equalToWhenPresent(row::getConfigurationAttributeId)
                .set(listIndex).equalToWhenPresent(row::getListIndex)
                .set(value).equalToWhenPresent(row::getValue);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7880117+01:00", comments="Source Table: configuration_value")
    default int updateByPrimaryKey(ConfigurationValueRecord row) {
        return update(c ->
            c.set(institutionId).equalTo(row::getInstitutionId)
            .set(configurationId).equalTo(row::getConfigurationId)
            .set(configurationAttributeId).equalTo(row::getConfigurationAttributeId)
            .set(listIndex).equalTo(row::getListIndex)
            .set(value).equalTo(row::getValue)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7880117+01:00", comments="Source Table: configuration_value")
    default int updateByPrimaryKeySelective(ConfigurationValueRecord row) {
        return update(c ->
            c.set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .set(configurationId).equalToWhenPresent(row::getConfigurationId)
            .set(configurationAttributeId).equalToWhenPresent(row::getConfigurationAttributeId)
            .set(listIndex).equalToWhenPresent(row::getListIndex)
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
                        .from(configurationValueRecord);
    }
}