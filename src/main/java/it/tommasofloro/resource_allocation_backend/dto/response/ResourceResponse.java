package it.tommasofloro.resource_allocation_backend.dto.response;

// Dati anagrafici della risorsa, indipendenti dal Time Report.
public record ResourceResponse(
        Long id,
        String firstName,
        String lastName,
        String category,
        String employeeCode,
        Long functionId
) {
}
