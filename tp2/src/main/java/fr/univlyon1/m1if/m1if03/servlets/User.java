package fr.univlyon1.m1if.m1if03.servlets;

import fr.univlyon1.m1if.m1if03.daos.Dao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.InvalidNameException;
import javax.naming.NameNotFoundException;
import java.io.IOException;

@WebServlet(name = "User", value = "/user")
public class User extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Dao<fr.univlyon1.m1if.m1if03.classes.User> users = (Dao<fr.univlyon1.m1if.m1if03.classes.User>) this.getServletContext().getAttribute("users");

        try {
            request.setAttribute("_user", users.findOne(request.getParameter("user")));
        } catch (NameNotFoundException | InvalidNameException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.getRequestDispatcher("/WEB-INF/components/user.jsp").forward(request, response);
    }
}
