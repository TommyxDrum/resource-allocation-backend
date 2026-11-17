package it.tommasofloro.resource_allocation_backend.service;

import it.tommasofloro.resource_allocation_backend.dto.request.ResourceNoteRequest;
import it.tommasofloro.resource_allocation_backend.dto.response.ResourceNoteResponse;

public interface ResourceNoteService {

    ResourceNoteResponse save(
            Long timeReportId, Long resourceId, ResourceNoteRequest request);
}
