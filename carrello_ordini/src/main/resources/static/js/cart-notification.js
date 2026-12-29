/* Mostra nell'header il numero reale di oggetti presenti nel carrello. */
(function () {
    const endpoint = '/api/carrello/righe';

    const renderCartCount = (lines) => {
        const total = lines.reduce(
            (sum, line) => sum + Number(line.quantita || 0),
            0
        );

        document.querySelectorAll('.cart-count').forEach((count) => {
            count.textContent = total > 0 ? String(total) : '';
            count.hidden = total === 0;
        });
    };

    const refreshCartCount = async () => {
        try {
            const response = await fetch(endpoint, { credentials: 'same-origin' });
            if (!response.ok) {
                renderCartCount([]);
                return;
            }
            renderCartCount(await response.json());
        } catch (error) {
            renderCartCount([]);
        }
    };

    window.refreshCartCount = refreshCartCount;
    document.addEventListener('DOMContentLoaded', refreshCartCount);
})();
