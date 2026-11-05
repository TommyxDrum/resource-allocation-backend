package it.tommasofloro.resource_allocation_backend.service;

import it.tommasofloro.resource_allocation_backend.dto.response.FunctionResponse;
import it.tommasofloro.resource_allocation_backend.entity.Function;

import java.util.List;

public interface FunctionService {

    List<FunctionResponse> findAll();

    List<FunctionResponse> findByDirectionId(Long directionId);
}
