document.addEventListener('DOMContentLoaded', () => {
    const filterButton = document.querySelector('.filter-button');
    const filterDialog = document.querySelector('.filter-dialog');
    const products = document.querySelector('.products');
    const categoryLinks = document.querySelectorAll('[data-category]');
    const productsTitle = document.querySelector('#prodotti');

    if (!filterButton || !filterDialog || !products) return;

    const productsEndpoint = document.body.dataset.productsEndpoint || '/api/prodotti/random';
    const cartLinesEndpoint = document.body.dataset.cartLinesEndpoint || '/api/carrello/righe';
    const productsImageBaseUrl = document.body.dataset.productsImageBaseUrl || window.location.origin;
    let productsData = [];

    /* legge il contenuto di un elemento XML */
    const getText = (product, field) => product.querySelector(field)?.textContent.trim() ?? '';

    const imageUrl = (path) => {
        if (!path) return '';
        return new URL(path, productsImageBaseUrl).toString();
    };

    /* filtra i prodotti in base al testo cercato, considerando nome, descrizione e marca. */
    const applySearch = (value = '') => {
        const term = value.trim().toLocaleLowerCase('it');
        const cards = [...products.querySelectorAll('.product')];
        const matches = cards.filter((card) => {
            const searchableText = [
                card.dataset.name,
                card.dataset.description,
                card.dataset.brand
            ].join(' ').toLocaleLowerCase('it');
            return !term || searchableText.includes(term);
        });

        cards.forEach((card) => {
            card.hidden = !matches.includes(card);
        });

        products.querySelector('.search-status')?.remove();
        if (term && matches.length === 0) {
            const message = document.createElement('p');
            message.className = 'search-status';
            message.textContent = 'Nessun prodotto corrisponde alla ricerca.';
            products.append(message);
        }
    };

    /* crea la singola scheda di prodotto */
    const createProductCard = (product) => {
        const name = getText(product, 'nome');
        const availability = getText(product, 'disponibilita');
        const isAvailable = availability.toLowerCase() === 'disponibile';
        const article = document.createElement('article');
        article.className = 'product';
        article.dataset.id = getText(product, 'id');
        article.dataset.name = name;
        article.dataset.price = getText(product, 'prezzo');
        article.dataset.description = getText(product, 'descrizione');
        article.dataset.brand = getText(product, 'marca');
        article.dataset.image = getText(product, 'immagine');
        article.dataset.availability = availability;

        const image = document.createElement('img');
        image.className = 'pic';
        image.src = imageUrl(getText(product, 'immagine'));
        image.alt = name;
        image.width = 720;
        image.height = 720;
        image.loading = 'lazy';

        const title = document.createElement('h3');
        title.append(document.createTextNode(`${name} `));
        const brand = document.createElement('span');
        brand.className = 'brand-label';
        brand.textContent = `(${getText(product, 'marca')})`;
        title.append(brand);

        const description = document.createElement('p');
        description.textContent = getText(product, 'descrizione');

        const availabilityInfo = document.createElement('p');
        availabilityInfo.className = 'product-meta';
        const availabilityIcon = document.createElement('span');
        availabilityIcon.className = `availability ${isAvailable ? 'available' : 'unavailable'}`;
        availabilityIcon.role = 'img';
        availabilityIcon.ariaLabel = availability;
        availabilityInfo.append(availabilityIcon, document.createTextNode(` ${availability}`));

        const price = document.createElement('b');
        price.textContent = `€ ${Number(getText(product, 'prezzo')).toFixed(2).replace('.', ',')}`;

        const cartButton = document.createElement('button');
        cartButton.type = 'button';
        cartButton.dataset.modal = 'cart';
        cartButton.textContent = 'Aggiungi al carrello';

        const detailsButton = document.createElement('button');
        detailsButton.type = 'button';
        detailsButton.dataset.modal = 'details';
        detailsButton.textContent = 'Visualizza dettagli';

        article.append(image, title, description, availabilityInfo, price,
            ...(isAvailable ? [cartButton] : []), detailsButton);
        return article;
    };

    const renderProducts = (category = '') => {
        const categoryLabel = category || 'selezionati dal catalogo';
        if (productsTitle) productsTitle.textContent = category
            ? `Prodotti della categoria ${category}`
            : `Prodotti ${categoryLabel}`;

        const filteredProducts = category
            ? productsData.filter((product) => getText(product, 'categoria').toLowerCase() === category)
            : productsData;

        products.replaceChildren(...filteredProducts.map(createProductCard));
        if (filteredProducts.length === 0) {
            const message = document.createElement('p');
            message.className = 'products-status';
            message.textContent = 'Nessun prodotto disponibile per questa categoria.';
            products.append(message);
        }
        applySearch(document.querySelector('.search input')?.value ?? '');
    };

    const loadProducts = (endpoint, category = '') => {
        products.textContent = 'Caricamento prodotti...';
        return requestText(endpoint)
            .then((xmlText) => {
                const xml = new DOMParser().parseFromString(xmlText, 'application/xml');
                if (xml.querySelector('parsererror')) throw new Error('XML non valido');
                productsData = [...xml.querySelectorAll('prodotto')];
                renderProducts(category);
            })
            .catch(() => {
                products.textContent = category
                    ? `Impossibile caricare i prodotti della categoria ${category}.`
                    : 'Impossibile caricare i prodotti dal catalogo.';
            });
    };

    loadProducts(productsEndpoint);

    /* ascolta gli eventi sul campo della ricarca e passa il valore ad aookysearch() */
    if (window.jQuery) {
        $(document).on('input', '.search input', function () {
            applySearch(this.value);
        });
        /* blocca l'esecuazione della action della form della ricerca per restare sulla pagina */
        $(document).on('submit', '.search', (event) => {
            event.preventDefault();
        });
    } else {
        document.addEventListener('input', (event) => {
            if (event.target.matches('.search input')) applySearch(event.target.value);
        });
        document.addEventListener('submit', (event) => {
            if (event.target.matches('.search')) event.preventDefault();
        });
    }

    $(categoryLinks).on('click', function (event) {
            event.preventDefault();
            const searchInput = document.querySelector('.search input');
            if (searchInput) searchInput.value = '';
            const category = this.dataset.category;
            const categoryEndpoint = `/api/prodotti?categoria=${encodeURIComponent(category)}`;
            loadProducts(categoryEndpoint, category);
            document.querySelector('#prodotti').scrollIntoView({ behavior: 'smooth' });
    });

    filterButton.addEventListener('click', () => filterDialog.showModal());

    filterDialog.addEventListener('submit', (event) => {
        if (event.submitter?.value !== 'apply') return;

        const sort = filterDialog.querySelector('input[name="sort"]:checked').value;
        [...products.querySelectorAll('.product')]
            .sort((a, b) => {
                if (sort.startsWith('name')) {
                    const result = a.dataset.name.localeCompare(b.dataset.name, 'it', {
                        sensitivity: 'base'
                    });
                    return result * (sort === 'name-asc' ? 1 : -1);
                }

                const priceA = Number(a.dataset.price);
                const priceB = Number(b.dataset.price);
                return (priceA - priceB) * (sort === 'price-asc' ? 1 : -1);
            })
            .forEach((card) => products.appendChild(card));
    });

    const $productDialog = $('.product-dialog');

    /* chiude la finestra con i dettagli del prodotto */
    const closeProductDialog = () => $productDialog.stop(true, true).fadeOut(150, () => {
        $productDialog.prop('hidden', true);
    });

    $(document).on('click', 'button[data-modal="details"], .product h3, .product img.pic', function () {
        const product = this.closest('.product');
        if (!product) return;

        $('#product-dialog-title').text(`${product.dataset.name} (${product.dataset.brand})`);
        $('#product-dialog-image')
            .attr('src', imageUrl(product.dataset.image))
            .attr('alt', product.dataset.name);
        $('#product-dialog-message').text(product.dataset.description);
        $('#product-dialog-price').text(`Prezzo: € ${Number(product.dataset.price).toFixed(2).replace('.', ',')}`);
        $('#product-dialog-availability').text(`Disponibilità: ${product.dataset.availability}`);

        $productDialog.prop('hidden', false).hide().fadeIn(150);
    });

    $(document).on('click', '.product-dialog-close', closeProductDialog);
    /* aggiorna il contatore leggendo il carrello persistito */
    const updateCartNotification = () => {
        window.refreshCartCount?.();
    };

    /* mostra la conferma dopo l'aggiunta di un prodotto al carrello */
    const addProductToCart = async (product) => {
        try {
            const response = await fetch(cartLinesEndpoint, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ prodottoId: product.dataset.id })
            });

            let message = '';
            try {
                const body = await response.json();
                message = body.detail || body.message || '';
            } catch (ignored) {
                // La risposta può non contenere JSON, ad esempio in caso di errore generico.
            }

            if (response.status === 409) {
                alert('Il prodotto è già presente nel carrello.');
                return;
            }

            if (response.status === 401) {
                alert('Devi effettuare il login prima di aggiungere prodotti al carrello.');
                return;
            }

            if (!response.ok) {
                alert(message || 'Impossibile aggiungere il prodotto al carrello.');
                return;
            }

            alert(`Prodotto aggiunto al carrello: ${product.dataset.name}`);
            updateCartNotification();
        } catch (error) {
            alert('Impossibile contattare il servizio del carrello.');
        }
    };

    $(document).on('click', 'button[data-modal="cart"]', function () {
        const product = this.closest('.product');
        if (product) addProductToCart(product);
    });

    $productDialog.on('click', function (event) {
        if (event.target === this) closeProductDialog();
    });
    $(document).on('keydown', function (event) {
        if (event.key === 'Escape' && !$productDialog.prop('hidden')) closeProductDialog();
    });
});
