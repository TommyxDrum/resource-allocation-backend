package it.tommasofloro.resource_allocation_backend.controller;

import it.tommasofloro.resource_allocation_backend.dto.request.AllocationRequest;
import it.tommasofloro.resource_allocation_backend.dto.request.AllocationUpdateRequest;
import it.tommasofloro.resource_allocation_backend.dto.request.ResourceNoteRequest;
import it.tommasofloro.resource_allocation_backend.dto.request.TimeReportCreateRequest;
import it.tommasofloro.resource_allocation_backend.dto.response.*;
import it.tommasofloro.resource_allocation_backend.service.AllocationService;
import it.tommasofloro.resource_allocation_backend.service.ResourceNoteService;
import it.tommasofloro.resource_allocation_backend.service.TimeReportMealVoucherService;
import it.tommasofloro.resource_allocation_backend.service.TimeReportService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/time-report")
public class TimeReportController {

    private final TimeReportService timeReportService;
    private final AllocationService allocationService;
    private final ResourceNoteService resourceNoteService;
    private final TimeReportMealVoucherService timeReportMealVoucherService;


    public TimeReportController(
            TimeReportService timeReportService, AllocationService allocationService, ResourceNoteService resourceNoteService, TimeReportMealVoucherService timeReportMealVoucherService) {
        this.timeReportService = timeReportService;
        this.allocationService = allocationService;
        this.resourceNoteService = resourceNoteService;
        this.timeReportMealVoucherService = timeReportMealVoucherService;
    }

    // Richiesta singolo report
    @GetMapping("/{year}/{month}/functions/{functionId}")
    public TimeReportResponse findByFunctionAndPeriod(
            @PathVariable("year")
            @Positive(message = "L'anno deve essere positivo") Integer year,

            @PathVariable("month")
            @Min(value = 1, message = "Il mese deve essere almeno 1")
            @Max(value = 12, message = "Il mese deve essere massimo 12")
            Integer month,

            @PathVariable("functionId")
            @Positive(message = "L'id della funzione delle essere positivo")
            Long functionId
    ) {

        return timeReportService.findTimeReport(
                functionId, year, month);
    }

    //Richiesta elenco time report
    @GetMapping("/functions/{functionId}")
    public List<TimeReportResponse> findByFunctionId(
            @PathVariable("functionId")
            @Positive(message = "L'identificativo della funzione deve essere positivo")
            Long functionId) {

        return timeReportService.findByFunctionId(functionId);
    }

    @GetMapping("/{timeReportId}")
    public TimeReportDetailResponse findDetailById(
            @PathVariable("timeReportId")
            @Positive(message = "L'identificativo del time report deve essere positivo")
            Long timeReportId) {

        return timeReportService.findDetailById(timeReportId);
    }

    @GetMapping("/{timeReportId}/resource/{resourceId}")
    public TimeReportResourceDetailResponse findDTimeReportResourceDetail(
            @PathVariable("timeReportId")
            @Positive(message = "L'identificativo del time report deve essere positivo")
            Long timeReportId,

            @PathVariable("resourceId")
            @Positive(message = "L'identificativo della risorsa deve essere positivo")
            Long resourceId) {

        return timeReportService.findResourceDetail(timeReportId, resourceId);
    }

    @PostMapping("/{timeReportId}/allocations")
    public AllocationResponse saveAllocation(
            @PathVariable("timeReportId")
            @Positive(message = "L'identificativo del Time Report deve essere positivo")
            Long timeReportId,

            @Valid @RequestBody AllocationRequest request) {

        return allocationService.save(timeReportId, request);
    }

    @PutMapping("/{timeReportId}/allocation")
    public AllocationResponse updateAllocation(
            @PathVariable("timeReportId")
            @Positive(message = "L'identificativo del time report deve essere positivo")
            Long timeReportId,

            @Valid
            @RequestBody AllocationUpdateRequest request) {

        return allocationService.updateAllocation(timeReportId, request.resourceId(), request);
    }

    @DeleteMapping("/{timeReportId}/allocations/{allocationId}")
    public ResponseEntity<Void> deleteAllocation(
            @PathVariable("timeReportId")
            @Positive(message = "L'identificativo del time report deve essere positivo")
            Long timeReportId,

            @PathVariable("allocationId")
            @Positive(message = "L'identificativo dell'allocazione deve essere positivo")
            Long allocationId) {

        allocationService.delete(allocationId, timeReportId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TimeReportResponse createTimeReport(
            @Valid @RequestBody TimeReportCreateRequest request) {
        return timeReportService.createTimeReport(
                request.functionId(),
                request.year(),
                request.month());
    }

    @PutMapping("/{timeReportId}/resources/{resourceId}/note")
    public ResourceNoteResponse saveResourceNote(
            @PathVariable("timeReportId")
            @Positive(message = "L'id del time report deve essere positivo")
            Long timeReportId,

            @PathVariable("resourceId")
            @Positive(message = "L'id della risorsa deve essere positivo")
            Long resourceId,

            @Valid @RequestBody ResourceNoteRequest request) {

        return resourceNoteService.save(
                timeReportId, resourceId, request);
    }

    @PostMapping("/{timeReportId}/submit")
    public TimeReportResponse submit(
            @PathVariable("timeReportId")
            @Positive(message = "L'id del time report deve essere positivo")
            Long timeReportId
    ) {
        return timeReportService.submit(timeReportId);
    }

    @PostMapping("/{timeReportId}/meal-vouchers")
    public MealVoucherCalculationResponse calculateMealVouchers(
            @PathVariable("timeReportId") Long timeReportId) {
        return timeReportMealVoucherService.calculate(timeReportId);
    }
}