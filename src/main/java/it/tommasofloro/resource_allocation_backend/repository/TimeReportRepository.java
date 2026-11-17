package it.tommasofloro.resource_allocation_backend.repository;

import it.tommasofloro.resource_allocation_backend.entity.TimeReport;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface TimeReportRepository extends JpaRepository<TimeReport, Long> {

    Optional<TimeReport> findByFunction_idAndYearAndMonth(Long id, Integer year, Integer month);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TimeReport> findForUpdateById(Long id);

    List<TimeReport> findByFunction_IdOrderByYearDescMonthDesc(
            Long functionId);

    boolean existsTimeReportByFunction_IdAndYearAndMonth(Long functionId, Integer year, Integer month);
}
