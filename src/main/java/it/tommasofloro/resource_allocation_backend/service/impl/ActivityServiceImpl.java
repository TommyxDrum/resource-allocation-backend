package it.tommasofloro.resource_allocation_backend.service.impl;

import it.tommasofloro.resource_allocation_backend.aop.annotation.LogExecution;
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
    @LogExecution
    public List<ActivityResponse> search(String code, String name) {
        //log.debug("Inizio ricerca delle attività");

        List<Activity> activities;

        // Se entrambi i filtri sono assenti, recupera tutte le attività.
        // Altrimenti applica il filtro per codice, nome o entrambi.
        if ((code == null || code.isBlank()) && (name == null || name.isBlank())) {
            activities = activitiesRepository.findAllByOrderByCodeAsc();
        } else if (name == null || name.isBlank()){
            activities = activitiesRepository.findByCodeIgnoreCaseOrderByCodeAsc(code.strip());
        } else if (code == null || code.isBlank()) {
            activities = activitiesRepository.findByNameContainingIgnoreCaseOrderByCodeAsc(name.strip());
        } else {
            activities = activitiesRepository.findByCodeIgnoreCaseAndNameContainingIgnoreCaseOrderByCodeAsc(code.strip(), name.strip());
        }

        //log.debug("Ricerca completata: {} attività", responses.size());

        return activities.stream()
                .map(activityMapper::toResponse)
                .toList();
    }
}