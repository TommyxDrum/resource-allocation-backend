package it.tommasofloro.resource_allocation_backend.controller;


import it.tommasofloro.resource_allocation_backend.dto.response.ActivityResponse;
import it.tommasofloro.resource_allocation_backend.service.ActivityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    public List<ActivityResponse> search(
            @RequestParam(name = "code", required = false) String code,
            @RequestParam(name = "name", required = false) String name) {

        return activityService.search(code, name);
    }
}
