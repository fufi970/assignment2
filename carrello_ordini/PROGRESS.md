# Progress — carrello_ordini

## Obiettivo

Realizzare l'applicativo CasaViva con architettura MVC, gestione locale di registrazione/login tramite Spring Boot, Thymeleaf e MySQL, lasciando prodotti e categorie al catalogo esterno esposto dall'applicativo backend.

## Stato attuale

- Registrazione utente disponibile alla pagina `/registrazione`.
- La registrazione salva l'utente nella tabella MySQL `utente` e crea contestualmente il carrello nella tabella `carrello`.
- Login disponibile alla pagina `/login` con verifica della password tramite BCrypt.
- Dopo il login la sessione contiene id, nome, cognome e iniziali dell'utente.
- L'header Thymeleaf mostra, per l'utente autenticato, cerchio con iniziali e link `Logout`; per l'utente anonimo mostra `Accedi` e `Registrati`.
- Il logout invalida la sessione e riporta alla home.
- L'accesso a `/carrello.html` richiede una sessione autenticata; in caso contrario l'utente viene reindirizzato a `/login.html`.
- Le pagine principali sono servite da controller MVC e usano frammenti Thymeleaf per header e footer.
- Il caricamento dei prodotti continua a usare il catalogo/backend esterno tramite API.
- La home carica un numero configurabile di prodotti casuali dal catalogo backend tramite il proxy MVC `/api/prodotti/random`.
- Il click su una categoria carica i prodotti tramite `/api/prodotti?categoria={categoria}`.
- Gli utenti autenticati hanno il link `Ordini` nell'header e possono consultare lo storico ordini.
- Gli endpoint `/api/ordini` e `/api/ordini/{id}` restituiscono lo storico e il dettaglio filtrati per utente.
- Il dettaglio ordine è disponibile anche in XML tramite `/api/ordini/{id}/xml` e viene usato dalla pagina storico.

## File modificati o aggiunti

### Backend Java

- `pom.xml` — dipendenze Spring Data JPA, MySQL, validazione e BCrypt.
- `src/main/resources/application.properties` — configurazione della connessione al database `casaviva`.
- `src/main/java/com/example/springboot/Application.java` — avvio Spring Boot.
- `src/main/java/com/example/springboot/PageController.java` — routing MVC per home, carrello, checkout e privacy.
- `src/main/java/com/example/springboot/config/PasswordConfig.java` — configurazione del `PasswordEncoder` BCrypt.
- `src/main/java/com/example/springboot/user/Utente.java` — entity JPA della tabella `utente`.
- `src/main/java/com/example/springboot/user/UtenteRepository.java` — accesso agli utenti.
- `src/main/java/com/example/springboot/user/LoginForm.java` — form Thymeleaf per il login.
- `src/main/java/com/example/springboot/user/LoginPageController.java` — login, sessione e logout.
- `src/main/java/com/example/springboot/user/RegistrazioneForm.java` — form Thymeleaf per la registrazione.
- `src/main/java/com/example/springboot/user/RegistrazionePageController.java` — pagina e submit della registrazione.
- `src/main/java/com/example/springboot/user/RegistrazioneController.java` — endpoint REST di registrazione ancora disponibile.
- `src/main/java/com/example/springboot/user/RegistrazioneRequest.java` — DTO della registrazione REST.
- `src/main/java/com/example/springboot/user/RegistrazioneResponse.java` — risposta della registrazione REST.
- `src/main/java/com/example/springboot/user/RegistrazioneService.java` — salvataggio utente e creazione carrello in transazione.
- `src/main/java/com/example/springboot/cart/Carrello.java` — entity JPA della tabella `carrello`.
- `src/main/java/com/example/springboot/cart/CarrelloRepository.java` — accesso ai carrelli.

### Template, CSS e JavaScript

- `src/main/resources/templates/fragments/header.html` — header Thymeleaf con stato login, avatar e logout.
- `src/main/resources/templates/fragments/footer.html` — footer Thymeleaf.
- `src/main/resources/templates/index.html` — home convertita a Thymeleaf.
- `src/main/resources/templates/login.html` — pagina login convertita a Thymeleaf.
- `src/main/resources/templates/registrazione.html` — pagina registrazione convertita a Thymeleaf.
- `src/main/resources/templates/carrello.html` — pagina carrello convertita a Thymeleaf.
- `src/main/resources/templates/checkout.html` — pagina checkout convertita a Thymeleaf.
- `src/main/resources/templates/privacy.html` — pagina privacy convertita a Thymeleaf.
- `src/main/resources/static/css/style.css` — stile per navigazione account e avatar circolare.
- `src/main/resources/static/js/request.js` — funzione condivisa per le richieste AJAX dei prodotti e del carrello.

