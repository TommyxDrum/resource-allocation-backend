package it.tommasofloro.resource_allocation_backend.service;

import it.tommasofloro.resource_allocation_backend.dto.response.DirectionResponse;
import it.tommasofloro.resource_allocation_backend.mapper.DirectionMapper;
import it.tommasofloro.resource_allocation_backend.repository.DirectionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DirectionService {

    private final DirectionRepository directionRepository;
    private final DirectionMapper directionMapper;

    public DirectionService(DirectionRepository directionRepository, DirectionMapper directionMapper) {
        this.directionRepository = directionRepository;
        this.directionMapper = directionMapper;
    }

    public List<DirectionResponse> findAll() {
        return directionRepository.findAll()
                .stream()
                .map(directionMapper::toResponse)
                .toList();
    }
}
