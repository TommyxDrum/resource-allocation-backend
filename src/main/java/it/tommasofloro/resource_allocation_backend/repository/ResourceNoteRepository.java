package it.tommasofloro.resource_allocation_backend.repository;

import it.tommasofloro.resource_allocation_backend.entity.ResourceNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResourceNoteRepository extends JpaRepository<ResourceNote, Long> {

    //Nota singole della risorsa
    Optional<ResourceNote> findByTimeReport_IdAndResource_Id(
            Long timeReportId, Long resourceId);

    //tutte le note del report
    List<ResourceNote> findByTimeReport_Id(Long timeReportId);
}
