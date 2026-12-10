package it.tommasofloro.resource_allocation_backend.service.impl;

import it.tommasofloro.resource_allocation_backend.aop.annotation.LogExecution;
import it.tommasofloro.resource_allocation_backend.dto.response.*;
import it.tommasofloro.resource_allocation_backend.entity.*;
import it.tommasofloro.resource_allocation_backend.exception.*;
import it.tommasofloro.resource_allocation_backend.mapper.AllocationMapper;
import it.tommasofloro.resource_allocation_backend.mapper.ResourceNoteMapper;
import it.tommasofloro.resource_allocation_backend.mapper.TimeReportMapper;
import it.tommasofloro.resource_allocation_backend.repository.*;
import it.tommasofloro.resource_allocation_backend.security.FunctionAccess;
import it.tommasofloro.resource_allocation_backend.service.TimeReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Service
public class TimeReportServiceImpl implements TimeReportService {

    private final TimeReportRepository timeReportRepository;
    private final TimeReportMapper timeReportMapper;
    private final FunctionRepository functionRepository;
    private final ResourceRepository resourceRepository;
    private final AllocationRepository allocationRepository;
    private final ResourceNoteRepository resourceNoteRepository;
    private final ResourceNoteMapper resourceNoteMapper;
    private final AllocationMapper allocationMapper;
    private final FunctionAccess functionAccess;


    public TimeReportServiceImpl(
            TimeReportRepository timeReportRepository, TimeReportMapper timeReportMapper, FunctionRepository functionRepository,
            ResourceRepository resourceRepository, AllocationRepository allocationRepository, ResourceNoteRepository resourceNoteRepository,
            ResourceNoteMapper resourceNoteMapper, AllocationMapper allocationMapper, FunctionAccess functionAccess) {
        this.timeReportRepository = timeReportRepository;
        this.timeReportMapper = timeReportMapper;
        this.functionRepository = functionRepository;
        this.resourceRepository = resourceRepository;
        this.allocationRepository = allocationRepository;
        this.resourceNoteRepository = resourceNoteRepository;
        this.resourceNoteMapper = resourceNoteMapper;
        this.allocationMapper = allocationMapper;
        this.functionAccess = functionAccess;
    }

    @Override
    @LogExecution
    public TimeReportResponse findTimeReport(
            Long functionId, Integer year, Integer month) {

        /*log.debug("Avvio recupero del Time Report della funzione con id {}, anno {}, mese {} ",
                functionId, year, month);*/

        TimeReport timeReport = timeReportRepository
                .findByFunction_idAndYearAndMonth(functionId, year, month)
                .orElseThrow(() -> new TimeReportNotFoundException(functionId, year, month));

        functionAccess.checkAccessTo(functionId);

        //log.debug("Recupero Time Report completato id: {}", timeReport.getId());

        return timeReportMapper
                .toResponse(timeReport);
    }


    @Override
    @LogExecution
    public List<TimeReportResponse> findByFunctionId(Long functionId) {

        //log.debug("Recupero Time Report della funzione con id: {}", functionId);

        if (!functionRepository.existsById(functionId)) {
            throw new FunctionNotFoundException(functionId);
        }

        List<TimeReportResponse> responses = timeReportRepository
                .findByFunction_IdOrderByYearDescMonthDesc(functionId)
                .stream()
                .map(timeReportMapper::toResponse)
                .toList();

        functionAccess.checkAccessTo(functionId);

        /*log.debug(
                "Recupero Time Report della funzione con id: {} completato: {} risultati",
                functionId, responses.size()
        );*/

        return responses;
    }

    @Override
    @LogExecution
    public TimeReportDetailResponse findDetailById(Long timeReportId) {

        //log.debug("Recupero dettaglio Time Report con id: {}", timeReportId);

        TimeReport timeReport = timeReportRepository.findById(timeReportId)
                .orElseThrow(() -> new TimeReportNotFoundException(timeReportId));

        functionAccess.checkAccessTo(timeReport.getFunction().getId());

        List<Resource> resources = resourceRepository
                .findByFunction_id(timeReport.getFunction().getId());

        List<Allocation> allocations = allocationRepository
                .findByTimeReport_IdOrderByIdAsc(timeReportId);

        List<TimeReportResourceResponse> resourceResponses = new ArrayList<>();

        for (Resource resource : resources) {
            BigDecimal totalPercentage = allocations.stream()
                    .filter(allocation ->
                            allocation.getResource().getId().equals(resource.getId()))
                    .map(Allocation::getPercentage)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            resourceResponses.add(new TimeReportResourceResponse(
                    resource.getId(),
                    resource.getFirstName(),
                    resource.getLastName(),
                    resource.getEmployeeCode(),
                    totalPercentage
            ));
        }

        TimeReportDetailResponse response = new TimeReportDetailResponse(
                timeReport.getId(),
                timeReport.getYear(),
                timeReport.getMonth(),
                timeReport.getFunction().getId(),
                timeReport.getFunction().getName(),
                timeReport.getStatus(),
                resourceResponses
        );

        /*log.debug(
                "Recupero dettaglio Time Report con id: {} completato: {} risorse",
                timeReportId, resourceResponses.size()
        );*/

        return response;
    }

