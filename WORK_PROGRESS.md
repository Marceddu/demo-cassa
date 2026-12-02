# Stato lavori — 2026-12-02

## Stato generale

Sviluppo sospeso su richiesta dell’utente. Non sono stati avviati nuovi agenti, non sono stati eseguiti test in questa sospensione e non sono state eseguite ulteriori modifiche al codice o al database.

Backup locale pre-implementazione:

- backups/pre-implementation-20261202-001027
- include il progetto e i file H2 presenti in demo/data

## Funzionalità implementate parzialmente

Nel working tree sono presenti modifiche backend preparatorie e strutturali:

- nuovi modelli e repository per giornate operative, sequenze per giornata/cucina, snapshot menu, job di stampa e baseline statistiche;
- nuovi DTO per giornate, backup, stampa, cestino, snapshot menu e reset statistiche;
- estensioni a modelli, DTO e repository esistenti per sessioni, storico e statistiche;
- nuove eccezioni applicative;
- configurazione H2/profilo locale e profilo prod aggiornata;
- migrazioni separate per H2 e PostgreSQL, più migrazione comune V4;
- configurazione di risorse di test presenti in src/test/resources.

Queste modifiche non costituiscono ancora funzionalità complete: non sono state verificate con compilazione o test.

## File e aree modificate

- src/main/java/com/example/demo/dto/
- src/main/java/com/example/demo/model/
- src/main/java/com/example/demo/repo/
- src/main/java/com/example/demo/exception/ApiErrorHandler.java
- src/main/resources/application.properties
- src/main/resources/application-local.yml
- src/main/resources/application-prod.yml
- src/main/resources/db/migration/h2/
- src/main/resources/db/migration/postgresql/
- src/main/resources/db/migration/common/
- src/test/resources/

Sono state rimosse dal percorso originale le migrazioni V1, V2 e V3 e ricollocate nelle directory vendor. Questa modifica deve essere verificata con attenzione prima di qualsiasi avvio su database reale.

Non risultano modifiche a:

- src/main/java/com/example/demo/controller/
- src/main/java/com/example/demo/service/
- src/main/resources/static/

Di conseguenza le API operative, il flusso di stampa, le pagine e l’integrazione completa non sono ancora aggiornati.

## Lavori incompleti

- integrazione dei nuovi modelli nei servizi e nei controller;
- idempotenza effettiva del salvataggio ordine;
- distinzione completa tra cancellazione dalla cucina, annullamento vendita e recupero;
- apertura/chiusura giornate e blocco transazionale degli ordini concorrenti;
- progressivi realmente scoping per giornata e cucina;
- statistiche, baseline e reset collegati ai dati reali;
- coda di stampa asincrona, due copie/due tagli, retry e ristampa;
- gestione menu e dashboard amministrativa;
- frontend tablet, cucina semplice e cestino;
- export e backup/restore esposti dalle API e dall’interfaccia;
- test isolati, test di compilazione e verifica su H2 vuoto/database esistente;
- verifica di compatibilità con dati H2 già presenti.

## Errori e problemi noti

- Nessun test è stato eseguito in questa sospensione, quindi non è noto se il progetto compili.
- La riorganizzazione delle migrazioni non è stata verificata su H2 vuoto né su una copia del database esistente.
- I nuovi modelli non sono ancora collegati ai servizi/controller esistenti.
- Il database operativo non è stato modificato; il backup è stato creato prima dell’implementazione.
- Il fleet mostra gli agenti senza attività corrente; non sono state riavviate o sollecitate ulteriormente le sessioni.

## Test eseguiti

Nessuno durante questa fase di sospensione. Non dichiarare superati compilazione, migrazioni, test API, stampa o regressioni.

## Prossimo task concreto

Riprendere con Dwight sul task backend: collegare i modelli/migrazioni già presenti a servizi e controller, completare i contratti API per Jim, quindi eseguire solo su database separati una compilazione e i test minimi di bootstrap H2. Dopo un backend verificato, assegnare a Jim il frontend e infine a Oscar la QA completa.
