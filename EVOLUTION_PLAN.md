# Piano evolutivo — Gestionale Ristorazione

## Stato del documento

Documento di analisi e progettazione. Non sono state apportate modifiche al codice applicativo.

Fonti: PROJECT_AUDIT.md, analisi di Dwight (backend), Jim (frontend/UX) e Oscar (QA).

## 1. Stato attuale delle funzionalità

L’applicazione è un monolite Java 17 / Spring Boot 3.3.5 con pagine statiche locali, API Spring MVC, JPA/Hibernate, Flyway e database H2 file-based nel profilo local.

Funzionalità presenti:

- inserimento ordini da pad.html;
- suddivisione delle comande tra due cucine;
- progressivi persistenti per cucina;
- visualizzazione e annullamento comande in kitchen.html;
- catalogo piatti e opzioni con API amministrative;
- statistiche aggregate parziali;
- anteprima e invio manuale di ricevute via TCP;
- pagina di eliminazione ordini;
- snapshot storici di nome, prezzo, peso e opzioni nelle righe V2.

Problemi principali:

- ogni ordine viene scritto in due modelli non collegati: V1 (orders) e V2 (customer_orders/kitchen_orders);
- un retry dopo perdita della risposta può creare un ordine duplicato;
- modifica, eliminazione e annullamento possono lasciare le due rappresentazioni incoerenti;
- sales_sessions esiste nello schema ma non viene usata dal flusso;
- il vincolo attuale dei progressivi impedisce il reset per giornata;
- la migrazione Flyway V2 contiene SQL PostgreSQL incompatibile con un bootstrap H2 pulito;
- la stampa è sincrona, hardcoded, senza timeout, registro o coda;
- le statistiche non sono coerenti con annullamenti e cucina;
- i test Spring usano potenzialmente il database H2 reale tracciato in demo/data;
- admin.html, delete.html e il polling hanno lacune di validazione e feedback.

## 2. Architettura proposta

### Fonte unica degli ordini

Adottare V2 come fonte canonica:

customer_orders -> kitchen_orders -> order_items_v2 -> order_item_options

Il modello V1 non deve più ricevere un secondo inserimento. Gli endpoint esistenti (/setordine, /getordini, /gettotali, /deleteordine/{id}) restano disponibili tramite adapter di compatibilità e traducono i dati V2 nel formato atteso dalle pagine attuali.

Per compatibilità aggiungere a customer_orders un public_id UUID univoco. Gli eventuali dati V1 esistenti vanno migrati o mantenuti come archivio di sola lettura dopo una decisione sulla conservazione del file H2.

### Idempotenza

Ogni invio dal tablet deve contenere una Idempotency-Key stabile fino alla conferma. Il database deve imporre una chiave univoca e conservare un hash del payload:

- stessa chiave e stesso hash: restituire la risposta originale;
- stessa chiave e hash diverso: 409 Conflict;
- richieste concorrenti: vincolo unico e rilettura del record già committato.

La risposta deve includere identificativo ordine, giornata, progressivo e stato delle eventuali stampe.

### Stati e transazioni

Le transizioni di ordine e comanda devono essere definite in modo esplicito e aggiornare lo stato aggregato dell’ordine cliente. Le scritture di ordine, righe, progressivi e coda stampa devono essere atomiche. Statistiche e stampa non devono fare I/O esterno dentro la transazione principale.

I lock dei progressivi vanno acquisiti in ordine deterministico per cucina. Le entità modificabili devono usare versionamento ottimistico.

## 3. Nuove schermate e UX

Mantenere gli URL e il flusso rapido attuali:

- pad.html: scelta piatti, carrello e invio;
- kitchen.html?kitchenId=<id>: lavagna della cucina;
- delete.html: accesso operativo agli ordini eliminati;
- admin.html: amministrazione e dashboard.

### Pad ordini

- pulsanti touch di almeno 48x48 pixel;
- carrello sticky su tablet;
- righe distinte per stesso piatto con opzioni o note diverse;
- conferma basata sulla risposta reale del server;
- clientRequestId, bozza locale e riconciliazione dopo caduta LAN;
- totale e progressivi restituiti dal server.

### Cucina

