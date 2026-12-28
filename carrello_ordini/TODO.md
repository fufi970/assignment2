# TODO — Primo servizio: gestione carrello e ordini

## Decisione architetturale

- [x] L'intero applicativo utilizza il pattern MVC: Model (entità/repository/servizi), View (HTML/JavaScript) e Controller (endpoint HTTP).
- [x] Separare la logica di business dai controller e non esporre direttamente le entità JPA: usare DTO nelle API.

## Stato attuale

- [ ] Il backend Spring contiene la classe di avvio e il primo flusso MVC di registrazione utente.
- [ ] Il catalogo e il carrello sono file XML statici in `src/main/resources/static/xml`.
- [ ] `carrello.js` calcola i totali nel browser e modifica soltanto il DOM.
- [ ] `checkout.js` intercetta il submit e mostra una conferma senza creare un ordine.
- [ ] Non esiste ancora persistenza, autenticazione applicativa, API REST o collegamento a MySQL.

## Obiettivo del servizio

Realizzare il **Primo servizio: gestione carrello e ordini** richiesto dall’Assignment 2, riusando il modello funzionale e i flussi dell’Assignment 1: consultazione dei prodotti, aggiunta/rimozione dal carrello, variazione delle quantità, calcolo dei subtotali/totale e conferma dell’acquisto.

## 1. Dipendenze e configurazione

- [ ] Aggiungere a `pom.xml` (o mantenere allineato anche `build.gradle`):
  - `spring-boot-starter-data-jpa`;
  - `com.mysql:mysql-connector-j` con scope runtime;
  - `spring-boot-starter-validation`;
  - `spring-boot-starter-web` se richiesto dagli endpoint REST.
- [ ] Configurare `spring.datasource.url`, username, password e driver in `application.properties`/`application.yml`.
- [ ] Impostare `spring.jpa.hibernate.ddl-auto` in modo esplicito (`update` solo per sviluppo; migrazioni versionate per l’ambiente finale).
- [ ] Impostare timezone, charset e logging SQL in profilo di sviluppo senza esporre credenziali nel repository.
- [ ] Aggiungere Docker Compose o istruzioni riproducibili per avviare MySQL, database, utente e password locali.
- [ ] Scegliere una strategia di migrazione (Flyway/Liquibase) e aggiungere schema e dati iniziali.

## 2. Modello dati MySQL/JPA

- [ ] Creare l’entità `Product`/`Prodotto`, migrando i dati oggi presenti nei vari XML di catalogo: id, nome, descrizione, prezzo, immagine, categoria e disponibilità/stock.
- [ ] Creare l’entità `Cart`/`Carrello`, associata all’utente/sessione secondo il modello di autenticazione previsto dalla consegna.
- [ ] Creare `CartItem`/`ElementoCarrello` con quantità e riferimento al prodotto; imporre unicità `(cart_id, product_id)` e quantità positiva.
- [ ] Creare `Order`/`Ordine` con numero/id, utente, data, stato, indirizzo/dati di consegna e totale.
- [ ] Creare `OrderItem`/`RigaOrdine` con snapshot di nome e prezzo, quantità e subtotale: l’ordine non deve cambiare se il prodotto viene aggiornato in seguito.
- [ ] Usare `BigDecimal` per prezzi e totali, mai `double`/`float`.
- [ ] Definire vincoli, indici, chiavi esterne e cascade con attenzione; evitare di cancellare prodotti o ordini per effetto di una cancellazione del carrello.
- [ ] Validare disponibilità e quantità lato server dentro una transazione.

## 3. API REST del primo servizio

- [ ] Implementare controller REST con DTO, senza esporre direttamente le entità JPA.
- [ ] Esporre almeno operazioni equivalenti ai flussi dell’Assignment 1:
  - `GET /api/products` e `GET /api/products/{id}`;
  - `GET /api/cart`;
  - `POST /api/cart/items` per aggiungere un prodotto;
  - `PATCH /api/cart/items/{productId}` per aggiornare la quantità;
  - `DELETE /api/cart/items/{productId}` e `DELETE /api/cart` per rimuovere elementi/svuotare;
  - `POST /api/orders` per confermare il checkout e creare l’ordine;
  - `GET /api/orders` e `GET /api/orders/{id}` per visualizzare gli ordini dell’utente.
