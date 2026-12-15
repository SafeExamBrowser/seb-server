package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ExamRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.JodaTimeTypeResolver;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ExamRecord;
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
public interface ExamRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8080159+01:00", comments="Source Table: exam")
    BasicColumn[] selectList = BasicColumn.columnList(id, institutionId, lmsSetupId, externalId, owner, supporter, type, quitPassword, browserKeys, status, lmsSebRestriction, updating, lastupdate, active, examTemplateId, lastModified, quizName, quizStartTime, quizEndTime, lmsAvailable, followupId, excludeFromDeletion);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source Table: exam")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ExamRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ExamRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="lms_setup_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="external_id", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="owner", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="supporter", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="quit_password", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="browser_keys", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="status", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="lms_seb_restriction", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="updating", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="lastupdate", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="active", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="exam_template_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="last_modified", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="quiz_name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="quiz_start_time", javaType=DateTime.class, typeHandler=JodaTimeTypeResolver.class, jdbcType=JdbcType.TIMESTAMP)
    @Arg(column="quiz_end_time", javaType=DateTime.class, typeHandler=JodaTimeTypeResolver.class, jdbcType=JdbcType.TIMESTAMP)
    @Arg(column="lms_available", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="followup_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="exclude_from_deletion", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    List<ExamRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8060099+01:00", comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ExamRecordResult")
    Optional<ExamRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8070123+01:00", comments="Source Table: exam")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, examRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8070123+01:00", comments="Source Table: exam")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, examRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8080159+01:00", comments="Source Table: exam")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8080159+01:00", comments="Source Table: exam")
    default int insert(ExamRecord row) {
        return MyBatis3Utils.insert(this::insert, row, examRecord, c ->
            c.withMappedColumn(institutionId)
            .withMappedColumn(lmsSetupId)
            .withMappedColumn(externalId)
            .withMappedColumn(owner)
            .withMappedColumn(supporter)
            .withMappedColumn(type)
            .withMappedColumn(quitPassword)
            .withMappedColumn(browserKeys)
            .withMappedColumn(status)
            .withMappedColumn(lmsSebRestriction)
            .withMappedColumn(updating)
            .withMappedColumn(lastupdate)
            .withMappedColumn(active)
            .withMappedColumn(examTemplateId)
            .withMappedColumn(lastModified)
            .withMappedColumn(quizName)
            .withMappedColumn(quizStartTime)
            .withMappedColumn(quizEndTime)
            .withMappedColumn(lmsAvailable)
            .withMappedColumn(followupId)
            .withMappedColumn(excludeFromDeletion)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8080159+01:00", comments="Source Table: exam")
    default int insertSelective(ExamRecord row) {
        return MyBatis3Utils.insert(this::insert, row, examRecord, c ->
            c.withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
            .withMappedColumnWhenPresent(lmsSetupId, row::getLmsSetupId)
            .withMappedColumnWhenPresent(externalId, row::getExternalId)
            .withMappedColumnWhenPresent(owner, row::getOwner)
            .withMappedColumnWhenPresent(supporter, row::getSupporter)
            .withMappedColumnWhenPresent(type, row::getType)
            .withMappedColumnWhenPresent(quitPassword, row::getQuitPassword)
            .withMappedColumnWhenPresent(browserKeys, row::getBrowserKeys)
            .withMappedColumnWhenPresent(status, row::getStatus)
            .withMappedColumnWhenPresent(lmsSebRestriction, row::getLmsSebRestriction)
            .withMappedColumnWhenPresent(updating, row::getUpdating)
            .withMappedColumnWhenPresent(lastupdate, row::getLastupdate)
            .withMappedColumnWhenPresent(active, row::getActive)
            .withMappedColumnWhenPresent(examTemplateId, row::getExamTemplateId)
            .withMappedColumnWhenPresent(lastModified, row::getLastModified)
            .withMappedColumnWhenPresent(quizName, row::getQuizName)
            .withMappedColumnWhenPresent(quizStartTime, row::getQuizStartTime)
            .withMappedColumnWhenPresent(quizEndTime, row::getQuizEndTime)
            .withMappedColumnWhenPresent(lmsAvailable, row::getLmsAvailable)
            .withMappedColumnWhenPresent(followupId, row::getFollowupId)
            .withMappedColumnWhenPresent(excludeFromDeletion, row::getExcludeFromDeletion)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8080159+01:00", comments="Source Table: exam")
    default Optional<ExamRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, examRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8080159+01:00", comments="Source Table: exam")
    default List<ExamRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, examRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8080159+01:00", comments="Source Table: exam")
    default List<ExamRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, examRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8080159+01:00", comments="Source Table: exam")
    default Optional<ExamRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8080159+01:00", comments="Source Table: exam")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, examRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8092035+01:00", comments="Source Table: exam")
    static UpdateDSL updateAllColumns(ExamRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(institutionId).equalTo(row::getInstitutionId)
                .set(lmsSetupId).equalTo(row::getLmsSetupId)
                .set(externalId).equalTo(row::getExternalId)
                .set(owner).equalTo(row::getOwner)
                .set(supporter).equalTo(row::getSupporter)
                .set(type).equalTo(row::getType)
                .set(quitPassword).equalTo(row::getQuitPassword)
                .set(browserKeys).equalTo(row::getBrowserKeys)
                .set(status).equalTo(row::getStatus)
                .set(lmsSebRestriction).equalTo(row::getLmsSebRestriction)
                .set(updating).equalTo(row::getUpdating)
                .set(lastupdate).equalTo(row::getLastupdate)
                .set(active).equalTo(row::getActive)
                .set(examTemplateId).equalTo(row::getExamTemplateId)
                .set(lastModified).equalTo(row::getLastModified)
                .set(quizName).equalTo(row::getQuizName)
                .set(quizStartTime).equalTo(row::getQuizStartTime)
                .set(quizEndTime).equalTo(row::getQuizEndTime)
                .set(lmsAvailable).equalTo(row::getLmsAvailable)
                .set(followupId).equalTo(row::getFollowupId)
                .set(excludeFromDeletion).equalTo(row::getExcludeFromDeletion);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8092035+01:00", comments="Source Table: exam")
    static UpdateDSL updateSelectiveColumns(ExamRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId)
                .set(lmsSetupId).equalToWhenPresent(row::getLmsSetupId)
                .set(externalId).equalToWhenPresent(row::getExternalId)
                .set(owner).equalToWhenPresent(row::getOwner)
                .set(supporter).equalToWhenPresent(row::getSupporter)
                .set(type).equalToWhenPresent(row::getType)
                .set(quitPassword).equalToWhenPresent(row::getQuitPassword)
                .set(browserKeys).equalToWhenPresent(row::getBrowserKeys)
                .set(status).equalToWhenPresent(row::getStatus)
                .set(lmsSebRestriction).equalToWhenPresent(row::getLmsSebRestriction)
                .set(updating).equalToWhenPresent(row::getUpdating)
                .set(lastupdate).equalToWhenPresent(row::getLastupdate)
                .set(active).equalToWhenPresent(row::getActive)
                .set(examTemplateId).equalToWhenPresent(row::getExamTemplateId)
                .set(lastModified).equalToWhenPresent(row::getLastModified)
                .set(quizName).equalToWhenPresent(row::getQuizName)
                .set(quizStartTime).equalToWhenPresent(row::getQuizStartTime)
                .set(quizEndTime).equalToWhenPresent(row::getQuizEndTime)
                .set(lmsAvailable).equalToWhenPresent(row::getLmsAvailable)
                .set(followupId).equalToWhenPresent(row::getFollowupId)
                .set(excludeFromDeletion).equalToWhenPresent(row::getExcludeFromDeletion);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8092035+01:00", comments="Source Table: exam")
    default int updateByPrimaryKey(ExamRecord row) {
        return update(c ->
            c.set(institutionId).equalTo(row::getInstitutionId)
            .set(lmsSetupId).equalTo(row::getLmsSetupId)
            .set(externalId).equalTo(row::getExternalId)
            .set(owner).equalTo(row::getOwner)
            .set(supporter).equalTo(row::getSupporter)
            .set(type).equalTo(row::getType)
            .set(quitPassword).equalTo(row::getQuitPassword)
            .set(browserKeys).equalTo(row::getBrowserKeys)
            .set(status).equalTo(row::getStatus)
            .set(lmsSebRestriction).equalTo(row::getLmsSebRestriction)
            .set(updating).equalTo(row::getUpdating)
            .set(lastupdate).equalTo(row::getLastupdate)
            .set(active).equalTo(row::getActive)
            .set(examTemplateId).equalTo(row::getExamTemplateId)
            .set(lastModified).equalTo(row::getLastModified)
            .set(quizName).equalTo(row::getQuizName)
            .set(quizStartTime).equalTo(row::getQuizStartTime)
            .set(quizEndTime).equalTo(row::getQuizEndTime)
            .set(lmsAvailable).equalTo(row::getLmsAvailable)
            .set(followupId).equalTo(row::getFollowupId)
            .set(excludeFromDeletion).equalTo(row::getExcludeFromDeletion)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8092035+01:00", comments="Source Table: exam")
    default int updateByPrimaryKeySelective(ExamRecord row) {
        return update(c ->
            c.set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .set(lmsSetupId).equalToWhenPresent(row::getLmsSetupId)
            .set(externalId).equalToWhenPresent(row::getExternalId)
            .set(owner).equalToWhenPresent(row::getOwner)
            .set(supporter).equalToWhenPresent(row::getSupporter)
            .set(type).equalToWhenPresent(row::getType)
            .set(quitPassword).equalToWhenPresent(row::getQuitPassword)
            .set(browserKeys).equalToWhenPresent(row::getBrowserKeys)
            .set(status).equalToWhenPresent(row::getStatus)
            .set(lmsSebRestriction).equalToWhenPresent(row::getLmsSebRestriction)
            .set(updating).equalToWhenPresent(row::getUpdating)
            .set(lastupdate).equalToWhenPresent(row::getLastupdate)
            .set(active).equalToWhenPresent(row::getActive)
            .set(examTemplateId).equalToWhenPresent(row::getExamTemplateId)
            .set(lastModified).equalToWhenPresent(row::getLastModified)
            .set(quizName).equalToWhenPresent(row::getQuizName)
            .set(quizStartTime).equalToWhenPresent(row::getQuizStartTime)
            .set(quizEndTime).equalToWhenPresent(row::getQuizEndTime)
            .set(lmsAvailable).equalToWhenPresent(row::getLmsAvailable)
            .set(followupId).equalToWhenPresent(row::getFollowupId)
            .set(excludeFromDeletion).equalToWhenPresent(row::getExcludeFromDeletion)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(examRecord);
    }
}