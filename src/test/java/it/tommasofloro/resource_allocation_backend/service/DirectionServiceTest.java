package it.tommasofloro.resource_allocation_backend.service;

import it.tommasofloro.resource_allocation_backend.dto.response.DirectionResponse;
import it.tommasofloro.resource_allocation_backend.entity.Direction;
import it.tommasofloro.resource_allocation_backend.mapper.DirectionMapper;
import it.tommasofloro.resource_allocation_backend.repository.DirectionRepository;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DirectionServiceTest {

    @Test
    void findAllReturnsMappedDirections() {
        DirectionRepository repository = mock(DirectionRepository.class);
        DirectionMapper mapper = Mappers.getMapper(DirectionMapper.class);
        DirectionService service = new DirectionService() {
            @Override
            public List<DirectionResponse> findAll() {
                return List.of();
            }
        };

        when(repository.findAll()).thenReturn(List.of(
                new Direction("TEC", "Tecnologia"),
                new Direction("HR", "Risorse Umane")
        ));

        List<DirectionResponse> result = service.findAll();

        assertEquals(List.of(
                new DirectionResponse(null, "TEC", "Tecnologia"),
                new DirectionResponse(null, "HR","Risorse Umane")
        ), result);
    }
}
