package it.tommasofloro.resource_allocation_backend.service.impl;

import it.tommasofloro.resource_allocation_backend.dto.response.ActivityResponse;
import it.tommasofloro.resource_allocation_backend.entity.Activity;
import it.tommasofloro.resource_allocation_backend.mapper.ActivityMapper;
import it.tommasofloro.resource_allocation_backend.repository.ActivitiesRepository;
import it.tommasofloro.resource_allocation_backend.service.ActivityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ActivityServiceImpl implements ActivityService {

    private final ActivitiesRepository activitiesRepository;
    private final ActivityMapper activityMapper;
    private final Logger log =
            LoggerFactory.getLogger(ActivityServiceImpl.class);

    public ActivityServiceImpl(ActivitiesRepository activitiesRepository, ActivityMapper activityMapper) {
        this.activitiesRepository = activitiesRepository;
        this.activityMapper = activityMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityResponse> search(String code, String name) {
        log.debug("Inizio ricerca delle attività");

        List<Activity> activities;

        if ((code == null || code.isBlank()) && (name == null || name.isBlank())) {
            activities = activitiesRepository.findAllByOrderByCodeAsc();
        } else if (name == null || name.isBlank()){
            activities = activitiesRepository.findByCodeIgnoreCaseOrderByCodeAsc(code.strip());
        } else if (code == null || code.isBlank()) {
            activities = activitiesRepository.findByNameContainingIgnoreCaseOrderByCodeAsc(name.strip());
        } else {
            activities = activitiesRepository.findByCodeIgnoreCaseAndNameContainingIgnoreCaseOrderByCodeAsc(code, name);
        }

        List<ActivityResponse> responses = activities.stream()
                .map(activityMapper::toResponse)
                .toList();

        log.debug("Ricerca completata: {} attività", responses.size());

        return responses;
    }
}
