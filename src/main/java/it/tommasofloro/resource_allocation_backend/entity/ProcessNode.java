package it.tommasofloro.resource_allocation_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "process_nodes")
public class ProcessNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private ProcessNode parent;

    public ProcessNode() {
    }

    public ProcessNode(String code, String name, ProcessNode parent) {
        this.code = code;
        this.name = name;
        this.parent = parent;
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

    public ProcessNode getParent() {
        return parent;
    }
}
