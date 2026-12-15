package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.UserRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.JodaTimeTypeResolver;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.UserRecord;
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
public interface UserRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    BasicColumn[] selectList = BasicColumn.columnList(id, institutionId, uuid, creationDate, name, surname, username, password, email, language, timezone, active, directLogin, localAccount);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<UserRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="UserRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="creation_date", javaType=DateTime.class, typeHandler=JodaTimeTypeResolver.class, jdbcType=JdbcType.TIMESTAMP)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="surname", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="username", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="password", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="email", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="language", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="timezone", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="active", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="direct_login", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="local_account", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    List<UserRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("UserRecordResult")
    Optional<UserRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, userRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, userRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    default int insert(UserRecord row) {
        return MyBatis3Utils.insert(this::insert, row, userRecord, c ->
            c.withMappedColumn(institutionId)
            .withMappedColumn(uuid)
            .withMappedColumn(creationDate)
            .withMappedColumn(name)
            .withMappedColumn(surname)
            .withMappedColumn(username)
            .withMappedColumn(password)
            .withMappedColumn(email)
            .withMappedColumn(language)
            .withMappedColumn(timezone)
            .withMappedColumn(active)
            .withMappedColumn(directLogin)
            .withMappedColumn(localAccount)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    default int insertSelective(UserRecord row) {
        return MyBatis3Utils.insert(this::insert, row, userRecord, c ->
            c.withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
            .withMappedColumnWhenPresent(uuid, row::getUuid)
            .withMappedColumnWhenPresent(creationDate, row::getCreationDate)
            .withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(surname, row::getSurname)
            .withMappedColumnWhenPresent(username, row::getUsername)
            .withMappedColumnWhenPresent(password, row::getPassword)
            .withMappedColumnWhenPresent(email, row::getEmail)
            .withMappedColumnWhenPresent(language, row::getLanguage)
            .withMappedColumnWhenPresent(timezone, row::getTimezone)
            .withMappedColumnWhenPresent(active, row::getActive)
            .withMappedColumnWhenPresent(directLogin, row::getDirectLogin)
            .withMappedColumnWhenPresent(localAccount, row::getLocalAccount)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    default Optional<UserRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, userRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    default List<UserRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, userRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    default List<UserRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, userRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    default Optional<UserRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, userRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    static UpdateDSL updateAllColumns(UserRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(institutionId).equalTo(row::getInstitutionId)
                .set(uuid).equalTo(row::getUuid)
                .set(creationDate).equalTo(row::getCreationDate)
                .set(name).equalTo(row::getName)
                .set(surname).equalTo(row::getSurname)
                .set(username).equalTo(row::getUsername)
                .set(password).equalTo(row::getPassword)
                .set(email).equalTo(row::getEmail)
                .set(language).equalTo(row::getLanguage)
                .set(timezone).equalTo(row::getTimezone)
                .set(active).equalTo(row::getActive)
                .set(directLogin).equalTo(row::getDirectLogin)
                .set(localAccount).equalTo(row::getLocalAccount);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    static UpdateDSL updateSelectiveColumns(UserRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId)
                .set(uuid).equalToWhenPresent(row::getUuid)
                .set(creationDate).equalToWhenPresent(row::getCreationDate)
                .set(name).equalToWhenPresent(row::getName)
                .set(surname).equalToWhenPresent(row::getSurname)
                .set(username).equalToWhenPresent(row::getUsername)
                .set(password).equalToWhenPresent(row::getPassword)
                .set(email).equalToWhenPresent(row::getEmail)
                .set(language).equalToWhenPresent(row::getLanguage)
                .set(timezone).equalToWhenPresent(row::getTimezone)
                .set(active).equalToWhenPresent(row::getActive)
                .set(directLogin).equalToWhenPresent(row::getDirectLogin)
                .set(localAccount).equalToWhenPresent(row::getLocalAccount);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    default int updateByPrimaryKey(UserRecord row) {
        return update(c ->
            c.set(institutionId).equalTo(row::getInstitutionId)
            .set(uuid).equalTo(row::getUuid)
            .set(creationDate).equalTo(row::getCreationDate)
            .set(name).equalTo(row::getName)
            .set(surname).equalTo(row::getSurname)
            .set(username).equalTo(row::getUsername)
            .set(password).equalTo(row::getPassword)
            .set(email).equalTo(row::getEmail)
            .set(language).equalTo(row::getLanguage)
            .set(timezone).equalTo(row::getTimezone)
            .set(active).equalTo(row::getActive)
            .set(directLogin).equalTo(row::getDirectLogin)
            .set(localAccount).equalTo(row::getLocalAccount)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8327559+01:00", comments="Source Table: user")
    default int updateByPrimaryKeySelective(UserRecord row) {
        return update(c ->
            c.set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .set(uuid).equalToWhenPresent(row::getUuid)
            .set(creationDate).equalToWhenPresent(row::getCreationDate)
            .set(name).equalToWhenPresent(row::getName)
            .set(surname).equalToWhenPresent(row::getSurname)
            .set(username).equalToWhenPresent(row::getUsername)
            .set(password).equalToWhenPresent(row::getPassword)
            .set(email).equalToWhenPresent(row::getEmail)
            .set(language).equalToWhenPresent(row::getLanguage)
            .set(timezone).equalToWhenPresent(row::getTimezone)
            .set(active).equalToWhenPresent(row::getActive)
            .set(directLogin).equalToWhenPresent(row::getDirectLogin)
            .set(localAccount).equalToWhenPresent(row::getLocalAccount)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(userRecord);
    }
}