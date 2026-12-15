package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.InstitutionRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.InstitutionRecord;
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
public interface InstitutionRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    BasicColumn[] selectList = BasicColumn.columnList(id, name, urlSuffix, themeName, active, logoImage);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<InstitutionRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="InstitutionRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="url_suffix", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="theme_name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="active", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="logo_image", javaType=String.class, jdbcType=JdbcType.CLOB)
    List<InstitutionRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("InstitutionRecordResult")
    Optional<InstitutionRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, institutionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, institutionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    default int insert(InstitutionRecord row) {
        return MyBatis3Utils.insert(this::insert, row, institutionRecord, c ->
            c.withMappedColumn(name)
            .withMappedColumn(urlSuffix)
            .withMappedColumn(themeName)
            .withMappedColumn(active)
            .withMappedColumn(logoImage)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    default int insertSelective(InstitutionRecord row) {
        return MyBatis3Utils.insert(this::insert, row, institutionRecord, c ->
            c.withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(urlSuffix, row::getUrlSuffix)
            .withMappedColumnWhenPresent(themeName, row::getThemeName)
            .withMappedColumnWhenPresent(active, row::getActive)
            .withMappedColumnWhenPresent(logoImage, row::getLogoImage)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    default Optional<InstitutionRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, institutionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    default List<InstitutionRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, institutionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    default List<InstitutionRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, institutionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    default Optional<InstitutionRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, institutionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8277529+01:00", comments="Source Table: institution")
    static UpdateDSL updateAllColumns(InstitutionRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(name).equalTo(row::getName)
                .set(urlSuffix).equalTo(row::getUrlSuffix)
                .set(themeName).equalTo(row::getThemeName)
                .set(active).equalTo(row::getActive)
                .set(logoImage).equalTo(row::getLogoImage);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source Table: institution")
    static UpdateDSL updateSelectiveColumns(InstitutionRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(name).equalToWhenPresent(row::getName)
                .set(urlSuffix).equalToWhenPresent(row::getUrlSuffix)
                .set(themeName).equalToWhenPresent(row::getThemeName)
                .set(active).equalToWhenPresent(row::getActive)
                .set(logoImage).equalToWhenPresent(row::getLogoImage);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source Table: institution")
    default int updateByPrimaryKey(InstitutionRecord row) {
        return update(c ->
            c.set(name).equalTo(row::getName)
            .set(urlSuffix).equalTo(row::getUrlSuffix)
            .set(themeName).equalTo(row::getThemeName)
            .set(active).equalTo(row::getActive)
            .set(logoImage).equalTo(row::getLogoImage)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8287533+01:00", comments="Source Table: institution")
    default int updateByPrimaryKeySelective(InstitutionRecord row) {
        return update(c ->
            c.set(name).equalToWhenPresent(row::getName)
            .set(urlSuffix).equalToWhenPresent(row::getUrlSuffix)
            .set(themeName).equalToWhenPresent(row::getThemeName)
            .set(active).equalToWhenPresent(row::getActive)
            .set(logoImage).equalToWhenPresent(row::getLogoImage)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(institutionRecord);
    }
}