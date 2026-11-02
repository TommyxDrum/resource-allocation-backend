package it.tommasofloro.resource_allocation_backend.controller;

import it.tommasofloro.resource_allocation_backend.dto.response.DirectionResponse;
import it.tommasofloro.resource_allocation_backend.service.DirectionService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class DirectionControllerTest {

    @Test
    void findAllReturnsDirectionsAsJson() throws Exception {
        DirectionService service = mock(DirectionService.class);

        when(service.findAll()).thenReturn(List.of(
                new DirectionResponse(1L, "TEC", "Tecnologia"),
                new DirectionResponse(2L, "HR","Risorse Umane")
        ));

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new DirectionController(service))
                .build();

        mockMvc.perform(get("/api/directions"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Tecnologia"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Risorse Umane"))
                .andExpect(jsonPath("$[0].code").value("TEC"))
                .andExpect(jsonPath("$[1].code").value("HR"));
    }
}
