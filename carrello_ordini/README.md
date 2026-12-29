# CasaViva — carrello e ordini

Applicazione Spring Boot per la gestione di utenti, carrelli e ordini. L'interfaccia usa Thymeleaf e JavaScript; i prodotti e le categorie sono forniti dal catalogo backend sulla porta `8081`.

## Architettura

Il progetto segue il pattern MVC:

- **Model**: entity JPA, repository e servizi;
- **View**: template Thymeleaf, frammenti header/footer e JavaScript;
- **Controller**: pagine MVC e API REST.

I controller delegano la logica di business ai servizi e le API restituiscono DTO, non entity JPA.

## Funzionalità disponibili

- registrazione locale con creazione contestuale del carrello;
- login/logout con sessione HTTP e password BCrypt;
- header con iniziali dell'utente e contatore reale del carrello;
- catalogo casuale fornito dal backend esterno;
- caricamento dei prodotti per categoria tramite il catalogo backend;
- aggiunta di prodotti con controllo duplicati;
- visualizzazione del carrello persistito;
- aggiornamento quantità e cancellazione delle righe;
- checkout transazionale;
- creazione di `ordine` e `ordine_righe`;
- svuotamento del carrello dopo checkout riuscito.
- storico degli ordini dell'utente autenticato;
- possibilità di riaggiungere al carrello i prodotti di un ordine precedente.

## Prerequisiti

- Java 17 o superiore;
- Docker;
- MySQL raggiungibile sulla porta `3306`;
- catalogo backend raggiungibile sulla porta `8081`.

Il database utilizzato è `casaviva`. Le credenziali locali vanno configurate nell'ambiente di sviluppo e non devono essere pubblicate nel repository.

## Configurazione

Le proprietà principali sono in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/casaviva
spring.datasource.username=<utente-mysql>
spring.datasource.password=<password-mysql>

catalog.products.random-url=http://localhost:8081/api/prodotti/random
catalog.products.random-count=10
catalog.products.product-url=http://localhost:8081/api/prodotti
catalog.products.image-base-url=http://localhost:8081
```

`catalog.products.random-count` stabilisce quanti prodotti casuali vengono richiesti alla home.

## Avvio

Dalla radice del progetto:

```bash
./start.sh
```

L'applicazione è disponibile su:

```text
http://localhost:8080/
```

Per fermarla, se previsto dall'ambiente locale:

```bash
./stop.sh
```

Dopo modifiche a Java, template o JavaScript è necessario riavviare l'applicazione e, se necessario, eseguire un refresh forzato del browser (`Ctrl+Shift+R`).

## Pagine principali

| URL | Descrizione |
|---|---|
| `/index.html` | Home e catalogo casuale |
| `/registrazione` | Registrazione utente |
| `/login.html` | Login |
| `/logout` | Logout e invalidazione sessione |
| `/carrello.html` | Carrello dell'utente autenticato |
| `/checkout.html` | Checkout dell'utente autenticato |
| `/privacy.html` | Informativa privacy |
| `/health` | Health check dell'applicazione, restituisce HTTP 200 |
| `/health/db` | Verifica la connessione MySQL; restituisce 200 se attiva, 503 altrimenti |

## API dell'applicazione

### Autenticazione

```text
POST /api/auth/register
POST /login
GET  /logout
```

### Catalogo

La home usa il proxy MVC locale, che inoltra le richieste al catalogo sulla porta `8081`:

```text
GET /api/prodotti/random
GET /api/prodotti?categoria={categoria}
GET /api/prodotti/{id}
```

Il catalogo esterno restituisce XML. Le immagini vengono caricate dalla base URL configurata in `catalog.products.image-base-url`.

### Carrello

Tutte le operazioni richiedono un utente autenticato:

```text
GET    /api/carrello/righe
POST   /api/carrello/righe
PATCH  /api/carrello/righe/{prodottoId}
DELETE /api/carrello/righe/{prodottoId}
```

Esempio per aggiungere un prodotto:

```json
{
  "prodottoId": "670000000000000000000101"
}
```

Esempio per modificare la quantità:

```json
{
  "quantita": 2
}
```

### Checkout

```text
POST /api/checkout
```

Esempio di richiesta:

```json
{
  "nome": "Mario",
  "cognome": "Rossi",
  "indirizzo": "Via Roma 1",
  "citta": "Roma",
  "cap": "00100",
  "pagamento": "CARTA"
}
```

Il backend calcola il totale usando i prezzi del catalogo, salva uno snapshot nelle righe ordine e svuota `carrello_righe` nella stessa transazione.

### Ordini

```text
GET /api/ordini
GET /api/ordini/{id}
GET /api/ordini/{id}/xml
```

Gli endpoint restituiscono solo gli ordini appartenenti all'utente autenticato. La pagina `/ordini.html` usa il dettaglio XML per mostrare destinatario, stato, data, totale e righe dell'ordine; ogni riga può essere aggiunta nuovamente al carrello.

Il formato XML del dettaglio è analogo a `carrello.xml`: contiene un elemento radice `<ordine>` e una sequenza di elementi prodotto `<elemento>`.

## Tabelle MySQL

- `utente`: utenti registrati e password BCrypt;
- `carrello`: un carrello per ogni utente;
- `carrello_righe`: id prodotto MongoDB e quantità;
- `ordine`: dati dell'ordine, destinatario, pagamento, stato e totale;
- `ordine_righe`: snapshot del prodotto, prezzo, quantità e subtotale.

Non esistono tabelle locali per prodotti o categorie: il catalogo rimane nel backend/MongoDB.

## Test e stato noto

Compilazione:

```bash
./mvnw -q -DskipTests compile
```

Il flusso applicativo è stato verificato manualmente con MySQL per registrazione, login, carrello e checkout.

La suite `./mvnw test` contiene ancora test iniziali del template Spring Boot che si aspettano `Greetings from Spring Boot!` e l'endpoint `/home`; questi test devono essere aggiornati ai flussi CasaViva.

Le prossime funzionalità principali sono l'integrazione del filtro prodotti per categoria, lo storico ordini, la validazione dello stock, i test automatici e la gestione centralizzata degli errori.
