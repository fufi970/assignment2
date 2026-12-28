/*
    Gestisce il funzionamento dinamico della pagina carrello, carica i prodotti dal file
    carrello.xml, gestisce aumento, diminuzione e cancellazione di un prodotto.
    Gestisce a run time anche i totali parziali e complessivo.
     */
document.addEventListener('DOMContentLoaded', () => {
    const productsContainer = document.querySelector('#cart-products');
    const totalElement = document.querySelector('[data-total]');
    const subtotalsContainer = document.querySelector('[data-subtotals]');
    if (!productsContainer || !totalElement || !subtotalsContainer) return;

    const getText = (product, field) => product.querySelector(field)?.textContent.trim() ?? '';
    const formatPrice = (price) => `€ ${price.toFixed(2).replace('.', ',')}`;

    /* aggiorna i totali parziali e complessivo */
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

    /*
    crea dinamicamente la scheda HTML di un prodotto del carrello,
    comprensiva di gadget di incremento, decremento e cancellazione
    */
    const createCartItem = (product) => {
        const item = document.createElement('article');
        const price = Number(getText(product, 'prezzoUnitario'));
        item.className = 'item';
        item.dataset.price = price;
        item.dataset.name = getText(product, 'nome');

        const image = document.createElement('img');
        image.className = 'pic';
        image.src = `/${getText(product, 'immagine')}`;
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
        input.value = getText(product, 'quantita') || '1';
        input.dataset.product = getText(product, 'idProdotto');
        input.addEventListener('change', () => {
            updateTotal();
            window.alert(`Quantità aggiornata: ${item.dataset.name} (${input.value})`);
        });

        /* gestione del controllo di incremento e decremento */
        const quantityControls = document.createElement('div');
        quantityControls.className = 'quantity-controls';
        /* gestione del decremento */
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

        /* gestione del'incremento */
        const increaseButton = document.createElement('button');
        increaseButton.type = 'button';
        increaseButton.className = 'quantity-button';
        increaseButton.textContent = '+';
        increaseButton.setAttribute('aria-label', `Aumenta quantità di ${item.dataset.name}`);
        increaseButton.addEventListener('click', () => {
            input.stepUp();
            input.dispatchEvent(new Event('change'));
        });
        /* gestione del tasto di rimozione */
        const removeButton = document.createElement('button');
        removeButton.className = 'remove-item';
        removeButton.type = 'button';
        removeButton.innerHTML = '<svg class="trash-icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7l1-3h4l1 3"/></svg>';
        removeButton.title = 'Rimuovi prodotto';
        removeButton.setAttribute('aria-label', `Rimuovi ${item.dataset.name}`);
        removeButton.addEventListener('click', () => {
            if (window.confirm(`Vuoi rimuovere "${item.dataset.name}" dal carrello?`)) {
                item.remove();
                updateTotal();
            }
        });
        quantityControls.append(decreaseButton, input, increaseButton, removeButton);
        quantity.append(label, quantityControls);

        item.append(image, details, quantity);
        return item;
    };

    /* fetch pr il caricamento a runtime del file carrello.xml*/
    requestText('/xml/carrello.xml')
        .then((xmlText) => {
            const xml = new DOMParser().parseFromString(xmlText, 'application/xml');
            if (xml.querySelector('parsererror')) throw new Error('XML non valido');
            const products = [...xml.querySelectorAll('elemento')];
            productsContainer.replaceChildren(...products.map(createCartItem));
            updateTotal();
        })
        .catch(() => {
            productsContainer.textContent = 'Impossibile caricare i prodotti.';
        });
});
