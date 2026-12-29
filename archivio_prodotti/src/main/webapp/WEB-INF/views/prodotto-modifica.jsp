<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="it"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Casa Viva | Modifica prodotto</title><link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body class="dashboard">
<jsp:include page="/WEB-INF/fragments/header.jsp" />
<div class="dashboard-layout">
    <jsp:include page="/WEB-INF/fragments/sidebar.jsp"><jsp:param name="evidenzia" value="prodotti" /></jsp:include>
    <main class="main dashboard-main">
        <div class="page-heading"><div><h1>Modifica prodotto</h1><p>L'ID è assegnato da MongoDB e non può essere modificato.</p></div></div>
        <form class="dashboard-card product-form" method="post" enctype="multipart/form-data">
            <c:if test="${not empty formError}"><p class="form-error"><c:out value="${formError}" /></p></c:if>
            <input type="hidden" name="id" value="${prodotto.id}">
            <div class="field"><label for="id-visibile">ID prodotto</label><input id="id-visibile" value="${prodotto.id}" readonly></div>
            <div class="field"><label for="nome">Nome *</label><input id="nome" name="nome" value="${prodotto.nome}" required maxlength="120"></div>
            <div class="field"><label for="descrizione">Descrizione</label><textarea id="descrizione" name="descrizione" rows="4"><c:out value="${prodotto.descrizione}" /></textarea></div>
            <div class="field-row"><div class="field"><label for="prezzo">Prezzo (€) *</label><input id="prezzo" name="prezzo" type="number" min="0" step="0.01" value="${prodotto.prezzo}" required></div><div class="field"><label for="marca">Marca</label><input id="marca" name="marca" value="${prodotto.marca}"></div></div>
            <div class="field"><label for="categoria">Categoria</label><input id="categoria" name="categoria" value="${prodotto.categoria}" maxlength="80"></div>
            <div class="field"><label for="disponibilita">Disponibilità</label><select id="disponibilita" name="disponibilita"><option ${prodotto.disponibilita == 'Disponibile' ? 'selected' : ''}>Disponibile</option><option ${prodotto.disponibilita == 'Non disponibile' ? 'selected' : ''}>Non disponibile</option></select></div>
            <div class="field"><label for="immagine">Sostituisci immagine</label><input id="immagine" name="immagine" type="file" accept="image/jpeg,image/png,image/gif,image/webp"><small>Lascia vuoto per mantenere l'immagine attuale. Massimo 5 MB.</small></div>
            <div class="product-edit-actions">
                <div>
                    <button type="submit">Salva modifiche</button>
                    <a class="btn" href="${pageContext.request.contextPath}/prodotti/dettaglio?id=${prodotto.id}">Annulla</a>
                </div>
                <button type="submit" class="delete-button"
                        formaction="${pageContext.request.contextPath}/prodotti/elimina"
                        formmethod="post"
                        onclick="return confirm('Sei sicuro di voler cancellare questo prodotto? L\'operazione non può essere annullata.');">
                    Cancella prodotto
                </button>
            </div>
        </form>
    </main>
</div>
<jsp:include page="/WEB-INF/fragments/footer.jsp" />
</body></html>
