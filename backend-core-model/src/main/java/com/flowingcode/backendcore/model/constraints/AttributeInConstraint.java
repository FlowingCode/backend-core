/*-
 * #%L
 * Commons Backend - Model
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
package com.flowingcode.backendcore.model.constraints;

import java.util.Collection;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

/**
 * Constraint that checks if the specified attribute's value is contained within a given collection.
 *
 * @author jgodoy
 * @deprecated Part of the legacy {@link com.flowingcode.backendcore.model.QuerySpec}-based
 *             filter API. New code should use
 *             {@link com.flowingcode.backendcore.model.filter.BaseFilter}.
 */
@Deprecated(since = "1.2.0", forRemoval = false)
@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AttributeInConstraint implements AttributeConstraint {

	@NonNull String attribute;
	@NonNull Collection<?> values;
	
}
