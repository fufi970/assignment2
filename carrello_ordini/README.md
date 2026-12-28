# esercitazione2
Esercitazione 2 WSAD - pagine statiche html

## Decisione architetturale

L'intero applicativo deve essere sviluppato secondo il pattern **MVC (Model-View-Controller)**.

- **Model**: entità JPA, repository e servizi che rappresentano e gestiscono i dati;
- **View**: pagine HTML, template e JavaScript dell'interfaccia utente;
- **Controller**: endpoint HTTP che ricevono le richieste, validano gli input e coordinano i servizi.

Le responsabilità devono rimanere separate: i controller non devono contenere logica di business, le viste non devono accedere direttamente al database e le entità non devono essere esposte direttamente come risposta delle API. Le risposte delle API devono usare DTO.
