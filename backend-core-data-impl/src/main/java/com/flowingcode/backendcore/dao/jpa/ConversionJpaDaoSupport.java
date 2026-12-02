/*-
 * #%L
 * Commons Backend - Data Access Layer Implementations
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
package com.flowingcode.backendcore.dao.jpa;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import com.flowingcode.backendcore.dao.CrudDao;
import com.flowingcode.backendcore.model.Identifiable;
import com.flowingcode.backendcore.model.QuerySpec;
import com.flowingcode.backendcore.model.filter.BaseFilter;

/**
 * DAO support interface that converts between source domain type S and persistent entity type T
 * and provides generic CRUD operations.
 *
 * <p>The {@link BaseFilter} overloads of {@code filter}, {@code filterWithSingleResult} and
 * {@code count} build a JPA Criteria query from the filter annotations. Override
 * {@link #customizePredicates customizePredicates} or {@link #customizeCriteria customizeCriteria}
 * to add conditions that the annotations cannot express.
 *
 * @param <S> the source domain type
 * @param <T> the persistent entity type
 * @param <K> the identifier type
 * @author mlopez
 */
public interface ConversionJpaDaoSupport<S, T extends Identifiable<K>, K extends Serializable>
		extends CrudDao<S, K> {

	EntityManager getEntityManager();

	T convertTo(S source);

	S convertFrom(T source);
		
	@SuppressWarnings("unchecked")
	default Class<T> getPersistentClass() {
		Type[] interfaces = getClass().getGenericInterfaces();
		for (Type type : interfaces) {
			if (type instanceof ParameterizedType) {
				ParameterizedType ptype = (ParameterizedType) type;
				if (ptype.getRawType().equals(ConversionJpaDaoSupport.class)) {
					return (Class<T>) ptype.getActualTypeArguments()[1];
				}
				if (ptype.getRawType().equals(JpaDaoSupport.class)) {
					return (Class<T>) ptype.getActualTypeArguments()[0];
				}
			}
		}
		throw new UnsupportedOperationException("Couldn't find entity type, probably " + ConversionJpaDaoSupport.class
				+ " is not being implemented, try overriding this method");
	}

	@Override
	default K save(S entity) {
		T persistentEntity = convertTo(entity);
		persistentEntity = getEntityManager().merge(persistentEntity);
		K id = persistentEntity.getId();
		return Objects.requireNonNull(id, "id");
	}

	@Override
	default void update(S entity) {
		T persistentEntity = convertTo(entity);
		Objects.requireNonNull(persistentEntity.getId(), "id");
		getEntityManager().merge(persistentEntity);
	}

	@Override
	default void delete(S entity) {
		T persistentEntity = convertTo(entity);
		EntityManager em = getEntityManager();
		persistentEntity = em.getReference(getPersistentClass(), persistentEntity.getId());
		em.remove(persistentEntity);
	}

	@Override
	default Optional<S> findById(K id) {
		return FilterProcesor.<T, K>of(getEntityManager(), getPersistentClass()).findById(id).map(this::convertFrom);
	}

	@Override
	default List<S> findAll() {
		return FilterProcesor.<T, K>of(getEntityManager(), getPersistentClass()).findAll().stream()
				.map(this::convertFrom).collect(Collectors.toList());
	}

	/**
	 * @deprecated Use {@link #count(BaseFilter)} with a {@link BaseFilter} subclass.
	 */
	@Override
	@Deprecated(since = "1.2.0", forRemoval = false)
	@SuppressWarnings("deprecation")
	default long count(QuerySpec filter) {
		return FilterProcesor.<T, K>of(getEntityManager(), getPersistentClass()).count(filter);
	}

	/**
	 * @deprecated Use {@link #filter(BaseFilter)} with a {@link BaseFilter} subclass.
	 */
	@Override
	@Deprecated(since = "1.2.0", forRemoval = false)
	@SuppressWarnings("deprecation")
	default List<S> filter(QuerySpec filter) {
		return FilterProcesor.<T, K>of(getEntityManager(), getPersistentClass()).filter(filter).stream()
				.map(this::convertFrom).collect(Collectors.toList());
	}

	/**
	 * @deprecated Use {@link #filterWithSingleResult(BaseFilter)} with a
	 *             {@link BaseFilter} subclass.
	 */
	@Override
	@Deprecated(since = "1.2.0", forRemoval = false)
	@SuppressWarnings("deprecation")
	default Optional<S> filterWithSingleResult(QuerySpec filter) {
		List<T> filtered = FilterProcesor.<T, K>of(getEntityManager(), getPersistentClass()).filter(filter);
		if (filtered.size()>1) {
			throw new IllegalStateException("Current filter returned more than one result");
		}
		return filtered.stream()
				.map(this::convertFrom).findAny();
	}

	@Override
	default List<S> filter(BaseFilter filter) {
		return baseFilterProcessor().filter(filter).stream()
				.map(this::convertFrom).collect(Collectors.toList());
	}

	@Override
	default Optional<S> filterWithSingleResult(BaseFilter filter) {
		return baseFilterProcessor().filterWithSingleResult(filter).map(this::convertFrom);
	}

	@Override
	default long count(BaseFilter filter) {
		return baseFilterProcessor().count(filter);
	}

	/**
	 * Hook for adding non-declarative predicates to a {@link BaseFilter}-driven
	 * query. Predicates returned here are ANDed with those derived from the
	 * filter's annotations, including the disjunction of its
	 * {@link com.flowingcode.backendcore.model.filter.Or @Or} fields. To combine a
	 * hand-built predicate with {@code OR}, return it already combined, e.g.
	 * {@code cb.or(...)}.
	 *
	 * <p>The hook reads the values it needs through the accessors of the concrete
	 * filter class, typically the fields declared as
	 * {@link com.flowingcode.backendcore.model.filter.Attribute#manual()
	 * manual}:
	 *
	 * <pre>{@code
	 * if (filter instanceof PersonFilter f && f.getSearch() != null) {
	 *     return List.of(cb.like(root.get("name"), "%" + f.getSearch() + "%"));
	 * }
	 * return List.of();
	 * }</pre>
	 *
	 * <p>Called once per filter, count and single-result query, with whichever
	 * filter class the caller passed. Defaults to no extra predicates.
	 */
	default Collection<Predicate> customizePredicates(BaseFilter filter, CriteriaBuilder cb,
			CriteriaQuery<?> cq, Root<T> root) {
		return Collections.emptyList();
	}

	/**
	 * Last-chance hook to mutate the in-progress {@code CriteriaQuery} (e.g.
	 * {@code distinct}, extra roots or joins). Called once per filter, count and
	 * single-result query after predicates have been applied; the count query is
	 * the one whose {@link CriteriaQuery#getResultType()} is {@code Long}.
	 *
	 * <p>The hook must keep the selection the query was created with, which is
	 * the entity root, or the count of it: replacing it (for instance, with a
	 * projection) makes the query fail with an {@code IllegalStateException}.
	 * The hook must not add a {@code GROUP BY} to the count query either. A
	 * {@code distinct(true)} set on the count query counts distinct entities.
	 *
	 * <p>Defaults to a no-op.
	 */
	default void customizeCriteria(BaseFilter filter, CriteriaBuilder cb, CriteriaQuery<?> cq,
			Root<T> root) {
		// no-op
	}

	private BaseFilterJpaProcessor<T, K> baseFilterProcessor() {
		final ConversionJpaDaoSupport<S, T, K> self = this;
		return BaseFilterJpaProcessor.<T, K>of(getEntityManager(), getPersistentClass(),
				new BaseFilterJpaProcessor.Hooks<T>() {
					@Override
					public Collection<Predicate> customizePredicates(BaseFilter filter,
							CriteriaBuilder cb, CriteriaQuery<?> cq, Root<T> root) {
						return self.customizePredicates(filter, cb, cq, root);
					}

					@Override
					public void customizeCriteria(BaseFilter filter, CriteriaBuilder cb,
							CriteriaQuery<?> cq, Root<T> root) {
						self.customizeCriteria(filter, cb, cq, root);
					}
				});
	}

	static class FilterProcesor<T extends Identifiable<K>, K extends Serializable> {

		private Class<T> persistentClass;
		private EntityManager entityManager;

		private static <T extends Identifiable<K>, K extends Serializable> FilterProcesor<T, K> of(
				EntityManager entityManager, Class<T> persistentClass) {
			return new FilterProcesor<>(entityManager, persistentClass);
		}

		long count(QuerySpec filter) {
			CriteriaBuilder cb = entityManager.getCriteriaBuilder();
			CriteriaQuery<Long> cq = cb.createQuery(Long.class);
			Root<T> root = cq.from(persistentClass);
			cq.select(cb.count(root));
			addWhere(filter, cb, cq, root);
			return entityManager.createQuery(cq).getSingleResult();
		}

		List<T> findAll() {
			CriteriaBuilder cb = entityManager.getCriteriaBuilder();
			CriteriaQuery<T> cq = cb.createQuery(persistentClass);
			Root<T> rootEntry = cq.from(persistentClass);
			CriteriaQuery<T> all = cq.select(rootEntry);
			TypedQuery<T> allQuery = entityManager.createQuery(all);
			return allQuery.getResultList();
		}

		Optional<T> findById(K id) {
			return Optional.ofNullable(entityManager.find(persistentClass, id));
		}

		private FilterProcesor(EntityManager entityManager, Class<T> persistentClass) {
			this.entityManager = entityManager;
			this.persistentClass = persistentClass;
		}

		public List<T> filter(QuerySpec baseFilter) {
			if (baseFilter.getReturnedAttributes() != null && baseFilter.getReturnedAttributes().length > 0) {
				return filterNotFullData(baseFilter);
			} else {
				return filterFullData(baseFilter);
			}
		}

		protected CriteriaQuery<T> createFilterCriteria(final QuerySpec baseFilter, CriteriaBuilder cb) {
			CriteriaQuery<T> crit = cb.createQuery(persistentClass);
			Root<T> root = crit.from(persistentClass);
			crit = addWhere(baseFilter, cb, crit, root);
			if (baseFilter.getOrders() != null) {
				for (Entry<String, QuerySpec.Order> entry : baseFilter.getOrders().entrySet()) {
					if (QuerySpec.Order.ASC.equals(entry.getValue())) {
						crit.orderBy(cb.asc(root.get(entry.getKey())));
					} else {
						crit.orderBy(cb.desc(root.get(entry.getKey())));
					}

				}
			}
			return crit;
		}

		private <U> CriteriaQuery<U> addWhere(final QuerySpec baseFilter, CriteriaBuilder cb, CriteriaQuery<U> cq, Root<T> root) {			
			if (!baseFilter.getConstraints().isEmpty()) {
				return cq.where(baseFilter.getConstraints().stream()
						.map(new ConstraintTransformerJpaImpl(entityManager, root))
						.toArray(Predicate[]::new));				
			} else {
				return cq;
			}
		}

		protected List<T> filterFullData(QuerySpec filter) {
			CriteriaBuilder cb = entityManager.getCriteriaBuilder();
			CriteriaQuery<T> criteria = createFilterCriteria(filter, cb);
			return addPagination(criteria, filter).getResultList();
		}

		protected List<T> filterNotFullData(QuerySpec filter) {
			CriteriaBuilder cb = entityManager.getCriteriaBuilder();
			CriteriaQuery<T> criteria = createFilterCriteria(filter, cb);
			return addPagination(criteria, filter).getResultList();
		}

		protected List<T> executeCriteria(CriteriaQuery<T> criteria) {
			return this.entityManager.createQuery(criteria).getResultList();
		}

		protected T executeCriteriaForUniqueResult(CriteriaQuery<T> criteria) {
			return this.entityManager.createQuery(criteria).getSingleResult();
		}

		protected TypedQuery<T> addPagination(CriteriaQuery<T> detachedCriteria, QuerySpec filter) {
			TypedQuery<T> criteria = this.entityManager.createQuery(detachedCriteria);
			if (filter.getFirstResult() != null) {
				criteria.setFirstResult(filter.getFirstResult());
			}
			if (filter.getMaxResult() != null) {
				criteria.setMaxResults(filter.getMaxResult());
			}
			return criteria;
		}
	}

}
