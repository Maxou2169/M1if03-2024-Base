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

@WebServlet(name = "GetLoggedInUsers", value = "/logged_in_users")
public class GetLoggedInUsers extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Access the application context
        ServletContext context = getServletContext();
        // Retrieve the users map from the context
        Map<String, User> users = (Map<String, User>) context.getAttribute("users");

        response.getWriter().print(users.size());
    }
}
