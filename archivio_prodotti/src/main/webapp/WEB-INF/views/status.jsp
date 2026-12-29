<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="it">
<head><meta charset="UTF-8"><title>Stato sistema | Casa Viva</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body class="dashboard">
<jsp:include page="/WEB-INF/fragments/header.jsp" />
<main class="main status-main">
    <h1>Stato sistema</h1>
    <div class="status-list">
        <div class="status-row"><span class="status-led ${catalogoDb ? 'status-ok' : 'status-ko'}"></span><span>Database catalogo</span><strong>${catalogoDb ? 'Attivo' : 'Non disponibile'}</strong></div>
        <div class="status-row"><span class="status-led ${frontendUrl ? 'status-ok' : 'status-ko'}"></span><span>URL frontend</span><strong>${frontendUrl ? 'Attivo' : 'Non disponibile'}</strong></div>
        <div class="status-row"><span class="status-led ${frontendDb ? 'status-ok' : 'status-ko'}"></span><span>Database frontend</span><strong>${frontendDb ? 'Attivo' : 'Non disponibile'}</strong></div>
    </div>
</main>
</body>
</html>
