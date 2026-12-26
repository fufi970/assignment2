<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="it"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Casa Viva | Login</title><link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body>
<main class="auth">
    <h1>Accesso amministratore</h1>
    <c:if test="${not empty loginError}"><p class="form-error"><c:out value="${loginError}" /></p></c:if>
    <form method="post" action="${pageContext.request.contextPath}/autenticazione">
        <div class="field"><label for="user">Utente</label><input id="user" name="user" required autocomplete="username"></div>
        <div class="field"><label for="password">Password</label><input id="password" name="password" type="password" required autocomplete="current-password"></div>
        <button type="submit">Accedi</button>
    </form>
</main>
</body></html>
