package it.tommasofloro.resource_allocation_backend.repository;

import it.tommasofloro.resource_allocation_backend.entity.MealVoucher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MealVoucherCountRepository extends JpaRepository<MealVoucher, Long> {

    List<MealVoucher> findByTimeReport_id(Long timeReportId);
}
