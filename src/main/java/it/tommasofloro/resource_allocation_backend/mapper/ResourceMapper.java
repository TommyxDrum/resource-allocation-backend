package it.tommasofloro.resource_allocation_backend.mapper;

import it.tommasofloro.resource_allocation_backend.dto.response.ResourceResponse;
import it.tommasofloro.resource_allocation_backend.entity.Resource;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ResourceMapper {

    @Mapping(target = "functionId", source = "function.id")
    ResourceResponse toResponse(Resource resource);
}
