package it.tommasofloro.resource_allocation_backend.service;

import it.tommasofloro.resource_allocation_backend.dto.request.AllocationRequest;
import it.tommasofloro.resource_allocation_backend.dto.request.AllocationUpdateRequest;
import it.tommasofloro.resource_allocation_backend.dto.response.AllocationResponse;

public interface AllocationService {

    AllocationResponse save(Long timeReportId, AllocationRequest request);

    void delete(Long timeReportId, Long resourceId);

    AllocationResponse updateAllocation (Long timeReportId, Long resourceId, AllocationUpdateRequest request);

}
