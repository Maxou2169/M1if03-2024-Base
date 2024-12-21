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
import java.util.concurrent.ConcurrentHashMap;

public class ReservationCacheFilter extends HttpFilter {
    private static final Map<String, Date> cache = new ConcurrentHashMap<>();

    // Truncate Date to second precision
    private Date truncateToSecond(Date date) {
        return new Date(date.getTime() / 1000 * 1000);
    }

    // Get the last part of a URI
    private String getLastPartOfUrl(String uri) {
        if (uri == null || uri.isEmpty()) return "";
        String[] parts = uri.split("/");
        return parts.length > 0 ? parts[1] : "";
    }

    // Overload for HttpServletRequest
    private String getLastPartOfUrl(HttpServletRequest request) {
        return this.getLastPartOfUrl(request.getRequestURI());
    }

    @Override
    public void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain filterChain) throws IOException, ServletException {
        String urlPart = this.getLastPartOfUrl(req); // Compute once per request
        System.out.println("Processing request for: " + urlPart);

        if ("GET".equalsIgnoreCase(req.getMethod())) {
            handleGetRequest(req, res, urlPart);
        } else { // PUT, POST, DELETE
            cache.put(urlPart, truncateToSecond(new Date()));
        }

        res.setDateHeader("Last-Modified", truncateToSecond(new Date()).getTime());
        filterChain.doFilter(req, res);

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            handlePostResponse(res);
        }
    }

    private void handleGetRequest(HttpServletRequest req, HttpServletResponse res, String urlPart) throws IOException {
        String ifModifiedSinceHeader = req.getHeader("If-Modified-Since");

        if (ifModifiedSinceHeader != null) {
            long ifModifiedSince = req.getDateHeader("If-Modified-Since");
            if (ifModifiedSince != -1) { // Valid header
                Date ifModifiedDate = new Date(ifModifiedSince);
                Date cachedDate = cache.get(urlPart);

                if (cachedDate != null && !ifModifiedDate.before(cachedDate)) {
                    res.sendError(HttpServletResponse.SC_NOT_MODIFIED, "Not Modified");
                    return;
                }
            } else {
                System.err.println("Invalid If-Modified-Since header: " + ifModifiedSinceHeader);
            }
        }

        // Update the cache if no valid header
        cache.put(urlPart, truncateToSecond(new Date()));
    }

    private void handlePostResponse(HttpServletResponse res) {
        String locationHeader = res.getHeader("Location");

        if (locationHeader != null) {
            String locationPart = this.getLastPartOfUrl(locationHeader);
            cache.put(locationPart, truncateToSecond(new Date()));
        }
    }
}