package it.tommasofloro.resource_allocation_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "meal_voucher_counts",
uniqueConstraints = @UniqueConstraint(
        name = "uk_meal_voucher_report_resource",
        columnNames = {"time_report_id", "resource_id"}
))
public class MealVoucher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "voucher_count", nullable = false)
    private int voucherCount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "time_report_id", nullable = false)
    private TimeReport timeReport;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resource_id", nullable = false)
    private Resource resource;

    public MealVoucher() {
    }

    public MealVoucher(int mealVoucher, TimeReport timeReport, Resource resource) {
        this.voucherCount = mealVoucher;
        this.timeReport = timeReport;
        this.resource = resource;
    }

    public Long getId() {
        return id;
    }

    public int getVoucherCount() {
        return voucherCount;
    }

    public TimeReport getTimeReport() {
        return timeReport;
    }

    public Resource getResource() {
        return resource;
    }
}
