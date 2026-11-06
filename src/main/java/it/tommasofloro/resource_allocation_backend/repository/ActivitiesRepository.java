package it.tommasofloro.resource_allocation_backend.repository;

import it.tommasofloro.resource_allocation_backend.entity.Activity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivitiesRepository extends JpaRepository<Activity, Long> {

    @EntityGraph(attributePaths = {"processNode", "processNode.parent"})
    List<Activity> findAllByOrderByCodeAsc();

    @EntityGraph(attributePaths = {"processNode", "processNode.parent"})
    List<Activity> findByCodeIgnoreCaseOrderByCodeAsc(String code);

    @EntityGraph(attributePaths = {"processNode", "processNode.parent"})
    List<Activity> findByNameContainingIgnoreCaseOrderByCodeAsc(String name);

    @EntityGraph(attributePaths = {"processNode", "processNode.parent"})
    List<Activity> findByCodeIgnoreCaseAndNameContainingIgnoreCaseOrderByCodeAsc(String code, String name);
}
