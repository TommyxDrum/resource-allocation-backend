package it.tommasofloro.resource_allocation_backend.service;

import it.tommasofloro.resource_allocation_backend.dto.response.DirectionResponse;

import java.util.List;

public interface DirectionService {

    List<DirectionResponse> findAll();
}
