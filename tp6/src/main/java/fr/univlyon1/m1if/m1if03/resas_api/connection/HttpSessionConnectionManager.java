package fr.univlyon1.m1if.m1if03.resas_api.connection;

import fr.univlyon1.m1if.m1if03.resas_api.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

/**
 * Gestion de la connexion par session HTTP classique.
 */
@Service
public class HttpSessionConnectionManager implements ConnectionManager {

    @Override
    public void connect(HttpServletRequest request, HttpServletResponse response, User user) {
        HttpSession session = request.getSession(true);
        session.setAttribute("user", user);
    }

    @Override
    public void disconnect(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if(session != null && session.getAttribute("user") != null && session.getAttribute("user") instanceof User) {
            session.invalidate();
        }
    }

    @Override
    public boolean isConnected(HttpServletRequest request) {
        // Note :
        //   le paramètre false dans request.getSession(false) permet de récupérer null si la session n'est pas déjà créée.
        //   Sinon, l'appel de la méthode getSession() la crée automatiquement.
        return request.getSession(false) != null;
    }

    @Override
    public String getUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return ((User) session.getAttribute("user")).getLogin();
    }

    @Override
    public void updateUser(HttpServletRequest request, HttpServletResponse response, String name) {
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("user");
        user.setName(name);
        session.setAttribute("user", user);
    }
}
