# Resource Allocation Backend

Progetto formativo backend per la gestione delle allocazioni mensili delle risorse aziendali sulle attività di un catalogo gerarchico.

## Perimetro funzionale

- Consultazione di Direzioni, Funzioni, Risorse e catalogo delle attività.
- Creazione e consultazione dei Time Report mensili.
- Gestione delle allocazioni e delle note giustificative.
- Controllo delle percentuali e dei ruoli operativi.
- Invio dei report, con blocco delle modifiche dopo l'invio.
- Monitoraggio e consultazione dei dati consolidati per il profilo HRO.
- Autorizzazioni per Responsabile di Funzione e Addetto HRO.

Il perimetro descrive l'obiettivo complessivo. Le funzionalità ancora
da realizzare sono indicate nelle attività successive.

## Stack

- Java 21 e Spring Boot 3.5.16.
- Maven Wrapper 3.10.0.
- Spring Web, Spring Data JPA e Bean Validation.
- H2 in memoria per lo sviluppo locale.
- MapStruct 1.6.3.
- Springdoc OpenAPI con Swagger UI 2.10.0.
- SLF4J per il logging.
- JUnit 5 e Mockito per i test.

PostgreSQL e l'ambiente Docker sono rimandati a una fase successiva.
Le dipendenze Spring Security sono state rimosse per la fase attuale.

## Organizzazione del codice

- `entity`: modello persistente e relazioni JPA.
- `repository`: accesso ai dati tramite Spring Data JPA.
- `dto.request`: dati ricevuti dalle API e relativa validazione.
- `dto.response`: dati restituiti dalle API.
- `mapper`: conversioni tra entity e DTO tramite MapStruct.
- `service`: interfacce delle operazioni applicative.
- `service.impl`: implementazioni e logica di business.
- `controller`: endpoint e gestione degli aspetti HTTP.
- `exception`: eccezioni applicative e gestione centralizzata degli errori.

I controller dipendono dalle interfacce dei service e restituiscono DTO,
senza esporre direttamente le entity.

## Funzionalità implementate

### Struttura organizzativa

- Consultazione delle Direzioni.
- Consultazione delle Funzioni, anche per Direzione.
- Consultazione delle Risorse appartenenti a una Funzione.

Una Funzione esistente senza Risorse restituisce una lista vuota.
Una Funzione inesistente restituisce HTTP 404 con codice
`FUNCTION_NOT_FOUND`.

### Catalogo delle attività

- Modellazione di `ProcessNode` e `Activity`.
- Consultazione delle attività con dati del processo e del nodo padre.
- Ricerca per codice esatto e nome parziale.
- Filtri facoltativi, combinabili e non sensibili a maiuscole/minuscole.
- Ordinamento dei risultati per codice.

Per l'esercitazione, il catalogo è organizzato su due livelli:
macroprocesso e processo, con attività associate al processo.

Il filtro per macroprocesso è rimandato a un approfondimento con il tutor
sulle query JPQL.

### Time Report

- Creazione su richiesta per Funzione, anno e mese.
- Assegnazione iniziale dello stato `DRAFT`.
- Vincolo univoco nel database su Funzione, anno e mese.
- Consultazione di un report per Funzione e periodo.
- Elenco dei report di una Funzione, ordinati per anno e mese decrescenti.
- Dettaglio del report con Risorse e percentuali totali.
- Dettaglio della singola Risorsa con allocazioni e nota.

La creazione del report non inserisce allocazioni a zero nel database.
La consultazione recupera le Risorse della Funzione e calcola il totale:
in assenza di allocazioni, la percentuale restituita è zero.

Questa soluzione utilizza l'appartenenza corrente delle Risorse alla
Funzione; non gestisce uno storico dei trasferimenti organizzativi.

### Allocazioni

