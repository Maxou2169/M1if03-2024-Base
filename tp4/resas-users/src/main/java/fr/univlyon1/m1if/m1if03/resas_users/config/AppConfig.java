package fr.univlyon1.m1if.m1if03.resas_users.config;

import org.springframework.context.annotation.Bean;
import org.springframework.web.context.annotation.ApplicationScope;
import org.springframework.context.annotation.Configuration;
import fr.univlyon1.m1if.m1if03.resas_users.daos.UserDao;

@Configuration
public class AppConfig {

    @Bean
    @ApplicationScope
    public UserDao userDao() {
        return new UserDao();
    }
}
