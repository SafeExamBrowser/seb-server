package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ConfigurationNodeRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ConfigurationNodeRecord;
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
public interface ConfigurationNodeRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source Table: configuration_node")
    BasicColumn[] selectList = BasicColumn.columnList(id, institutionId, templateId, owner, name, description, type, status, lastUpdateTime, lastUpdateUser);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source Table: configuration_node")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ConfigurationNodeRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source Table: configuration_node")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ConfigurationNodeRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="template_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="owner", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="description", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="status", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="last_update_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="last_update_user", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<ConfigurationNodeRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source Table: configuration_node")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ConfigurationNodeRecordResult")
    Optional<ConfigurationNodeRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source Table: configuration_node")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, configurationNodeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source Table: configuration_node")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, configurationNodeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source Table: configuration_node")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source Table: configuration_node")
    default int insert(ConfigurationNodeRecord row) {
        return MyBatis3Utils.insert(this::insert, row, configurationNodeRecord, c ->
            c.withMappedColumn(institutionId)
            .withMappedColumn(templateId)
            .withMappedColumn(owner)
            .withMappedColumn(name)
            .withMappedColumn(description)
            .withMappedColumn(type)
            .withMappedColumn(status)
            .withMappedColumn(lastUpdateTime)
            .withMappedColumn(lastUpdateUser)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source Table: configuration_node")
    default int insertSelective(ConfigurationNodeRecord row) {
        return MyBatis3Utils.insert(this::insert, row, configurationNodeRecord, c ->
            c.withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
            .withMappedColumnWhenPresent(templateId, row::getTemplateId)
            .withMappedColumnWhenPresent(owner, row::getOwner)
            .withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(description, row::getDescription)
            .withMappedColumnWhenPresent(type, row::getType)
            .withMappedColumnWhenPresent(status, row::getStatus)
            .withMappedColumnWhenPresent(lastUpdateTime, row::getLastUpdateTime)
            .withMappedColumnWhenPresent(lastUpdateUser, row::getLastUpdateUser)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8010093+01:00", comments="Source Table: configuration_node")
    default Optional<ConfigurationNodeRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, configurationNodeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source Table: configuration_node")
    default List<ConfigurationNodeRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, configurationNodeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source Table: configuration_node")
    default List<ConfigurationNodeRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, configurationNodeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source Table: configuration_node")
    default Optional<ConfigurationNodeRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source Table: configuration_node")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, configurationNodeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source Table: configuration_node")
    static UpdateDSL updateAllColumns(ConfigurationNodeRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(institutionId).equalTo(row::getInstitutionId)
                .set(templateId).equalTo(row::getTemplateId)
                .set(owner).equalTo(row::getOwner)
                .set(name).equalTo(row::getName)
                .set(description).equalTo(row::getDescription)
                .set(type).equalTo(row::getType)
                .set(status).equalTo(row::getStatus)
                .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
                .set(lastUpdateUser).equalTo(row::getLastUpdateUser);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source Table: configuration_node")
    static UpdateDSL updateSelectiveColumns(ConfigurationNodeRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId)
                .set(templateId).equalToWhenPresent(row::getTemplateId)
                .set(owner).equalToWhenPresent(row::getOwner)
                .set(name).equalToWhenPresent(row::getName)
                .set(description).equalToWhenPresent(row::getDescription)
                .set(type).equalToWhenPresent(row::getType)
                .set(status).equalToWhenPresent(row::getStatus)
                .set(lastUpdateTime).equalToWhenPresent(row::getLastUpdateTime)
                .set(lastUpdateUser).equalToWhenPresent(row::getLastUpdateUser);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source Table: configuration_node")
    default int updateByPrimaryKey(ConfigurationNodeRecord row) {
        return update(c ->
            c.set(institutionId).equalTo(row::getInstitutionId)
            .set(templateId).equalTo(row::getTemplateId)
            .set(owner).equalTo(row::getOwner)
            .set(name).equalTo(row::getName)
            .set(description).equalTo(row::getDescription)
            .set(type).equalTo(row::getType)
            .set(status).equalTo(row::getStatus)
            .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
            .set(lastUpdateUser).equalTo(row::getLastUpdateUser)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8020096+01:00", comments="Source Table: configuration_node")
    default int updateByPrimaryKeySelective(ConfigurationNodeRecord row) {
        return update(c ->
            c.set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .set(templateId).equalToWhenPresent(row::getTemplateId)
            .set(owner).equalToWhenPresent(row::getOwner)
            .set(name).equalToWhenPresent(row::getName)
            .set(description).equalToWhenPresent(row::getDescription)
            .set(type).equalToWhenPresent(row::getType)
            .set(status).equalToWhenPresent(row::getStatus)
            .set(lastUpdateTime).equalToWhenPresent(row::getLastUpdateTime)
            .set(lastUpdateUser).equalToWhenPresent(row::getLastUpdateUser)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(configurationNodeRecord);
    }
}