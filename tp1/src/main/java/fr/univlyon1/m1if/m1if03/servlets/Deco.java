package fr.univlyon1.m1if.m1if03.servlets;

import fr.univlyon1.m1if.m1if03.classes.User;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet(name = "Deco", value = "/deco")
public class Deco extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Access the application context
        ServletContext context = getServletContext();
        // Retrieve the users map from the context
        Map<String, User> users = (Map<String, User>) context.getAttribute("users");

        if (users != null) {
            // Retrieve the user from the session
            User user = (User) request.getSession().getAttribute("user");

            if (user != null) {
                // Remove the user from the map
                users.remove(user.getLogin());
                // Optionally invalidate the session
                request.getSession().invalidate();
            }
        }

        // Redirect the user to the homepage or another page
        response.sendRedirect("index.html");
    }
}
