# Resource Allocation Backend

Progetto formativo backend per la gestione delle allocazioni mensili delle risorse aziendali sulle attività di un catalogo gerarchico.

## Perimetro funzionale

- Consultazione di Direzioni, Funzioni, Risorse e catalogo delle attività.
- Gestione dei Time Report mensili e delle allocazioni.
- Controllo delle percentuali, delle note giustificative e dei ruoli.
- Verifica e invio dei report, con blocco delle modifiche dopo l'invio.
- Monitoraggio e consultazione dei dati consolidati per il profilo HRO.
- Autorizzazioni per Responsabile di Funzione e Addetto HRO.

## Stack

- Java 21 e Spring Boot 3.5.16.
- Maven Wrapper 3.10.0.
- Spring Web, Spring Data JPA e Bean Validation.
- H2 in memoria per lo sviluppo locale.
- MapStruct 1.6.3.
- Springdoc OpenAPI con Swagger UI 2.10.0.
- JUnit 5 e Mockito per i test.

PostgreSQL e l'ambiente Docker sono rimandati a una fase successiva.
Le dipendenze Spring Security sono state rimosse per la fase attuale.

## Stato del progetto

### Consultazione di Direzioni, Funzioni e Risorse

Implementati entity, repository, DTO di risposta, mapper MapStruct,
service e controller per Direzioni e Funzioni.

Endpoint disponibili:

| Metodo | Percorso | Risultato |
|---|---|---|
| GET | /api/directions | Elenco delle Direzioni |
| GET | /api/functions | Elenco delle Funzioni con directionId |
| GET | /api/functions/direction/{id} | Funzioni appartenenti alla Direzione indicata |
| GET | /api/functions/{id}/resources | Risorse appartenenti alla Funzione indicata |

Direction comprende id, code e name.
Function comprende id, code, name e la relazione con Direction.

I controller restituiscono DTO, separati dalle entity persistenti.
Il mapper delle Funzioni converte direction.id nel campo directionId.

Per una Funzione esistente, la consultazione delle Risorse restituisce
HTTP 200 con una lista, anche vuota. Per una Funzione inesistente,
il gestore centralizzato restituisce HTTP 404 con il codice FUNCTION_NOT_FOUND.

### Database locale e dati fittizi

L'applicazione utilizza H2 in memoria.
Hibernate crea le tabelle dalle entity tramite ddl-auto=create-drop.

Il file src/main/resources/data.sql carica:

- Due Direzioni: Tecnologia e Risorse Umane.
- Tre Funzioni: Sviluppo, Infrastrutture e Selezione.

Gli inserimenti delle Funzioni recuperano l'ID della Direzione tramite
una sottoquery sul codice.

La proprietà spring.jpa.defer-datasource-initialization=true permette
di eseguire data.sql dopo la creazione delle tabelle.

I dati sono temporanei: a ogni riavvio il database viene ricreato
e vengono caricati nuovamente i dati di esempio.

### Logging

DirectionService e FunctionService utilizzano SLF4J per registrare,
a livello DEBUG, l'inizio della consultazione e il numero di risultati.

Il livello DEBUG è abilitato per il package applicativo service.
Controller, mapper, DTO ed entity non duplicano questi messaggi.

### Sicurezza

Su indicazione del tutor, in questa fase tutte le rotte sono accessibili
senza autenticazione e autorizzazione.

Login e JWT sono sospesi.
È previsto lo studio di AOP, con un'annotazione personalizzata e un Aspect;
la logica da applicare sarà definita nella fase dedicata.

I requisiti di autorizzazione del progetto restano da implementare:
il Responsabile opera nel proprio perimetro e HRO consulta tutte le Funzioni.

### Consultazione del Time Report

- Modellato il Time Report con funzione, anno, mese e stato.
- Definito il vincolo univoco su funzione, anno e mese.
- Implementato GET /api/time-reports/{year}/{month}/functions/{functionId}.
- La risposta include id, anno, mese, functionId e stato.
- Gestiti report non trovato, parametri non validi ed errori di conversione.
- Inserito un report DRAFT dimostrativo in data.sql.

Verificati manualmente tramite Postman:
- 200 per il report esistente.
- 404 per un report assente.
- 400 per un mese fuori intervallo.
- 400 per un parametro numerico non convertibile.

