package it.tommasofloro.resource_allocation_backend.service;

import it.tommasofloro.resource_allocation_backend.dto.response.ActivityResponse;

import java.util.List;

public interface ActivityService {

    List<ActivityResponse> search(String code, String name);
}
