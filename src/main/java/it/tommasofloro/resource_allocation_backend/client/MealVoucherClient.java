package it.tommasofloro.resource_allocation_backend.client;

import it.tommasofloro.resource_allocation_backend.dto.request.MealVoucherCalculationRequest;
import it.tommasofloro.resource_allocation_backend.dto.response.MealVoucherCalculationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class MealVoucherClient {

    private final RestTemplate restTemplate;
    private final String calculationUrl;


    public MealVoucherClient(RestTemplate restTemplate,
                             @Value("${meal-voucher.calculation-url}") String calculationUrl) {
        this.restTemplate = restTemplate;
        this.calculationUrl = calculationUrl;
    }

    public MealVoucherCalculationResponse calculate(MealVoucherCalculationRequest request) {
        return restTemplate.postForObject(
                calculationUrl,
                request,
                MealVoucherCalculationResponse.class
        );
    }
}
