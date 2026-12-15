package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamTemplateRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ExamTemplateRecord;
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
public interface ExamTemplateRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8407841+01:00", comments="Source Table: exam_template")
    BasicColumn[] selectList = BasicColumn.columnList(id, institutionId, configurationTemplateId, name, description, examType, supporter, indicatorTemplates, institutionalDefault, lmsIntegration, clientConfigurationId);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8407841+01:00", comments="Source Table: exam_template")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ExamTemplateRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8407841+01:00", comments="Source Table: exam_template")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ExamTemplateRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="configuration_template_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="description", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="exam_type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="supporter", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="indicator_templates", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="institutional_default", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="lms_integration", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="client_configuration_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<ExamTemplateRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8407841+01:00", comments="Source Table: exam_template")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ExamTemplateRecordResult")
    Optional<ExamTemplateRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8407841+01:00", comments="Source Table: exam_template")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, examTemplateRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8407841+01:00", comments="Source Table: exam_template")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, examTemplateRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8407841+01:00", comments="Source Table: exam_template")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8407841+01:00", comments="Source Table: exam_template")
    default int insert(ExamTemplateRecord row) {
        return MyBatis3Utils.insert(this::insert, row, examTemplateRecord, c ->
            c.withMappedColumn(institutionId)
            .withMappedColumn(configurationTemplateId)
            .withMappedColumn(name)
            .withMappedColumn(description)
            .withMappedColumn(examType)
            .withMappedColumn(supporter)
            .withMappedColumn(indicatorTemplates)
            .withMappedColumn(institutionalDefault)
            .withMappedColumn(lmsIntegration)
            .withMappedColumn(clientConfigurationId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8407841+01:00", comments="Source Table: exam_template")
    default int insertSelective(ExamTemplateRecord row) {
        return MyBatis3Utils.insert(this::insert, row, examTemplateRecord, c ->
            c.withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
            .withMappedColumnWhenPresent(configurationTemplateId, row::getConfigurationTemplateId)
            .withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(description, row::getDescription)
            .withMappedColumnWhenPresent(examType, row::getExamType)
            .withMappedColumnWhenPresent(supporter, row::getSupporter)
            .withMappedColumnWhenPresent(indicatorTemplates, row::getIndicatorTemplates)
            .withMappedColumnWhenPresent(institutionalDefault, row::getInstitutionalDefault)
            .withMappedColumnWhenPresent(lmsIntegration, row::getLmsIntegration)
            .withMappedColumnWhenPresent(clientConfigurationId, row::getClientConfigurationId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8407841+01:00", comments="Source Table: exam_template")
    default Optional<ExamTemplateRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, examTemplateRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8407841+01:00", comments="Source Table: exam_template")
    default List<ExamTemplateRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, examTemplateRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8407841+01:00", comments="Source Table: exam_template")
    default List<ExamTemplateRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, examTemplateRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8407841+01:00", comments="Source Table: exam_template")
    default Optional<ExamTemplateRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8417849+01:00", comments="Source Table: exam_template")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, examTemplateRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8417849+01:00", comments="Source Table: exam_template")
    static UpdateDSL updateAllColumns(ExamTemplateRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(institutionId).equalTo(row::getInstitutionId)
                .set(configurationTemplateId).equalTo(row::getConfigurationTemplateId)
                .set(name).equalTo(row::getName)
                .set(description).equalTo(row::getDescription)
                .set(examType).equalTo(row::getExamType)
                .set(supporter).equalTo(row::getSupporter)
                .set(indicatorTemplates).equalTo(row::getIndicatorTemplates)
                .set(institutionalDefault).equalTo(row::getInstitutionalDefault)
                .set(lmsIntegration).equalTo(row::getLmsIntegration)
                .set(clientConfigurationId).equalTo(row::getClientConfigurationId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8417849+01:00", comments="Source Table: exam_template")
    static UpdateDSL updateSelectiveColumns(ExamTemplateRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId)
                .set(configurationTemplateId).equalToWhenPresent(row::getConfigurationTemplateId)
                .set(name).equalToWhenPresent(row::getName)
                .set(description).equalToWhenPresent(row::getDescription)
                .set(examType).equalToWhenPresent(row::getExamType)
                .set(supporter).equalToWhenPresent(row::getSupporter)
                .set(indicatorTemplates).equalToWhenPresent(row::getIndicatorTemplates)
                .set(institutionalDefault).equalToWhenPresent(row::getInstitutionalDefault)
                .set(lmsIntegration).equalToWhenPresent(row::getLmsIntegration)
                .set(clientConfigurationId).equalToWhenPresent(row::getClientConfigurationId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8417849+01:00", comments="Source Table: exam_template")
    default int updateByPrimaryKey(ExamTemplateRecord row) {
        return update(c ->
            c.set(institutionId).equalTo(row::getInstitutionId)
            .set(configurationTemplateId).equalTo(row::getConfigurationTemplateId)
            .set(name).equalTo(row::getName)
            .set(description).equalTo(row::getDescription)
            .set(examType).equalTo(row::getExamType)
            .set(supporter).equalTo(row::getSupporter)
            .set(indicatorTemplates).equalTo(row::getIndicatorTemplates)
            .set(institutionalDefault).equalTo(row::getInstitutionalDefault)
            .set(lmsIntegration).equalTo(row::getLmsIntegration)
            .set(clientConfigurationId).equalTo(row::getClientConfigurationId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8417849+01:00", comments="Source Table: exam_template")
    default int updateByPrimaryKeySelective(ExamTemplateRecord row) {
        return update(c ->
            c.set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .set(configurationTemplateId).equalToWhenPresent(row::getConfigurationTemplateId)
            .set(name).equalToWhenPresent(row::getName)
            .set(description).equalToWhenPresent(row::getDescription)
            .set(examType).equalToWhenPresent(row::getExamType)
            .set(supporter).equalToWhenPresent(row::getSupporter)
            .set(indicatorTemplates).equalToWhenPresent(row::getIndicatorTemplates)
            .set(institutionalDefault).equalToWhenPresent(row::getInstitutionalDefault)
            .set(lmsIntegration).equalToWhenPresent(row::getLmsIntegration)
            .set(clientConfigurationId).equalToWhenPresent(row::getClientConfigurationId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(examTemplateRecord);
    }
}