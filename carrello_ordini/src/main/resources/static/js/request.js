/* Funzione HTTP condivisa dalle pagine catalogo e carrello. */
function requestText(url) {
    if (window.jQuery) {
        return window.jQuery.ajax({ url, dataType: 'text' });
    }

    return new Promise((resolve, reject) => {
        const request = new XMLHttpRequest();
        request.open('GET', url);
        request.onload = () => request.status >= 200 && request.status < 300
            ? resolve(request.responseText)
            : reject(new Error(`HTTP ${request.status}`));
        request.onerror = () => reject(new Error('Errore di rete'));
        request.send();
    });
}
