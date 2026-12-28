document.addEventListener('DOMContentLoaded', () => {
    const form = document.querySelector('#registration-form');
    const message = document.querySelector('#registration-message');

    if (!form || !message) return;

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        message.hidden = true;

        const data = Object.fromEntries(new FormData(form));

        try {
            const response = await fetch('/api/auth/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(data)
            });

            const body = await response.json().catch(() => ({}));
            if (!response.ok) {
                throw new Error(body.detail || body.message || 'Registrazione non riuscita.');
            }

            form.reset();
            message.className = 'registration-message success';
            message.textContent = 'Account creato correttamente. Il tuo carrello è pronto.';
            message.hidden = false;
        } catch (error) {
            message.className = 'registration-message error';
            message.textContent = error.message;
            message.hidden = false;
        }
    });
});
