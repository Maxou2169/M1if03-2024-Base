package fr.univlyon1.m1if.m1if03.resas_api.filter;

import fr.univlyon1.m1if.m1if03.resas_api.dao.UserDao;
import fr.univlyon1.m1if.m1if03.resas_api.model.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Le filtre de cache des réservations
 */
public class UsersCacheFilter extends HttpFilter {
    private final UserDao userDao;

    public UsersCacheFilter(UserDao userDao) {
        this.userDao = userDao;
    }

    private static final Map<String, String> cache = new HashMap<>();

    private String getLastPartOfUrl(HttpServletRequest request) {
        String uri = request.getRequestURI(); // Get the full URI
        String[] parts = uri.split("/"); // Split the URI by "/"
        return parts.length > 0 ? parts[parts.length - 1] : ""; // Get the last part
    }

    private String getTag(User u) {
        return u.getLogin() + u.getName();
    }

    @Override
    public void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain filterChain) throws IOException, ServletException {
        User u = null;
        try {
            u = userDao.findOne(getLastPartOfUrl(req));
        } catch (Exception e) {}

        if (req.getMethod().equals("GET")) {
            String eTag = req.getHeader("If-None-Match");
            if (eTag != null && u != null && eTag.equals(getTag(u))) {
                res.sendError(HttpServletResponse.SC_NOT_MODIFIED, "Not Modified");
                return;
            }
        }
        if (u != null) {
            res.setHeader("ETag", getTag(u));
        }
        filterChain.doFilter(req, res);
    }
}
