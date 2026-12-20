<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html><html lang="it"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Casa Viva | Gestionale prodotti</title><link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body class="dashboard">
<header class="site-header">
    <div class="bar"><a class="brand" href="${pageContext.request.contextPath}/" aria-label="Casa Viva home"><img src="${pageContext.request.contextPath}/static/images/casaviva_logo_con_scritta.svg" alt="Casa Viva"></a>
        <p class="header-context">Gestione archivio prodotti</p>
        <form class="search" action="${pageContext.request.contextPath}/prodotti/" method="get" role="search"><label
                class="sr-only" for="product-search">Cerca prodotti</label><input id="product-search" name="q"
                                                                                  type="search"
                                                                                  placeholder="Cerca un prodotto...">
            <button type="submit">Cerca</button>
        </form>
        <a class="header-user" href="${pageContext.request.contextPath}/login">Accedi</a></div>
</header>
<div class="dashboard-layout">
    <aside class="side" id="sidebar">
        <button class="sidebar-toggle" id="sidebar-toggle" type="button" aria-controls="sidebar" aria-expanded="true">
            <span aria-hidden="true">☰</span> Nascondi menu
        </button>
        <nav aria-label="Menu principale">
            <a class="active" href="${pageContext.request.contextPath}/">Home</a>
            <a href="${pageContext.request.contextPath}/prodotti/">Tutti i prodotti</a>
            <a href="${pageContext.request.contextPath}/marche">Marche</a>
            <a href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
            <a href="${pageContext.request.contextPath}/status">Stato sistema</a>
        </nav>
    </aside>
    <main class="main dashboard-main">
        <div class="page-heading">
            <div><p class="eyebrow">GESTIONALE PRODOTTI</p>
                <h1>Benvenuto in Casa Viva</h1>
                <p>Gestisci il catalogo dei tuoi prodotti in modo semplice e ordinato.</p></div>
            <a class="btn" href="${pageContext.request.contextPath}/prodotti/">Vai al catalogo</a></div>
        <section class="dashboard-cards" aria-label="Riepilogo catalogo">
            <article class="dashboard-card"><span class="card-label">Catalogo</span><strong>Prodotti</strong><a
                    href="${pageContext.request.contextPath}/prodotti/">Visualizza elenco →</a></article>
            <article class="dashboard-card"><span class="card-label">Gestione</span><strong>Aggiungi prodotto</strong><a
                    href="${pageContext.request.contextPath}/prodotti/nuovo">Inserisci un nuovo articolo →</a></article>
            <article class="dashboard-card"><span class="card-label">Sistema</span><strong>Database</strong><a
                    href="${pageContext.request.contextPath}/status">Stato sistema →</a></article>
        </section>
    </main>
</div>
<footer class="site-footer"><p><strong>Casa Viva</strong> · Gestionale prodotti</p>
    <p><small>© 2026 Casa Viva. Tutti i diritti riservati.</small></p></footer>
<script>const toggle = document.getElementById('sidebar-toggle');
const layout = document.querySelector('.dashboard-layout');
toggle.addEventListener('click', () => {
    const collapsed = layout.classList.toggle('menu-collapsed');
    toggle.setAttribute('aria-expanded', String(!collapsed));
    toggle.innerHTML = collapsed ? '<span aria-hidden="true">☰</span> Mostra menu' : '<span aria-hidden="true">☰</span> Nascondi menu';
});</script>
</body>
</html>
