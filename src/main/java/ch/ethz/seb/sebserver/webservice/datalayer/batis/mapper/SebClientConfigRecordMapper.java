package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.SebClientConfigRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.JodaTimeTypeResolver;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.SebClientConfigRecord;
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
public interface SebClientConfigRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source Table: seb_client_configuration")
    BasicColumn[] selectList = BasicColumn.columnList(id, institutionId, name, date, clientName, clientSecret, encryptSecret, active, lastUpdateTime, lastUpdateUser);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source Table: seb_client_configuration")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<SebClientConfigRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source Table: seb_client_configuration")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="SebClientConfigRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="date", javaType=DateTime.class, typeHandler=JodaTimeTypeResolver.class, jdbcType=JdbcType.TIMESTAMP)
    @Arg(column="client_name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="client_secret", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="encrypt_secret", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="active", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="last_update_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="last_update_user", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<SebClientConfigRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source Table: seb_client_configuration")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("SebClientConfigRecordResult")
    Optional<SebClientConfigRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source Table: seb_client_configuration")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, sebClientConfigRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source Table: seb_client_configuration")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, sebClientConfigRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source Table: seb_client_configuration")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source Table: seb_client_configuration")
    default int insert(SebClientConfigRecord row) {
        return MyBatis3Utils.insert(this::insert, row, sebClientConfigRecord, c ->
            c.withMappedColumn(institutionId)
            .withMappedColumn(name)
            .withMappedColumn(date)
            .withMappedColumn(clientName)
            .withMappedColumn(clientSecret)
            .withMappedColumn(encryptSecret)
            .withMappedColumn(active)
            .withMappedColumn(lastUpdateTime)
            .withMappedColumn(lastUpdateUser)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source Table: seb_client_configuration")
    default int insertSelective(SebClientConfigRecord row) {
        return MyBatis3Utils.insert(this::insert, row, sebClientConfigRecord, c ->
            c.withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
            .withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(date, row::getDate)
            .withMappedColumnWhenPresent(clientName, row::getClientName)
            .withMappedColumnWhenPresent(clientSecret, row::getClientSecret)
            .withMappedColumnWhenPresent(encryptSecret, row::getEncryptSecret)
            .withMappedColumnWhenPresent(active, row::getActive)
            .withMappedColumnWhenPresent(lastUpdateTime, row::getLastUpdateTime)
            .withMappedColumnWhenPresent(lastUpdateUser, row::getLastUpdateUser)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source Table: seb_client_configuration")
    default Optional<SebClientConfigRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, sebClientConfigRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source Table: seb_client_configuration")
    default List<SebClientConfigRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, sebClientConfigRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source Table: seb_client_configuration")
    default List<SebClientConfigRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, sebClientConfigRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source Table: seb_client_configuration")
    default Optional<SebClientConfigRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source Table: seb_client_configuration")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, sebClientConfigRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source Table: seb_client_configuration")
    static UpdateDSL updateAllColumns(SebClientConfigRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(institutionId).equalTo(row::getInstitutionId)
                .set(name).equalTo(row::getName)
                .set(date).equalTo(row::getDate)
                .set(clientName).equalTo(row::getClientName)
                .set(clientSecret).equalTo(row::getClientSecret)
                .set(encryptSecret).equalTo(row::getEncryptSecret)
                .set(active).equalTo(row::getActive)
                .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
                .set(lastUpdateUser).equalTo(row::getLastUpdateUser);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source Table: seb_client_configuration")
    static UpdateDSL updateSelectiveColumns(SebClientConfigRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId)
                .set(name).equalToWhenPresent(row::getName)
                .set(date).equalToWhenPresent(row::getDate)
                .set(clientName).equalToWhenPresent(row::getClientName)
                .set(clientSecret).equalToWhenPresent(row::getClientSecret)
                .set(encryptSecret).equalToWhenPresent(row::getEncryptSecret)
                .set(active).equalToWhenPresent(row::getActive)
                .set(lastUpdateTime).equalToWhenPresent(row::getLastUpdateTime)
                .set(lastUpdateUser).equalToWhenPresent(row::getLastUpdateUser);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source Table: seb_client_configuration")
    default int updateByPrimaryKey(SebClientConfigRecord row) {
        return update(c ->
            c.set(institutionId).equalTo(row::getInstitutionId)
            .set(name).equalTo(row::getName)
            .set(date).equalTo(row::getDate)
            .set(clientName).equalTo(row::getClientName)
            .set(clientSecret).equalTo(row::getClientSecret)
            .set(encryptSecret).equalTo(row::getEncryptSecret)
            .set(active).equalTo(row::getActive)
            .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
            .set(lastUpdateUser).equalTo(row::getLastUpdateUser)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8297518+01:00", comments="Source Table: seb_client_configuration")
    default int updateByPrimaryKeySelective(SebClientConfigRecord row) {
        return update(c ->
            c.set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .set(name).equalToWhenPresent(row::getName)
            .set(date).equalToWhenPresent(row::getDate)
            .set(clientName).equalToWhenPresent(row::getClientName)
            .set(clientSecret).equalToWhenPresent(row::getClientSecret)
            .set(encryptSecret).equalToWhenPresent(row::getEncryptSecret)
            .set(active).equalToWhenPresent(row::getActive)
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
                        .from(sebClientConfigRecord);
    }
}