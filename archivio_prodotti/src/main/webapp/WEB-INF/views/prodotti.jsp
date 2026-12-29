<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html><html lang="it"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Casa Viva | Gestionale prodotti</title><link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body class="dashboard">
<!-- HEADER -->
<jsp:include page="/WEB-INF/fragments/header.jsp">
    <jsp:param name="TODO" value="TODO" />
</jsp:include>
<div class="dashboard-layout">
    <!-- MENU -->
    <jsp:include page="/WEB-INF/fragments/sidebar.jsp">
        <jsp:param name="evidenzia" value="prodotti" />
    </jsp:include>
    <main class="main dashboard-main">
        <div class="page-heading">
            <div>
                <h1>Gestione Prodotti</h1>
                <p>Ricerca, cancella, modifica, inserisci un prodotto.</p>
            </div>
        </div>
        <form class="dashboard-card" action="${pageContext.request.contextPath}/prodotti"
              method="get" role="search">
            <fieldset>
                <legend>Cerca prodotto</legend>
                <div class="field">
                    <label for="product-id">ID prodotto</label>
                    <input id="product-id" name="id" type="text" placeholder="6b158cba5a0c74e37784d897"
                           pattern="[0-9a-fA-F]{24}" title="Inserisci un ObjectId di 24 caratteri esadecimali"
                           value="${requestScope.productId}">
                </div>
                <div class="field-row">
                    <div class="field">
                        <label for="nome">Nome o descrizione prodotto</label>
                    <input id="nome" name="nome" pattern=".*\S.*" value="${requestScope.nome}">
                    </div>
                    <div class="field">
                        <label for="marca">Marca</label>
                    <input id="marca" name="marca" pattern=".*\S.*" value="${requestScope.marca}">
                    </div>
                </div>
            <!--div class="field">
                <label for="prezzo">Prezzo (€)</label>
                <input id="prezzo" name="prezzo" type="number" min="0" step="0.01" required>
            </div-->
                <div class="field-row">Disponibilit&agrave;
                    <label><input type="checkbox" name="disponibilita" value="Disponibile" ${requestScope.disponibileSelezionato ? 'checked' : ''}> Disponibile</label>
                    <label><input type="checkbox" name="disponibilita" value="Non disponibile" ${requestScope.nonDisponibileSelezionato ? 'checked' : ''}> Non disponibile</label>
                </div>
            </fieldset>
            <div class="product-search-actions">
                <div>
                    <button type="submit">Cerca</button>
                    <button type="reset">Svuota campi</button>
                </div>
                <a class="btn product-new-button"
                   href="${pageContext.request.contextPath}/prodotti/nuovo">
                    Nuovo
                </a>
            </div>
            <output id="preview" aria-live="polite"></output>
        </form>
        <div class="product-results" tabindex="0" role="region" aria-labelledby="results-title">
            <svg width="0" height="0" aria-hidden="true" style="position: absolute">
                <symbol id="view-icon" viewBox="0 0 24 24">
                    <path d="M2 12Q12 -3 22 12Q12 27 2 12Z"/>
                    <circle cx="12" cy="12" r="3"/>
                </symbol>
                <symbol id="edit-icon" viewBox="0 0 24 24">
                    <path d="M3 21l1-5L17 3l4 4L8 20zM14 6l4 4"/>
                </symbol>
            </svg>
            <c:if test="${not empty requestScope.searchMessage}">
                <p class="search-message">
                    <c:out value="${requestScope.searchMessage}" />
                </p>
            </c:if>
            <table>
                <caption id="results-title">Risultati della ricerca</caption>
                <thead>
                    <tr>
                        <th scope="col">ID</th>
                        <th scope="col">Nome</th>
                        <th scope="col">Descrizione</th>
                        <th scope="col">Prezzo</th>
                        <th scope="col">Marca</th>
                        <th scope="col">Categoria</th>
                        <th scope="col">Immagine</th>
                        <th scope="col">Disponibilità</th>
                        <th scope="col">Azioni</th>
                    </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty requestScope.prodotti}">
                        <tr>
                            <td colspan="9">
                                Nessun prodotto trovato.
                            </td>
                        </tr>
                    </c:when>

                    <c:otherwise>
                        <c:forEach var="prodotto"
                                   items="${requestScope.prodotti}">
                            <tr>
                                <td>
                                    <code>
                                        ...<c:out value="${fn:substring(prodotto.id, 18, 24)}" />
                                    </code>
                                </td>
                                <td>
                                    <c:out value="${prodotto.nome}" />
                                </td>
                                <td>
                                    <c:out value="${prodotto.descrizione}" />
                                </td>
                                <td>
                                    <c:out value="${prodotto.prezzo}" /> €
                                </td>
                                <td>
                                    <c:out value="${prodotto.marca}" />
                                </td>
                                <td>
                                    <c:out value="${prodotto.categoria}" />
                                </td>
                                <td>
                                    <c:if test="${not empty prodotto.immagine}">
                                        <img src="<c:url value='${prodotto.immagine}' />"
                                             alt="<c:out value='${prodotto.nome}' />"
                                             width="48"
                                             height="48">
                                    </c:if>
                                </td>
                                <td>
                                    <c:out value="${prodotto.disponibilita}" />
                                </td>
                                <td>
                                    <a class="btn"
                                       href="${pageContext.request.contextPath}/prodotti/dettaglio?id=<c:out value='${prodotto.id}' />">
                                        Visualizza
                                    </a>
                                    <a class="btn"
                                       href="${pageContext.request.contextPath}/prodotti/modifica?id=<c:out value='${prodotto.id}' />">
                                        Modifica
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>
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
