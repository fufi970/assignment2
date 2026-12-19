# 1. Obiettivo del progetto
Il secondo rilascio ha l’obiettivo di trasformare la piattaforma realizzata nel primo assignment da applicazione prevalentemente statica a sistema web dotato di backend e persistenza dei dati. Le operazioni precedentemente simulate mediante file XML e messaggi alert() dovranno essere sostituite da
richieste verso servizi backend e da operazioni su database.

L’applicazione dovrà essere organizzata in due servizi indipendenti: un servizio per la gestione del catalogo prodotti e un servizio per la gestione del carrello e degli ordini. I servizi dovranno comunicare esclusivamente attraverso API o altri meccanismi di comunicazione espliciti, senza accedere
direttamente ai database dell’altro servizio. 

In questo rilascio non è richiesta la gestione degli utenti, l’autenticazione degli utenti o l’associazione degli ordini a diversi account. Tali funzionalità saranno affrontate nel rilascio successivo.

# 2. Primo servizio: gestione carrello e ordini
Questo servizio deve dar vita alle funzionalità del front-end che nel primo rilascio erano soltanto simulate (ad esempio: aggiunta di prodotti al carrello, modifica quantità, etc…). Il front-end dovrà quindi restare quasi immutato rispetto al primo rilascio. Le funzionalità di back-end le implementerete nell’applicazione Spring Boot che avete già realizzato per il front-end.

Aggiungete inoltre la funzionalità di check-out che semplicemente vi porterà a una pagina di conferma che il vostro ordine è stato effettuato. I dati dell’ordine devono comunque essere memorizzati nel database. E’ infatti richiesta la possibilità di vedere lo storico di tutti gli ordini fatti in precedenza. 

Aggiungerete nella pagina principale un pulsante, vicino a quello che vi porta al carrello, che vi porta alla pagina degli ordini precedenti e dove potete vedere i dettagli di ciascun ordine passato inclusi i dettagli dei prodotti con la possibilità di aggiungerli al carrello. Per i dettagli degli ordini passati utilizzate un formato XML analogo a quello usato per il carrello.

Dovrete prevedere un database di supporto di tipo relazionale a cui accedere tramite Spring Data JPA. Al momento non è prevista la funzionalità di login e la gestione di più utenti ma pensate il modello dei dati nell’ottica della successiva versione con login e multi utenza

# 3. Secondo servizio: archivio prodotti
Il progetto consiste nello sviluppo di una applicazione JakartaEE con un database SQL per gestire l’archivio dei prodotti in vendita e la generazione delle corrispondenti risposte XML che verranno elaborate dal front-end dell’assignment1.

La struttura dei dati (che potrebbe essere anche noSQL document-based) deve essere tale da poter generare le risposte XML nel formato previsto. Potrebbe però contenere anche informazioni aggiuntive che non verranno esportate nelle risposte XML ma potrebbero tornare utili in futuro secondo voi. Se utilizzate un relazionale deve essere un database distinto da quello utilizzato per il primo servizio (in teoriaCommentaEvidenzia dovrebbero essere su macchine diverse) in ogni caso **il secondo servizio non deve mai accedere direttamente al database del primo e viceversa.**

L’applicazione, oltre a generare le risposte XML dinamicamente prendendo elementi a caso dal DB, deve esporre una API per ottenere i dettagli di un singolo prodotto in base all’id (funzionalità che verrà usata dal primo servizio se ha necessità di ottenere i dati di un singolo prodotto) e altre eventuali funzionalità che riterrete utili. Per l’accesso alle API che restituiscono i dettagli dei prodotti o un elenco di prodotti non è richiesta autenticazione.

Deve inoltre essere presente un’interfaccia di amministrazione in cui è possibile caricare, cancellare o modificare i prodotti. Le credenziali dell’utente amministratore, così come quelle del database, devono essere in un file di configurazione e non hard-coded nel codice Java. Per gestire il login dell’amministratore usate una sessione: dalla pagina di login, se user e password sono corrette, settate un flag loggedIn nella sessione; quando accedete alle pagine di amministrazione verificate loggedIn; al logout invalidate la sessione.
# 4. Requisiti tecnici
Entrambi i progetti devono essere implementati seguendo un’architettura stratificata e con approccio MVC ove opportuno. Deve essere garantita una adeguata gestione degli errori sia sul front-end che sul back-end con opportuni messaggi sul front-end.
## 4.1 Risultato atteso
Al termine del progetto dovrà essere possibile aprire la pagina principale, selezionare una categoria, caricare un insieme casuale di prodotti tramite l’archivio prodotti, cercare e ordinare i risultati, visualizzare i dettagli di un prodotto e aggiungere al carrello.

Dalla pagina del catalogo dovrà inoltre essere possibile accedere alla pagina del carrello, dove i dati dovranno essere caricati dal back-end che produrrà una risposta XML secondo il formato previsto dal primo assignment e dove l’utente potrà modificare la quantità o rimuovere i prodotti. Chiaramente eventuali modifiche al carrello dovranno essere riportate anche sul database.

## 4.2 Collaborazione e strumenti AI consentiti

Gli studenti possono utilizzare liberamente gli strumenti di intelligenza artificiale per la progettazione e la generazione del codice, nonché consultarsi con i colleghi e condividere esperienze, idee ed esempi di codice.

Ciascuno studente rimane tuttavia pienamente responsabile del materiale consegnato. Il codice presentato deve essere stato compreso e verificato personalmente dallo st udente, che dovrà essere in grado di illustrare e motivare tutte le scelte progettuali, descrivere il funzionamento dell’applicazione e spiegare il significato di ogni parte del codice.

L’utilizzo di strumenti di intelligenza artificiale o di contributi condivisi non esonera pertanto lo studente dalla responsabilità individuale  sull’autenticità, correttezza e comprensione del lavoro consegnato.
## 4.3 Materiale da consegnare e modalità di consegna

Ogni studente dovrà consegnare i sorgenti di entrambi i progetti mediante la condivisione OneDrive all’indirizzo marco.lacascia@unipa.it delle **sole cartelle src/main** dei vostri progetti. **NON CONDIVIDETE
LE INTERE CARTELLE DEI PROGETTI**

**<div align=center>Scadenza 23:59 del 30 Dicembre 2026</div>**

