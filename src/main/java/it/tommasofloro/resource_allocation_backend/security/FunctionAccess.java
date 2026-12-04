package it.tommasofloro.resource_allocation_backend.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import org.springframework.security.access.AccessDeniedException;

@Component
public class FunctionAccess {

    public void checkAccessTo(Long reportFunctionId) {

        //Recupero chi sta facendo la richiesta
        //Quando la richiesta arriva con un JWT valido, Spring Security verifica il token e registra l’autenticazione nel
        //SecurityContext. Questa riga recupera quel contesto con getContext() e poi legge l’oggetto Authentication con getAuthentication()
        //il contesto è associato al thread che sta elaborando la richiesta
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        //Se manca un’autenticazione di tipo JWT, oppure quella presente non risulta autenticata, interrompi l’operazione
        if (!(authentication instanceof JwtAuthenticationToken jwtAuth) || !jwtAuth.isAuthenticated()) {
            throw new AccessDeniedException("Autenticazione JWT richiesta");
        }

        //recupera il JWT associato all’autenticazione
        Object claim = jwtAuth.getToken().getClaim("function_id");

        if (!(claim instanceof Long || claim instanceof Integer)) {
            throw new AccessDeniedException("ID funzione assente o non valido nel JWT");
        }

        long tokenFunctionId = ((Number) claim).longValue();

        if (reportFunctionId == null || reportFunctionId.longValue() != tokenFunctionId) {
            throw new AccessDeniedException("Accesso alla funzione non consentito");
        }
    }
}
