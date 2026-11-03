package it.tommasofloro.resource_allocation_backend.service;

import it.tommasofloro.resource_allocation_backend.dto.response.FunctionResponse;
import it.tommasofloro.resource_allocation_backend.mapper.FunctionMapper;
import it.tommasofloro.resource_allocation_backend.repository.FunctionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class FunctionService {

    private final FunctionRepository functionRepository;
    private final FunctionMapper functionMapper;

    private static final Logger log =
            LoggerFactory.getLogger(FunctionService.class);


    public FunctionService(FunctionRepository directionRepository,
                           FunctionMapper functionMapper) {
        this.functionRepository = directionRepository;
        this.functionMapper = functionMapper;
    }

    public List<FunctionResponse> findAll() {
        log.debug("Avvio recupero delle funzioni");

        List<FunctionResponse> responses = functionRepository.findAll()
                .stream()
                .map(functionMapper::toResponse)
                .toList();

        log.debug("Recupero delle funzioni completate: {} eisultati", responses.size());

        return responses;
    }
}
