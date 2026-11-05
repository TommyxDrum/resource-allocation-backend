package it.tommasofloro.resource_allocation_backend.experiment.manytomany;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "demo_students")
public class DemoStudent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "demo_enrollments",
            joinColumns = @JoinColumn(name = "student_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id")
    )

    private Set<DemoCourse> courses = new HashSet<>();

    protected DemoStudent() {
    }

    public DemoStudent(String name) {
        this.name = name;
    }

    public void enrollIn(DemoCourse course) {
        courses.add(course);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<DemoCourse> getCourses() {
        return courses;
    }
}
