package it.tommasofloro.resource_allocation_backend.service.impl;

import it.tommasofloro.resource_allocation_backend.aop.annotation.LogExecution;
import it.tommasofloro.resource_allocation_backend.dto.response.FunctionResponse;
import it.tommasofloro.resource_allocation_backend.mapper.FunctionMapper;
import it.tommasofloro.resource_allocation_backend.repository.FunctionRepository;
import it.tommasofloro.resource_allocation_backend.service.FunctionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FunctionServiceImpl implements FunctionService {
    private final FunctionRepository functionRepository;
    private final FunctionMapper functionMapper;

    private static final Logger log =
            LoggerFactory.getLogger(FunctionService.class);

    public FunctionServiceImpl(FunctionRepository functionRepository, FunctionMapper functionMapper) {
        this.functionRepository = functionRepository;
        this.functionMapper = functionMapper;
    }

    @Override
    @LogExecution
    public List<FunctionResponse> findAll() {
        //log.debug("Avvio recupero delle funzioni");

        List<FunctionResponse> responses = functionRepository.findAll()
                .stream()
                .map(functionMapper::toResponse)
                .toList();

        //log.debug("Recupero delle funzioni completate: {} eisultati", responses.size());

        return responses;
    }

    @Override
    @LogExecution
    public List<FunctionResponse> findByDirectionId(Long directionId) {
        //log.debug("Recupero delle funzioni associate a una direzione");

        List<FunctionResponse> functions = functionRepository.findByDirectionId(directionId)
                .stream()
                .map(functionMapper::toResponse)
                .toList();

        //log.debug("Recupero delle funzioni della direzione {}", functions.getFirst().directionId());

        return functions;
    }
}