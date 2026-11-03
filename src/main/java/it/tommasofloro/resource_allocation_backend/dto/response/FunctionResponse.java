package it.tommasofloro.resource_allocation_backend.dto.response;

public record FunctionResponse(
        Long id,
        String code,
        String name,
        Long directionId  //Esponiamo solo l'identificativo della direzione
    ) {
}
