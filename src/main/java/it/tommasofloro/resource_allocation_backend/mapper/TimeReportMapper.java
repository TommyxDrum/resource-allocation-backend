package it.tommasofloro.resource_allocation_backend.mapper;

import it.tommasofloro.resource_allocation_backend.dto.response.TimeReportResponse;
import it.tommasofloro.resource_allocation_backend.entity.TimeReport;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TimeReportMapper {

    @Mapping(target = "function_id", source = "timeReport.id")
    TimeReportResponse toResponse(TimeReport timeReport);
}
