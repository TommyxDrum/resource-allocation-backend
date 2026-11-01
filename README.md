# Resource Allocation Backend

Progetto formativo backend per la gestione delle allocazioni mensili delle risorse aziendali sulle attività di un catalogo gerarchico.

## Perimetro funzionale

- Consultazione di Direzioni, Funzioni, Risorse e catalogo delle attività.
- Gestione dei Time Report mensili e delle allocazioni.
- Controllo delle percentuali, delle note giustificative e dei ruoli.
- Verifica e invio dei report, con blocco delle modifiche dopo l'invio.
- Monitoraggio e consultazione dei dati consolidati per il profilo HRO.
- Autorizzazioni per Responsabile di Funzione e Addetto HRO.

## Stack previsto

Java 21, Spring Boot 3, Maven, Spring Web, Spring Data JPA, Bean Validation, PostgreSQL, Spring Security, JUnit 5, Mockito, OpenAPI/Swagger e Docker Compose.

## Stato del progetto

Scheletro iniziale configurato con Java 21 e Spring Boot 3.5.16.
Maven 3.10.0 viene eseguito tramite il Maven Wrapper incluso nel repository.
Aggiunta la dipendenza Springdoc OpenAPI con Swagger UI, versione 2.10.0.

Verifiche completate:

- Compilazione dei sorgenti applicativi e dei test tramite PowerShell.
- Esecuzione della fase test-compile anche da IntelliJ IDEA.

La fase test-compile compila i test, ma non li esegue.

Da completare:

- Installazione della distribuzione Ubuntu in WSL 2.
- Configurazione di Docker Engine, Docker Compose e PostgreSQL.
- Configurazione della connessione al database.
- Primo avvio dell'applicazione ed esecuzione dei test.
- Verifica di OpenAPI/Swagger nell'applicazione avviata.
- Implementazione delle funzionalità applicative.

Durante la verifica da IntelliJ sono comparsi avvisi di recupero metadati da repository snapshot, relativi a DNS e certificati.
Il comando è comunque terminato con BUILD SUCCESS.

### Compilazione da PowerShell

Prerequisito: JDK 21 installato e JAVA_HOME configurato sul suo percorso.
Dalla cartella principale del repository eseguire:

    .\mvnw.cmd test-compile

Il primo utilizzo richiede accesso ai repository Maven per scaricare la distribuzione e le dipendenze necessarie.

## Configurazioni locali

Credenziali e configurazioni sensibili non devono essere versionate.
Gli eventuali file di esempio dovranno contenere soltanto valori dimostrativi.
