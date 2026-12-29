# API

Le API pubbliche restituiscono risposte in formato XML.

## Recupero di un prodotto

```http
GET /api/prodotti/{id}
```

## Ricerca per categoria

```http
GET /api/prodotti?categoria={categoria}
```

Restituisce tutti i prodotti della categoria indicata, senza distinzione tra maiuscole e minuscole.

Esempio:

```text
GET /api/prodotti?categoria=lampade
```

Risposta `200 OK`:

```xml
<prodotti>
    <prodotto>...</prodotto>
</prodotti>
```

- `id`: identificativo MongoDB del prodotto, in formato `ObjectId`.

Risposta `200 OK`:

```xml
<prodotto>
    <id>...</id>
    <nome>...</nome>
    <descrizione>...</descrizione>
    <prezzo>...</prezzo>
    <marca>...</marca>
    <categoria>...</categoria>
    <immagine>...</immagine>
    <disponibilita>...</disponibilita>
</prodotto>
```

Esempio:

```text
GET /api/prodotti/507f1f77bcf86cd799439011
```

## Recupero di prodotti casuali

```http
GET /api/prodotti/random?n={quantita}
```

- `n`: numero di prodotti da restituire, intero compreso tra `1` e `100`.

Risposta `200 OK`:

```xml
<prodotti>
    <prodotto>...</prodotto>
</prodotti>
```

Esempio:

```text
GET /api/prodotti/random?n=5
```

## Errori

Le API restituiscono un elemento XML `<errore>` con `codice` e `messaggio`:

- `400 Bad Request`: identificativo non valido o parametro `n` assente/non valido.
- `400 Bad Request`: parametro `categoria` assente o vuoto nella ricerca per categoria.
- `404 Not Found`: prodotto inesistente.
- `405 Method Not Allowed`: metodo HTTP non supportato; le API accettano solo `GET`.
- `500 Internal Server Error`: errore durante il collegamento al database.
