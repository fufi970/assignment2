<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="it">
<head><meta charset="UTF-8"><title>Dashboard prodotti | Casa Viva</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body class="dashboard">
<jsp:include page="/WEB-INF/fragments/header.jsp" />
<div class="dashboard-layout">
<jsp:include page="/WEB-INF/fragments/sidebar.jsp"><jsp:param name="evidenzia" value="dashboard" /></jsp:include>
<main class="main dashboard-main">
    <div class="page-heading"><div><h1>Dashboard prodotti</h1><p>Riepilogo del catalogo.</p></div></div>
    <section class="dashboard-cards" aria-label="Riepilogo prodotti">
        <article class="dashboard-card"><span>Prodotti totali</span><strong>${totale}</strong></article>
        <article class="dashboard-card"><span>Disponibili</span><strong class="metric-ok">${disponibili}</strong></article>
        <article class="dashboard-card"><span>Non disponibili</span><strong class="metric-ko">${nonDisponibili}</strong></article>
    </section>
    <section class="dashboard-section"><h2>Prodotti per categoria</h2>
        <div class="category-grid"><c:forEach var="categoria" items="${categorie}">
            <article class="category-card"><span><c:out value="${categoria.key}" /></span><strong>${categoria.value}</strong></article>
        </c:forEach></div>
    </section>
    <section class="dashboard-section"><h2>Prodotti per marca</h2>
        <div class="category-grid"><c:forEach var="marca" items="${marche}">
            <article class="category-card"><span><c:out value="${marca.key}" /></span><strong>${marca.value}</strong></article>
        </c:forEach></div>
    </section>
</main></div>
<jsp:include page="/WEB-INF/fragments/footer.jsp" />
<script>const toggle=document.getElementById('sidebar-toggle');const layout=document.querySelector('.dashboard-layout');if(toggle)toggle.addEventListener('click',()=>{const c=layout.classList.toggle('menu-collapsed');toggle.setAttribute('aria-expanded',String(!c));toggle.innerHTML=c?'<span aria-hidden="true">☰</span> Mostra menu':'<span aria-hidden="true">☰</span> Nascondi menu';});</script>
</body></html>