- [ ] Definire JSON di richiesta/risposta coerenti: id, prodotto, quantità, prezzo unitario, subtotale e totale.
- [ ] Restituire codici HTTP corretti (`200/201/204`, `400`, `404`, `409`, `500`) e un formato uniforme per gli errori.
- [ ] Aggiungere `@ControllerAdvice` per gestione centralizzata delle eccezioni.
- [ ] Rendere la creazione dell’ordine atomica: verificare carrello e stock, calcolare il totale sul server, salvare ordine e righe, aggiornare stock e svuotare il carrello nella stessa transazione.
- [ ] Prevenire doppia conferma/idempotenza del checkout e race condition su quantità e disponibilità.

## 4. Utente e sicurezza

- [ ] Stabilire come Assignment 2 identifica l’utente (sessione, token o servizio autenticazione) e usare quell’identificativo per isolare carrelli e ordini.
- [ ] Non accettare dal client prezzo, totale o proprietario come dati attendibili: recuperarli dal database.
- [ ] Proteggere gli endpoint del carrello e degli ordini; un utente deve poter leggere/modificare solo le proprie risorse.
- [ ] Validare input e dati di checkout (`@Valid`), non salvare password in chiaro e non registrare dati sensibili nei log.

## 5. Frontend dell’Assignment 1

- [ ] Sostituire il `fetch('/xml/carrello.xml')` in `carrello.js` con `fetch('/api/cart')`.
- [ ] Collegare aggiunta prodotto, incremento/decremento, rimozione e svuotamento alle API; aggiornare la UI solo dopo risposta positiva.
- [ ] Visualizzare errori di rete, quantità non valida, prodotto esaurito e conflitti di disponibilità.
- [ ] Sostituire la conferma simulata in `checkout.js` con `POST /api/orders` e mostrare numero/stato dell’ordine restituito dal server.
- [ ] Inviare al checkout i dati presenti nella pagina e visualizzare il riepilogo ricevuto dall’API; il totale visualizzato deve provenire dal server.
- [ ] Mantenere layout, catalogo, immagini e flussi di navigazione dell’Assignment 1, rimuovendo gradualmente la dipendenza runtime da `carrello.xml`.
- [ ] Aggiornare header/notifica carrello per usare il numero reale di articoli del carrello persistito.

## 6. Test e qualità

- [ ] Aggiungere test unitari dei servizi: prezzi, quantità, totale, prodotto inesistente, stock insufficiente e isolamento utente.
- [ ] Aggiungere test MVC/API per tutti gli endpoint e per i codici di errore.
- [ ] Aggiungere test di integrazione JPA/MySQL (preferibilmente Testcontainers) e test della transazione di checkout.
- [ ] Verificare che un refresh o un nuovo accesso conservi il carrello secondo la politica scelta.
- [ ] Eseguire `./mvnw clean test` e verificare il flusso completo catalogo → carrello → checkout → ordine con MySQL.
- [ ] Aggiornare `README.md` con prerequisiti, configurazione MySQL, avvio, API e credenziali di esempio non sensibili.

## Ordine consigliato di implementazione

1. Configurazione MySQL, migrazioni e dati iniziali.
2. Entità, repository e DTO.
3. Servizi transazionali per carrello e ordine.
4. Controller REST e gestione errori.
5. Collegamento del frontend alle API.
6. Autenticazione/autorizzazione e isolamento utente.
7. Test, documentazione e rimozione dei vecchi XML usati come sorgente del carrello.

## Decisioni da confermare dalla consegna

- [ ] Identificatore dell’utente e modalità di autenticazione/condivisione con gli altri servizi.
- [ ] Stato iniziale e transizioni consentite dell’ordine.
- [ ] Gestione dello stock: presente nel primo servizio o delegata a un altro microservizio.
- [ ] Contratto definitivo degli endpoint richiesto dall’Assignment 2 e convenzione per gli URL.
- [ ] Dati obbligatori di spedizione e pagamento; il pagamento può restare simulato se la consegna non richiede un provider reale.
