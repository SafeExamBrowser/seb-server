package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.IndicatorRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.IndicatorRecord;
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
public interface IndicatorRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source Table: indicator")
    BasicColumn[] selectList = BasicColumn.columnList(id, examId, type, name, color, icon, tags);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source Table: indicator")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<IndicatorRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source Table: indicator")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="IndicatorRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="exam_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="color", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="icon", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="tags", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<IndicatorRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source Table: indicator")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("IndicatorRecordResult")
    Optional<IndicatorRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source Table: indicator")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, indicatorRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source Table: indicator")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, indicatorRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source Table: indicator")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source Table: indicator")
    default int insert(IndicatorRecord row) {
        return MyBatis3Utils.insert(this::insert, row, indicatorRecord, c ->
            c.withMappedColumn(examId)
            .withMappedColumn(type)
            .withMappedColumn(name)
            .withMappedColumn(color)
            .withMappedColumn(icon)
            .withMappedColumn(tags)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source Table: indicator")
    default int insertSelective(IndicatorRecord row) {
        return MyBatis3Utils.insert(this::insert, row, indicatorRecord, c ->
            c.withMappedColumnWhenPresent(examId, row::getExamId)
            .withMappedColumnWhenPresent(type, row::getType)
            .withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(color, row::getColor)
            .withMappedColumnWhenPresent(icon, row::getIcon)
            .withMappedColumnWhenPresent(tags, row::getTags)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source Table: indicator")
    default Optional<IndicatorRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, indicatorRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source Table: indicator")
    default List<IndicatorRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, indicatorRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source Table: indicator")
    default List<IndicatorRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, indicatorRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.824753+01:00", comments="Source Table: indicator")
    default Optional<IndicatorRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8257538+01:00", comments="Source Table: indicator")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, indicatorRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8257538+01:00", comments="Source Table: indicator")
    static UpdateDSL updateAllColumns(IndicatorRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(examId).equalTo(row::getExamId)
                .set(type).equalTo(row::getType)
                .set(name).equalTo(row::getName)
                .set(color).equalTo(row::getColor)
                .set(icon).equalTo(row::getIcon)
                .set(tags).equalTo(row::getTags);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8257538+01:00", comments="Source Table: indicator")
    static UpdateDSL updateSelectiveColumns(IndicatorRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(examId).equalToWhenPresent(row::getExamId)
                .set(type).equalToWhenPresent(row::getType)
                .set(name).equalToWhenPresent(row::getName)
                .set(color).equalToWhenPresent(row::getColor)
                .set(icon).equalToWhenPresent(row::getIcon)
                .set(tags).equalToWhenPresent(row::getTags);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8257538+01:00", comments="Source Table: indicator")
    default int updateByPrimaryKey(IndicatorRecord row) {
        return update(c ->
            c.set(examId).equalTo(row::getExamId)
            .set(type).equalTo(row::getType)
            .set(name).equalTo(row::getName)
            .set(color).equalTo(row::getColor)
            .set(icon).equalTo(row::getIcon)
            .set(tags).equalTo(row::getTags)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8257538+01:00", comments="Source Table: indicator")
    default int updateByPrimaryKeySelective(IndicatorRecord row) {
        return update(c ->
            c.set(examId).equalToWhenPresent(row::getExamId)
            .set(type).equalToWhenPresent(row::getType)
            .set(name).equalToWhenPresent(row::getName)
            .set(color).equalToWhenPresent(row::getColor)
            .set(icon).equalToWhenPresent(row::getIcon)
            .set(tags).equalToWhenPresent(row::getTags)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(indicatorRecord);
    }
}