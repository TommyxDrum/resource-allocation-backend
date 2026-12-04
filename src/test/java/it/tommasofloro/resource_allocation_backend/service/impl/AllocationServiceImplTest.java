package it.tommasofloro.resource_allocation_backend.service.impl;

import it.tommasofloro.resource_allocation_backend.dto.request.AllocationRequest;
import it.tommasofloro.resource_allocation_backend.entity.*;
import it.tommasofloro.resource_allocation_backend.exception.AllocationRuleException;
import it.tommasofloro.resource_allocation_backend.exception.ResourceNotFoundException;
import it.tommasofloro.resource_allocation_backend.exception.TimeReportNotFoundException;
import it.tommasofloro.resource_allocation_backend.mapper.AllocationMapper;
import it.tommasofloro.resource_allocation_backend.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AllocationServiceImplTest {

    @Mock
    private TimeReportRepository timeReportRepository;
    @Mock
    private ActivitiesRepository activitiesRepository;
    @Mock
    private AllocationRepository allocationRepository;
    @Mock
    private AllocationMapper allocationMapper;
    @Mock
    private ResourceRepository resourceRepository;
    @InjectMocks
    private AllocationServiceImpl allocationService;

    @Test
    public void updatePercentageAndRoleOfExistingAllocation() {

        Function function = mock(Function.class);
        Activity activity = mock(Activity.class);

        BigDecimal existPercentage = new BigDecimal("40");
        BigDecimal newPercentage = new BigDecimal("70");

        AllocationRole existRole = AllocationRole.REFERENTE;
        AllocationRole newRole = AllocationRole.SUPPORTO;

        Long timeReportId = 1L;
        Long resourceId = 2L;
        Long activitiesId = 3L;

        Resource resource = new Resource("Anna", "Rossi", " ", "EMP-001", function);

        TimeReport timeReport = new TimeReport(2026, 11, function);
        Allocation existAllocation = new Allocation(timeReport, resource, activity, existPercentage, existRole);
        AllocationRequest allocationRequest = new AllocationRequest(resourceId, activitiesId, newPercentage, newRole);

        when(timeReportRepository.findForUpdateById(timeReportId)).thenReturn(Optional.of(timeReport));
        when(resourceRepository.findById(resourceId)).thenReturn(Optional.of(resource));
        when(function.getId()).thenReturn(10L);
        when(activitiesRepository.findById(activitiesId)).thenReturn(Optional.of(activity));
        when(allocationRepository.findByTimeReport_IdAndResource_IdAndActivity_Id(timeReportId, resourceId, activitiesId)).thenReturn(Optional.of(existAllocation));
        when(allocationRepository.findByTimeReport_IdAndResource_Id(timeReportId, resourceId)).thenReturn(List.of(existAllocation));
        when(allocationRepository.save(existAllocation)).thenReturn(existAllocation);

        allocationService.save(timeReportId, allocationRequest);

        assertEquals(newPercentage, existAllocation.getPercentage());
        assertEquals(newRole, existAllocation.getRole());
    }

    @Test
    public void rejectAllocationWhenTimeReportIsSubmit() {

        Long timeReportId = 1L;
        TimeReport timeReport = mock(TimeReport.class);
        AllocationRequest allocationRequest = mock(AllocationRequest.class);

        when(timeReportRepository.findForUpdateById(timeReportId)).thenReturn(Optional.of(timeReport));

        AllocationRuleException exception = assertThrows(AllocationRuleException.class,
                () -> allocationService.save(timeReportId, allocationRequest));

        assertEquals("TIME_REPORT_NOT_EDITABLE", exception.getMessage());
    }

    @Test
    public void saveThrowsTimeReportNotFoundExceptionWhenReportDoesNotExist() {

        Long timeReportId = 1L;
        AllocationRequest allocationRequest = mock(AllocationRequest.class);

        when(timeReportRepository.findForUpdateById(timeReportId)).thenReturn(Optional.empty());

        TimeReportNotFoundException exception = assertThrows(TimeReportNotFoundException.class,
                () -> allocationService.save(timeReportId, allocationRequest));

        assertEquals("Time report non trovato con id 1", exception.getMessage());
    }

    @Test
    public void saveThrowsResourceNotFoundExceptionWhenResourceNotExist() {

        Long timeReportId = 1L;
        Long resourceId = 2L;

        Activity activity = mock(Activity.class);
        TimeReport timeReport = mock(TimeReport.class);

        //Non posso mockere allocationRequest perché in ResourceNotFoundException è stato dichiarao come parametro request.resourceId)
        //Quindi mockando AllocationRequest, quando l'eccezione richiama request.resourceId, non trovava niente.
        AllocationRequest allocationRequest =
                new AllocationRequest(resourceId, activity.getId(), BigDecimal.ZERO, AllocationRole.REFERENTE);



        when(timeReportRepository.findForUpdateById(timeReportId)).thenReturn(Optional.of(timeReport));
        when(timeReport.getStatus()).thenReturn(TimeReportStatus.DRAFT);
        when(resourceRepository.findById(resourceId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> allocationService.save(timeReportId, allocationRequest));

        assertEquals("Risorsa non trovata con id: 2", exception.getMessage());
    }

    @Test
    public void saveThrowsResourceFunctionAndTimeReportFunctionMissMatch() {

        Long timeReportId = 1L;
        Long resourceId = 2L;
        TimeReportStatus timeReportStatus = TimeReportStatus.DRAFT;

        Function resourceFunction = mock(Function.class);
        when(resourceFunction.getId()).thenReturn(1L);

        Function timeReportFunction = mock(Function.class);
        when(timeReportFunction.getId()).thenReturn(2L);

        TimeReport timeReport = mock(TimeReport.class);
        when(timeReport.getFunction()).thenReturn(timeReportFunction);

        Resource resource = mock(Resource.class);
        when(resource.getFunction()).thenReturn(resourceFunction);

        AllocationRequest request = new AllocationRequest(resourceId, null, null, null);

        when(timeReportRepository.findForUpdateById(timeReportId)).thenReturn(Optional.of(timeReport));
        when(timeReport.getStatus()).thenReturn(timeReportStatus);
        when(resourceRepository.findById(request.resourceId())).thenReturn(Optional.of(resource));
        when(timeReport.getFunction()).thenReturn(timeReportFunction);
        when(resource.getFunction()).thenReturn(resourceFunction);

        AllocationRuleException exception = assertThrows(AllocationRuleException.class,
                () -> allocationService.save(timeReportId, request));

        assertEquals("RESOURCE_FUNCTION_MISMATCH", exception.getMessage());

    }
    
}
