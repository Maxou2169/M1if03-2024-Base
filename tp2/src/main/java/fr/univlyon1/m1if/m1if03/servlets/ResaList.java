package fr.univlyon1.m1if.m1if03.servlets;

import fr.univlyon1.m1if.m1if03.classes.Resa;

import fr.univlyon1.m1if.m1if03.classes.Resa;
import fr.univlyon1.m1if.m1if03.classes.User;
import fr.univlyon1.m1if.m1if03.daos.Dao;
import fr.univlyon1.m1if.m1if03.daos.ResaDao;
import fr.univlyon1.m1if.m1if03.exceptions.MissingParameterException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.naming.NameAlreadyBoundException;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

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
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        request.getRequestDispatcher("components/resalist.jsp").include(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        HttpSession session = request.getSession();
        Dao<Resa> resas = (Dao<Resa>) this.getServletContext().getAttribute("resas");

        try {
            String operation = request.getParameter("operation");
            if (operation == null) {
                throw new MissingParameterException("Opération non spécifiée.");
            }

            switch (operation) {
                case "add" -> AddResa(request, session, resas);
                case "update" -> UpdateResa(request, session);
                default -> throw new UnsupportedOperationException("Opération non prise en charge.");
            }
            request.setAttribute("resas", resas);
            request.getRequestDispatcher("components/resalist.jsp").include(request, response);

        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    private void AddResa(HttpServletRequest request, HttpSession session, Dao<Resa> resas) throws MissingParameterException, NameAlreadyBoundException {
        // Vérification des paramètres
        if (request.getParameter("title") == null || request.getParameter("startDate") == null || request.getParameter("startTime") == null) {
            throw new MissingParameterException("Paramètres de la réservation insuffisants.");
        }

        // Créer une nouvelle réservation
        String title = request.getParameter("title");
        LocalDateTime startDate = LocalDateTime.parse(request.getParameter("startDate") + " " + request.getParameter("startTime"), FORMATTER);
        Duration duration = Duration.parse("PT" + request.getParameter("duration") + "M");
        User user = (User) session.getAttribute("user");

        Resa newResa = new Resa(title, user.getLogin(), startDate, duration);
        resas.add(newResa);
    }

    private void UpdateResa(HttpServletRequest request, HttpSession session) throws IOException {
        try {
            // Récupération de l'index
            int index = Integer.parseInt(request.getParameter("index"));

            // Récupérer la liste des réservations directement depuis le contexte
            List<Resa> resas = (List<Resa>) this.getServletContext().getAttribute("resas");

            if (resas == null || index < 0 || index >= resas.size()) {
                throw new IndexOutOfBoundsException("Index invalide.");
            }

            // Accéder à la réservation à l'index spécifié
            Resa resa = resas.get(index);
            User user = (User) session.getAttribute("user");

            // Mettre à jour la réservation selon l'opération spécifiée
            if ("M'inscrire".equals(request.getParameter("toggle"))) {
                resa.addPlayer(user.getLogin());
            } else if ("Me désinscrire".equals(request.getParameter("toggle"))) {
                resa.removePlayer(user.getLogin());
            }

            // Ajout d'un commentaire
            if (request.getParameter("comment") != null && !request.getParameter("comment").isEmpty()) {
                resa.addComment(request.getParameter("comment"));
            }
        } catch (NumberFormatException e) {
            throw new IOException("Format de l'index de réservation incorrect.", e);
        } catch (IndexOutOfBoundsException e) {
            throw new IOException("Aucune réservation trouvée à cet index.", e);
        }
    }

}
