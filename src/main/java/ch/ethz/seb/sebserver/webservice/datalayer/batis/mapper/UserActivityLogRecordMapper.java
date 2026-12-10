package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.UserActivityLogRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.UserActivityLogRecord;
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
public interface UserActivityLogRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    BasicColumn[] selectList = BasicColumn.columnList(id, userUuid, timestamp, activityType, entityType, entityId, message);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<UserActivityLogRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="UserActivityLogRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="user_uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="timestamp", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="activity_type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="entity_type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="entity_id", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="message", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<UserActivityLogRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("UserActivityLogRecordResult")
    Optional<UserActivityLogRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, userActivityLogRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, userActivityLogRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    default int insert(UserActivityLogRecord row) {
        return MyBatis3Utils.insert(this::insert, row, userActivityLogRecord, c ->
            c.withMappedColumn(userUuid)
            .withMappedColumn(timestamp)
            .withMappedColumn(activityType)
            .withMappedColumn(entityType)
            .withMappedColumn(entityId)
            .withMappedColumn(message)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    default int insertSelective(UserActivityLogRecord row) {
        return MyBatis3Utils.insert(this::insert, row, userActivityLogRecord, c ->
            c.withMappedColumnWhenPresent(userUuid, row::getUserUuid)
            .withMappedColumnWhenPresent(timestamp, row::getTimestamp)
            .withMappedColumnWhenPresent(activityType, row::getActivityType)
            .withMappedColumnWhenPresent(entityType, row::getEntityType)
            .withMappedColumnWhenPresent(entityId, row::getEntityId)
            .withMappedColumnWhenPresent(message, row::getMessage)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    default Optional<UserActivityLogRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, userActivityLogRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    default List<UserActivityLogRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, userActivityLogRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    default List<UserActivityLogRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, userActivityLogRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    default Optional<UserActivityLogRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, userActivityLogRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    static UpdateDSL updateAllColumns(UserActivityLogRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(userUuid).equalTo(row::getUserUuid)
                .set(timestamp).equalTo(row::getTimestamp)
                .set(activityType).equalTo(row::getActivityType)
                .set(entityType).equalTo(row::getEntityType)
                .set(entityId).equalTo(row::getEntityId)
                .set(message).equalTo(row::getMessage);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    static UpdateDSL updateSelectiveColumns(UserActivityLogRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(userUuid).equalToWhenPresent(row::getUserUuid)
                .set(timestamp).equalToWhenPresent(row::getTimestamp)
                .set(activityType).equalToWhenPresent(row::getActivityType)
                .set(entityType).equalToWhenPresent(row::getEntityType)
                .set(entityId).equalToWhenPresent(row::getEntityId)
                .set(message).equalToWhenPresent(row::getMessage);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    default int updateByPrimaryKey(UserActivityLogRecord row) {
        return update(c ->
            c.set(userUuid).equalTo(row::getUserUuid)
            .set(timestamp).equalTo(row::getTimestamp)
            .set(activityType).equalTo(row::getActivityType)
            .set(entityType).equalTo(row::getEntityType)
            .set(entityId).equalTo(row::getEntityId)
            .set(message).equalTo(row::getMessage)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8347532+01:00", comments="Source Table: user_activity_log")
    default int updateByPrimaryKeySelective(UserActivityLogRecord row) {
        return update(c ->
            c.set(userUuid).equalToWhenPresent(row::getUserUuid)
            .set(timestamp).equalToWhenPresent(row::getTimestamp)
            .set(activityType).equalToWhenPresent(row::getActivityType)
            .set(entityType).equalToWhenPresent(row::getEntityType)
            .set(entityId).equalToWhenPresent(row::getEntityId)
            .set(message).equalToWhenPresent(row::getMessage)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(userActivityLogRecord);
    }
}