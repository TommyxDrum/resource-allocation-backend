package it.tommasofloro.resource_allocation_backend.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "time_reports")
public class TimeReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_year", nullable = false)
    private Integer year;

    @Column(name = "report_month", nullable = false)
    private Integer month;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "function_id", nullable = false)
    private Function function;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TimeReportStatus status;

    public TimeReport() {
    }

    public TimeReport(Integer year, Integer month, Function function) {
        this.year = year;
        this.month = month;
        this.function = function;
        this.status = TimeReportStatus.DRAFT;
    }

    public Long getId() {
        return id;
    }

    public Integer getYear() {
        return year;
    }

    public Integer getMonth() {
        return month;
    }

    public Function getFunction() {
        return function;
    }

    public TimeReportStatus getStatus() {
        return status;
    }
}