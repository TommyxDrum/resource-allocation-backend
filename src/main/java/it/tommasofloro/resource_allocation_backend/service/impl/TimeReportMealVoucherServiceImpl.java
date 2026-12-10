package it.tommasofloro.resource_allocation_backend.service.impl;

import it.tommasofloro.resource_allocation_backend.client.MealVoucherClient;
import it.tommasofloro.resource_allocation_backend.dto.request.MealVoucherCalculationRequest;
import it.tommasofloro.resource_allocation_backend.dto.request.ResourcePercentageRequest;
import it.tommasofloro.resource_allocation_backend.dto.response.MealVoucherCalculationResponse;
import it.tommasofloro.resource_allocation_backend.dto.response.TimeReportDetailResponse;
import it.tommasofloro.resource_allocation_backend.entity.MealVoucher;
import it.tommasofloro.resource_allocation_backend.entity.Resource;
import it.tommasofloro.resource_allocation_backend.entity.TimeReport;
import it.tommasofloro.resource_allocation_backend.entity.TimeReportStatus;
import it.tommasofloro.resource_allocation_backend.exception.MealVoucherNotCalculateException;
import it.tommasofloro.resource_allocation_backend.exception.ResourceNotFoundException;
import it.tommasofloro.resource_allocation_backend.exception.TimeReportNotFoundException;
import it.tommasofloro.resource_allocation_backend.repository.MealVoucherCountRepository;
import it.tommasofloro.resource_allocation_backend.repository.ResourceRepository;
import it.tommasofloro.resource_allocation_backend.repository.TimeReportRepository;
import it.tommasofloro.resource_allocation_backend.security.FunctionAccess;
import it.tommasofloro.resource_allocation_backend.service.TimeReportMealVoucherService;
import it.tommasofloro.resource_allocation_backend.service.TimeReportService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TimeReportMealVoucherServiceImpl implements TimeReportMealVoucherService {

    private final TimeReportService timeReportService;
    private final FunctionAccess functionAccess;
    private final MealVoucherClient mealVoucherClient;
    private final ResourceRepository resourceRepository;
    private final MealVoucherCountRepository mealVoucherCountRepository;
    private final TimeReportRepository timeReportRepository;

    public TimeReportMealVoucherServiceImpl(
            TimeReportService timeReportService,
            FunctionAccess functionAccess,
            MealVoucherClient mealVoucherClient, ResourceRepository resourceRepository, MealVoucherCountRepository mealVoucherCountRepository, TimeReportRepository timeReportRepository) {
        this.timeReportService = timeReportService;
        this.functionAccess = functionAccess;
        this.mealVoucherClient = mealVoucherClient;
        this.resourceRepository = resourceRepository;
        this.mealVoucherCountRepository = mealVoucherCountRepository;
        this.timeReportRepository = timeReportRepository;
    }


    @Override
    public MealVoucherCalculationResponse calculate(Long timeReportId) {

        TimeReportDetailResponse report = timeReportService.findDetailById(timeReportId);

        functionAccess.checkAccessTo(report.functionId());

        if (report.status() != TimeReportStatus.SUBMITTED) {
            throw new MealVoucherNotCalculateException(report.id());
        }

        List<ResourcePercentageRequest> resources = report.resources().stream()
                .map(resource -> new ResourcePercentageRequest(
                        resource.resourceId(),
                        resource.totalPercentage()
                ))
                .toList();

        if (resources.isEmpty()) {
            return new MealVoucherCalculationResponse(java.util.Map.of());
        }

        MealVoucherCalculationResponse response =
                mealVoucherClient.calculate(new MealVoucherCalculationRequest(resources));

        List<MealVoucher> mealVouchers = response.vouchersByResourceId().entrySet().stream()
                .map(entry -> {
                    Long resourceId = entry.getKey();
                    int voucherCount = entry.getValue();

                    Resource resource = resourceRepository.findById(resourceId)
                            .orElseThrow(() -> new ResourceNotFoundException(resourceId));

                    TimeReport timeReport = timeReportRepository.findById(timeReportId)
                            .orElseThrow(() -> new TimeReportNotFoundException(timeReportId));

                    return new MealVoucher(voucherCount, timeReport, resource);
                }).toList();

        mealVoucherCountRepository.saveAll(mealVouchers);

        return response;
    }
}