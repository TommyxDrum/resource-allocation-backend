package it.tommasofloro.resource_allocation_backend.mapper;

import it.tommasofloro.resource_allocation_backend.dto.response.AllocationResponse;
import it.tommasofloro.resource_allocation_backend.entity.Allocation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AllocationMapper {
    @Mapping(target = "timeReportId", source = "timeReport.id")
    @Mapping(target = "resourceId", source = "resource.id")
    @Mapping(target = "activityId", source = "activity.id")
    @Mapping(target = "activityCode", source = "activity.code")
    @Mapping(target = "activityName", source = "activity.name")
    @Mapping(target = "role", source = "role")
    AllocationResponse toResponse(Allocation allocation);

}
