package ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper;

import static ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientIndicatorRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.model.ClientIndicatorRecord;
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
public interface ClientIndicatorRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    BasicColumn[] selectList = BasicColumn.columnList(id, clientConnectionId, type, value);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="row.id", before=false, resultType=Long.class)
    int insert(InsertStatementProvider<ClientIndicatorRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ClientIndicatorRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="client_connection_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="type", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="value", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<ClientIndicatorRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ClientIndicatorRecordResult")
    Optional<ClientIndicatorRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, clientIndicatorRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, clientIndicatorRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    default int insert(ClientIndicatorRecord row) {
        return MyBatis3Utils.insert(this::insert, row, clientIndicatorRecord, c ->
            c.withMappedColumn(clientConnectionId)
            .withMappedColumn(type)
            .withMappedColumn(value)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    default int insertSelective(ClientIndicatorRecord row) {
        return MyBatis3Utils.insert(this::insert, row, clientIndicatorRecord, c ->
            c.withMappedColumnWhenPresent(clientConnectionId, row::getClientConnectionId)
            .withMappedColumnWhenPresent(type, row::getType)
            .withMappedColumnWhenPresent(value, row::getValue)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    default Optional<ClientIndicatorRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, clientIndicatorRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    default List<ClientIndicatorRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, clientIndicatorRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    default List<ClientIndicatorRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, clientIndicatorRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    default Optional<ClientIndicatorRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, clientIndicatorRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    static UpdateDSL updateAllColumns(ClientIndicatorRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(clientConnectionId).equalTo(row::getClientConnectionId)
                .set(type).equalTo(row::getType)
                .set(value).equalTo(row::getValue);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    static UpdateDSL updateSelectiveColumns(ClientIndicatorRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(clientConnectionId).equalToWhenPresent(row::getClientConnectionId)
                .set(type).equalToWhenPresent(row::getType)
                .set(value).equalToWhenPresent(row::getValue);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    default int updateByPrimaryKey(ClientIndicatorRecord row) {
        return update(c ->
            c.set(clientConnectionId).equalTo(row::getClientConnectionId)
            .set(type).equalTo(row::getType)
            .set(value).equalTo(row::getValue)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T10:20:39.8437866+01:00", comments="Source Table: client_indicator")
    default int updateByPrimaryKeySelective(ClientIndicatorRecord row) {
        return update(c ->
            c.set(clientConnectionId).equalToWhenPresent(row::getClientConnectionId)
            .set(type).equalToWhenPresent(row::getType)
            .set(value).equalToWhenPresent(row::getValue)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator",comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(clientIndicatorRecord);
    }
}