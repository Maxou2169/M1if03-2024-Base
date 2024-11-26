package fr.univlyon1.m1if.m1if03.resas_users.controllers;

import fr.univlyon1.m1if.m1if03.resas_users.daos.UserDao;
import fr.univlyon1.m1if.m1if03.resas_users.models.User;
import fr.univlyon1.m1if.m1if03.resas_users.session.HttpSessionConnectionManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.naming.NameNotFoundException;
import java.util.Map;

@Controller
@RequestMapping("/users")
public class UserController {

    @Autowired
    private HttpSessionConnectionManager connectionManager;

    @Autowired
    private UserDao userDao;

    @GetMapping("/hello")
    public String greeting(@RequestParam(name="name", required=false, defaultValue="inconnu") String name, Model model) {
        model.addAttribute("name", name);
        return "hello";
    }

    @PostMapping("/connect")
    public ModelAndView greeting(@RequestParam(name="name", required=false, defaultValue="inconnu") String name,
                                 @RequestParam(name="login", required=false, defaultValue="inconnu") String login,
                                 HttpServletRequest request)  {
        User user = new User(login,name);
        connectionManager.connect(request, null, user);
        return new ModelAndView("redirect:/users/reload");
    }

    @GetMapping("/reload")
    public String reload(HttpServletRequest request, Model model) throws NameNotFoundException {
        String login = connectionManager.getUser(request);
        User user = userDao.findByLogin(login);
        model.addAttribute("user", user);
        return "hello";
    }

    @RequestMapping("/update")
    public String  update(@RequestParam(name = "name", required = false) String name, HttpServletRequest request) {
        connectionManager.updateUser(request, null, name);
        return "redirect:/users/reload";
    }
}
