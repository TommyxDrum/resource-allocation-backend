package it.tommasofloro.resource_allocation_backend.service;

import it.tommasofloro.resource_allocation_backend.dto.response.TimeReportDetailResponse;
import it.tommasofloro.resource_allocation_backend.dto.response.TimeReportResourceDetailResponse;
import it.tommasofloro.resource_allocation_backend.dto.response.TimeReportResponse;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;

public interface TimeReportService {

    TimeReportResponse findTimeReport(
            Long functionId, Integer year, Integer month) throws AccessDeniedException;

    List<TimeReportResponse> findByFunctionId(Long functionId);

    TimeReportDetailResponse findDetailById(Long timeReportId);

    TimeReportResourceDetailResponse findResourceDetail(Long reportId, Long resourceId);

    TimeReportResponse createTimeReport(Long functionId, Integer year, Integer month);

    TimeReportResponse submit(Long timeReportId);

}
