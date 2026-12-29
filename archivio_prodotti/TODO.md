# TODO funzionale

Rispetto all'`assignment2.pdf`, il progetto copre solo una parte del gestionale prodotti.

## Funzionalità già presenti

- Login amministratore e logout.
- Protezione dell'area amministrativa tramite sessione.
- Connessione a MongoDB.
- CRUD prodotti:
  - elenco prodotti;
  - ricerca per ID, nome/descrizione, marca e disponibilità;
  - visualizzazione dettaglio;
  - inserimento;
  - modifica;
  - cancellazione.
- Upload e sostituzione immagini prodotto.
- Validazione di base di ID, prezzo e formato immagini.
- Layout generale con header, sidebar, dashboard e stile CSS.
- Dashboard catalogo disponibile su `/dashboard` con totale prodotti, disponibilità,
  statistiche per categoria e marca.
- Pagina di stato disponibile su `/status` con controlli per MongoDB catalogo,
  health check frontend e database MySQL frontend.
- Protezione globale delle pagine tramite sessione autenticata; le API XML restano pubbliche.

## Funzionalità mancanti

1. **Dashboard prodotti e vendite**

   La parte relativa al riepilogo del catalogo è implementata.

   Mancano:

   - statistiche sul catalogo;
   Restano da implementare:

   - dati relativi a vendite o andamento vendite;
   - grafici o riepiloghi visuali;
   - eventuali filtri temporali.

2. **Stato del sistema**

   La pagina `/status` e i controlli principali sono implementati.

   Restano da migliorare:

   Mancano:

   - informazioni dettagliate sugli errori o sui tempi di risposta;

3. **Ricerca globale dall'header**

   L'header invia il parametro `q` a `/prodotti/`, mentre la servlet legge `nome`, `marca`, `id` e `disponibilita`. La ricerca rapida in alto non funziona realmente.

4. **Gestione coerente delle marche**

   Attualmente `marca` è una stringa libera inserita nel prodotto. Se l'assignment richiede una gestione autonoma delle marche, mancano:

   - modello `Marca`;
   - repository delle marche;
   - collezione MongoDB dedicata;
   - selezione della marca nei form prodotto;
   - controllo di marche duplicate o inesistenti.

5. **Gestione delle vendite**

   Nel progetto non risultano modelli, repository o pagine per vendite/ordini.

   Mancano, se richiesti dall'assignment:

   - registrazione di una vendita;
   - quantità vendute;
   - storico vendite;
   - totale incassi;
   - aggiornamento disponibilità o giacenze;
   - statistiche utilizzabili nella dashboard.

6. **Collegamenti della home non corretti**

8. **Validazione applicativa incompleta**

   Mancano controlli server-side più robusti su:

   - prezzo negativo o non finito (`NaN`, infinito);
   - lunghezza massima dei campi;
   - valori ammessi per disponibilità;
   - contenuto reale dei file caricati, non solo estensione;
   - dati obbligatori durante la modifica;
   - gestione degli errori MongoDB.

9. **Sicurezza delle operazioni**

   Da completare o migliorare:

   - token CSRF sui form POST;
   - rigenerazione della sessione dopo il login;
   - timeout/inattività della sessione;
   - eliminazione delle immagini sostituite o associate a prodotti cancellati;
   - gestione più sicura dei file caricati.

10. **Test**

    Non risultano test automatici. Mancano almeno test per autenticazione, ricerca prodotti, validazione, CRUD e gestione degli errori.

11. **Documentazione**

    Il `README.md` è obsoleto: dichiara che CRUD, persistenza e area amministrativa sono ancora da implementare, mentre sono già presenti.

    Va aggiornato con funzionalità disponibili, rotte, configurazione MongoDB, segreti necessari e istruzioni di test.

## Priorità consigliata

1. Correggere la ricerca globale `q`.
2. Implementare la gestione vendite, se prevista esplicitamente dall'assignment.
3. Rafforzare validazione e sicurezza.
4. Aggiungere test e aggiornare il README.
