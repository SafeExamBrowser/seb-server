/*
 * Copyright (c) 2018 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.datalayer.batis;

import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import java.util.Collection;

import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.ResultType;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.type.JdbcType;
import org.mybatis.dynamic.sql.select.QueryExpressionDSL;
import org.mybatis.dynamic.sql.select.SelectDSL;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;
import org.mybatis.dynamic.sql.util.SqlProviderAdapter;

import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientConnectionRecordDynamicSqlSupport;
import ch.ethz.seb.sebserver.webservice.datalayer.batis.mapper.ClientEventRecordDynamicSqlSupport;

@Mapper
public interface ClientEventExtensionMapper {

    @SelectProvider(type = SqlProviderAdapter.class, method = "select")
    Long num(SelectStatementProvider selectStatement);


    @SelectProvider(type = SqlProviderAdapter.class, method = "select")
    @ResultType(ClientEventExtensionMapper.ConnectionEventJoinRecord.class)
    @ConstructorArgs({
            @Arg(column = "id", javaType = Long.class, jdbcType = JdbcType.BIGINT, id = true),
            @Arg(column = "connection_id", javaType = Long.class, jdbcType = JdbcType.BIGINT),
            @Arg(column = "type", javaType = Integer.class, jdbcType = JdbcType.INTEGER),
            @Arg(column = "client_time", javaType = Long.class, jdbcType = JdbcType.BIGINT),
            @Arg(column = "server_time", javaType = Long.class, jdbcType = JdbcType.BIGINT),
            @Arg(column = "numeric_value", javaType = Double.class, jdbcType = JdbcType.DECIMAL),
            @Arg(column = "text", javaType = String.class, jdbcType = JdbcType.VARCHAR),

            @Arg(column = "institution_id", javaType = Long.class, jdbcType = JdbcType.BIGINT),
            @Arg(column = "exam_id", javaType = Long.class, jdbcType = JdbcType.BIGINT),
            @Arg(column = "exam_user_session_identifier", javaType = String.class, jdbcType = JdbcType.VARCHAR)
    })
    Collection<ConnectionEventJoinRecord> selectMany(SelectStatementProvider select);

    default QueryExpressionDSL<MyBatis3SelectModelAdapter<Collection<ConnectionEventJoinRecord>>>.JoinSpecificationFinisher selectByExample() {
        return SelectDSL.select(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectMany),

                ClientEventRecordDynamicSqlSupport.id,
                ClientEventRecordDynamicSqlSupport.clientConnectionId.as("connection_id"),
                ClientEventRecordDynamicSqlSupport.type,
                ClientEventRecordDynamicSqlSupport.clientTime.as("client_time"),
                ClientEventRecordDynamicSqlSupport.serverTime.as("server_time"),
                ClientEventRecordDynamicSqlSupport.numericValue.as("numeric_value"),
                ClientEventRecordDynamicSqlSupport.text,

                ClientConnectionRecordDynamicSqlSupport.institutionId.as("institution_id"),
                ClientConnectionRecordDynamicSqlSupport.examId.as("exam_id"),
                ClientConnectionRecordDynamicSqlSupport.examUserSessionId.as("exam_user_session_identifier"))

                .from(ClientEventRecordDynamicSqlSupport.clientEventRecord)

                .join(ClientConnectionRecordDynamicSqlSupport.clientConnectionRecord)
                .on(
                        ClientEventRecordDynamicSqlSupport.clientEventRecord.clientConnectionId,
                        isEqualTo(ClientConnectionRecordDynamicSqlSupport.clientConnectionRecord.id));
    }

    record ConnectionEventJoinRecord(
            Long id, Long connection_id, Integer type, Long client_time, Long server_time,
            Double numeric_value, String text, Long institution_id, Long exam_id,
            String exam_user_session_identifier) {

    }

}
