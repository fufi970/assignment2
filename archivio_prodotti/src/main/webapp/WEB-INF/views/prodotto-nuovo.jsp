<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="it"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Casa Viva | Nuovo prodotto</title><link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body class="dashboard">
<jsp:include page="/WEB-INF/fragments/header.jsp" />
<div class="dashboard-layout">
    <jsp:include page="/WEB-INF/fragments/sidebar.jsp"><jsp:param name="evidenzia" value="prodotti" /></jsp:include>
    <main class="main dashboard-main">
        <div class="page-heading"><div><h1>Nuovo prodotto</h1><p>Inserisci i dati e, se necessario, carica un'immagine.</p></div></div>
        <form class="dashboard-card product-form" method="post" enctype="multipart/form-data">
            <c:if test="${not empty formError}"><p class="form-error"><c:out value="${formError}" /></p></c:if>
            <div class="field"><label for="nome">Nome *</label><input id="nome" name="nome" required maxlength="120"></div>
            <div class="field"><label for="descrizione">Descrizione</label><textarea id="descrizione" name="descrizione" rows="4"></textarea></div>
            <div class="field-row"><div class="field"><label for="prezzo">Prezzo (€) *</label><input id="prezzo" name="prezzo" type="number" min="0" step="0.01" required></div><div class="field"><label for="marca">Marca</label><input id="marca" name="marca"></div></div>
            <div class="field"><label for="categoria">Categoria</label><input id="categoria" name="categoria" maxlength="80"></div>
            <div class="field"><label for="disponibilita">Disponibilità</label><select id="disponibilita" name="disponibilita"><option>Disponibile</option><option>Non disponibile</option></select></div>
            <div class="field"><label for="immagine">Immagine</label><input id="immagine" name="immagine" type="file" accept="image/jpeg,image/png,image/gif,image/webp"><small>Massimo 5 MB.</small></div>
            <div><button type="submit">Salva prodotto</button> <a class="btn" href="${pageContext.request.contextPath}/prodotti">Annulla</a></div>
        </form>
    </main>
</div>
<jsp:include page="/WEB-INF/fragments/footer.jsp" />
</body></html>
