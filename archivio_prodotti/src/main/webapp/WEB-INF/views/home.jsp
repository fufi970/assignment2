<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html><html lang="it"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Casa Viva | Gestionale prodotti</title><link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body class="dashboard">
<!-- HEADER -->
<jsp:include page="/WEB-INF/fragments/header.jsp">
    <jsp:param name="TODO" value="TODO" />
</jsp:include>

<div class="dashboard-layout">
    <!-- MENU -->
    <jsp:include page="/WEB-INF/fragments/sidebar.jsp">
        <jsp:param name="evidenzia" value="home" />
    </jsp:include>
    <main class="main dashboard-main">
        <div class="page-heading">
            <div><h1>Benvenuto in Casa Viva</h1>
                <p>Gestisci il catalogo dei tuoi prodotti in modo semplice e ordinato.</p></div>
            <a class="btn" href="${pageContext.request.contextPath}/prodotti/">Vai al catalogo</a></div>
        <section class="dashboard-cards" aria-label="Riepilogo catalogo">
            <article class="dashboard-card"><strong>Prodotti</strong><a
                    href="${pageContext.request.contextPath}/prodotti/">Visualizza elenco →</a></article>
            <article class="dashboard-card"><span class="card-label">Gestione</span><strong>Aggiungi prodotto</strong><a
                    href="${pageContext.request.contextPath}/prodotti/nuovo">Inserisci un nuovo articolo →</a></article>
            <article class="dashboard-card"><span class="card-label">Sistema</span><strong>Database</strong><a
                    href="${pageContext.request.contextPath}/status">Stato sistema →</a></article>
        </section>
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
<!-- FOOTER -->
<jsp:include page="/WEB-INF/fragments/footer.jsp">
    <jsp:param name="TODO" value="TODO" />
</jsp:include>
<script>const toggle = document.getElementById('sidebar-toggle');
const layout = document.querySelector('.dashboard-layout');
toggle.addEventListener('click', () => {
    const collapsed = layout.classList.toggle('menu-collapsed');
    toggle.setAttribute('aria-expanded', String(!collapsed));
    toggle.innerHTML = collapsed ? '<span aria-hidden="true">☰</span> Mostra menu' : '<span aria-hidden="true">☰</span> Nascondi menu';
});</script>
</body>
</html>
