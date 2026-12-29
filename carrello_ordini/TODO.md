# TODO — CasaViva: carrello e ordini

## Stato dell'implementazione

### Completato

- [x] Adottare l'architettura MVC con controller, servizi, repository, entity JPA, DTO e template Thymeleaf.
- [x] Configurare Spring Boot, Thymeleaf, JPA, MySQL, validazione e BCrypt.
- [x] Collegare l'applicazione al database MySQL `casaviva`.
- [x] Creare la registrazione locale dell'utente.
- [x] Creare automaticamente un carrello durante la registrazione.
- [x] Implementare login, logout e sessione HTTP dell'utente.
- [x] Proteggere `/carrello.html` e `/checkout.html` dagli utenti non autenticati.
- [x] Convertire home, login, registrazione, carrello, checkout, privacy, header e footer in pagine/frammenti Thymeleaf.
- [x] Recuperare i prodotti casuali dal catalogo backend tramite `/api/prodotti/random?n=...`.
- [x] Rendere configurabile il numero di prodotti casuali con `catalog.products.random-count`.
- [x] Usare il proxy Spring Boot per evitare problemi CORS tra le porte `8080` e `8081`.
- [x] Salvare le righe in `carrello_righe` usando l'id MongoDB del prodotto.
- [x] Impedire l'inserimento duplicato dello stesso prodotto nello stesso carrello.
- [x] Aggiornare la quantità di una riga persistita in MySQL.
- [x] Eliminare una riga persistita in MySQL.
- [x] Mostrare il contenuto persistito del carrello dell'utente autenticato.
- [x] Mostrare `Carrello vuoto` quando il carrello non contiene righe.
- [x] Aggiornare il contatore dell'header con la somma delle quantità persistite.
- [x] Creare `ordine` e `ordine_righe` durante il checkout.
- [x] Salvare nelle righe ordine uno snapshot di nome prodotto, prezzo, quantità e subtotale.
- [x] Calcolare il totale del checkout lato server usando `BigDecimal`.
- [x] Svuotare `carrello_righe` solo dopo la creazione riuscita dell'ordine.
- [x] Verificare manualmente registrazione, login, carrello, aggiornamento, cancellazione e checkout con MySQL.

### Da completare — priorità alta

- [ ] Aggiornare i test iniziali `HelloControllerTest` e `HelloControllerIntegrationTest`, che verificano ancora il testo `Greetings from Spring Boot!` e l'endpoint inesistente `/home`.
- [ ] Aggiungere test automatici per registrazione, login, autorizzazione, aggiunta duplicata, lettura carrello, aggiornamento quantità e cancellazione.
- [ ] Aggiungere test di integrazione del checkout: ordine, righe ordine, totale e svuotamento atomico del carrello.
- [x] Integrare nella home l'endpoint backend per categoria, ad esempio `/api/prodotti?categoria=lampade`.
- [ ] Verificare e gestire l'indisponibilità dei prodotti e lo stock lato server durante aggiunta e checkout.
- [ ] Aggiungere gestione centralizzata degli errori con `@ControllerAdvice` e formato JSON uniforme.

### Da completare — priorità media

- [ ] Aggiungere `GET /api/ordini` per lo storico ordini dell'utente autenticato.
- [ ] Aggiungere `GET /api/ordini/{id}` per il dettaglio di un ordine dell'utente autenticato.
- [ ] Aggiungere una pagina Thymeleaf per lo storico e il dettaglio degli ordini.
- [ ] Aggiungere un endpoint per svuotare manualmente tutto il carrello, se richiesto dal flusso finale.
- [ ] Impedire doppie conferme checkout e gestire race condition con locking/idempotenza.
- [ ] Rimuovere gradualmente i file XML locali non più usati come sorgente runtime del catalogo e del carrello.

### Da completare — qualità, sicurezza e deploy

- [ ] Sostituire `spring.jpa.hibernate.ddl-auto=update` con migrazioni versionate Flyway o Liquibase.
- [ ] Spostare credenziali e configurazioni variabili in variabili d'ambiente o profili Spring, senza password nel repository.
- [ ] Aggiungere Docker Compose o istruzioni complete per avviare MySQL e il catalogo backend.
- [ ] Valutare CSRF, cookie `HttpOnly`/`Secure`, gestione sessione e protezione degli endpoint in produzione.
- [ ] Disabilitare o limitare `spring.jpa.show-sql` nei profili non di sviluppo.
- [ ] Aggiornare la documentazione API e aggiungere esempi di richieste/risposte.
- [ ] Eseguire `./mvnw clean test` senza fallimenti dopo l'aggiornamento dei test.

## Decisioni architetturali

- Prodotti e categorie restano nel catalogo backend/MongoDB e non vengono duplicati nel database CasaViva.
- MySQL conserva utenti, carrelli, righe carrello, ordini e righe ordine.
- Gli id prodotto sono ObjectId MongoDB memorizzati in MySQL come `prodotto_id` senza foreign key verso MongoDB.
- Il pagamento è simulato con i valori `CARTA` e `CONTRASSEGNO`.
- Il prezzo dell'ordine viene recuperato dal catalogo e salvato come snapshot in `ordine_righe`.
