package it.tommasofloro.resource_allocation_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "resource_note",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_resource_note_report_resource",
                columnNames = {"time_report_id", "resource_id"}
        )
)
public class ResourceNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "time_report_id", nullable = false)
    private TimeReport timeReport;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resource_id", nullable = false)
    private Resource resource;

    @Column(name = "note_text", nullable = false, length = 1000)
    private String text;

    public ResourceNote() {
    }

    public ResourceNote(TimeReport timeReport, Resource resource, String text) {
        this.timeReport = timeReport;
        this.resource = resource;
        this.text = text;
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

    public String getText() {
        return text;
    }

    public void updateText(String text) {
        this.text = text;
    }
}
