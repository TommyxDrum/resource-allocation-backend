package it.tommasofloro.resource_allocation_backend.mapper;

import it.tommasofloro.resource_allocation_backend.dto.response.DirectionResponse;
import it.tommasofloro.resource_allocation_backend.entity.Direction;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DirectionMapper {

    DirectionResponse toResponse(Direction direction);

}