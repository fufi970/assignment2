<%--
  Created by IntelliJ IDEA.
  User: fulvi
  Date: 23/12/2026
  Time: 12:18
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header class="site-header">
    <div class="bar"><a class="brand" href="${pageContext.request.contextPath}/" aria-label="Casa Viva home"><img src="${pageContext.request.contextPath}/static/images/casaviva_logo_con_scritta.svg" alt="Casa Viva"></a>
        <p class="header-context">Gestione archivio prodotti</p>
        <form class="search" action="${pageContext.request.contextPath}/prodotti/" method="get" role="search"><label
                class="sr-only" for="product-search">Cerca prodotti</label><input id="product-search" name="q"
                                                                                  type="search"
                                                                                  placeholder="Cerca un prodotto...">
            <button type="submit">Cerca</button>
        </form>
        <c:choose><c:when test="${sessionScope.loggedIn}"><a class="header-user" href="${pageContext.request.contextPath}/logout">Esci</a></c:when><c:otherwise><a class="header-user" href="${pageContext.request.contextPath}/login">Accedi</a></c:otherwise></c:choose></div>
</header>