- Inserimento o aggiornamento per Time Report, Risorsa e Attività.
- Cancellazione di un'allocazione appartenente al report indicato.
- Vincolo univoco sulla combinazione report, Risorsa e Attività.
- Percentuale compresa tra 0 e 100, con massimo due cifre decimali.
- Controllo del totale della Risorsa, che non può superare il 100%.
- Ruolo operativo obbligatorio per le allocazioni positive.
- Controllo dell'appartenenza della Risorsa alla Funzione del report.
- Modifiche consentite soltanto quando il report è `DRAFT`.

Una percentuale pari a zero è ammessa e non equivale alla cancellazione.
Il ruolo operativo dell'allocazione è distinto dai ruoli applicativi
Responsabile di Funzione e Addetto HRO.

### Note giustificative

- Inserimento o aggiornamento della nota per report e Risorsa.
- Vincolo univoco sulla coppia report e Risorsa.
- Testo non vuoto, con limite di 1.000 caratteri.
- Consultazione della nota nel dettaglio della Risorsa.
- Controllo dell'appartenenza della Risorsa alla Funzione del report.
- Modifiche consentite soltanto quando il report è `DRAFT`.

Il limite di 1.000 caratteri è una scelta dell'esercitazione.
La nota è riferita alla Risorsa nel report, non alla singola allocazione.

### Invio del Time Report

L'invio controlla che:

- Il report sia in stato `DRAFT`.
- La Funzione abbia almeno una Risorsa.
- Il totale delle allocazioni di ogni Risorsa non superi il 100%.
- Ogni Risorsa sotto il 100%, comprese quelle allo 0%, abbia una nota valida.
- Ogni allocazione positiva abbia un ruolo.

I problemi relativi ai dati vengono raccolti in una lista.
Se presenti, l'API restituisce HTTP 409 e mantiene il report in `DRAFT`.
Se i controlli passano, il report diventa `SUBMITTED`.

Il salvataggio di allocazioni e note e la cancellazione delle allocazioni
rifiutano le modifiche ai report inviati. Un secondo invio viene rifiutato.

Per l'esercitazione è consentito inviare un report con tutte le Risorse
allo 0%, purché ciascuna abbia una nota valida. Non è consentito inviare
un report senza Risorse.

L'endpoint separato di verifica preventiva è rimandato:
i controlli sono attualmente eseguiti durante l'invio.

## Endpoint

I percorsi riportati utilizzano le convenzioni attualmente adottate.

### Struttura organizzativa e catalogo

| Metodo | Percorso | Operazione |
|---|---|---|
| GET | `/api/directions` | Elenco Direzioni |
| GET | `/api/functions` | Elenco Funzioni |
| GET | `/api/functions/direction/{id}` | Funzioni della Direzione |
| GET | `/api/functions/{id}/resources` | Risorse della Funzione |
| GET | `/api/activities` | Ricerca attività con parametri facoltativi `code` e `name` |

### Time Report, allocazioni e note

| Metodo | Percorso | Operazione |
|---|---|---|
| POST | `/api/time-reports` | Creazione report |
| GET | `/api/time-reports/functions/{functionId}` | Elenco report della Funzione |
| GET | `/api/time-reports/{year}/{month}/functions/{functionId}` | Report della Funzione per periodo |
| GET | `/api/time-reports/{timeReportId}` | Dettaglio report |
| GET | `/api/time-reports/{timeReportId}/resources/{resourceId}` | Dettaglio Risorsa nel report |
| PUT | `/api/time-reports/{timeReportId}/allocations` | Inserimento o aggiornamento allocazione |
| DELETE | `/api/time-reports/{timeReportId}/allocations/{allocationId}` | Cancellazione allocazione |
| PUT | `/api/time-reports/{timeReportId}/resources/{resourceId}/note` | Inserimento o aggiornamento nota |
| POST | `/api/time-reports/{timeReportId}/submit` | Invio report, senza body |

## Transazioni e concorrenza

