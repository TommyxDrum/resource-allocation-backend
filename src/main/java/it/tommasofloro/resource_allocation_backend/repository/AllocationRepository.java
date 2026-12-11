package it.tommasofloro.resource_allocation_backend.repository;

import it.tommasofloro.resource_allocation_backend.entity.Activity;
import it.tommasofloro.resource_allocation_backend.entity.Allocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AllocationRepository extends JpaRepository<Allocation, Long> {

    List<Allocation> findByTimeReport_IdOrderByIdAsc(Long timeReportId);  //Cerca la liste delle allocazioni di un time report

    Optional<Allocation> findByTimeReport_IdAndResource_IdAndActivity_Id(  //Cerca un'allocazione specifica
                                                                           Long timeReportId,
                                                                           Long resourceId,
                                                                           Long activityId);

    List<Allocation> findByTimeReport_IdAndResource_Id(  //Es. recupera tutte le allocazioni della risorsa 1 nel report 1
                                                         Long timeReport,
                                                         Long resourceId);

    Optional<Allocation> findByIdAndTimeReportId(Long allocationId, Long timeReportId);

    Optional<Allocation> findByIdAndTimeReport_IdAndResource_Id(Long id, Long timeReportId, Long resourceId);
}
