package com.flowingcode.backendcore.model.constraints;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

/**
 * Constraint indicating that the specified attribute's value must be null.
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
public class AttributeNullConstraint implements AttributeConstraint {

	@NonNull
	String attribute;
}
