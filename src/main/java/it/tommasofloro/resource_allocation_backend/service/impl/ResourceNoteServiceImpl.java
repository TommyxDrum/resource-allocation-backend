package it.tommasofloro.resource_allocation_backend.service.impl;

import it.tommasofloro.resource_allocation_backend.aop.annotation.LogExecution;
import it.tommasofloro.resource_allocation_backend.dto.request.ResourceNoteRequest;
import it.tommasofloro.resource_allocation_backend.dto.response.ResourceNoteResponse;
import it.tommasofloro.resource_allocation_backend.entity.*;
import it.tommasofloro.resource_allocation_backend.exception.AllocationRuleException;
import it.tommasofloro.resource_allocation_backend.exception.ResourceNotFoundException;
import it.tommasofloro.resource_allocation_backend.exception.TimeReportNotFoundException;
import it.tommasofloro.resource_allocation_backend.mapper.ResourceNoteMapper;
import it.tommasofloro.resource_allocation_backend.repository.ResourceNoteRepository;
import it.tommasofloro.resource_allocation_backend.repository.ResourceRepository;
import it.tommasofloro.resource_allocation_backend.repository.TimeReportRepository;
import it.tommasofloro.resource_allocation_backend.security.FunctionAccess;
import it.tommasofloro.resource_allocation_backend.service.ResourceNoteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResourceNoteServiceImpl implements ResourceNoteService {
    private final Logger log = LoggerFactory
            .getLogger(ResourceNoteService.class);

    private final ResourceNoteRepository resourceNoteRepository;
    private final TimeReportRepository timeReportRepository;
    private final ResourceRepository resourceRepository;
    private final ResourceNoteMapper resourceNoteMapper;
    private final FunctionAccess functionAccess;

    public ResourceNoteServiceImpl(ResourceNoteRepository resourceNoteRepository, TimeReportRepository timeReportRepository,
                                   ResourceRepository resourceRepository, ResourceNoteMapper resourceNoteMapper, FunctionAccess functionAccess) {
        this.resourceNoteRepository = resourceNoteRepository;
        this.timeReportRepository = timeReportRepository;
        this.resourceRepository = resourceRepository;
        this.resourceNoteMapper = resourceNoteMapper;
        this.functionAccess = functionAccess;
    }

    @Override
    @LogExecution
    @Transactional
    public ResourceNoteResponse save(
            Long timeReportId, Long resourceId, ResourceNoteRequest request) {

        //log.debug("Avvio salvataggio nota: report id {}, resource id {} ",timeReportId, resourceId);

        TimeReport timeReport = timeReportRepository
                .findForUpdateById(timeReportId)
                .orElseThrow(() -> new TimeReportNotFoundException(timeReportId));

        functionAccess.checkAccessTo(timeReport.getFunction().getId());

        //Controllo che il time report sia in stato DRAFT
        if (timeReport.getStatus() != TimeReportStatus.DRAFT) {
            throw new AllocationRuleException("TIME_REPORT_NOT_EDITABLE",
                    "Il Time Report non può essere modificato");
        }


        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new ResourceNotFoundException(resourceId));

        //Controllo che la risorsa appartenga alla funzione del time report
        if (!resource.getFunction().getId().equals(timeReport.getFunction().getId())) {
            throw new AllocationRuleException("RESOURCE_FUNCTION_MISMATCH",
                    "La risorsa non appartiene alla funzione del Time Report");
        }

        ResourceNote note = resourceNoteRepository.findByTimeReport_IdAndResource_Id(
                        timeReportId, resourceId)
                .orElse(null);

        if (note == null) {
            note = new ResourceNote(timeReport, resource, request.text());
        } else {
            note.updateText(request.text());
        }

        ResourceNote savedNote = resourceNoteRepository.save(note);

        ResourceNoteResponse resourceNoteResponse = resourceNoteMapper.toResponse(savedNote);

        //log.debug("Salvataggio nota elaborato: id {}, report id {}, resource id {} ",savedNote.getId(), timeReportId, resourceId);

        return resourceNoteResponse;

    }
}
