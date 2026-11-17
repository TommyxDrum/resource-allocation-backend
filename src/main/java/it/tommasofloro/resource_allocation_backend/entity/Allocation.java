package it.tommasofloro.resource_allocation_backend.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(
        name = "allocation",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_allocation_report_resource_activity",
                columnNames = {
                        "time_report_id",
                        "resource_id",
                        "activity_id"
                }
        )
)
public class Allocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "time_report_id", nullable = false)
    private TimeReport timeReport;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resource_id", nullable = false)
    private Resource resource;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", nullable = false)
    private Activity activity;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal percentage;

    @Enumerated(EnumType.STRING)
    @Column(name = "allocation_role")
    private AllocationRole role;

    public Allocation() {
    }

    public Allocation(TimeReport timeReport, Resource resource, Activity activity, BigDecimal percentage, AllocationRole role) {
        this.timeReport = timeReport;
        this.resource = resource;
        this.activity = activity;
        this.percentage = percentage;
        this.role = role;
    }

    public void updateDetails(BigDecimal percentage, AllocationRole rele) {
        this.percentage = percentage;
        this.role = rele;
    }

    public Long getId() {
        return id;
    }

    public TimeReport getTimeReport() {
        return timeReport;
    }

    public Resource getResource() {
        return resource;
    }

    public Activity getActivity() {
        return activity;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public AllocationRole getRole() {
        return role;
    }
}
