package it.tommasofloro.resource_allocation_backend.service.impl;

import it.tommasofloro.resource_allocation_backend.dto.request.AllocationRequest;
import it.tommasofloro.resource_allocation_backend.dto.response.AllocationResponse;
import it.tommasofloro.resource_allocation_backend.entity.*;
import it.tommasofloro.resource_allocation_backend.exception.*;
import it.tommasofloro.resource_allocation_backend.mapper.AllocationMapper;
import it.tommasofloro.resource_allocation_backend.repository.ActivitiesRepository;
import it.tommasofloro.resource_allocation_backend.repository.AllocationRepository;
import it.tommasofloro.resource_allocation_backend.repository.ResourceRepository;
import it.tommasofloro.resource_allocation_backend.repository.TimeReportRepository;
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

    public AllocationServiceImpl(TimeReportRepository timeReportRepository, ResourceRepository resourceRepository, ActivitiesRepository activitiesRepository, AllocationRepository allocationRepository, AllocationMapper allocationMapper) {
        this.timeReportRepository = timeReportRepository;
        this.resourceRepository = resourceRepository;
        this.activitiesRepository = activitiesRepository;
        this.allocationRepository = allocationRepository;
        this.allocationMapper = allocationMapper;
    }


    @Override
    @Transactional
    public AllocationResponse save(
            Long timeReportId,
            AllocationRequest request) {

        log.debug(
                "Avvio salvataggio allocazione: report {}, risorsa {}, attività {}",
                timeReportId, request.resourceId(), request.activityId()
        );

        // 1. Recupero il report e acquisisco il blocco previsto dal repository.
        // Il blocco rimane attivo fino alla conclusione della transazione.
        TimeReport timeReport = timeReportRepository
                .findForUpdateById(timeReportId)
                .orElseThrow(() ->
                        new TimeReportNotFoundException(timeReportId));

        // 2. Solo i report in bozza possono essere modificati.
        if (timeReport.getStatus() != TimeReportStatus.DRAFT) {
            throw new AllocationRuleException(
                    "TIME_REPORT_NOT_EDITABLE",
                    "Il Time Report non è modificabile perché non è in bozza"
            );
        }

        // 3. Recupero la risorsa indicata nella richiesta.
        Resource resource = resourceRepository
                .findById(request.resourceId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(request.resourceId()));

        // La risorsa deve appartenere alla stessa funzione del report.
        // Questo controllo riguarda i dati, non i permessi dell'utente.
        if (!resource.getFunction().getId()
                .equals(timeReport.getFunction().getId())) {

            throw new AllocationRuleException(
                    "RESOURCE_FUNCTION_MISMATCH",
                    "La risorsa non appartiene alla funzione del Time Report"
            );
        }

        // 4. Recupero l'attività: deve esistere per poterla allocare.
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

        // 6. Cerco l'allocazione per la combinazione report + risorsa + attività.
        // Se non esiste, null indica che dovremo crearne una nuova.
        Allocation existingAllocation = allocationRepository
                .findByTimeReport_IdAndResource_IdAndActivity_Id(
                        timeReportId,
                        request.resourceId(),
                        request.activityId())
                .orElse(null);

        // 7. Sommo le percentuali di tutte le allocazioni della risorsa
        // nel report selezionato. Se non ce ne sono, il totale è zero.
        BigDecimal currentTotal = allocationRepository
                .findByTimeReport_IdAndResource_Id(
                        timeReportId,
                        request.resourceId())
                .stream()
                .map(Allocation::getPercentage)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Se sto aggiornando, recupero la percentuale da sostituire.
        // Se sto creando, non c'è una percentuale precedente da sottrarre.
        BigDecimal previousPercentage = existingAllocation == null
                ? BigDecimal.ZERO
                : existingAllocation.getPercentage();

        // Tolgo il vecchio valore e aggiungo quello richiesto.
        // Esempio: totale 80, vecchia percentuale 30, nuova 40 → totale 90.
        BigDecimal newTotal = currentTotal
                .subtract(previousPercentage)
                .add(request.percentage());

        // 8. Verifico il nuovo totale prima di modificare l'entity.
        if (newTotal.compareTo(MAX_PERCENTAGE) > 0) {
            throw new AllocationRuleException(
                    "ALLOCATION_TOTAL_EXCEEDED",
                    "Il totale delle allocazioni della risorsa non può superare il 100%"
            );
        }

        // 9. Superati i controlli, creo oppure aggiorno l'allocazione.
        Allocation allocation;

        if (existingAllocation == null) {
            allocation = new Allocation(
                    timeReport,
                    resource,
                    activity,
                    request.percentage(),
                    request.role()
            );
        } else {
            allocation = existingAllocation;
            allocation.updateDetails(
                    request.percentage(),
                    request.role()
            );
        }

        // 10. Salvo l'allocazione.
        Allocation savedAllocation = allocationRepository.save(allocation);

        log.debug(
                "Salvataggio allocazione elaborato: id {}",
                savedAllocation.getId()
        );

        // 11. Converto l'entity nel DTO di risposta.
        // Il mapper valorizza anche activityCode e activityName.
        return allocationMapper.toResponse(savedAllocation);
    }

    @Override
    @Transactional
    public void delete(Long timeReportId, Long allocationId) {

        log.debug("Avvio cancellazione allocazione {} del time report {}"
                , timeReportId, allocationId);

        TimeReport timeReport = timeReportRepository
                .findById(timeReportId)
                .orElseThrow(() -> new TimeReportNotFoundException(timeReportId));

        Allocation allocation = allocationRepository
                .findByIdAndTimeReportId(timeReportId, allocationId)
                .orElseThrow(() -> new AllocationNotFoundException(timeReportId, allocationId));

        if (timeReport.getStatus() != TimeReportStatus.DRAFT) {
            throw new AllocationRuleException("TIME_REPORT_NOT_EDITABLE",
                    "Il time report inviato non può essere cancellato");
        }

        allocationRepository.delete(allocation);

        log.debug("Cancellazione allocazione {} dal time report {} effettuata"
                , allocationId, timeReportId);
    }
}
