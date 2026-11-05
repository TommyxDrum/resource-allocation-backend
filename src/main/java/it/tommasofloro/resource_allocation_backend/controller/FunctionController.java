package it.tommasofloro.resource_allocation_backend.controller;

import it.tommasofloro.resource_allocation_backend.dto.response.FunctionResponse;
import it.tommasofloro.resource_allocation_backend.dto.response.ResourceResponse;
import it.tommasofloro.resource_allocation_backend.service.FunctionService;
import it.tommasofloro.resource_allocation_backend.service.ResourceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/function")
public class FunctionController {

    private final FunctionService functionService;
    private final ResourceService resourceService;

    public FunctionController(FunctionService functionService, ResourceService resourceService) {
        this.functionService = functionService;
        this.resourceService = resourceService;
    }

    @GetMapping
    public List<FunctionResponse> findAll() {
        return functionService.findAll();
    }

    @GetMapping("/directions/{id}")
    public List<FunctionResponse> findFunctionByDirectorId
            (@PathVariable("id") Long directionId) {

        return functionService.findByDirectionId(directionId);
    }

    @GetMapping("/{id}/resources")
    public List<ResourceResponse> findResourcesByFunctionId(
            @PathVariable("id") Long functionId) {
        return resourceService.findByFunctionId(functionId);
    }

}
