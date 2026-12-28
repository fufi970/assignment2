/*
    non appena vie aggiunto un prodotto al carrello viene simulata
    la notifica de il numero di prodotti distinti inseriti nel carrello
* */
document.addEventListener('DOMContentLoaded', () => {
    if (sessionStorage.getItem('cartHasItems') !== 'true') return;

    document.querySelectorAll('.cart-count').forEach((count) => {
        count.textContent = '4';
        count.hidden = false;
    });
});
