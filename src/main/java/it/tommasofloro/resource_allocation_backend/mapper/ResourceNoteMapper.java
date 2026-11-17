package it.tommasofloro.resource_allocation_backend.mapper;

import it.tommasofloro.resource_allocation_backend.dto.response.ResourceNoteResponse;
import it.tommasofloro.resource_allocation_backend.entity.ResourceNote;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ResourceNoteMapper {

    @Mapping(target = "timeReportId", source = "timeReport.id")
    @Mapping(target = "resourceId", source = "resource.id")
    ResourceNoteResponse toResponse(ResourceNote resourceNote);
}
