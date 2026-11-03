package it.tommasofloro.resource_allocation_backend.controller;

import it.tommasofloro.resource_allocation_backend.dto.response.FunctionResponse;
import it.tommasofloro.resource_allocation_backend.service.FunctionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/function")
public class FunctionController {

    private final FunctionService functionService;

    public FunctionController(FunctionService functionService) {
        this.functionService = functionService;
    }

    @GetMapping
    public List<FunctionResponse> findAll() {
        return functionService.findAll();
    }
}
