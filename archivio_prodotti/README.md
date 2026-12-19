# Archivio prodotti

Applicazione Jakarta EE impacchettata come WAR e pubblicata su Apache Tomcat 10.1.

## Compilazione

Dalla cartella `archivio_prodotti`:

```bash
mvn package -DskipTests
```

Il file generato è `target/app.war`.

## Avvio con Docker

```bash
./start.sh
```

L'applicazione è raggiungibile su `http://localhost:8081/`.

Per fermarla o riavviarla usare rispettivamente `./stop.sh` e `./restart.sh`.

La servlet attuale è una pagina di verifica; API, persistenza dei prodotti e area amministrativa sono ancora da implementare.

