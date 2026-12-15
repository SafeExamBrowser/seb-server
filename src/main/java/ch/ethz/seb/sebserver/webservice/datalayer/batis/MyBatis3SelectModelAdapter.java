/*
 * Copyright (c) 2026 ETH Zürich, Educational Development and Technology (LET)
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sebserver.webservice.datalayer.batis;

import java.util.Objects;
import java.util.function.Function;

import org.mybatis.dynamic.sql.render.RenderingStrategies;
import org.mybatis.dynamic.sql.select.SelectModel;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;

/** Drop-in replacement for org.mybatis.dynamic.sql.select.MyBatis3SelectModelAdapter which was removed in
 * mybatis-dynamic-sql 2.0.0 (along with SelectDSL.selectDistinctWithMapper/selectWithMapper).
 * <p>
 * This keeps the generated mapper methods of the form:
 *
 * <pre>
 * default QueryExpressionDSL&lt;MyBatis3SelectModelAdapter&lt;List&lt;Long&gt;&gt;&gt; selectIdsByExample() {
 *     return SelectDSL.selectDistinct(selectModel -&gt; MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
 *                     .from(exam);
 * }
 * </pre>
 *
 * and therefore every existing {@code mapper.selectIdsByExample().where(...).build().execute()} call site working
 * unchanged after the mybatis-generator-core / mybatis-dynamic-sql 2.0.0 upgrade. See
 * ch.ethz.seb.sebserver.gen.AdditionalMapperMethodsPlugin in the seb-server-code-gen project. */
public final class MyBatis3SelectModelAdapter<R> {

    private final SelectModel selectModel;
    private final Function<SelectStatementProvider, R> mapperMethod;

    private MyBatis3SelectModelAdapter(
            final SelectModel selectModel,
            final Function<SelectStatementProvider, R> mapperMethod) {

        this.selectModel = Objects.requireNonNull(selectModel);
        this.mapperMethod = Objects.requireNonNull(mapperMethod);
    }

    public R execute() {
        return this.mapperMethod.apply(this.selectModel.render(RenderingStrategies.MYBATIS3));
    }

    public static <R> MyBatis3SelectModelAdapter<R> of(
            final SelectModel selectModel,
            final Function<SelectStatementProvider, R> mapperMethod) {

        return new MyBatis3SelectModelAdapter<>(selectModel, mapperMethod);
    }
}
