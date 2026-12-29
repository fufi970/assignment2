# Archivio prodotti

Applicazione web Jakarta EE per la gestione del catalogo prodotti Casa Viva,
eseguita su Tomcat 10.1 con Java 17 e MongoDB.

## Funzionalità

- autenticazione amministratore tramite sessione;
- gestione prodotti: elenco, ricerca, dettaglio, inserimento, modifica,
  cancellazione e immagini;
- dashboard su `/dashboard` con totale, disponibilità e raggruppamenti per
  categoria e marca;
- pagina `/status` con stato MongoDB catalogo, health check frontend e database
  MySQL frontend;
- API XML pubbliche per il recupero dei prodotti.

Le pagine dell’interfaccia richiedono il login. Le API sotto `/api/` restano
pubbliche per permettere al frontend di consumare il catalogo.

## Avvio

Prerequisiti: Docker, Docker Compose e Maven.

```bash
./start.sh
```

L’applicazione è disponibile su [http://localhost:8081/](http://localhost:8081/).
Per fermarla usare `./stop.sh`.

## Configurazione

La configurazione MongoDB è in `config/mongodb.properties` e viene montata nel
container come `/run/secrets/mongodb.properties`:

```properties
mongodb.uri=mongodb://utente:password@mongodb:27017/casaviva?authSource=admin
mongodb.database=casaviva
mongodb.collection=prodotti
```

La configurazione dei controlli di stato è in `config/status.properties`:

```properties
frontend.health.url=http://frontend:8080/health
frontend.db.type=mysql
frontend.db.host=frontend-db
frontend.db.port=3306
frontend.db.name=frontend
frontend.db.user=frontend_user
frontend.db.password=password
```

Il controllo del database frontend esegue `SELECT 1`. In produzione la password
dovrebbe essere fornita tramite Docker secret. Le credenziali amministrative
sono in `config/admin.properties`; la password è un hash SHA-256.

## Rotte principali

| Metodo | Rotta | Descrizione |
|---|---|---|
| `GET` | `/login` | Pagina di accesso |
| `GET` | `/home` | Home amministrativa |
| `GET` | `/prodotti` | Gestione catalogo |
| `GET` | `/dashboard` | Riepilogo del catalogo |
| `GET` | `/status` | Stato dei servizi |

## API XML

| Metodo | Endpoint | Descrizione |
|---|---|---|
| `GET` | `/api/prodotti/{id}` | Recupera un prodotto per ObjectId |
| `GET` | `/api/prodotti?categoria=lampade` | Recupera i prodotti di una categoria |
| `GET` | `/api/prodotti/random?n=5` | Recupera da 1 a 100 prodotti casuali |

La documentazione completa delle API è disponibile in [API.md](API.md).

## Build e test

```bash
mvn test
mvn package -DskipTests
```

Il WAR generato si trova in `target/app.war`.

