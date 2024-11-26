package fr.univlyon1.m1if.m1if03.resas_users.controllers;

import fr.univlyon1.m1if.m1if03.resas_users.daos.UserDao;
import fr.univlyon1.m1if.m1if03.resas_users.models.User;
import fr.univlyon1.m1if.m1if03.resas_users.session.HttpSessionConnectionManager;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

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
        return "hello"; // nom du template Thymeleaf
    }

    @PostMapping("/connect")
    public ModelAndView greeting(@RequestParam(name="name", required=false, defaultValue="inconnu") String name,
                                 @RequestParam(name="login", required=false, defaultValue="inconnu") String login)  {
        User user = new User(login,name);
        Map<String, Object> model = new ModelMap();
        model.put("user", user);
        return new ModelAndView("hello", model);
    }

    @GetMapping("/reload")
    public String reload(HttpSession session, Model model) {
        model.addAttribute("name", session.getAttribute("name"));
        return "hello";
    }

    @RequestMapping("/update")
    @ResponseStatus(code = HttpStatus.NOT_IMPLEMENTED, reason = "Not implemented yet, coming soon...")
    public void update() {
    }
}
