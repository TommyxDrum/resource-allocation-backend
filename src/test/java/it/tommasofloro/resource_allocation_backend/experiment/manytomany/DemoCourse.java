package it.tommasofloro.resource_allocation_backend.experiment.manytomany;

import jakarta.persistence.*;

@Entity
@Table(name = "demo_courses")
public class DemoCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;

    public DemoCourse() {
    }

    public DemoCourse(String title) {
        this.title = title;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }
}
