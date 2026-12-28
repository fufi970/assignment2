/*
trattandosi di una simulazione serve a inibire la azione
della form e a fare comparire il messaggio di avvenuto acquisto
*/
document.addEventListener('DOMContentLoaded', () => {
    const checkoutForm = document.querySelector('#checkout');
    const confirmation = document.querySelector('.confirm');

    if (!checkoutForm || !confirmation) return;

    checkoutForm.addEventListener('submit', (event) => {
        event.preventDefault();
        confirmation.style.display = 'block';
    });
});