Le operazioni di scrittura sono gestite tramite `@Transactional`.

Le modifiche ad allocazioni e note, la cancellazione delle allocazioni
e l'invio acquisiscono un blocco pessimistico sul Time Report attraverso
`findForUpdateById()`, configurato con `PESSIMISTIC_WRITE`.

Queste operazioni utilizzano lo stesso report come punto di coordinamento.
Il blocco resta attivo fino alla conclusione della transazione.

`@Transactional` definisce il confine transazionale: da sola non impedisce
a due richieste di leggere e modificare contemporaneamente gli stessi dati.

La creazione dei report utilizza un controllo preliminare di esistenza
e un vincolo univoco nel database. Il vincolo impedisce duplicati anche
quando due richieste superano entrambe il controllo preliminare.

Le prove sistematiche di concorrenza restano da completare,
anche sul database PostgreSQL previsto per la fase successiva.

## Gestione degli errori

Il `GlobalExceptionHandler` centralizza le risposte di errore.

- HTTP 400: parametri non validi o non convertibili.
- HTTP 404: risorse applicative non trovate.
- HTTP 409: conflitti con le regole applicative o i vincoli dei dati.
- Errori di invio: risposta con `code`, `message` e lista `issues`.

Le violazioni di integrità del database ricevono attualmente una risposta
generica `DATA_INTEGRITY_CONFLICT`. Si tratta di una gestione semplificata:
non identifica singolarmente tutti i vincoli violati.

## Database locale e dati fittizi

L'applicazione utilizza H2 in memoria.

Hibernate crea le tabelle dalle entity tramite:

```properties
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.defer-datasource-initialization=true
```

Il file `src/main/resources/data.sql` contiene dati dimostrativi
per la struttura organizzativa, le Risorse, il catalogo e i Time Report.

L'inizializzazione SQL viene eseguita dopo la creazione delle tabelle.

I dati sono temporanei: a ogni riavvio il database viene ricreato
e vengono caricati nuovamente i dati di esempio. Le modifiche effettuate
tramite API durante la precedente esecuzione non vengono conservate.

## Logging

Le implementazioni dei service utilizzano SLF4J per registrare
l'avvio delle operazioni, gli identificativi coinvolti e i risultati
essenziali, prevalentemente a livello DEBUG.

Il livello DEBUG è abilitato per il package applicativo `service`.
Il gestore centralizzato registra gli errori con livelli appropriati.

Controller, mapper, DTO ed entity evitano di duplicare i messaggi
già prodotti dai service. Il contenuto delle note non viene registrato
nei log applicativi.

## Sicurezza

Su indicazione del tutor, in questa fase tutte le rotte sono accessibili
senza autenticazione e autorizzazione. Login e JWT sono sospesi.

I controlli di appartenenza tra Risorsa e Funzione del report verificano
la coerenza dei dati; non sostituiscono l'autorizzazione dell'utente.

È previsto lo studio di AOP con un'annotazione personalizzata e un Aspect.
La logica da applicare sarà definita nella fase dedicata.

I requisiti di autorizzazione restano da implementare:
il Responsabile opera nel proprio perimetro e HRO accede alle consultazioni
previste per il proprio ruolo.

## Stato delle verifiche

### Verifiche manuali

Sono state eseguite compilazioni e prove manuali su H2 tramite Postman,
console SQL e PowerShell durante lo sviluppo di:

- Consultazione della struttura organizzativa e del catalogo.
- Ricerca delle attività.
- Creazione e consultazione dei report.
- Gestione delle allocazioni.
- Salvataggio, aggiornamento e consultazione delle note.
- Invio dei report e gestione dei problemi.

È stato verificato il rifiuto di un report duplicato direttamente nel database.
Una prova con due richieste di creazione concorrenti ha restituito
una risposta 201 e una risposta 409.

Questa prova HTTP non ha distinto se il conflitto sia stato intercettato
dal controllo preliminare del service oppure dal vincolo nel database.

