package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ViewRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ViewRecord;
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
public interface ViewRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7910159+01:00", comments="Source Table: view")
    BasicColumn[] selectList = BasicColumn.columnList(id, name, columns, position, templateId);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7900094+01:00", comments="Source Table: view")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ViewRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7910159+01:00", comments="Source Table: view")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ViewRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="columns", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="position", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="template_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<ViewRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7910159+01:00", comments="Source Table: view")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ViewRecordResult")
    Optional<ViewRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7910159+01:00", comments="Source Table: view")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, viewRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7910159+01:00", comments="Source Table: view")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, viewRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7910159+01:00", comments="Source Table: view")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7910159+01:00", comments="Source Table: view")
    default int insert(ViewRecord row) {
        return MyBatis3Utils.insert(this::insert, row, viewRecord, c ->
            c.withMappedColumn(name)
            .withMappedColumn(columns)
            .withMappedColumn(position)
            .withMappedColumn(templateId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7910159+01:00", comments="Source Table: view")
    default int insertSelective(ViewRecord row) {
        return MyBatis3Utils.insert(this::insert, row, viewRecord, c ->
            c.withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(columns, row::getColumns)
            .withMappedColumnWhenPresent(position, row::getPosition)
            .withMappedColumnWhenPresent(templateId, row::getTemplateId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7910159+01:00", comments="Source Table: view")
    default Optional<ViewRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, viewRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7920088+01:00", comments="Source Table: view")
    default List<ViewRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, viewRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7920088+01:00", comments="Source Table: view")
    default List<ViewRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, viewRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7920088+01:00", comments="Source Table: view")
    default Optional<ViewRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7920088+01:00", comments="Source Table: view")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, viewRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7920088+01:00", comments="Source Table: view")
    static UpdateDSL updateAllColumns(ViewRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(name).equalTo(row::getName)
                .set(columns).equalTo(row::getColumns)
                .set(position).equalTo(row::getPosition)
                .set(templateId).equalTo(row::getTemplateId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7920088+01:00", comments="Source Table: view")
    static UpdateDSL updateSelectiveColumns(ViewRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(name).equalToWhenPresent(row::getName)
                .set(columns).equalToWhenPresent(row::getColumns)
                .set(position).equalToWhenPresent(row::getPosition)
                .set(templateId).equalToWhenPresent(row::getTemplateId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.79301+01:00", comments="Source Table: view")
    default int updateByPrimaryKey(ViewRecord row) {
        return update(c ->
            c.set(name).equalTo(row::getName)
            .set(columns).equalTo(row::getColumns)
            .set(position).equalTo(row::getPosition)
            .set(templateId).equalTo(row::getTemplateId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.79301+01:00", comments="Source Table: view")
    default int updateByPrimaryKeySelective(ViewRecord row) {
        return update(c ->
            c.set(name).equalToWhenPresent(row::getName)
            .set(columns).equalToWhenPresent(row::getColumns)
            .set(position).equalToWhenPresent(row::getPosition)
            .set(templateId).equalToWhenPresent(row::getTemplateId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(viewRecord);
    }
}