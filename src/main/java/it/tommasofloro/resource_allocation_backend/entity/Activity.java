package it.tommasofloro.resource_allocation_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "activities")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String name;
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "process_node_id", nullable = false)
    private ProcessNode processNode;

    public Activity() {
    }

    public Activity(String code, String name, String description, ProcessNode processNode) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.processNode = processNode;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ProcessNode getProcessNode() {
        return processNode;
    }
}