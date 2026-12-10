package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ThresholdRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ThresholdRecord;
import jakarta.annotation.Generated;
import java.math.BigDecimal;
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
public interface ThresholdRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    BasicColumn[] selectList = BasicColumn.columnList(id, indicatorId, value, color, icon);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ThresholdRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ThresholdRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="indicator_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="value", javaType=BigDecimal.class, jdbcType=JdbcType.DECIMAL)
    @Arg(column="color", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="icon", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<ThresholdRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ThresholdRecordResult")
    Optional<ThresholdRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, thresholdRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, thresholdRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    default int insert(ThresholdRecord row) {
        return MyBatis3Utils.insert(this::insert, row, thresholdRecord, c ->
            c.withMappedColumn(indicatorId)
            .withMappedColumn(value)
            .withMappedColumn(color)
            .withMappedColumn(icon)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    default int insertSelective(ThresholdRecord row) {
        return MyBatis3Utils.insert(this::insert, row, thresholdRecord, c ->
            c.withMappedColumnWhenPresent(indicatorId, row::getIndicatorId)
            .withMappedColumnWhenPresent(value, row::getValue)
            .withMappedColumnWhenPresent(color, row::getColor)
            .withMappedColumnWhenPresent(icon, row::getIcon)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    default Optional<ThresholdRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, thresholdRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    default List<ThresholdRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, thresholdRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    default List<ThresholdRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, thresholdRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    default Optional<ThresholdRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, thresholdRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    static UpdateDSL updateAllColumns(ThresholdRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(indicatorId).equalTo(row::getIndicatorId)
                .set(value).equalTo(row::getValue)
                .set(color).equalTo(row::getColor)
                .set(icon).equalTo(row::getIcon);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    static UpdateDSL updateSelectiveColumns(ThresholdRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(indicatorId).equalToWhenPresent(row::getIndicatorId)
                .set(value).equalToWhenPresent(row::getValue)
                .set(color).equalToWhenPresent(row::getColor)
                .set(icon).equalToWhenPresent(row::getIcon);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    default int updateByPrimaryKey(ThresholdRecord row) {
        return update(c ->
            c.set(indicatorId).equalTo(row::getIndicatorId)
            .set(value).equalTo(row::getValue)
            .set(color).equalTo(row::getColor)
            .set(icon).equalTo(row::getIcon)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8267541+01:00", comments="Source Table: threshold")
    default int updateByPrimaryKeySelective(ThresholdRecord row) {
        return update(c ->
            c.set(indicatorId).equalToWhenPresent(row::getIndicatorId)
            .set(value).equalToWhenPresent(row::getValue)
            .set(color).equalToWhenPresent(row::getColor)
            .set(icon).equalToWhenPresent(row::getIcon)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(thresholdRecord);
    }
}