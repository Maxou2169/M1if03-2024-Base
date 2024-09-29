package fr.univlyon1.m1if.m1if03.servlets;

import fr.univlyon1.m1if.m1if03.classes.User;
import fr.univlyon1.m1if.m1if03.daos.Dao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.InvalidNameException;
import javax.naming.NameNotFoundException;
import java.io.IOException;

@WebServlet(name = "UserList", value = "/userlist")
public class UserList extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            User user = ((Dao<User>) request.getServletContext().getAttribute("users")).findOne(request.getParameter("login"));
            user.setName(request.getParameter("name"));
        } catch (NullPointerException | InvalidNameException | NameNotFoundException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Login de l'utilisateur vide ou inexistant: " + request.getParameter("login") + ".");
            return;
        }
        // On redirige la totalité de l'interface pour afficher le nouveau nom dans l'interface
        response.sendRedirect("interface.jsp");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Dao<User> users = (Dao<User>) request.getServletContext().getAttribute("users");
        request.setAttribute("_users", users.findAll().stream().toList());
        request.setAttribute("_usersCount", users.findAll().size());
        request.getRequestDispatcher("/WEB-INF/components/userlist.jsp").forward(request, response);
    }
}