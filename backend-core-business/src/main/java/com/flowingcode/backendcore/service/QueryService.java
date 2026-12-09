/*-
 * #%L
 * Commons Backend - Business Interfaces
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

import com.flowingcode.backendcore.model.QuerySpec;
import com.flowingcode.backendcore.model.filter.BaseFilter;

/**
 * Specifies the contract of a generic service that handles querying operations on entities.
 *
 * <p>Filtered queries take a {@link BaseFilter} subclass. The {@link QuerySpec} overloads are
 * deprecated.
 *
 * @param <T> the type of the entity to be queried
 * @param <K> the type of the entity's identifying key
 *
 * @author mlopez
 */
public interface QueryService<T, K> {

  /**
   * Find an entity by its identifying key.
   *
   * @param id the entity's identifying key
   * @return an {@code Optional} instance containing the entity if it exists; otherwise empty
   */
  Optional<T> findById(K id);

  /**
   * Find all entities.
   *
   * @return a {@code List} containing all entities in the system
   */
  List<T> findAll();

  /**
   * Apply filtering to entities in the system based on a certain query specification.
   *
   * @param filter the query specification used for filtering
   * @return a {@code List} containing all entities matching the query specification
   * @deprecated Use {@link #filter(BaseFilter)} with a {@link BaseFilter} subclass.
   */
  @Deprecated(since = "1.2.0", forRemoval = false)
  List<T> filter(QuerySpec filter);

  /**
   * Count the number of entities that match a certain query specification.
   *
   * @param filter the query specification used for filtering
   * @return the number of entities that match the query specification
   * @deprecated Use {@link #count(BaseFilter)} with a {@link BaseFilter} subclass.
   */
  @Deprecated(since = "1.2.0", forRemoval = false)
  long count(QuerySpec filter);

  /**
   * Apply filtering to entities in the system based on a certain query specification and retrieve a
   * single result.
   *
   * @param filter the query specification used for filtering
   * @return an {@code Optional} instance containing a single entity matching the query
   *         specification if it exists; otherwise empty
   * @deprecated Use {@link #filterWithSingleResult(BaseFilter)} with a {@link BaseFilter}
   *             subclass.
   */
  @Deprecated(since = "1.2.0", forRemoval = false)
  Optional<T> filterWithSingleResult(QuerySpec filter);

  /**
   * Apply filtering to entities in the system based on a {@code BaseFilter}. Annotations on the
   * filter fields drive the generated query.
   *
   * <p>The default implementation throws {@code UnsupportedOperationException} so that existing
   * {@code QueryService} implementors keep compiling when upgrading. Services built on
   * {@code QueryServiceMixin} / {@code ConversionQueryServiceMixin} override it by delegating to
   * the underlying {@code QueryDao}; standalone implementors should override it too.
   *
   * @param filter the filter used for querying
   * @return a {@code List} containing all entities matching the filter
   * @throws UnsupportedOperationException if the implementation does not support
   *         {@code BaseFilter}-based queries
   */
  default List<T> filter(BaseFilter filter) {
    throw new UnsupportedOperationException(
        "filter(BaseFilter) is not implemented by this QueryService");
  }

  /**
   * Count the number of entities that match a {@code BaseFilter}.
   *
   * <p>The default implementation throws {@code UnsupportedOperationException} so that existing
   * {@code QueryService} implementors keep compiling when upgrading. Services built on
   * {@code QueryServiceMixin} / {@code ConversionQueryServiceMixin} override it by delegating to
   * the underlying {@code QueryDao}; standalone implementors should override it too.
   *
   * @param filter the filter used for querying
   * @return the number of entities that match the filter
   * @throws UnsupportedOperationException if the implementation does not support
   *         {@code BaseFilter}-based queries
   */
  default long count(BaseFilter filter) {
    throw new UnsupportedOperationException(
        "count(BaseFilter) is not implemented by this QueryService");
  }

  /**
   * Apply filtering to entities in the system based on a {@code BaseFilter} and retrieve a single
   * result.
   *
   * <p>The default implementation throws {@code UnsupportedOperationException} so that existing
   * {@code QueryService} implementors keep compiling when upgrading. Services built on
   * {@code QueryServiceMixin} / {@code ConversionQueryServiceMixin} override it by delegating to
   * the underlying {@code QueryDao}; standalone implementors should override it too.
   *
   * @param filter the filter used for querying
   * @return an {@code Optional} instance containing a single entity matching the filter if it
   *         exists; otherwise empty
   * @throws IllegalStateException if more than one entity matches
   * @throws UnsupportedOperationException if the implementation does not support
   *         {@code BaseFilter}-based queries
   */
  default Optional<T> filterWithSingleResult(BaseFilter filter) {
    throw new UnsupportedOperationException(
        "filterWithSingleResult(BaseFilter) is not implemented by this QueryService");
  }

}
