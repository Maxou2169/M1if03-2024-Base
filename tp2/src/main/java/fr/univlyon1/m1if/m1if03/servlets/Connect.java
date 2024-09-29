package fr.univlyon1.m1if.m1if03.servlets;

import fr.univlyon1.m1if.m1if03.classes.User;

import fr.univlyon1.m1if.m1if03.daos.Dao;
import fr.univlyon1.m1if.m1if03.daos.UserDao;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.naming.InvalidNameException;
import javax.naming.NameAlreadyBoundException;
import javax.naming.NameNotFoundException;
import java.io.IOException;

/**
 * Cette servlet initialise les objets communs à toute l'application,
 * récupère les infos de l'utilisateur pour les placer dans sa session
 * et affiche l'interface du chat (sans modifier l'URL).
 * &Agrave; noter le fait que l'URL à laquelle elle répond ("/resas") n'est pas le nom de la servlet.
 */
@WebServlet(name = "Connect", value = "/resas")
public class Connect extends HttpServlet {
    private void logoutUser(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();

        Dao<User> users = (Dao<User>) this.getServletContext().getAttribute("users");
        try {
            users.delete((User) session.getAttribute("user"));
        } catch (NameNotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
        session.invalidate();
    }

    private void loginUser(HttpServletRequest req, HttpServletResponse resp, User userToCreate)
            throws ServletException, IOException {
        HttpSession session = req.getSession();

        Dao<User> users = (Dao<User>) this.getServletContext().getAttribute("users");

        session.setAttribute("user", userToCreate);
        try {
            users.add(userToCreate);
        } catch (NameAlreadyBoundException e) {
            resp.sendError(HttpServletResponse.SC_CONFLICT);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Récupère l'User dans l'attribut de session et le place dans la map (qui est un attribut de contexte)
        HttpSession session = request.getSession();

        Dao<User> users = (Dao<User>) this.getServletContext().getAttribute("users");

        // Traite les formulaires d'authentification
        String login = request.getParameter("login");
        if(request.getMethod().equals("POST") && login != null && !login.isEmpty() && request.getParameter("operation").equals("connect")) {
            // Gestion de la session utilisateur
            User userToCreate =  new User(login, request.getParameter("name"));
            this.loginUser(request, response, userToCreate);
        } else if (request.getParameter("operation").equals("deco")) {
            this.logoutUser(request, response);
        }

        // Utilise un RequestDispatcher pour "transférer" la requête à un autre objet, en interne du serveur.
        // Ceci n'est pas une redirection HTTP ; le client n'est pas informé de cette redirection.
        // Note :
        //     il existe deux méthodes pour transférer une requête (et une réponse) à l'aide d'un RequestDispatcher : include et forward
        //     voir les différences ici : https://docs.oracle.com/javaee/6/tutorial/doc/bnagi.html
        request.getRequestDispatcher("interface.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Ceci est une redirection HTTP ; le client est informé qu'il doit requêter une autre ressource
        if (request.getParameter("operation").equals("deco")) {
            this.logoutUser(request, response);
        }
        response.sendRedirect("index.html");
    }
}
