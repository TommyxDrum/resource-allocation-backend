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

Java 21, Spring Boot 3, Maven, Spring Web, Spring Data JPA, Bean Validation, PostgreSQL, Spring Security, JUnit 5, Mockito, MapStruct, OpenAPI/Swagger e Docker Compose.

## Stato del progetto

Progetto configurato con Java 21 e Spring Boot 3.5.16.
Maven 3.10.0 viene eseguito tramite il Maven Wrapper incluso nel repository.
Sono configurati Springdoc OpenAPI con Swagger UI 2.10.0 e MapStruct 1.6.3.

### Primo incremento: consultazione delle Direzioni

Implementati:
- Entity Direction e DirectionRepository.
- DTO DirectionResponse.
- DirectionMapper con implementazione generata da MapStruct.
- DirectionService per recuperare e convertire la lista delle Direzioni.
- DirectionController con endpoint GET /api/directions.

Verificati sulle specifiche originali:
- Direction comprende i campi essenziali id, code e name (sezione 6).
- GET /api/directions corrisponde al percorso indicativo della sezione 5.
- L'endpoint è previsto per Responsabile di Funzione e Addetto HRO.

I test verificano anche la conversione di code e la sua presenza nel JSON.
Le autorizzazioni applicative non sono ancora implementate.
Resta da definire il filtro delle Direzioni visibili al Responsabile,
coerentemente con il suo perimetro.
La persistenza su PostgreSQL resta da verificare.

### Verifiche completate

- Compilazione pulita con JDK 21.0.13.
- Generazione del Mapper tramite MapStruct con JDK 21.
- DirectionServiceTest: conversione dei dati restituiti da un Repository
  simulato, utilizzando il Mapper reale.
- DirectionControllerTest: verifica di HTTP 200 e del JSON restituito,
  con Service simulato e MockMvc in modalità standalone.

Ultima esecuzione mirata: 2 test superati, nessun fallimento,
errore o test saltato.

Il test del Controller non include i filtri di Spring Security.
Non sono ancora verificati l'accesso al database e il funzionamento
completo dell'applicazione.

### Attività successive

Su indicazione del tutor, lo sviluppo Spring prosegue senza predisporre
subito il database. PostgreSQL e l'ambiente Docker sono rimandati
a una fase successiva.

Restano da completare:
- Configurazione di PostgreSQL e dell'ambiente necessario.
- Connessione dell'applicazione al database.
- Verifica dei mapping JPA, dei Repository e dei vincoli persistenti.
- Implementazione e verifica delle autorizzazioni.
- Primo avvio completo ed esecuzione di contextLoads().
- Test di integrazione, transazioni e concorrenza.
- Verifica di OpenAPI/Swagger nell'applicazione avviata.
- Implementazione dei restanti requisiti.

### Compilazione e test da PowerShell

Prerequisito: JDK 21 installato e JAVA_HOME configurato sul suo percorso.
Verificare il JDK utilizzato dal Wrapper:

    .\mvnw.cmd -version

Compilazione pulita dei sorgenti applicativi:F

    .\mvnw.cmd clean compile

Esecuzione dei due test indipendenti dal database:

    .\mvnw.cmd "-Dtest=DirectionServiceTest,DirectionControllerTest" test

Questo comando seleziona soltanto i due test indicati.
Il test contextLoads() resta da eseguire dopo la configurazione
della persistenza.

Il primo utilizzo richiede accesso ai repository Maven per scaricare
la distribuzione e le dipendenze necessarie.

### Avvisi tecnici aperti

Le build hanno mostrato avvisi DNS e di verifica dei certificati
durante il recupero dei metadati dai repository snapshot.
I comandi verificati sono comunque terminati con BUILD SUCCESS.

Durante i test Mockito segnala il caricamento dinamico dell'agente.
La configurazione esplicita dell'agente resta da sistemare.

## Configurazioni locali

Credenziali e configurazioni sensibili non devono essere versionate.
Gli eventuali file di esempio dovranno contenere soltanto valori dimostrativi.
