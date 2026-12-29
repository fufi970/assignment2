document.addEventListener('DOMContentLoaded', () => {
    const ordersContainer = document.querySelector('#orders-list');
    if (!ordersContainer) return;

    const formatPrice = (price) => `€ ${Number(price).toFixed(2).replace('.', ',')}`;
    const xmlText = (document, field) =>
        document.querySelector(field)?.textContent.trim() ?? '';

    const addToCart = async (productId, productName) => {
        try {
            const response = await fetch('/api/carrello/righe', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ prodottoId: productId })
            });
            const body = await response.json().catch(() => ({}));

            if (response.status === 409) {
                alert('Il prodotto è già presente nel carrello.');
                return;
            }
            if (!response.ok) {
                alert(body.detail || body.message || 'Impossibile aggiungere il prodotto al carrello.');
                return;
            }

            alert(`Prodotto aggiunto al carrello: ${productName}`);
            window.refreshCartCount?.();
        } catch (error) {
            alert('Impossibile contattare il servizio del carrello.');
        }
    };

    const createOrderCard = async (orderSummary) => {
        const card = document.createElement('article');
        card.className = 'order-card';

        try {
            const response = await fetch(`/api/ordini/${orderSummary.id}/xml`);
            if (!response.ok) throw new Error('Dettaglio ordine non disponibile.');
            const xml = new DOMParser().parseFromString(await response.text(), 'application/xml');
            if (xml.querySelector('parsererror')) throw new Error('XML ordine non valido.');

            const heading = document.createElement('div');
            heading.className = 'order-heading';
            const title = document.createElement('h2');
            title.textContent = `Ordine ${xmlText(xml, 'numeroOrdine')}`;
            const status = document.createElement('span');
            status.textContent = xmlText(xml, 'stato');
            heading.append(title, status);

            const metadata = document.createElement('p');
            metadata.textContent = `Data: ${xmlText(xml, 'data')} — Totale: ${formatPrice(xmlText(xml, 'totale'))}`;

            const shipping = document.createElement('p');
            shipping.textContent = `Spedizione: ${xmlText(xml, 'nomeDestinatario')} `
                + `${xmlText(xml, 'cognomeDestinatario')}, ${xmlText(xml, 'indirizzoSpedizione')}, `
                + `${xmlText(xml, 'capSpedizione')} ${xmlText(xml, 'cittaSpedizione')}`;

            const lines = document.createElement('div');
            lines.className = 'order-lines';
            xml.querySelectorAll('ordine > elemento').forEach((line) => {
                const row = document.createElement('div');
                row.className = 'order-line';
                const productId = line.querySelector('idProdotto')?.textContent.trim() ?? '';
                const productName = line.querySelector('nome')?.textContent.trim() ?? '';
                const quantity = line.querySelector('quantita')?.textContent.trim() ?? '0';
                const subtotal = line.querySelector('subtotale')?.textContent.trim() ?? '0';

                const description = document.createElement('span');
                description.textContent = `${productName} × ${quantity} — ${formatPrice(subtotal)}`;

                const button = document.createElement('button');
                button.type = 'button';
                button.textContent = 'Aggiungi al carrello';
                button.addEventListener('click', () => addToCart(productId, productName));

                row.append(description, button);
                lines.append(row);
            });

            card.append(heading, metadata, shipping, lines);
        } catch (error) {
            card.textContent = error.message || 'Impossibile caricare il dettaglio ordine.';
        }
        return card;
    };

    fetch('/api/ordini')
        .then(async (response) => {
            if (!response.ok) throw new Error('Impossibile caricare gli ordini.');
            return response.json();
        })
        .then(async (orders) => {
            if (orders.length === 0) {
                ordersContainer.textContent = 'Non hai ancora effettuato ordini.';
                return;
            }
            ordersContainer.replaceChildren(...await Promise.all(orders.map(createOrderCard)));
        })
        .catch((error) => {
            ordersContainer.textContent = error.message || 'Impossibile caricare gli ordini.';
        });
});
