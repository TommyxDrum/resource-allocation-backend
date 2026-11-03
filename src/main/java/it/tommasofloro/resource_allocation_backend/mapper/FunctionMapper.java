package it.tommasofloro.resource_allocation_backend.mapper;

import it.tommasofloro.resource_allocation_backend.dto.response.FunctionResponse;
import it.tommasofloro.resource_allocation_backend.entity.Function;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FunctionMapper {

    @Mapping(target = "directionId", source = "direction.id")
    FunctionResponse toResponse(Function function);
}
