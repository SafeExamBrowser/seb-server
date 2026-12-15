package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.FeaturePrivilegeRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.FeaturePrivilegeRecord;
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
public interface FeaturePrivilegeRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    BasicColumn[] selectList = BasicColumn.columnList(id, featureId, userUuid);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<FeaturePrivilegeRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="FeaturePrivilegeRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="feature_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="user_uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<FeaturePrivilegeRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("FeaturePrivilegeRecordResult")
    Optional<FeaturePrivilegeRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, featurePrivilegeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, featurePrivilegeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    default int insert(FeaturePrivilegeRecord row) {
        return MyBatis3Utils.insert(this::insert, row, featurePrivilegeRecord, c ->
            c.withMappedColumn(featureId)
            .withMappedColumn(userUuid)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    default int insertSelective(FeaturePrivilegeRecord row) {
        return MyBatis3Utils.insert(this::insert, row, featurePrivilegeRecord, c ->
            c.withMappedColumnWhenPresent(featureId, row::getFeatureId)
            .withMappedColumnWhenPresent(userUuid, row::getUserUuid)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    default Optional<FeaturePrivilegeRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, featurePrivilegeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    default List<FeaturePrivilegeRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, featurePrivilegeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    default List<FeaturePrivilegeRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, featurePrivilegeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    default Optional<FeaturePrivilegeRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, featurePrivilegeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    static UpdateDSL updateAllColumns(FeaturePrivilegeRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(featureId).equalTo(row::getFeatureId)
                .set(userUuid).equalTo(row::getUserUuid);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    static UpdateDSL updateSelectiveColumns(FeaturePrivilegeRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(featureId).equalToWhenPresent(row::getFeatureId)
                .set(userUuid).equalToWhenPresent(row::getUserUuid);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    default int updateByPrimaryKey(FeaturePrivilegeRecord row) {
        return update(c ->
            c.set(featureId).equalTo(row::getFeatureId)
            .set(userUuid).equalTo(row::getUserUuid)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.848785+01:00", comments="Source Table: feature_privilege")
    default int updateByPrimaryKeySelective(FeaturePrivilegeRecord row) {
        return update(c ->
            c.set(featureId).equalToWhenPresent(row::getFeatureId)
            .set(userUuid).equalToWhenPresent(row::getUserUuid)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(featurePrivilegeRecord);
    }
}