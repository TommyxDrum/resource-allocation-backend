package it.tommasofloro.resource_allocation_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "resources")
public class Resource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;
    private String category;
    private String employeeCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "function_Id", nullable = false)
    private Function function;

    public Resource() {
    }

    public Resource(String firstName, String lastName, String category, String employeeCode, Function function) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.category = category;
        this.employeeCode = employeeCode;
        this.function = function;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getCategory() {
        return category;
    }

    public Function getFunction() {
        return function;
    }
}
