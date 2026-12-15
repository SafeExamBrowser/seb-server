package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.SecurityKeyRegistryRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.SecurityKeyRegistryRecord;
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
public interface SecurityKeyRegistryRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    BasicColumn[] selectList = BasicColumn.columnList(id, institutionId, keyType, keyValue, tag, examId, examTemplateId);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<SecurityKeyRegistryRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="SecurityKeyRegistryRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="key_type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="key_value", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="tag", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="exam_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="exam_template_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<SecurityKeyRegistryRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("SecurityKeyRegistryRecordResult")
    Optional<SecurityKeyRegistryRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, securityKeyRegistryRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, securityKeyRegistryRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    default int insert(SecurityKeyRegistryRecord row) {
        return MyBatis3Utils.insert(this::insert, row, securityKeyRegistryRecord, c ->
            c.withMappedColumn(institutionId)
            .withMappedColumn(keyType)
            .withMappedColumn(keyValue)
            .withMappedColumn(tag)
            .withMappedColumn(examId)
            .withMappedColumn(examTemplateId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    default int insertSelective(SecurityKeyRegistryRecord row) {
        return MyBatis3Utils.insert(this::insert, row, securityKeyRegistryRecord, c ->
            c.withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
            .withMappedColumnWhenPresent(keyType, row::getKeyType)
            .withMappedColumnWhenPresent(keyValue, row::getKeyValue)
            .withMappedColumnWhenPresent(tag, row::getTag)
            .withMappedColumnWhenPresent(examId, row::getExamId)
            .withMappedColumnWhenPresent(examTemplateId, row::getExamTemplateId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    default Optional<SecurityKeyRegistryRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, securityKeyRegistryRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    default List<SecurityKeyRegistryRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, securityKeyRegistryRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    default List<SecurityKeyRegistryRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, securityKeyRegistryRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    default Optional<SecurityKeyRegistryRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, securityKeyRegistryRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    static UpdateDSL updateAllColumns(SecurityKeyRegistryRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(institutionId).equalTo(row::getInstitutionId)
                .set(keyType).equalTo(row::getKeyType)
                .set(keyValue).equalTo(row::getKeyValue)
                .set(tag).equalTo(row::getTag)
                .set(examId).equalTo(row::getExamId)
                .set(examTemplateId).equalTo(row::getExamTemplateId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    static UpdateDSL updateSelectiveColumns(SecurityKeyRegistryRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId)
                .set(keyType).equalToWhenPresent(row::getKeyType)
                .set(keyValue).equalToWhenPresent(row::getKeyValue)
                .set(tag).equalToWhenPresent(row::getTag)
                .set(examId).equalToWhenPresent(row::getExamId)
                .set(examTemplateId).equalToWhenPresent(row::getExamTemplateId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    default int updateByPrimaryKey(SecurityKeyRegistryRecord row) {
        return update(c ->
            c.set(institutionId).equalTo(row::getInstitutionId)
            .set(keyType).equalTo(row::getKeyType)
            .set(keyValue).equalTo(row::getKeyValue)
            .set(tag).equalTo(row::getTag)
            .set(examId).equalTo(row::getExamId)
            .set(examTemplateId).equalTo(row::getExamTemplateId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8467829+01:00", comments="Source Table: seb_security_key_registry")
    default int updateByPrimaryKeySelective(SecurityKeyRegistryRecord row) {
        return update(c ->
            c.set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .set(keyType).equalToWhenPresent(row::getKeyType)
            .set(keyValue).equalToWhenPresent(row::getKeyValue)
            .set(tag).equalToWhenPresent(row::getTag)
            .set(examId).equalToWhenPresent(row::getExamId)
            .set(examTemplateId).equalToWhenPresent(row::getExamTemplateId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(securityKeyRegistryRecord);
    }
}