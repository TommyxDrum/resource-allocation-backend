package it.tommasofloro.resource_allocation_backend.repository;

import it.tommasofloro.resource_allocation_backend.dto.response.FunctionResponse;
import it.tommasofloro.resource_allocation_backend.entity.Function;
import it.tommasofloro.resource_allocation_backend.entity.Resource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FunctionRepository extends JpaRepository<Function, Long> {

    //aggiungeremo i filtri quando avremo definito l’operazione che li richiede

    List<Function> findByDirectionId(Long functionId);

}
