package it.tommasofloro.resource_allocation_backend.controller;

import it.tommasofloro.resource_allocation_backend.dto.response.TimeReportResponse;
import it.tommasofloro.resource_allocation_backend.service.TimeReportService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/time-report")
public class TimeReportController {

    private final TimeReportService timeReportService;

    public TimeReportController(TimeReportService timeReportService) {
        this.timeReportService = timeReportService;
    }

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
}
