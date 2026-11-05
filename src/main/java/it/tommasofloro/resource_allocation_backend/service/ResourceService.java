package it.tommasofloro.resource_allocation_backend.service;

import it.tommasofloro.resource_allocation_backend.dto.response.ResourceResponse;

import java.util.List;

public interface ResourceService {
    public List<ResourceResponse> findByFunctionId(Long functionId);
}
