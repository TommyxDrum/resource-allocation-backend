package it.tommasofloro.resource_allocation_backend.dto.response;

public record ActivityResponse(
        Long id,
        String code,
        String name,
        String description,
        Long processNodeId,
        String processNodeName, //processo
        String parentNodeName //Macro-processo
) {
}