## Decisioni prese

- L'applicativo segue un approccio MVC.
- La registrazione e il login sono gestiti localmente, senza API esterne.
- Le tabelle locali principali sono denominate al singolare: `utente` e `carrello`.
- Prodotti e categorie non vengono duplicati nel database di CasaViva: sono forniti dal catalogo/backend esterno tramite API.
- Gli identificativi dei prodotti del carrello devono provenire da MongoDB e non hanno una foreign key verso MySQL.
- La registrazione crea sempre anche il carrello dell'utente.
- La password non viene salvata in chiaro: viene memorizzata come hash BCrypt.
- Header e footer sono frammenti Thymeleaf inclusi nelle pagine.
- L'URL esterno del catalogo e la base URL delle immagini sono configurati in `application.properties`.
- Il numero di prodotti richiesti è configurato tramite `catalog.products.random-count`.
- L'aggiunta al carrello usa l'endpoint locale `/api/carrello/righe` e persiste le righe in MySQL.
- `carrello.html` legge le righe dell'utente autenticato da MySQL e mostra `Carrello vuoto` quando non ce ne sono.
- Le variazioni di quantità e la rimozione delle righe del carrello vengono persistite in MySQL.
- Il checkout crea atomicamente `ordine` e `ordine_righe`, poi svuota `carrello_righe`.
- L'icona del carrello mostra la somma delle quantità persistite solo per utenti autenticati e solo se maggiore di zero.

## Problemi risolti

- Corretto il nome del file `application.properties`, che aveva uno spazio finale.
- Risolta la connessione dell'applicazione al database MySQL `casaviva`.
- Risolto il salvataggio della registrazione: utente e carrello vengono creati nella stessa transazione.
- Convertite le pagine login e registrazione da HTML statico a pagine Thymeleaf.
- Ripristinato il caricamento dei prodotti dopo la rimozione del vecchio `fragment.js`, introducendo `request.js` condiviso.
- Collegati header e footer tramite frammenti Thymeleaf.
- Implementati login, sessione, avatar con iniziali, link Logout e invalidazione della sessione.
- Protetto l'endpoint MVC `/carrello.html` dagli accessi anonimi.
- Sostituito il caricamento dei prodotti della home dai file XML locali con il catalogo backend.
- Gestita la risposta XML dell'endpoint casuale e il caricamento delle immagini dalla porta `8081`.
- Aggiunto un proxy server-side per evitare problemi CORS tra le porte `8080` e `8081`.
- Implementato l'inserimento delle righe di carrello con controllo autenticazione e duplicati.
- Collegata la pagina carrello alle righe persistite e al catalogo per i dettagli dei prodotti.
- Aggiunti gli endpoint `PATCH` e `DELETE` per aggiornare o eliminare una riga di carrello.
- Implementato `POST /api/checkout` con calcolo server-side del totale e snapshot dei dati prodotto nelle righe ordine.
- Sostituito il contatore simulato dell'header con il conteggio reale ottenuto da `/api/carrello/righe`.
- Corretto l'inclusione dello script del contatore nel frammento Thymeleaf dell'header.
- Verificati compilazione, rendering delle pagine, registrazione, login e logout.

## Prossimi passi

- Riavviare l'applicazione con gli script del progetto dopo ogni modifica, se è già presente un'istanza attiva sulla porta 8080.
- Verificare manualmente dal browser il flusso completo: registrazione → login → visualizzazione avatar/Logout → logout.
- Implementare il salvataggio delle righe del carrello (`carrello_righe`) usando gli id prodotto provenienti da MongoDB.
- Implementare checkout, creazione ordine e trasferimento delle righe in `ordine_righe`.
- Aggiungere i controlli di autorizzazione sulle operazioni che richiedono un utente autenticato.
- Aggiungere o completare i test automatici per autenticazione, carrello e checkout.

> Questo file è un promemoria temporaneo dello stato del progetto e può essere aggiornato durante il lavoro.
