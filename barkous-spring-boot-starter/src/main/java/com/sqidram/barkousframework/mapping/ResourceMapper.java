// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.mapping;

import java.util.List;
import org.mapstruct.BeanMapping;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * Converts between an entity and the resource exchanged with clients. Declare a MapStruct interface
 * that extends it, with {@code @Mapper(componentModel = "spring")}: MapStruct writes every method.
 *
 * @param <M> entity type
 * @param <R> resource type
 */
public interface ResourceMapper<M, R> {

    M toModel(R resource);

    @InheritInverseConfiguration(name = "toModel")
    R toResource(M model);

    List<M> toModels(List<R> resources);

    List<R> toResources(List<M> models);

    /** Copies the non-null properties of {@code resource} into {@code model}. */
    @InheritConfiguration(name = "toModel")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateModel(R resource, @MappingTarget M model);
}
