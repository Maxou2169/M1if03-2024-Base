package fr.univlyon1.m1if.m1if03.filters;

import fr.univlyon1.m1if.m1if03.classes.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * The target of this filter is to see if the user is the owner of the user he tries to modify
 */
@WebFilter(filterName = "UserListOwnerFilter", urlPatterns = {"/userlist"})

public class UserListOwnerFilter extends HttpFilter {

    @Override
    public void init(FilterConfig config) throws ServletException {
        super.init(config);
    }

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "This shouldn't happen but we cover it");
            return;
        }

        User loggedUser = (User) session.getAttribute("user");
        if (loggedUser == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "You are not logged in, it should not happen too");
        }

        if (request.getMethod().equals("POST") && !request.getParameter("login").equals(loggedUser.getLogin()))
        {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "You are trying to modify a user who is not you");
        }

        chain.doFilter(request, response);
    }
    }
