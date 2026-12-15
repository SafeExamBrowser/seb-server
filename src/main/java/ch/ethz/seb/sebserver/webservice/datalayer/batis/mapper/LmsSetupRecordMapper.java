package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.LmsSetupRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.LmsSetupRecord;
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
public interface LmsSetupRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    BasicColumn[] selectList = BasicColumn.columnList(id, institutionId, name, lmsType, lmsUrl, lmsClientname, lmsClientsecret, lmsRestApiToken, lmsProxyHost, lmsProxyPort, lmsProxyAuthUsername, lmsProxyAuthSecret, updateTime, active, connectionId, integrationActive);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<LmsSetupRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="LmsSetupRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="lms_type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="lms_url", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="lms_clientname", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="lms_clientsecret", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="lms_rest_api_token", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="lms_proxy_host", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="lms_proxy_port", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="lms_proxy_auth_username", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="lms_proxy_auth_secret", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="update_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="active", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="connection_id", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="integration_active", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    List<LmsSetupRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("LmsSetupRecordResult")
    Optional<LmsSetupRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, lmsSetupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, lmsSetupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    default int insert(LmsSetupRecord row) {
        return MyBatis3Utils.insert(this::insert, row, lmsSetupRecord, c ->
            c.withMappedColumn(institutionId)
            .withMappedColumn(name)
            .withMappedColumn(lmsType)
            .withMappedColumn(lmsUrl)
            .withMappedColumn(lmsClientname)
            .withMappedColumn(lmsClientsecret)
            .withMappedColumn(lmsRestApiToken)
            .withMappedColumn(lmsProxyHost)
            .withMappedColumn(lmsProxyPort)
            .withMappedColumn(lmsProxyAuthUsername)
            .withMappedColumn(lmsProxyAuthSecret)
            .withMappedColumn(updateTime)
            .withMappedColumn(active)
            .withMappedColumn(connectionId)
            .withMappedColumn(integrationActive)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    default int insertSelective(LmsSetupRecord row) {
        return MyBatis3Utils.insert(this::insert, row, lmsSetupRecord, c ->
            c.withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
            .withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(lmsType, row::getLmsType)
            .withMappedColumnWhenPresent(lmsUrl, row::getLmsUrl)
            .withMappedColumnWhenPresent(lmsClientname, row::getLmsClientname)
            .withMappedColumnWhenPresent(lmsClientsecret, row::getLmsClientsecret)
            .withMappedColumnWhenPresent(lmsRestApiToken, row::getLmsRestApiToken)
            .withMappedColumnWhenPresent(lmsProxyHost, row::getLmsProxyHost)
            .withMappedColumnWhenPresent(lmsProxyPort, row::getLmsProxyPort)
            .withMappedColumnWhenPresent(lmsProxyAuthUsername, row::getLmsProxyAuthUsername)
            .withMappedColumnWhenPresent(lmsProxyAuthSecret, row::getLmsProxyAuthSecret)
            .withMappedColumnWhenPresent(updateTime, row::getUpdateTime)
            .withMappedColumnWhenPresent(active, row::getActive)
            .withMappedColumnWhenPresent(connectionId, row::getConnectionId)
            .withMappedColumnWhenPresent(integrationActive, row::getIntegrationActive)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    default Optional<LmsSetupRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, lmsSetupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    default List<LmsSetupRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, lmsSetupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    default List<LmsSetupRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, lmsSetupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    default Optional<LmsSetupRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, lmsSetupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    static UpdateDSL updateAllColumns(LmsSetupRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(institutionId).equalTo(row::getInstitutionId)
                .set(name).equalTo(row::getName)
                .set(lmsType).equalTo(row::getLmsType)
                .set(lmsUrl).equalTo(row::getLmsUrl)
                .set(lmsClientname).equalTo(row::getLmsClientname)
                .set(lmsClientsecret).equalTo(row::getLmsClientsecret)
                .set(lmsRestApiToken).equalTo(row::getLmsRestApiToken)
                .set(lmsProxyHost).equalTo(row::getLmsProxyHost)
                .set(lmsProxyPort).equalTo(row::getLmsProxyPort)
                .set(lmsProxyAuthUsername).equalTo(row::getLmsProxyAuthUsername)
                .set(lmsProxyAuthSecret).equalTo(row::getLmsProxyAuthSecret)
                .set(updateTime).equalTo(row::getUpdateTime)
                .set(active).equalTo(row::getActive)
                .set(connectionId).equalTo(row::getConnectionId)
                .set(integrationActive).equalTo(row::getIntegrationActive);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    static UpdateDSL updateSelectiveColumns(LmsSetupRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId)
                .set(name).equalToWhenPresent(row::getName)
                .set(lmsType).equalToWhenPresent(row::getLmsType)
                .set(lmsUrl).equalToWhenPresent(row::getLmsUrl)
                .set(lmsClientname).equalToWhenPresent(row::getLmsClientname)
                .set(lmsClientsecret).equalToWhenPresent(row::getLmsClientsecret)
                .set(lmsRestApiToken).equalToWhenPresent(row::getLmsRestApiToken)
                .set(lmsProxyHost).equalToWhenPresent(row::getLmsProxyHost)
                .set(lmsProxyPort).equalToWhenPresent(row::getLmsProxyPort)
                .set(lmsProxyAuthUsername).equalToWhenPresent(row::getLmsProxyAuthUsername)
                .set(lmsProxyAuthSecret).equalToWhenPresent(row::getLmsProxyAuthSecret)
                .set(updateTime).equalToWhenPresent(row::getUpdateTime)
                .set(active).equalToWhenPresent(row::getActive)
                .set(connectionId).equalToWhenPresent(row::getConnectionId)
                .set(integrationActive).equalToWhenPresent(row::getIntegrationActive);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    default int updateByPrimaryKey(LmsSetupRecord row) {
        return update(c ->
            c.set(institutionId).equalTo(row::getInstitutionId)
            .set(name).equalTo(row::getName)
            .set(lmsType).equalTo(row::getLmsType)
            .set(lmsUrl).equalTo(row::getLmsUrl)
            .set(lmsClientname).equalTo(row::getLmsClientname)
            .set(lmsClientsecret).equalTo(row::getLmsClientsecret)
            .set(lmsRestApiToken).equalTo(row::getLmsRestApiToken)
            .set(lmsProxyHost).equalTo(row::getLmsProxyHost)
            .set(lmsProxyPort).equalTo(row::getLmsProxyPort)
            .set(lmsProxyAuthUsername).equalTo(row::getLmsProxyAuthUsername)
            .set(lmsProxyAuthSecret).equalTo(row::getLmsProxyAuthSecret)
            .set(updateTime).equalTo(row::getUpdateTime)
            .set(active).equalTo(row::getActive)
            .set(connectionId).equalTo(row::getConnectionId)
            .set(integrationActive).equalTo(row::getIntegrationActive)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.830755+01:00", comments="Source Table: lms_setup")
    default int updateByPrimaryKeySelective(LmsSetupRecord row) {
        return update(c ->
            c.set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .set(name).equalToWhenPresent(row::getName)
            .set(lmsType).equalToWhenPresent(row::getLmsType)
            .set(lmsUrl).equalToWhenPresent(row::getLmsUrl)
            .set(lmsClientname).equalToWhenPresent(row::getLmsClientname)
            .set(lmsClientsecret).equalToWhenPresent(row::getLmsClientsecret)
            .set(lmsRestApiToken).equalToWhenPresent(row::getLmsRestApiToken)
            .set(lmsProxyHost).equalToWhenPresent(row::getLmsProxyHost)
            .set(lmsProxyPort).equalToWhenPresent(row::getLmsProxyPort)
            .set(lmsProxyAuthUsername).equalToWhenPresent(row::getLmsProxyAuthUsername)
            .set(lmsProxyAuthSecret).equalToWhenPresent(row::getLmsProxyAuthSecret)
            .set(updateTime).equalToWhenPresent(row::getUpdateTime)
            .set(active).equalToWhenPresent(row::getActive)
            .set(connectionId).equalToWhenPresent(row::getConnectionId)
            .set(integrationActive).equalToWhenPresent(row::getIntegrationActive)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(lmsSetupRecord);
    }
}