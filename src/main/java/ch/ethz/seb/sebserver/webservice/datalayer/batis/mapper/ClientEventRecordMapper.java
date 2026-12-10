package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientEventRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ClientEventRecord;
import jakarta.annotation.Generated;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.type.JdbcType;
import org.mybatis.dynamic.sql.BasicColumn;
import org.mybatis.dynamic.sql.dsl.CountDSLCompleter;
import org.mybatis.dynamic.sql.dsl.DeleteDSLCompleter;
import org.mybatis.dynamic.sql.dsl.SelectDSLCompleter;
import org.mybatis.dynamic.sql.dsl.UpdateDSL;
import org.mybatis.dynamic.sql.dsl.UpdateDSLCompleter;
import org.mybatis.dynamic.sql.select.SelectDSL;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;
import org.mybatis.dynamic.sql.util.SqlProviderAdapter;
import org.mybatis.dynamic.sql.util.mybatis3.CommonCountMapper;
import org.mybatis.dynamic.sql.util.mybatis3.CommonDeleteMapper;
import org.mybatis.dynamic.sql.util.mybatis3.CommonInsertMapper;
import org.mybatis.dynamic.sql.util.mybatis3.CommonUpdateMapper;
import org.mybatis.dynamic.sql.util.mybatis3.MyBatis3Utils;

@Mapper
public interface ClientEventRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonInsertMapper<ClientEventRecord>, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    BasicColumn[] selectList = BasicColumn.columnList(id, clientConnectionId, type, clientTime, serverTime, numericValue, text);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ClientEventRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="client_connection_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="type", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="client_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="server_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="numeric_value", javaType=BigDecimal.class, jdbcType=JdbcType.DECIMAL)
    @Arg(column="text", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<ClientEventRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ClientEventRecordResult")
    Optional<ClientEventRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, clientEventRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, clientEventRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    default int insert(ClientEventRecord row) {
        return MyBatis3Utils.insert(this::insert, row, clientEventRecord, c ->
            c.withMappedColumn(id)
            .withMappedColumn(clientConnectionId)
            .withMappedColumn(type)
            .withMappedColumn(clientTime)
            .withMappedColumn(serverTime)
            .withMappedColumn(numericValue)
            .withMappedColumn(text)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    default int insertMultiple(Collection<ClientEventRecord> records) {
        return MyBatis3Utils.insertMultiple(this::insertMultiple, records, clientEventRecord, c ->
            c.withMappedColumn(id)
            .withMappedColumn(clientConnectionId)
            .withMappedColumn(type)
            .withMappedColumn(clientTime)
            .withMappedColumn(serverTime)
            .withMappedColumn(numericValue)
            .withMappedColumn(text)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    default int insertSelective(ClientEventRecord row) {
        return MyBatis3Utils.insert(this::insert, row, clientEventRecord, c ->
            c.withMappedColumnWhenPresent(id, row::getId)
            .withMappedColumnWhenPresent(clientConnectionId, row::getClientConnectionId)
            .withMappedColumnWhenPresent(type, row::getType)
            .withMappedColumnWhenPresent(clientTime, row::getClientTime)
            .withMappedColumnWhenPresent(serverTime, row::getServerTime)
            .withMappedColumnWhenPresent(numericValue, row::getNumericValue)
            .withMappedColumnWhenPresent(text, row::getText)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    default Optional<ClientEventRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, clientEventRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    default List<ClientEventRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, clientEventRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    default List<ClientEventRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, clientEventRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    default Optional<ClientEventRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, clientEventRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8196271+01:00", comments="Source Table: client_event")
    static UpdateDSL updateAllColumns(ClientEventRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(clientConnectionId).equalTo(row::getClientConnectionId)
                .set(type).equalTo(row::getType)
                .set(clientTime).equalTo(row::getClientTime)
                .set(serverTime).equalTo(row::getServerTime)
                .set(numericValue).equalTo(row::getNumericValue)
                .set(text).equalTo(row::getText);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8206285+01:00", comments="Source Table: client_event")
    static UpdateDSL updateSelectiveColumns(ClientEventRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(clientConnectionId).equalToWhenPresent(row::getClientConnectionId)
                .set(type).equalToWhenPresent(row::getType)
                .set(clientTime).equalToWhenPresent(row::getClientTime)
                .set(serverTime).equalToWhenPresent(row::getServerTime)
                .set(numericValue).equalToWhenPresent(row::getNumericValue)
                .set(text).equalToWhenPresent(row::getText);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8206285+01:00", comments="Source Table: client_event")
    default int updateByPrimaryKey(ClientEventRecord row) {
        return update(c ->
            c.set(clientConnectionId).equalTo(row::getClientConnectionId)
            .set(type).equalTo(row::getType)
            .set(clientTime).equalTo(row::getClientTime)
            .set(serverTime).equalTo(row::getServerTime)
            .set(numericValue).equalTo(row::getNumericValue)
            .set(text).equalTo(row::getText)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8206285+01:00", comments="Source Table: client_event")
    default int updateByPrimaryKeySelective(ClientEventRecord row) {
        return update(c ->
            c.set(clientConnectionId).equalToWhenPresent(row::getClientConnectionId)
            .set(type).equalToWhenPresent(row::getType)
            .set(clientTime).equalToWhenPresent(row::getClientTime)
            .set(serverTime).equalToWhenPresent(row::getServerTime)
            .set(numericValue).equalToWhenPresent(row::getNumericValue)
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
                        .from(clientEventRecord);
    }
}