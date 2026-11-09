package it.tommasofloro.resource_allocation_backend.service.impl;

import it.tommasofloro.resource_allocation_backend.dto.response.TimeReportResponse;
import it.tommasofloro.resource_allocation_backend.entity.TimeReport;
import it.tommasofloro.resource_allocation_backend.exception.TimeReportNotFoundException;
import it.tommasofloro.resource_allocation_backend.mapper.TimeReportMapper;
import it.tommasofloro.resource_allocation_backend.repository.TimeReportRepository;
import it.tommasofloro.resource_allocation_backend.service.TimeReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class TimeReportServiceImpl implements TimeReportService {
    private static  Logger log = LoggerFactory.getLogger(TimeReportServiceImpl.class);

    private final TimeReportRepository timeReportRepository;
    private final TimeReportMapper timeReportMapper;

    public TimeReportServiceImpl(TimeReportRepository timeReportRepository, TimeReportMapper timeReportMapper) {
        this.timeReportRepository = timeReportRepository;
        this.timeReportMapper = timeReportMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public TimeReportResponse findTimeReport(
            Long functionId, Integer year, Integer month) {

        log.debug("Avvio recupero del Time Report della funzione con id {}, anno {}, mese {} ",
                functionId, month, year);

        TimeReport timeReport = timeReportRepository
                .findByFunction_idAndYearAndMonth(functionId, year, month)
                .orElseThrow(() -> new TimeReportNotFoundException(functionId, year, month));

        TimeReportResponse timeReportResponse = timeReportMapper
                .toResponse(timeReport);

        log.debug("Recupero Time Report completato id: {}", timeReport.getId());

        return timeReportResponse;
    }
}