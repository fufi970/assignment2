<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Casa Viva | Dettaglio prodotto</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body class="dashboard">
<jsp:include page="/WEB-INF/fragments/header.jsp" />
<div class="dashboard-layout">
    <jsp:include page="/WEB-INF/fragments/sidebar.jsp">
        <jsp:param name="evidenzia" value="prodotti" />
    </jsp:include>
    <main class="main dashboard-main">
        <div class="page-heading">
            <div>
                <h1>Dettaglio prodotto</h1>
                <p>Scheda completa dell'articolo selezionato.</p>
            </div>
            <a class="btn" href="${pageContext.request.contextPath}/prodotti">Torna ai prodotti</a>
        </div>
        <section class="dashboard-card product-detail" aria-labelledby="product-name">
            <h2 id="product-name"><c:out value="${prodotto.nome}" /></h2>
            <div class="product-detail-layout">
                <c:if test="${not empty prodotto.immagine}">
                    <div class="product-detail-image">
                        <img border="1" src="<c:url value='${prodotto.immagine}' />"
                             alt="<c:out value='${prodotto.nome}' />">
                    </div>
                </c:if>
                <div class="product-results">
                    <table class="product-detail-table">
                        <caption>Informazioni prodotto</caption>
                        <tbody>
                        <tr><th scope="row">ID</th><td><c:out value="${prodotto.id}" /></td></tr>
                        <tr><th scope="row">Descrizione</th><td><c:out value="${prodotto.descrizione}" /></td></tr>
                        <tr><th scope="row">Marca</th><td><c:out value="${prodotto.marca}" /></td></tr>
                        <tr><th scope="row">Categoria</th><td><c:out value="${prodotto.categoria}" /></td></tr>
                        <tr><th scope="row">Prezzo</th><td><c:out value="${prodotto.prezzo}" /> €</td></tr>
                        <tr><th scope="row">Disponibilità</th><td><c:out value="${prodotto.disponibilita}" /></td></tr>
                        </tbody>
                        </table>
                </div>
            </div>
        </section>
    </main>
</div>
<jsp:include page="/WEB-INF/fragments/footer.jsp" />
</body>
</html>
