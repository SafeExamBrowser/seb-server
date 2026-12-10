package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientNotificationRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ClientNotificationRecord;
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
public interface ClientNotificationRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    BasicColumn[] selectList = BasicColumn.columnList(id, clientConnectionId, eventType, notificationType, value, text);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ClientNotificationRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ClientNotificationRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="client_connection_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="event_type", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="notification_type", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="value", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="text", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<ClientNotificationRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ClientNotificationRecordResult")
    Optional<ClientNotificationRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, clientNotificationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, clientNotificationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    default int insert(ClientNotificationRecord row) {
        return MyBatis3Utils.insert(this::insert, row, clientNotificationRecord, c ->
            c.withMappedColumn(clientConnectionId)
            .withMappedColumn(eventType)
            .withMappedColumn(notificationType)
            .withMappedColumn(value)
            .withMappedColumn(text)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    default int insertSelective(ClientNotificationRecord row) {
        return MyBatis3Utils.insert(this::insert, row, clientNotificationRecord, c ->
            c.withMappedColumnWhenPresent(clientConnectionId, row::getClientConnectionId)
            .withMappedColumnWhenPresent(eventType, row::getEventType)
            .withMappedColumnWhenPresent(notificationType, row::getNotificationType)
            .withMappedColumnWhenPresent(value, row::getValue)
            .withMappedColumnWhenPresent(text, row::getText)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    default Optional<ClientNotificationRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, clientNotificationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    default List<ClientNotificationRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, clientNotificationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    default List<ClientNotificationRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, clientNotificationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    default Optional<ClientNotificationRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, clientNotificationRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    static UpdateDSL updateAllColumns(ClientNotificationRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(clientConnectionId).equalTo(row::getClientConnectionId)
                .set(eventType).equalTo(row::getEventType)
                .set(notificationType).equalTo(row::getNotificationType)
                .set(value).equalTo(row::getValue)
                .set(text).equalTo(row::getText);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    static UpdateDSL updateSelectiveColumns(ClientNotificationRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(clientConnectionId).equalToWhenPresent(row::getClientConnectionId)
                .set(eventType).equalToWhenPresent(row::getEventType)
                .set(notificationType).equalToWhenPresent(row::getNotificationType)
                .set(value).equalToWhenPresent(row::getValue)
                .set(text).equalToWhenPresent(row::getText);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    default int updateByPrimaryKey(ClientNotificationRecord row) {
        return update(c ->
            c.set(clientConnectionId).equalTo(row::getClientConnectionId)
            .set(eventType).equalTo(row::getEventType)
            .set(notificationType).equalTo(row::getNotificationType)
            .set(value).equalTo(row::getValue)
            .set(text).equalTo(row::getText)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8447842+01:00", comments="Source Table: client_notification")
    default int updateByPrimaryKeySelective(ClientNotificationRecord row) {
        return update(c ->
            c.set(clientConnectionId).equalToWhenPresent(row::getClientConnectionId)
            .set(eventType).equalToWhenPresent(row::getEventType)
            .set(notificationType).equalToWhenPresent(row::getNotificationType)
            .set(value).equalToWhenPresent(row::getValue)
            .set(text).equalToWhenPresent(row::getText)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(clientNotificationRecord);
    }
}