- card leggibili a distanza e modalità schermo intero;
- stati Inizia, Pronto, Evaso, con annullamento confermato;
- filtro attive/evase;
- somma corretta della grammatura;
- anteprima, stampa e ristampa con esito esplicito;
- indicatore Connesso, Offline e ultimo aggiornamento;
- polling sequenziale con timeout e backoff, non setInterval sovrapposto.

### Amministrazione

Organizzare admin.html in sezioni o schede: Menu, Opzioni, Contatori e statistiche, Giornate, Cestino, Export/backup e diagnostica stampa.

Il menu deve filtrare per cucina, stato e testo, consentire modifica completa e preferire l’archiviazione alla cancellazione fisica. Le opzioni inattive devono rimanere visibili e riattivabili.

## 4. Contatori consigliati

### Calcolabili con il modello proposto

- ordini totali, attivi, annullati e recuperati;
- comande per cucina;
- prodotti venduti e quantità per piatto;
- importo lordo, netto e medio per ordine;
- importo e quantità per cucina;
- piatto più e meno venduto;
- distribuzione per fascia oraria;
- quantità e peso complessivo per cucina e piatto;
- numero di modifiche, annullamenti e recuperi;
- ordini aperti e tempi di permanenza, se gli eventi di stato vengono registrati;
- stato e numero dei job di stampa.

Ogni report deve poter filtrare per giornata, intervallo, cucina, piatto e stato. Le vendite annullate o nel cestino non devono entrare nei totali netti.

### Dati che richiedono una decisione o nuove colonne

- incasso effettivamente riscosso: richiede payment_status, importo pagato e timestamp;
- tempi reali di preparazione: richiedono eventi di stato;
- confronto listini tra giornate: richiede versioni menu, oltre agli snapshot già presenti;
- motivi di annullamento e recupero: richiedono campi evento o audit;
- copie effettivamente stampate: richiedono print_jobs e stato per copia.

Evitare contatori incrementali duplicati durante la prima fase. La fonte primaria deve essere l’ordine canonico; i riepiloghi persistenti sono cache verificabili o snapshot di chiusura.

## 5. Gestione delle giornate

Usare sales_sessions come giornata operativa, indipendente dalla mezzanotte:

1. la prima installazione apre una sessione;
2. una sola sessione può essere OPEN;
3. l’operatore apre e chiude la giornata da amministrazione con conferma;
4. la chiusura consolida statistiche, esegue il backup e impedisce nuovi ordini;
5. la nuova giornata crea una nuova sessione e azzera i progressivi solo nel nuovo ambito;
6. lo storico resta consultabile e i totali complessivi non vengono azzerati.

I progressivi devono essere unici per (sales_session_id, kitchen_id, progressive_number). La chiusura con ordini NEW o IN_PROGRESS deve essere bloccata per default; l’operatore deve decidere esplicitamente come gestirli.

## 6. Cestino, eliminazione e recupero

Sostituire la cancellazione fisica con soft-delete transazionale:

- deleted_at;
- deleted_reason;
- previous_status;
- restored_at;
- eventuale autore dell’azione.

Eliminare un ordine dalla vista operativa deve farlo sparire dalla cucina, mantenendo dati e progressivo. Il ripristino deve reinserirlo nello stato precedente e nella cucina originale senza creare un nuovo ordine o nuovo progressivo.

Supportare sia il cestino dell’intero ordine cliente sia l’annullamento controllato di una singola comanda, con ricalcolo coerente dei totali. Non svuotare automaticamente il cestino finché non è definita una politica di conservazione e backup.

## 7. Persistenza H2 e migrazioni

- usare APP_DATA_DIR assoluto, esterno al repository e al container;
- correggere V2 separando le migrazioni H2 da quelle PostgreSQL, oppure riscriverla con SQL portabile;
- da V4 usare SQL ANSI comune ai due database;
- passare a ddl-auto: validate;
- testare Flyway su H2 vuoto e su una copia del database esistente;
- verificare esplicitamente il contenuto e la versione di demo/data/demo.mv.db prima di migrare o scartare dati;
- usare open-in-view=false anche in locale e fare il mapping entro transazioni di lettura;
- ridurre le query del polling con fetch/batch e filtri per sessione/stato.

## 8. Stampa, esportazione e backup

### Stampa

Introdurre una coda persistente print_jobs:

