<%@ page import="java.util.Map" %>
<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Resas Web</title>
    <link rel="stylesheet" href="css/style.css">
</head>

<body>

<jsp:useBean id="nameGet" class="fr.univlyon1.m1if.m1if03.classes.GetName" scope="session"/>
<jsp:useBean id="loginGet" class="fr.univlyon1.m1if.m1if03.classes.GetLogin" scope="session"/>

<h1>Réservation de courts de tennis</h1>

<jsp:setProperty name="nameGet" property="user"
                 value='<%= session.getAttribute("user") %>' />

<jsp:setProperty name="loginGet" property="user"
                 value='<%= session.getAttribute("user") %>' />

<form method="post" action="resas">
    <p>
        Modifier votre prénom :<br>
        <label>Login : <input type="text" name="login" value='<%=loginGet.getLogin()%>' readonly></label><br>
        <label>Prénom : <input type="text" name="name" value='<%=nameGet.getName()%>'></label><br>
        <input type="submit" value="Connexion">
    </p>
</form>
</body>