    @Override
    @LogExecution
    public TimeReportResourceDetailResponse findResourceDetail(
            Long reportId, Long resourceId) {

        /*log.debug("Recupero dettaglio della risorsa con id: {}, e Time Report id {}",
                resourceId, reportId);*/

        TimeReport timeReport = timeReportRepository.findById(reportId)
                .orElseThrow(() -> new TimeReportNotFoundException(reportId));

        functionAccess.checkAccessTo(timeReport.getFunction().getId());

        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new ResourceNotFoundException(resourceId));

        if (!timeReport.getFunction().getId()
                .equals(resource.getFunction().getId())) {
            throw new AllocationRuleException("RESOURCE_FUNCTION_MISSMATCH",
                    "La risorsa non appartiene alla funzione del time report");
        }

        List<Allocation> allocations = allocationRepository
                .findByTimeReport_IdAndResource_Id(reportId, resourceId);

        List<AllocationResponse> allocationResponses = new ArrayList<>();

        BigDecimal totalResourcePercentage = BigDecimal.ZERO;

        for (Allocation allocation : allocations) {
            BigDecimal percentageResource = allocation.getPercentage();
            totalResourcePercentage = totalResourcePercentage.add(percentageResource);
        }

        for (Allocation allocation : allocations) {
            allocationResponses.add(allocationMapper.toResponse(allocation));
        }

        ResourceNoteResponse noteResponse = resourceNoteRepository
                .findByTimeReport_IdAndResource_Id(reportId, resourceId)
                .map(resourceNoteMapper::toResponse)
                .orElse(null);

        TimeReportResourceDetailResponse timeReportResourceDetailResponse =
                new TimeReportResourceDetailResponse(
                        timeReport.getId(),
                        resource.getId(),
                        resource.getFirstName(),
                        resource.getLastName(),
                        resource.getEmployeeCode(),
                        totalResourcePercentage,
                        allocationResponses,
                        noteResponse);

        /*log.debug("Recupero dettaglio risorsa {} nel Time Report {} completato: {} allocazioni",
                resourceId, reportId, allocationResponses.size());*/

