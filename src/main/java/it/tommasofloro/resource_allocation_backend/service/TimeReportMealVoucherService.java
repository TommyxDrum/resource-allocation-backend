package it.tommasofloro.resource_allocation_backend.service;

import it.tommasofloro.resource_allocation_backend.dto.response.MealVoucherCalculationResponse;

public interface TimeReportMealVoucherService {

    MealVoucherCalculationResponse calculate(Long timeReportId);
}
