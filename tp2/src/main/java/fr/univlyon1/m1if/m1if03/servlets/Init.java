package fr.univlyon1.m1if.m1if03.servlets;

import fr.univlyon1.m1if.m1if03.daos.ResaDao;
import fr.univlyon1.m1if.m1if03.daos.UserDao;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;

@WebServlet(name = "Init", value = "/__init", loadOnStartup = 1)
public class Init extends HttpServlet {
    @Override
    public void init(ServletConfig config) throws ServletException {
        // Cette instruction doit toujours être au début de la méthode init() pour pouvoir accéder à l'objet config.
        super.init(config);
        //Récupère le contexte applicatif et y place les variables globales
        ServletContext context = config.getServletContext();
        context.setAttribute("users", new UserDao());
        context.setAttribute("resas", new ResaDao());
    }
}
