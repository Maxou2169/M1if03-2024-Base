<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>User</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<h2>Utilisateur ${requestScope._user.login}</h2>
<div>
    Login : ${requestScope._user.login}<br>
    <form method="post" action="userlist" target="_parent">
        <label for="name">Prénom : <input type="text" name="name" id="name" value="${requestScope._user.name}"></label>&nbsp;
        <input type="submit" value="Modification">
        <input type="hidden" name="login" value="${requestScope._user.login}" readonly>
    </form>
</div>
</body>
</html>