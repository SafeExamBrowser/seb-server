package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.JodaTimeTypeResolver;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationRecord;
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
import org.joda.time.DateTime;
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
public interface ConfigurationRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source Table: configuration")
    BasicColumn[] selectList = BasicColumn.columnList(id, institutionId, configurationNodeId, version, versionDate, followup);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source Table: configuration")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ConfigurationRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source Table: configuration")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ConfigurationRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="configuration_node_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="version", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="version_date", javaType=DateTime.class, typeHandler=JodaTimeTypeResolver.class, jdbcType=JdbcType.TIMESTAMP)
    @Arg(column="followup", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    List<ConfigurationRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source Table: configuration")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ConfigurationRecordResult")
    Optional<ConfigurationRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source Table: configuration")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, configurationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source Table: configuration")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, configurationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source Table: configuration")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source Table: configuration")
    default int insert(ConfigurationRecord row) {
        return MyBatis3Utils.insert(this::insert, row, configurationRecord, c ->
            c.withMappedColumn(institutionId)
            .withMappedColumn(configurationNodeId)
            .withMappedColumn(version)
            .withMappedColumn(versionDate)
            .withMappedColumn(followup)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source Table: configuration")
    default int insertSelective(ConfigurationRecord row) {
        return MyBatis3Utils.insert(this::insert, row, configurationRecord, c ->
            c.withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
            .withMappedColumnWhenPresent(configurationNodeId, row::getConfigurationNodeId)
            .withMappedColumnWhenPresent(version, row::getVersion)
            .withMappedColumnWhenPresent(versionDate, row::getVersionDate)
            .withMappedColumnWhenPresent(followup, row::getFollowup)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7980098+01:00", comments="Source Table: configuration")
    default Optional<ConfigurationRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, configurationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7990089+01:00", comments="Source Table: configuration")
    default List<ConfigurationRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, configurationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7990089+01:00", comments="Source Table: configuration")
    default List<ConfigurationRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, configurationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7990089+01:00", comments="Source Table: configuration")
    default Optional<ConfigurationRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7990089+01:00", comments="Source Table: configuration")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, configurationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7990089+01:00", comments="Source Table: configuration")
    static UpdateDSL updateAllColumns(ConfigurationRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(institutionId).equalTo(row::getInstitutionId)
                .set(configurationNodeId).equalTo(row::getConfigurationNodeId)
                .set(version).equalTo(row::getVersion)
                .set(versionDate).equalTo(row::getVersionDate)
                .set(followup).equalTo(row::getFollowup);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7990089+01:00", comments="Source Table: configuration")
    static UpdateDSL updateSelectiveColumns(ConfigurationRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId)
                .set(configurationNodeId).equalToWhenPresent(row::getConfigurationNodeId)
                .set(version).equalToWhenPresent(row::getVersion)
                .set(versionDate).equalToWhenPresent(row::getVersionDate)
                .set(followup).equalToWhenPresent(row::getFollowup);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7990089+01:00", comments="Source Table: configuration")
    default int updateByPrimaryKey(ConfigurationRecord row) {
        return update(c ->
            c.set(institutionId).equalTo(row::getInstitutionId)
            .set(configurationNodeId).equalTo(row::getConfigurationNodeId)
            .set(version).equalTo(row::getVersion)
            .set(versionDate).equalTo(row::getVersionDate)
            .set(followup).equalTo(row::getFollowup)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7990089+01:00", comments="Source Table: configuration")
    default int updateByPrimaryKeySelective(ConfigurationRecord row) {
        return update(c ->
            c.set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .set(configurationNodeId).equalToWhenPresent(row::getConfigurationNodeId)
            .set(version).equalToWhenPresent(row::getVersion)
            .set(versionDate).equalToWhenPresent(row::getVersionDate)
            .set(followup).equalToWhenPresent(row::getFollowup)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(configurationRecord);
    }
}