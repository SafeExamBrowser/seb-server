package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamConfigurationMapRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ExamConfigurationMapRecord;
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
public interface ExamConfigurationMapRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    BasicColumn[] selectList = BasicColumn.columnList(id, institutionId, examId, configurationNodeId, encryptSecret, clientGroupId);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ExamConfigurationMapRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ExamConfigurationMapRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="exam_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="configuration_node_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="encrypt_secret", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="client_group_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<ExamConfigurationMapRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ExamConfigurationMapRecordResult")
    Optional<ExamConfigurationMapRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, examConfigurationMapRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, examConfigurationMapRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    default int insert(ExamConfigurationMapRecord row) {
        return MyBatis3Utils.insert(this::insert, row, examConfigurationMapRecord, c ->
            c.withMappedColumn(institutionId)
            .withMappedColumn(examId)
            .withMappedColumn(configurationNodeId)
            .withMappedColumn(encryptSecret)
            .withMappedColumn(clientGroupId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    default int insertSelective(ExamConfigurationMapRecord row) {
        return MyBatis3Utils.insert(this::insert, row, examConfigurationMapRecord, c ->
            c.withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
            .withMappedColumnWhenPresent(examId, row::getExamId)
            .withMappedColumnWhenPresent(configurationNodeId, row::getConfigurationNodeId)
            .withMappedColumnWhenPresent(encryptSecret, row::getEncryptSecret)
            .withMappedColumnWhenPresent(clientGroupId, row::getClientGroupId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    default Optional<ExamConfigurationMapRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, examConfigurationMapRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    default List<ExamConfigurationMapRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, examConfigurationMapRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    default List<ExamConfigurationMapRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, examConfigurationMapRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8030096+01:00", comments="Source Table: exam_configuration_map")
    default Optional<ExamConfigurationMapRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8040102+01:00", comments="Source Table: exam_configuration_map")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, examConfigurationMapRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8040102+01:00", comments="Source Table: exam_configuration_map")
    static UpdateDSL updateAllColumns(ExamConfigurationMapRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(institutionId).equalTo(row::getInstitutionId)
                .set(examId).equalTo(row::getExamId)
                .set(configurationNodeId).equalTo(row::getConfigurationNodeId)
                .set(encryptSecret).equalTo(row::getEncryptSecret)
                .set(clientGroupId).equalTo(row::getClientGroupId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8040102+01:00", comments="Source Table: exam_configuration_map")
    static UpdateDSL updateSelectiveColumns(ExamConfigurationMapRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId)
                .set(examId).equalToWhenPresent(row::getExamId)
                .set(configurationNodeId).equalToWhenPresent(row::getConfigurationNodeId)
                .set(encryptSecret).equalToWhenPresent(row::getEncryptSecret)
                .set(clientGroupId).equalToWhenPresent(row::getClientGroupId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8040102+01:00", comments="Source Table: exam_configuration_map")
    default int updateByPrimaryKey(ExamConfigurationMapRecord row) {
        return update(c ->
            c.set(institutionId).equalTo(row::getInstitutionId)
            .set(examId).equalTo(row::getExamId)
            .set(configurationNodeId).equalTo(row::getConfigurationNodeId)
            .set(encryptSecret).equalTo(row::getEncryptSecret)
            .set(clientGroupId).equalTo(row::getClientGroupId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8040102+01:00", comments="Source Table: exam_configuration_map")
    default int updateByPrimaryKeySelective(ExamConfigurationMapRecord row) {
        return update(c ->
            c.set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .set(examId).equalToWhenPresent(row::getExamId)
            .set(configurationNodeId).equalToWhenPresent(row::getConfigurationNodeId)
            .set(encryptSecret).equalToWhenPresent(row::getEncryptSecret)
            .set(clientGroupId).equalToWhenPresent(row::getClientGroupId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(examConfigurationMapRecord);
    }
}