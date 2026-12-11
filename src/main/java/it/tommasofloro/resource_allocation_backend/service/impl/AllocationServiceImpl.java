package it.tommasofloro.resource_allocation_backend.service.impl;

import it.tommasofloro.resource_allocation_backend.aop.annotation.LogExecution;
import it.tommasofloro.resource_allocation_backend.dto.request.AllocationRequest;
import it.tommasofloro.resource_allocation_backend.dto.request.AllocationUpdateRequest;
import it.tommasofloro.resource_allocation_backend.dto.response.AllocationResponse;
import it.tommasofloro.resource_allocation_backend.entity.*;
import it.tommasofloro.resource_allocation_backend.exception.*;
import it.tommasofloro.resource_allocation_backend.mapper.AllocationMapper;
import it.tommasofloro.resource_allocation_backend.repository.ActivitiesRepository;
import it.tommasofloro.resource_allocation_backend.repository.AllocationRepository;
import it.tommasofloro.resource_allocation_backend.repository.ResourceRepository;
import it.tommasofloro.resource_allocation_backend.repository.TimeReportRepository;
import it.tommasofloro.resource_allocation_backend.security.FunctionAccess;
import it.tommasofloro.resource_allocation_backend.service.AllocationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AllocationServiceImpl implements AllocationService {

    public static final Logger log =
            LoggerFactory.getLogger(AllocationServiceImpl.class);

    private static final BigDecimal MAX_PERCENTAGE =
            new BigDecimal("100");

    private final TimeReportRepository timeReportRepository;
    private final ResourceRepository resourceRepository;
    private final ActivitiesRepository activitiesRepository;
    private final AllocationRepository allocationRepository;
    private final AllocationMapper allocationMapper;
    private final FunctionAccess functionAccess;

    public AllocationServiceImpl(
            TimeReportRepository timeReportRepository, ResourceRepository resourceRepository,
            ActivitiesRepository activitiesRepository, AllocationRepository allocationRepository, AllocationMapper allocationMapper, FunctionAccess functionAccess) {
        this.timeReportRepository = timeReportRepository;
        this.resourceRepository = resourceRepository;
        this.activitiesRepository = activitiesRepository;
        this.allocationRepository = allocationRepository;
        this.allocationMapper = allocationMapper;
        this.functionAccess = functionAccess;
    }

    @Override
    @LogExecution
    public AllocationResponse save(
            Long timeReportId,
            AllocationRequest request) {

        /*log.debug(
                "Avvio salvataggio allocazione: report {}, risorsa {}, attività {}",
                timeReportId, request.resourceId(), request.activityId()
        );*/

        // Recupero il report
        TimeReport timeReport = findTimeReport(timeReportId);

        functionAccess.checkAccessTo(timeReport.getFunction().getId());

        //Solo i report in bozza possono essere modificati.
        if (timeReport.getStatus() != TimeReportStatus.DRAFT) {
            throw new AllocationRuleException(
                    "TIME_REPORT_NOT_EDITABLE",
                    "Il Time Report non è modificabile perché non è in bozza"
            );
        }

        //Recupero la risorsa indicata nella richiesta.
        Resource resource = findResource(request.resourceId());

        // La risorsa deve appartenere alla stessa funzione del report.
        if (!resource.getFunction().getId()
                .equals(timeReport.getFunction().getId())) {

            throw new AllocationRuleException(
                    "RESOURCE_FUNCTION_MISMATCH",
                    "La risorsa non appartiene alla funzione del Time Report"
            );
        }

        //Recupero l'attività: deve esistere per poterla allocare.
        Activity activity = activitiesRepository
                .findById(request.activityId())
                .orElseThrow(() ->
                        new ActivityNotFoundException(request.activityId()));

        // 5. Se la percentuale è positiva, il ruolo è obbligatorio.
        if (request.percentage().compareTo(BigDecimal.ZERO) > 0
                && request.role() == null) {

            throw new AllocationRuleException(
                    "ALLOCATION_ROLE_REQUIRED",
                    "Il ruolo è obbligatorio per una percentuale maggiore di zero"
            );
        }

        //Calcolo il totale delle percentuali delle allocazioni della risorsa
        BigDecimal totalPercentage = sumAllocationPercentage(timeReportId, request);

        if (totalPercentage.add(request.percentage()).compareTo(MAX_PERCENTAGE) > 0) {

            throw new AllocationRuleException(
                    "MAXIMUM_PERCENTAGE_EXCEEDED",
                    "Le allocazioni non possono superare il 100%");
        }

        //Superati i controlli, creo oppure aggiorno l'allocazione.
        Allocation allocation = new Allocation(
                timeReport, resource, activity, request.percentage(), request.role());

        // Salvo l'allocazione.
        Allocation savedAllocation = allocationRepository.save(allocation);

        /*log.debug(
                "Salvataggio allocazione elaborato: id {}",
                savedAllocation.getId()
        );*/

        return allocationMapper.toResponse(savedAllocation);
    }


    @Override
    @LogExecution
    public AllocationResponse updateAllocation(
            Long timeReportId, Long resourceId, AllocationUpdateRequest request) {

        TimeReport timeReport = findTimeReport(timeReportId);

        functionAccess.checkAccessTo(timeReport.getFunction().getId());

        //Controllo che il time report sia in stato DRAFT
        if (!timeReport.getStatus().equals(TimeReportStatus.DRAFT)) {
            throw new AllocationRuleException(
                    "Il Time Report in stato SUBMIT non può essere modificato",
                    "TIME_REPORT_NOT_EDITABLE"
                    );
        }

        Resource resource = findResource(resourceId);

        //Controllo che il time report e la risorsa appartengano alla stessa funzione
        if (!timeReport.getFunction().getId().equals(resource.getFunction().getId())) {
            throw new AllocationRuleException("TIME_REPORT_AND_RESOURCE_FUNCTION_MISSMATCH",
                    "Il Time Report e la risorsa devono appartenere alla stessa funzione");
        }

        //Richiama l'allocazione da modificare
        Allocation existingAllocation = allocationRepository
                .findByIdAndTimeReport_IdAndResource_Id(request.id(), timeReportId, resourceId)
                .orElseThrow(() -> new AllocationNotFoundException(request.id(), timeReportId));

        //Devo verificare che la nuova percentuale di allocazione non faccia superare il 100% del totale delle allocazioni
        //Quindi recupero la percentuale attuale delle allocazioni
        BigDecimal currentPercentage = existingAllocation.getPercentage();

        //Recupero la nuova percentuale da assegnare
        BigDecimal newPercentage = request.percentage();

        //Recupero il totale delle allocazioni della risorsa
        //Sottraggo l'attuale percentuale con la percentuale che voglio modificare
        BigDecimal totalAllocationsPercentage = allocationRepository
                .findByTimeReport_IdAndResource_Id(
                        timeReportId,
                        request.resourceId())
                .stream()
                .map(Allocation::getPercentage)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .subtract(currentPercentage)
                .add(newPercentage);

        //Se la modifica della allocazione fa superare il 100% lancio eccezione
        if (totalAllocationsPercentage.compareTo(MAX_PERCENTAGE) > 0) {
            throw new AllocationRuleException("ALLOCATION_PERCENTAGE_EXCEDEED",
                    "Le allocazioni non possono superare il 100%");
        }

        //Aggiorno l'allocazione esistente
        existingAllocation.updateDetails(newPercentage, request.role());

        //Salvo l'allocazione modificata
        Allocation savedAllocation = allocationRepository.save(existingAllocation);

        return allocationMapper.toResponse(savedAllocation);
    }

    @Override
    @LogExecution
    public void delete(Long timeReportId, Long allocationId) {

        //log.debug("Avvio cancellazione allocazione {} del time report {}", timeReportId, allocationId);

        //Mi serve per recuperare lo stato del Time report
        TimeReport timeReport = timeReportRepository
                .findById(timeReportId)
                .orElseThrow(() -> new TimeReportNotFoundException(timeReportId));

        functionAccess.checkAccessTo(timeReport.getFunction().getId());

        Allocation allocation = allocationRepository
                .findByIdAndTimeReportId(allocationId, timeReportId)
                .orElseThrow(() -> new AllocationNotFoundException(allocationId, timeReportId));

        if (timeReport.getStatus() != TimeReportStatus.DRAFT) {
            throw new AllocationRuleException("TIME_REPORT_NOT_EDITABLE",
                    "Il time report inviato non può essere cancellato");
        }

        allocationRepository.delete(allocation);

        //log.debug("Cancellazione allocazione {} dal time report {} effettuata", allocationId, timeReportId);
    }

    private TimeReport findTimeReport(Long timeReportId) {
        return timeReportRepository.findById(timeReportId)
                .orElseThrow(() -> new TimeReportNotFoundException(timeReportId));
    }

    private Resource findResource(Long resourceId) {
        return resourceRepository.findById(resourceId)
                .orElseThrow(() -> new ResourceNotFoundException(resourceId));
    }

    private BigDecimal sumAllocationPercentage(Long timeReportId, AllocationRequest request) {

        return allocationRepository
                .findByTimeReport_IdAndResource_Id(
                        timeReportId,
                        request.resourceId())
                .stream()
                .map(Allocation::getPercentage)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}