package it.tommasofloro.resource_allocation_backend.service;

import it.tommasofloro.resource_allocation_backend.dto.response.TimeReportResponse;

import java.util.List;

public interface TimeReportService {

    TimeReportResponse findTimeReport(
            Long functionId, Integer year, Integer month);

}
