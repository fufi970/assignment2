/* Gestisce il carrello persistito dell'utente autenticato. */
document.addEventListener('DOMContentLoaded', () => {
    const productsContainer = document.querySelector('#cart-products');
    const totalElement = document.querySelector('[data-total]');
    const subtotalsContainer = document.querySelector('[data-subtotals]');
    if (!productsContainer || !totalElement || !subtotalsContainer) return;

    const linesEndpoint = document.body.dataset.cartLinesEndpoint || '/api/carrello/righe';
    const imageBaseUrl = document.body.dataset.productsImageBaseUrl || window.location.origin;
    const getText = (product, field) => product.querySelector(field)?.textContent.trim() ?? '';
    const formatPrice = (price) => `€ ${price.toFixed(2).replace('.', ',')}`;
    const imageUrl = (path) => path ? new URL(path, imageBaseUrl).toString() : '';

    const updateTotal = () => {
        const subtotalRows = [];
        const total = [...productsContainer.querySelectorAll('.item')].reduce((sum, item) => {
            const subtotal = Number(item.dataset.price)
                * Number(item.querySelector('input').value);
            const row = document.createElement('div');
            row.className = 'row';
            const name = document.createElement('span');
            name.textContent = item.dataset.name;
            const value = document.createElement('strong');
            value.textContent = formatPrice(subtotal);
            row.append(name, value);
            subtotalRows.push(row);
            return sum + subtotal;
        }, 0);
        subtotalsContainer.replaceChildren(...subtotalRows);
        totalElement.textContent = formatPrice(total);
    };

    const createCartItem = (product, line) => {
        const item = document.createElement('article');
        const price = Number(getText(product, 'prezzo'));
        item.className = 'item';
        item.dataset.price = price;
        item.dataset.name = getText(product, 'nome');
        item.dataset.quantity = line.quantita || '1';

        const image = document.createElement('img');
        image.className = 'pic';
        image.src = imageUrl(getText(product, 'immagine'));
        image.alt = getText(product, 'nome');
        image.loading = 'lazy';

        const details = document.createElement('div');
        const name = document.createElement('h2');
        name.textContent = getText(product, 'nome');
        const description = document.createElement('p');
        description.textContent = getText(product, 'descrizione');
        if (!description.textContent) description.hidden = true;
        const priceElement = document.createElement('b');
        priceElement.textContent = formatPrice(price);
        details.append(name, description, priceElement);

        const quantity = document.createElement('div');
        quantity.className = 'qty';
        const label = document.createElement('label');
        label.textContent = 'Quantità';
        const input = document.createElement('input');
        input.type = 'number';
        input.min = '1';
        input.value = line.quantita || '1';
        input.dataset.product = line.prodottoId;
        input.addEventListener('change', async () => {
            const previousQuantity = Number(item.dataset.quantity);
            const newQuantity = Number(input.value);

            if (!Number.isInteger(newQuantity) || newQuantity < 1) {
                input.value = previousQuantity;
                return;
            }

            try {
                const response = await fetch(
                    `${linesEndpoint}/${encodeURIComponent(input.dataset.product)}`,
                    {
                        method: 'PATCH',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify({ quantita: newQuantity })
                    }
                );
                if (!response.ok) throw new Error('Aggiornamento non riuscito');

                item.dataset.quantity = String(newQuantity);
                updateTotal();
                window.refreshCartCount?.();
                window.alert(`Quantità aggiornata: ${item.dataset.name} (${newQuantity})`);
            } catch (error) {
                input.value = previousQuantity;
                updateTotal();
                window.alert('Impossibile aggiornare la quantità del prodotto.');
            }
        });

        const quantityControls = document.createElement('div');
        quantityControls.className = 'quantity-controls';

        const decreaseButton = document.createElement('button');
        decreaseButton.type = 'button';
        decreaseButton.className = 'quantity-button';
        decreaseButton.textContent = '−';
        decreaseButton.setAttribute('aria-label', `Diminuisci quantità di ${item.dataset.name}`);
        decreaseButton.addEventListener('click', () => {
            if (Number(input.value) > 1) {
                input.stepDown();
                input.dispatchEvent(new Event('change'));
            }
        });

        const increaseButton = document.createElement('button');
        increaseButton.type = 'button';
        increaseButton.className = 'quantity-button';
        increaseButton.textContent = '+';
        increaseButton.setAttribute('aria-label', `Aumenta quantità di ${item.dataset.name}`);
        increaseButton.addEventListener('click', () => {
            input.stepUp();
            input.dispatchEvent(new Event('change'));
        });

        const removeButton = document.createElement('button');
        removeButton.className = 'remove-item';
        removeButton.type = 'button';
        removeButton.innerHTML = '<svg class="trash-icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7l1-3h4l1 3"/></svg>';
        removeButton.title = 'Rimuovi prodotto';
        removeButton.setAttribute('aria-label', `Rimuovi ${item.dataset.name}`);
        removeButton.addEventListener('click', async () => {
            if (!window.confirm(`Vuoi rimuovere "${item.dataset.name}" dal carrello?`)) return;

            try {
                const response = await fetch(
                    `${linesEndpoint}/${encodeURIComponent(input.dataset.product)}`,
                    { method: 'DELETE' }
                );
                if (!response.ok) throw new Error('Rimozione non riuscita');

                item.remove();
                updateTotal();
                window.refreshCartCount?.();
            } catch (error) {
                window.alert('Impossibile rimuovere il prodotto dal carrello.');
            }
        });

        quantityControls.append(decreaseButton, input, increaseButton, removeButton);
        quantity.append(label, quantityControls);
        item.append(image, details, quantity);
        return item;
    };

    const loadProduct = async (line) => {
        const response = await fetch(`/api/prodotti/${encodeURIComponent(line.prodottoId)}`);
        if (!response.ok) throw new Error(`Prodotto non disponibile: ${line.prodottoId}`);

        const xmlText = await response.text();
        const xml = new DOMParser().parseFromString(xmlText, 'application/xml');
        if (xml.querySelector('parsererror')) throw new Error('XML non valido');
        return { product: xml.querySelector('prodotto'), line };
    };

    fetch(linesEndpoint)
        .then(async (response) => {
            if (response.status === 401) {
                throw new Error('Devi effettuare il login per vedere il carrello.');
            }
            if (!response.ok) throw new Error('Impossibile caricare il carrello.');
            return response.json();
        })
        .then(async (lines) => {
            if (lines.length === 0) {
                productsContainer.textContent = 'Carrello vuoto';
                updateTotal();
                return;
            }

            const products = await Promise.all(lines.map(loadProduct));
            productsContainer.replaceChildren(
                ...products
                    .filter(({ product }) => product)
                    .map(({ product, line }) => createCartItem(product, line))
            );
            updateTotal();
        })
        .catch((error) => {
            productsContainer.textContent = error.message || 'Impossibile caricare il carrello.';
        });
});
