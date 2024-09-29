package fr.univlyon1.m1if.m1if03.servlets;

import fr.univlyon1.m1if.m1if03.classes.Resa;

import fr.univlyon1.m1if.m1if03.classes.User;
import fr.univlyon1.m1if.m1if03.daos.Dao;
import fr.univlyon1.m1if.m1if03.daos.ResaDao;
import fr.univlyon1.m1if.m1if03.exceptions.MissingParameterException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Cette servlet gère la liste des réservations.
 * Elle permet actuellement d'afficher la liste et de créer de nouvelles réservations.
 * Elle devra aussi permettre de modifier l'état d'un réservation
 */
@WebServlet(name = "ResaList", value = "/resalist")
public class ResaList extends HttpServlet {
    // Format des dates
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        //config.getServletContext().setAttribute("resas", new ArrayList<Resa>());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        //noinspection unchecked
        Dao<Resa> resas = (Dao<Resa>) getServletContext().getAttribute("resas");
        Dao<User> users = (Dao<User>) getServletContext().getAttribute("users");

        // build a list of all the mappings login -> name for the view
        Map<String, String> loginsToNames = users.findAll().stream()
                .collect(Collectors.toMap(User::getLogin, User::getName));

        Map<Resa, Serializable> resasToIds = resas.findAll().stream()
                .collect(Collectors.toMap(
                        resa -> resa,
                        resa -> {
                            try {
                                return resas.getId(resa);
                            } catch (Exception e) {
                                throw new RuntimeException("Failed to get ID for resa: " + resa, e);
                            }
                        }
                ));

        request.setAttribute("_resas", resas.findAll().stream().toList());
        request.setAttribute("_loginsToNames", loginsToNames);
        request.setAttribute("_resasToIds", resasToIds);
        request.getRequestDispatcher("/WEB-INF/components/resalist.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            //noinspection unchecked
            Dao<Resa> resas = (Dao<Resa>) this.getServletContext().getAttribute("resas");

            switch (request.getParameter("operation")) {
                case "add" -> {
                    if (request.getParameter("title") == null ||
                            request.getParameter("startDate") == null ||
                            request.getParameter("startDate").isEmpty() ||
                            request.getParameter("startTime") == null ||
                            request.getParameter("startTime").isEmpty() ||
                            request.getParameter("duration") == null ||
                            request.getParameter("duration").isEmpty()) {
                        throw new MissingParameterException("Paramètres de la réservation insuffisamment spécifiés.");
                    }

                    // crée une nouvelle réservation en fonction des paramètres et l'ajoute à la liste
                    LocalDateTime startDate = LocalDateTime.parse(request.getParameter("startDate") + " " + request.getParameter("startTime"), FORMATTER);
                    if(request.getParameter("duration") != null && !request.getParameter("duration").isEmpty()) {
                        // Formatage de la durée au standard ISO8601
                        Duration duration = Duration.parse("PT" + request.getParameter("duration") + "M");
                        resas.add(new Resa(request.getParameter("title"), ((User) request.getSession().getAttribute("user")).getLogin(), startDate, duration));
                    } else {
                        LocalDateTime endDate = LocalDateTime.parse(request.getParameter("end"));
                        resas.add(new Resa(request.getParameter("title"), ((User) request.getSession().getAttribute("user")).getLogin(), startDate, endDate));
                    }
                    // Reprend le comportement des requêtes GET
                    doGet(request, response);
                }
                case "update" -> {
                    // Récupération de l'index
                    int index = Integer.parseInt(request.getParameter("index"));
                    if (index < 0 || index >= resas.findAll().size()) {
                        throw new StringIndexOutOfBoundsException("Pas de réservation avec l'index " + index + ".");
                    }
                    Resa resa = resas.findOne(index);
                    if (request.getParameter("toggle") != null && !request.getParameter("toggle").isEmpty()) {
                        if(request.getParameter("toggle").equals("M'inscrire")) {
                            resa.addPlayer(((User) request.getSession().getAttribute("user")).getLogin());
                        } else {
                            resa.removePlayer(((User) request.getSession().getAttribute("user")).getLogin());
                        }
                    } else if (request.getParameter("comment") != null && !request.getParameter("comment").isEmpty()) {
                        resa.addComment(request.getParameter("commentData"));
                    } else {
                        throw new MissingParameterException("Modification à réaliser non spécifiée.");
                    }

                    resas.update(index, resa);
                    // Reprend le comportement des requêtes GET
                    doGet(request, response);
                }
                default -> throw new UnsupportedOperationException("Opération à réaliser non prise en charge.");
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Format de l'index de la réservation incorrect.");
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }

    }
}
