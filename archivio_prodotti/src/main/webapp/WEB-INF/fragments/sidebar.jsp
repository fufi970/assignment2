<%--
  Created by IntelliJ IDEA.
  User: fulvi
  Date: 23/12/2026
  Time: 11:12
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<aside class="side" id="sidebar">
    <button class="sidebar-toggle" id="sidebar-toggle" type="button" aria-controls="sidebar" aria-expanded="true">
        <span aria-hidden="true">☰</span> Nascondi menu
    </button>
    <nav aria-label="Menu principale">
        <a class="${param.evidenzia == 'home' ? 'active' : ''}" href="${pageContext.request.contextPath}/">Home</a>
        <a class="${param.evidenzia == 'prodotti' ? 'active' : ''}" href="${pageContext.request.contextPath}/prodotti">Gestione prodotti</a>
        <a href="${pageContext.request.contextPath}/marche">Gestione marche</a>
        <a href="${pageContext.request.contextPath}/dashboard">Dashboard prodotti e vendite</a>
        <a href="${pageContext.request.contextPath}/status">Stato sistema</a>
    </nav>
</aside>