- un job per comanda e cucina;
- host, porta, copie e abilitazione configurabili per cucina;
- stati PENDING, PRINTING, PRINTED, FAILED, CANCELLED;
- timeout di connessione e I/O;
- retry controllato e conteggio copie già inviate;
- lookup esatto dell’ID, senza fallback sul primo ordine;
- ristampa manuale dalla cucina o dall’amministrazione.

La creazione dell’ordine deve confermare prima il salvataggio; la stampa può fallire senza perdere l’ordine e deve rendere visibile l’errore.

### Export e backup

Dal pannello amministrativo offrire:

- CSV ordini per giornata;
- CSV quantità/importi per piatto e cucina;
- JSON completo per integrazioni locali;
- TXT leggibile per riepiloghi;
- export catalogo e opzioni;
- backup H2 ZIP tramite BACKUP TO;
- download e verifica del backup;
- procedura documentata di restore a servizio fermo.

Eseguire backup alla chiusura giornata, con scheduler opzionale e comando manuale. Il backup deve essere provato su una copia prima dell’evento.

## 9. Rischi e compatibilità

Rischi critici:

- migrazione da doppio modello a V2 senza perdita dei dati;
- retry di rete e concorrenza tra tablet;
- reset progressivi incompatibile con il vincolo globale attuale;
- stampa duplicata o con esito incerto;
- H2 non avviabile da schema vuoto;
- dati storici già presenti nel file H2;
- accesso non protetto a amministrazione, cancellazione e console H2;
- test che scrivono sul database reale;
- carico del polling con molte comande.

Compatibilità da preservare:

- endpoint e URL esistenti;
- separazione delle due cucine;
- eliminazione operativa riconoscibile dagli operatori;
- funzionamento senza Internet e senza CDN;
- esecuzione su Java 17 e mini PC Linux;
- dati storici di nome, prezzo, peso e opzioni.

## 10. Piano di implementazione per priorità

### P0 — affidabilità prima dell’evento

1. Isolare i test da demo/data e predisporre fixture deterministiche.
2. Correggere Flyway/H2 e verificare bootstrap da database vuoto.
3. Definire la migrazione V2 come fonte unica e la strategia dati esistenti.
4. Implementare idempotenza e validazione completa del payload.
5. Collegare ogni ordine a una giornata e ordinare i lock dei progressivi.
6. Eliminare I/O stampa e refresh statistiche dalla transazione ordine.
7. Introdurre coda stampa, timeout, lookup esatto e stato visibile.
8. Correggere i bug immediati frontend: risposta HTTP, grammatura, kitchenId, escaping e polling.

### P1 — operatività e amministrazione

1. Completare il workflow della cucina e la ristampa.
2. Rendere completo il CRUD menu con archiviazione e opzioni inattive.
3. Aggiungere dashboard e statistiche filtrabili.
4. Aggiungere export CSV/JSON/TXT e backup H2.
5. Aggiungere indicatori di rete e bozze locali sul tablet.

### P2 — governance e storico

1. Implementare apertura/chiusura giornate con protezioni.
2. Implementare cestino e ripristino unificati.
3. Aggiungere audit, eventuale PIN locale e gestione pagamenti.
4. Aggiungere versioni menu se servono confronti nominali tra giornate.

Ogni fase richiede test automatici isolati, test H2/PostgreSQL dove applicabile, prova di concorrenza, prova di riavvio e collaudo con stampante reale prima del rilascio.

## 11. Decisioni ancora da prendere con l’utente

1. Confermare V2 come fonte unica o mantenere temporaneamente un ponte tra V1 e V2.
2. Confermare H2 file-based come database del mini PC oppure PostgreSQL locale.
3. Stabilire cosa fare degli ordini aperti alla chiusura giornata.
4. Decidere se i progressivi ripartono da 1 per ogni cucina e giornata.
5. Decidere stampa automatica o manuale, numero copie, rotolo 58/80 mm e contenuto dello scontrino.
6. Stabilire se e come registrare pagamenti riscossi.
7. Decidere se demo/data/demo.mv.db contiene dati da migrare o solo dati di sviluppo.
8. Definire ruoli o PIN per amministrazione, chiusura giornata, cestino e backup.
9. Definire la conservazione del cestino e dei backup.

## Esito della fase

La fase di analisi è completa. Il piano non autorizza ancora modifiche al codice applicativo. L’implementazione potrà iniziare solo dopo l’approvazione delle decisioni aperte e del presente documento.
