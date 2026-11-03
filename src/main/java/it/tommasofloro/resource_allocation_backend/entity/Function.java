package it.tommasofloro.resource_allocation_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "functions")
public class Function {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "direction_id", nullable = false)
    private Direction direction;

    public Function() {
    }

    public Function(String code, String name, Direction direction) {
        this.code = code;
        this.name = name;
        this.direction = direction;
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

    public Direction getDirection() {
        return direction;
    }
}
