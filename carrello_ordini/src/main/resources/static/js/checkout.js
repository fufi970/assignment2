document.addEventListener('DOMContentLoaded', () => {
    const checkoutForm = document.querySelector('#checkout');
    const confirmation = document.querySelector('.confirm');
    if (!checkoutForm || !confirmation) return;

    const endpoint = document.body.dataset.checkoutEndpoint || '/api/checkout';
    const orderNumber = confirmation.querySelector('[data-order-number]');
    const orderTotal = confirmation.querySelector('[data-order-total]');
    const formatPrice = (price) => `€ ${Number(price).toFixed(2).replace('.', ',')}`;

    checkoutForm.addEventListener('submit', async (event) => {
        event.preventDefault();

        const formData = new FormData(checkoutForm);
        const request = {
            nome: formData.get('nome'),
            cognome: formData.get('cognome'),
            indirizzo: formData.get('indirizzo'),
            citta: formData.get('citta'),
            cap: formData.get('cap'),
            pagamento: formData.get('pagamento')
        };

        const submitButton = checkoutForm.querySelector('button[type="submit"]');
        if (submitButton) submitButton.disabled = true;

        try {
            const response = await fetch(endpoint, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(request)
            });
            const body = await response.json().catch(() => ({}));

            if (!response.ok) {
                alert(body.detail || body.message || 'Impossibile completare il checkout.');
                return;
            }

            if (orderNumber) orderNumber.textContent = body.numeroOrdine;
            if (orderTotal) orderTotal.textContent = formatPrice(body.totale);
            confirmation.hidden = false;
            window.refreshCartCount?.();
            checkoutForm.querySelectorAll('input, button').forEach((element) => {
                element.disabled = true;
            });
        } catch (error) {
            alert('Impossibile contattare il servizio checkout.');
        } finally {
            if (submitButton && !confirmation.hidden) submitButton.disabled = true;
            else if (submitButton) submitButton.disabled = false;
        }
    });
});
