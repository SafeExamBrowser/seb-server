package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.OrientationRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.OrientationRecord;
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
public interface OrientationRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    BasicColumn[] selectList = BasicColumn.columnList(id, configAttributeId, templateId, viewId, groupId, xPosition, yPosition, width, height, title);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7950116+01:00", comments="Source Table: orientation")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<OrientationRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7950116+01:00", comments="Source Table: orientation")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="OrientationRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="config_attribute_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="template_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="view_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="group_id", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="x_position", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="y_position", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="width", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="height", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="title", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<OrientationRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("OrientationRecordResult")
    Optional<OrientationRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, orientationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, orientationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    default int insert(OrientationRecord row) {
        return MyBatis3Utils.insert(this::insert, row, orientationRecord, c ->
            c.withMappedColumn(configAttributeId)
            .withMappedColumn(templateId)
            .withMappedColumn(viewId)
            .withMappedColumn(groupId)
            .withMappedColumn(xPosition)
            .withMappedColumn(yPosition)
            .withMappedColumn(width)
            .withMappedColumn(height)
            .withMappedColumn(title)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    default int insertSelective(OrientationRecord row) {
        return MyBatis3Utils.insert(this::insert, row, orientationRecord, c ->
            c.withMappedColumnWhenPresent(configAttributeId, row::getConfigAttributeId)
            .withMappedColumnWhenPresent(templateId, row::getTemplateId)
            .withMappedColumnWhenPresent(viewId, row::getViewId)
            .withMappedColumnWhenPresent(groupId, row::getGroupId)
            .withMappedColumnWhenPresent(xPosition, row::getxPosition)
            .withMappedColumnWhenPresent(yPosition, row::getyPosition)
            .withMappedColumnWhenPresent(width, row::getWidth)
            .withMappedColumnWhenPresent(height, row::getHeight)
            .withMappedColumnWhenPresent(title, row::getTitle)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    default Optional<OrientationRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, orientationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    default List<OrientationRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, orientationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    default List<OrientationRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, orientationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    default Optional<OrientationRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, orientationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    static UpdateDSL updateAllColumns(OrientationRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(configAttributeId).equalTo(row::getConfigAttributeId)
                .set(templateId).equalTo(row::getTemplateId)
                .set(viewId).equalTo(row::getViewId)
                .set(groupId).equalTo(row::getGroupId)
                .set(xPosition).equalTo(row::getxPosition)
                .set(yPosition).equalTo(row::getyPosition)
                .set(width).equalTo(row::getWidth)
                .set(height).equalTo(row::getHeight)
                .set(title).equalTo(row::getTitle);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    static UpdateDSL updateSelectiveColumns(OrientationRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(configAttributeId).equalToWhenPresent(row::getConfigAttributeId)
                .set(templateId).equalToWhenPresent(row::getTemplateId)
                .set(viewId).equalToWhenPresent(row::getViewId)
                .set(groupId).equalToWhenPresent(row::getGroupId)
                .set(xPosition).equalToWhenPresent(row::getxPosition)
                .set(yPosition).equalToWhenPresent(row::getyPosition)
                .set(width).equalToWhenPresent(row::getWidth)
                .set(height).equalToWhenPresent(row::getHeight)
                .set(title).equalToWhenPresent(row::getTitle);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.7960103+01:00", comments="Source Table: orientation")
    default int updateByPrimaryKey(OrientationRecord row) {
        return update(c ->
            c.set(configAttributeId).equalTo(row::getConfigAttributeId)
            .set(templateId).equalTo(row::getTemplateId)
            .set(viewId).equalTo(row::getViewId)
            .set(groupId).equalTo(row::getGroupId)
            .set(xPosition).equalTo(row::getxPosition)
            .set(yPosition).equalTo(row::getyPosition)
            .set(width).equalTo(row::getWidth)
            .set(height).equalTo(row::getHeight)
            .set(title).equalTo(row::getTitle)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.797009+01:00", comments="Source Table: orientation")
    default int updateByPrimaryKeySelective(OrientationRecord row) {
        return update(c ->
            c.set(configAttributeId).equalToWhenPresent(row::getConfigAttributeId)
            .set(templateId).equalToWhenPresent(row::getTemplateId)
            .set(viewId).equalToWhenPresent(row::getViewId)
            .set(groupId).equalToWhenPresent(row::getGroupId)
            .set(xPosition).equalToWhenPresent(row::getxPosition)
            .set(yPosition).equalToWhenPresent(row::getyPosition)
            .set(width).equalToWhenPresent(row::getWidth)
            .set(height).equalToWhenPresent(row::getHeight)
            .set(title).equalToWhenPresent(row::getTitle)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(orientationRecord);
    }
}