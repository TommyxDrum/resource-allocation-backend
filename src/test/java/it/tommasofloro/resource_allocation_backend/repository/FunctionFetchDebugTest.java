package it.tommasofloro.resource_allocation_backend.repository;


import it.tommasofloro.resource_allocation_backend.entity.Direction;
import it.tommasofloro.resource_allocation_backend.entity.Function;
import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
@SpringBootTest(properties = {
        "logging.level.org.hibernate.SQL=DEBUG",
        "spring.jpa.properties.hibernate.format_sql=true"
})
@Transactional
public class FunctionFetchDebugTest {

    private static final Logger log =
            LoggerFactory.getLogger(FunctionFetchDebugTest.class);

    @Autowired
    private FunctionRepository functionRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void observeDirectionLoading() {
        entityManager.clear();

        log.info("FASE 1 - Recupero delle funzioni");

        List<Function> functionsList = functionRepository.findAll();

        assertFalse(functionsList.isEmpty(),
                "La prova richiede le funzioni caricate da data.sql");

        Function function = functionsList.getFirst();

        Direction direction = function.getDirection();

        boolean loadedAfterQuery = Hibernate.isInitialized(direction);

        log.info("Direzione caricata dopo la query: {}", loadedAfterQuery);

        log.info("FASE 2 - Lettura dell'identificativo");

        Long directionId = direction.getId();
        boolean loadedAfterId = Hibernate.isInitialized(direction);

        log.info("ID: {} - Direzione caricata: {}",
                directionId, loadedAfterId);

        log.info("FASE 3 - Lettura del nome");

        String directionName = direction.getName();
        boolean loadedAfterName = Hibernate.isInitialized(direction);

        log.info("Nome: {} - Direzione caricata: {}",
                directionName, loadedAfterName);

        assertTrue(loadedAfterName);
    }
    }