        return timeReportResourceDetailResponse;
    }

    @Override
    @LogExecution
    public TimeReportResponse createTimeReport(
            Long functionId, Integer year, Integer month) {

        //log.debug("Avvio creazione Time Report: funzione {}, anno {}, mese {}", functionId, year, month);

        functionAccess.checkAccessTo(functionId);

        Function function = functionRepository.findById(functionId)
                .orElseThrow(() -> new FunctionNotFoundException(functionId));

        if (timeReportRepository.existsTimeReportByFunction_IdAndYearAndMonth(functionId, year, month)) {
            throw new TimeReportAlreadyExist(functionId, year, month);
        }

        //Lo stato DRAFT viene assegnato nel costruttore
        TimeReport timeReport = new TimeReport(
                year,
                month,
                function
        );

        TimeReport savedTimeReport = timeReportRepository.save(timeReport);

        //log.debug("Creazione Time Report elaborata: id {}", savedTimeReport.getId());

        return timeReportMapper.toResponse(savedTimeReport);
    }

    @Override
    @LogExecution
    @Transactional
    public TimeReportResponse submit(Long timeReportId) {

        //log.debug("Avvio invio Time Report: {}", timeReportId);

        // Recupero il report acquisendo il blocco previsto dal repository.
        // Il blocco rimane attivo fino alla conclusione della transazione.
        TimeReport timeReport = timeReportRepository
                .findForUpdateById(timeReportId)
                .orElseThrow(() ->
                        new TimeReportNotFoundException(timeReportId));

        functionAccess.checkAccessTo(timeReport.getFunction().getId());

        // Raccolgo i problemi che impediscono l'invio.
        List<TimeReportValidationIssue> issues = new ArrayList<>();

        // Solo un report in DRAFT può essere inviato.
        // Se lo stato non è valido, interrompo subito l'operazione.
        if (timeReport.getStatus() != TimeReportStatus.DRAFT) {
            issues.add(new TimeReportValidationIssue(
                    "TIME_REPORT_NOT_DRAFT",
                    "Il Time Report non è in stato DRAFT",
                    null,
                    null
            ));

            throw new TimeReportSubmissionException(issues);
        }

        // Recupero tutte le risorse della funzione del report,
        // comprese quelle che non hanno ancora allocazioni.
        List<Resource> resources = resourceRepository
                .findByFunction_id(timeReport.getFunction().getId());

        // Recupero tutte le allocazioni del report.
        List<Allocation> allocations = allocationRepository
                .findByTimeReport_IdOrderByIdAsc(timeReportId);

        // Recupero tutte le note del report.
        List<ResourceNote> notes = resourceNoteRepository
                .findByTimeReport_Id(timeReportId);

        BigDecimal maxPercentage = new BigDecimal("100");

        // Per la scelta adottata nell'esercitazione,
        // un report senza risorse non può essere inviato.
        if (resources.isEmpty()) {
            issues.add(new TimeReportValidationIssue(
                    "TIME_REPORT_WITHOUT_RESOURCES",
                    "Non è possibile inviare un report senza risorse",
                    null,
                    null
            ));
        }

        // Controllo separatamente il totale e la nota di ogni risorsa.
        for (Resource resource : resources) {

            // Il totale riparte da zero per ogni risorsa.
            BigDecimal totalPercentage = BigDecimal.ZERO;

            // Sommo soltanto le allocazioni della risorsa corrente.
            for (Allocation allocation : allocations) {
                if (allocation.getResource().getId().equals(resource.getId())) {
                    totalPercentage =
                            totalPercentage.add(allocation.getPercentage());
                }
            }

            // Terminata la somma, controllo il totale definitivo.
            if (totalPercentage.compareTo(maxPercentage) > 0) {
                issues.add(new TimeReportValidationIssue(
                        "ALLOCATION_TOTAL_EXCEEDED",
                        "Il totale delle allocazioni supera il 100%",
                        resource.getId(),
                        null
                ));
            }

            // Un totale inferiore al 100%, incluso lo 0%,
            // richiede una nota giustificativa.
            if (totalPercentage.compareTo(maxPercentage) < 0) {

                boolean hasValidNote = false;

                // Cerco una nota della risorsa corrente
                // con testo non nullo e non composto soltanto da spazi.
                for (ResourceNote note : notes) {
                    if (resource.getId().equals(note.getResource().getId())
                            && note.getText() != null
                            && !note.getText().isBlank()) {

                        hasValidNote = true;

                        // Ho trovato una nota valida:
                        // non occorre controllare le altre.
                        break;
                    }
                }

                // Se non ho trovato una nota valida, registro il problema.
                if (!hasValidNote) {
                    issues.add(new TimeReportValidationIssue(
                            "RESOURCE_NOTE_REQUIRED",
                            "Il totale è inferiore al 100%: serve una nota giustificativa",
                            resource.getId(),
                            null
                    ));
                }
            }
        }

        // Fuori dal ciclo delle risorse, controllo ogni allocazione
        // una sola volta: una percentuale positiva richiede un ruolo.
        for (Allocation allocation : allocations) {
            if (allocation.getPercentage().compareTo(BigDecimal.ZERO) > 0
                    && allocation.getRole() == null) {

                issues.add(new TimeReportValidationIssue(
                        "ALLOCATION_ROLE_REQUIRED",
                        "Un'allocazione positiva deve avere un ruolo",
                        allocation.getResource().getId(),
                        allocation.getId()
                ));
            }
        }

        // Se ci sono problemi, interrompo l'invio.
        // Lo stato non è stato modificato e rimane DRAFT.
        if (!issues.isEmpty()) {
            throw new TimeReportSubmissionException(issues);
        }

        // Tutti i controlli sono superati: passo a SUBMITTED.
        timeReport.submit();

        // Salvo il report. Il commit avverrà al termine della transazione.
        TimeReport savedTimeReport = timeReportRepository.save(timeReport);

        //log.debug("Invio Time Report elaborato: {}", timeReportId);

        // Converto l'entity nel DTO di risposta.
        return timeReportMapper.toResponse(savedTimeReport);
    }
}