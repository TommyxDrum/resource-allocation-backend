package it.tommasofloro.resource_allocation_backend.mapper;

import it.tommasofloro.resource_allocation_backend.dto.response.ActivityResponse;
import it.tommasofloro.resource_allocation_backend.entity.Activity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ActivityMapper {

    @Mapping(target = "processNodeId", source = "processNode.id")
    @Mapping(target = "processNodeName", source = "processNode.name")
    @Mapping(target = "parentNodeName", source = "processNode.parent.name")
    ActivityResponse toResponse(Activity activity);
}