Da completare:
- Definizione della modalità di creazione dei report con il tutor.
- Allocazioni, totali per risorsa e note.
- Validazione dell'invio e blocco delle modifiche dopo l'invio.
- Test automatici dedicati.

## Verifiche completate

- Compilazione pulita con JDK 21.0.13.
- Generazione dei mapper tramite MapStruct.
- Avvio dell'applicazione con H2 e creazione delle tabelle.
- Consultazione manuale delle API di Direzioni e Funzioni.
- Verifica dei dati fittizi restituiti e dei directionId delle Funzioni.
- Verifica dei log DEBUG di DirectionService durante una richiesta HTTP.



Test automatici già presenti:

- DirectionServiceTest: conversione dei dati di un repository simulato,
  utilizzando il mapper reale.
- DirectionControllerTest: verifica di HTTP 200 e JSON,
  con service simulato e MockMvc standalone.

Ultima esecuzione mirata documentata: 2 test superati, nessun fallimento,
errore o test saltato. Questa esecuzione precede le ultime modifiche.

La scrittura dei nuovi test è rimandata a una fase di studio dedicata.
Le verifiche manuali non sostituiscono i test automatici.
contextLoads(), test delle Funzioni e test di integrazione restano da verificare.

## Avvio da PowerShell

Prerequisito: JDK 21 installato e JAVA_HOME configurato sul suo percorso.
Eseguire i comandi dalla cartella principale del repository.

Verifica del JDK utilizzato:

```powershell
.\mvnw.cmd -version
```

Compilazione pulita:

```powershell
.\mvnw.cmd clean compile
```

Avvio dell'applicazione:

```powershell
.\mvnw.cmd spring-boot:run
```

L'applicazione risponde su http://localhost:8080.
Per interromperla utilizzare Ctrl+C.

Il primo utilizzo richiede accesso ai repository Maven per scaricare
la distribuzione e le dipendenze necessarie.

### Console H2

Indirizzo: http://localhost:8080/h2-console

- Driver Class: org.h2.Driver
- JDBC URL: jdbc:h2:mem:resourceallocation
- User Name: sa
- Password: vuota

Questa configurazione è destinata allo sviluppo locale con dati fittizi.

### Test automatici esistenti

```powershell
.\mvnw.cmd "-Dtest=DirectionServiceTest,DirectionControllerTest" test
```

Il comando seleziona soltanto i due test indicati.

### Ricerca nel catalogo delle attività

- Implementata la consultazione delle attività con dati del processo
  e del suo padre.
- Implementati i filtri facoltativi per codice esatto e nome parziale,
  anche combinati, ignorando maiuscole e minuscole.
- Verificato manualmente il funzionamento tramite Postman.
- Filtro per macroprocesso da implementare dopo un approfondimento
  con il tutor sulle query JPQL.
- Ipotesi attuale: catalogo composto da macroprocesso e processo,
  con attività associate al processo.

## Attività successive

- Implementazione della consultazione delle Risorse.
- Implementazione del catalogo e dei restanti requisiti applicativi.
- Applicazione ragionata del logging alle nuove funzionalità.
- Studio e implementazione di annotazioni personalizzate e Aspect.
- Implementazione delle autorizzazioni.
- Scrittura dei nuovi test e verifica di contextLoads().
- Test di integrazione, vincoli, transazioni e concorrenza.
- Configurazione e verifica della persistenza su PostgreSQL.
- Verifica manuale di OpenAPI e Swagger UI.

## Avvisi tecnici aperti

Sono comparsi problemi DNS e di verifica dei certificati durante
il recupero di dipendenze e metadati dai repository Maven.

Un primo tentativo di avvio è fallito per un problema DNS;
il tentativo successivo ha scaricato le dipendenze e avviato l'applicazione.

Durante i test Mockito segnala il caricamento dinamico dell'agente.
La configurazione esplicita dell'agente resta da sistemare.

All'avvio viene segnalata l'abilitazione predefinita di Open Session in View;
la configurazione e i confini transazionali saranno riesaminati.

## Configurazioni locali

Credenziali e configurazioni sensibili non devono essere versionate.
I dati di esempio devono essere fittizi.
La configurazione H2 attuale non è una configurazione di produzione.