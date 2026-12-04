package it.tommasofloro.resource_allocation_backend.service.impl;

import it.tommasofloro.resource_allocation_backend.aop.annotation.LogExecution;
import it.tommasofloro.resource_allocation_backend.dto.response.DirectionResponse;
import it.tommasofloro.resource_allocation_backend.mapper.DirectionMapper;
import it.tommasofloro.resource_allocation_backend.repository.DirectionRepository;
import it.tommasofloro.resource_allocation_backend.service.DirectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DirectionServiceImpl implements DirectionService {
    private final DirectionRepository directionRepository;
    private final DirectionMapper directionMapper;

    private static final Logger log =
            LoggerFactory.getLogger(DirectionService.class);

    public DirectionServiceImpl(DirectionRepository directionRepository, DirectionMapper directionMapper) {
        this.directionRepository = directionRepository;
        this.directionMapper = directionMapper;
    }

    @Override
    @LogExecution
    public List<DirectionResponse> findAll() {

        //log.debug("Avvio recupero delle direzioni");

        List<DirectionResponse> responses = directionRepository.findAll()
                .stream()
                .map(directionMapper::toResponse)
                .toList();
        //log.debug("Recupero delle direzioni completato: {}", responses.size());

        return responses;
    }
}