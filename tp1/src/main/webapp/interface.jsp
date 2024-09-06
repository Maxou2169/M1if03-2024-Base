<%@ page import="java.util.Map" %>
<%@ page contentType="text/html; charset=UTF-8" %>

<jsp:useBean id="nameGetter" class="fr.univlyon1.m1if.m1if03.classes.GetNameBean"
             scope="page" />

<jsp:setProperty name="nameGetter" property="user"
                 value='<%= session.getAttribute("user") %>' />

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Resas Web</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<jsp:useBean id="namGet" class="fr.univlyon1.m1if.m1if03.classes.GetName" scope="session"/>

<header>
    <h1 class="header-titre">Réservation de courts de tennis</h1>
    <p class="header-user">Bonjour <strong><a href="user.jsp"><%= nameGetter.getName() %></a></strong>,<br>
        il y a actuellement <span id="usersCount"><%=((Map<?, ?>) (application.getAttribute("users"))).size()%></span> utilisateur(s) connect&eacute;(s).
    </p>

</header>

<div class="wrapper">
    <aside class="menu">
        <h2>Menu</h2>
        <div>
            <!-- TODO -->
            <a href="deco">D&eacute;connexion</a>
        </div>
    </aside>

    <article class="contenu">
        <h2>Liste des réservations</h2>
        <iframe src="resalist" name="list" style="border: none; width: 100%; height: 300px;"></iframe>
        <hr>
        <form method="post" action="resalist" target="list">
            <p>
                <em>Ajouter une réservation</em>
                <br>
                Titre :
                <label>
                    <input type="text" name="title">
                </label>
                Date :
                <label>
                    <input type="date" name="startDate">
                </label>
                Heure :
                <label>
                    <input type="time" name="startTime">
                </label>
                Durée :
                <label>
                    <input type="number" size="3" name="duration" value="60">
                </label>
                minutes

                <input type="submit" value="Envoyer">
                <input type="hidden" name="operation" value="add">
            </p>
        </form>
    </article>
</div>

<footer>
    <div>Licence : <a rel="license" href="https://creativecommons.org/licenses/by-nc-sa/3.0/fr/"><img
            alt="Licence Creative Commons" style="border-width:0; vertical-align:middle;"
            src="https://i.creativecommons.org/l/by-nc-sa/3.0/fr/88x31.png"/></a></div>
</footer>
</body>

<script src="js/setNumberOfUsers.js" defer="defer"></script>
</html>