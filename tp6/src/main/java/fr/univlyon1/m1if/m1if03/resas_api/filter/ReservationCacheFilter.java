package fr.univlyon1.m1if.m1if03.resas_api.filter;

import fr.univlyon1.m1if.m1if03.resas_api.util.UrlDecomposer;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Le filtre de cache des réservations
 */
public class ReservationCacheFilter extends HttpFilter {
    private static final Map<String, Date> cache = new HashMap<>();

    private String getLastPartOfUrl(HttpServletRequest request) {
        String uri = request.getRequestURI(); // Get the full URI
        String[] parts = uri.split("/"); // Split the URI by "/"
        return parts.length > 0 ? parts[parts.length - 1] : ""; // Get the last part
    }

    @Override
    public void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain filterChain) throws IOException, ServletException {
        if (req.getMethod().equals("GET")) {
            if (req.getHeader("If-Modified-Since") != null) {
                Date ifModified = new Date(req.getDateHeader("If-Modified-Since"));
                if (cache.containsKey(this.getLastPartOfUrl(req))) {
                    if (ifModified.after(cache.get(this.getLastPartOfUrl(req)))) {
                        res.sendError(HttpServletResponse.SC_NOT_MODIFIED, "Not Modified");
                        return;
                    }
                } else {
                    cache.put(this.getLastPartOfUrl(req), new Date());
                    System.out.println("Header but no cache for");
                    System.out.println(this.getLastPartOfUrl(req));
                }
            } else {
                cache.put(this.getLastPartOfUrl(req), new Date());
            }
        } else { // Then we are in a PUT, POST, DELETE
            cache.put(this.getLastPartOfUrl(req), new Date());
        }
        res.setDateHeader("Last-Modified", System.currentTimeMillis() / 1000 * 1000);
        filterChain.doFilter(req, res);
    }
}
