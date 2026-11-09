package it.tommasofloro.resource_allocation_backend.repository;

import it.tommasofloro.resource_allocation_backend.entity.TimeReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TimeReportRepository extends JpaRepository<TimeReport, Long> {

    Optional<TimeReport> findByFunction_idAndYearAndMonth(Long id, Integer year, Integer month);
}
