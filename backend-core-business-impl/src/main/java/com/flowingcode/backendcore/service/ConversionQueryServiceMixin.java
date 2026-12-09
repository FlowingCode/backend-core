/*-
 * #%L
 * Commons Backend - Business Implementations
 * %%
 * Copyright (C) 2020 - 2021 Flowing Code
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */
package com.flowingcode.backendcore.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;

import com.flowingcode.backendcore.dao.QueryDao;
import com.flowingcode.backendcore.model.QuerySpec;
import com.flowingcode.backendcore.model.filter.BaseFilter;
import com.flowingcode.backendcore.service.QueryService;

/**
 * A special kind of service that allows entities querying
 * 
 * @author mlopez
 * @author jgodoy
 *
 * @param <B> The type of the business layer entity
 * @param <P> The type of the persistence layer entity
 * @param <K> The type of the entity identifier 
 */
public interface ConversionQueryServiceMixin<B, P, K> extends QueryService<B, K>, BusinessConversionSupport<B, P> {

	QueryDao<P, K> getQueryDao();

	@Transactional(value = TxType.REQUIRED, rollbackOn = Exception.class)
	@Override
	default Optional<B> findById(K id) {
		return Optional.ofNullable(id).flatMap(getQueryDao()::findById).map(this::convertToBusiness);
	}

	@Transactional(value = TxType.REQUIRED, rollbackOn = Exception.class)
	@Override
	default List<B> findAll() {
		return getQueryDao().findAll().stream().map(this::convertToBusiness).collect(Collectors.toList());
	}

	/**
	 * @deprecated Use {@link #filter(BaseFilter)} with a {@link BaseFilter} subclass.
	 */
	@Deprecated(since = "1.2.0", forRemoval = false)
	@Transactional(value = TxType.REQUIRED, rollbackOn = Exception.class)
	@Override
	default List<B> filter(QuerySpec filter) {
		return getQueryDao().filter(filter).stream().map(this::convertToBusiness).collect(Collectors.toList());
	}

	/**
	 * @deprecated Use {@link #filterWithSingleResult(BaseFilter)} with a {@link BaseFilter} subclass.
	 */
	@Deprecated(since = "1.2.0", forRemoval = false)
	@Transactional(value = TxType.REQUIRED, rollbackOn = Exception.class)
	@Override
	default Optional<B> filterWithSingleResult(QuerySpec filter) {
		return getQueryDao().filterWithSingleResult(filter).map(this::convertToBusiness);
	}

	/**
	 * @deprecated Use {@link #count(BaseFilter)} with a {@link BaseFilter} subclass.
	 */
	@Deprecated(since = "1.2.0", forRemoval = false)
	@Transactional(value = TxType.REQUIRED, rollbackOn = Exception.class)
	@Override
	default long count(QuerySpec filter) {
		return getQueryDao().count(filter);
	}

	@Transactional(value = TxType.REQUIRED, rollbackOn = Exception.class)
	@Override
	default List<B> filter(BaseFilter filter) {
		return getQueryDao().filter(filter).stream().map(this::convertToBusiness).collect(Collectors.toList());
	}

	@Transactional(value = TxType.REQUIRED, rollbackOn = Exception.class)
	@Override
	default Optional<B> filterWithSingleResult(BaseFilter filter) {
		return getQueryDao().filterWithSingleResult(filter).map(this::convertToBusiness);
	}

	@Transactional(value = TxType.REQUIRED, rollbackOn = Exception.class)
	@Override
	default long count(BaseFilter filter) {
		return getQueryDao().count(filter);
	}

}