Le verifiche manuali non costituiscono una copertura completa dei casi
negativi, della concorrenza o delle regressioni.

### Test automatici

Test già presenti:

- `DirectionServiceTest`: conversione dei dati di un repository simulato
  utilizzando il mapper reale.
- `DirectionControllerTest`: verifica di HTTP 200 e JSON con service
  simulato e MockMvc standalone.

Ultima esecuzione mirata documentata: 2 test superati, nessun fallimento,
errore o test saltato. Questa esecuzione precede gli ultimi incrementi.

Sono state svolte anche prove didattiche sul caricamento LAZY/EAGER;
la loro presenza nel repository va distinta dalla suite di regressione.

I test automatici dei nuovi flussi, `contextLoads()` e le verifiche
di integrazione restano da completare. La scrittura dei nuovi test
è rimandata a una fase di studio dedicata.

## Avvio da PowerShell

Prerequisito: JDK 21 installato e `JAVA_HOME` configurato sul suo percorso.
Eseguire i comandi dalla cartella principale del repository.

Verifica del JDK utilizzato:

```powershell
.\mvnw.cmd -version
```

Compilazione pulita dei sorgenti applicativi:

```powershell
.\mvnw.cmd clean compile
```

Questo comando non esegue i test.

Avvio dell'applicazione:

```powershell
.\mvnw.cmd spring-boot:run
```

L'applicazione risponde su http://localhost:8080.
Per interromperla utilizzare `Ctrl+C`.

Il primo utilizzo richiede accesso ai repository Maven per scaricare
la distribuzione e le dipendenze necessarie.

### Console H2

Indirizzo: http://localhost:8080/h2-console

- Driver Class: `org.h2.Driver`
- JDBC URL: `jdbc:h2:mem:resourceallocation`
- User Name: `sa`
- Password: vuota

Questa configurazione è destinata allo sviluppo locale con dati fittizi.

### Esecuzione dei test esistenti sulle Direzioni

```powershell
.\mvnw.cmd "-Dtest=DirectionServiceTest,DirectionControllerTest" test
```

Il comando seleziona soltanto i due test indicati.

## Attività successive

- Completamento del monitoraggio degli invii per HRO.
- Consultazione dei dati consolidati, limitata ai report `SUBMITTED`.
- Approfondimento del filtro del catalogo per macroprocesso.
- Riesame con il tutor dell'endpoint separato di verifica.
- Studio e implementazione di annotazioni personalizzate e Aspect.
- Implementazione delle autorizzazioni.
- Completamento della gestione degli errori di validazione dei body JSON.
- Test automatici dei nuovi flussi e verifica di `contextLoads()`.
- Test di integrazione, rollback, vincoli e concorrenza.
- Verifica del blocco di tutte le operazioni di modifica dopo l'invio.
- Configurazione e verifica della persistenza su PostgreSQL.
- Verifica della documentazione OpenAPI e dell'interfaccia Swagger UI.
- Revisione finale rispetto alle specifiche e ai criteri di completamento.

## Avvisi tecnici aperti

Sono comparsi problemi DNS e di verifica dei certificati durante
il recupero di dipendenze e metadati dai repository Maven.

Alcuni tentativi sono falliti; quelli successivi hanno consentito
il download delle dipendenze, la compilazione e l'avvio.

Durante i test Mockito segnala il caricamento dinamico dell'agente.
La configurazione esplicita dell'agente resta da sistemare.

All'avvio viene segnalata l'abilitazione predefinita di Open Session in View.
La configurazione e i confini transazionali saranno riesaminati.

## Configurazioni locali

Credenziali e configurazioni sensibili non devono essere versionate.
I dati di esempio devono essere fittizi.

La configurazione H2 attuale, con console abilitata e rotte pubbliche,
è destinata all'esercitazione locale e non alla produzione.