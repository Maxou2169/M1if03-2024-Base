package fr.univlyon1.m1if.m1if03.resas_api.config;

import fr.univlyon1.m1if.m1if03.resas_api.dao.UserDao;
import fr.univlyon1.m1if.m1if03.resas_api.filter.ReservationCacheFilter;
import fr.univlyon1.m1if.m1if03.resas_api.filter.UsersCacheFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {
    @Autowired
    UserDao userDao;

    @Bean
    public FilterRegistrationBean<ReservationCacheFilter> reservationCacheFilter() {
        FilterRegistrationBean<ReservationCacheFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new ReservationCacheFilter());
        registrationBean.addUrlPatterns("/reservations/*"); // Apply filter to /reservations/*
        registrationBean.setOrder(3); // Set filter execution order
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<UsersCacheFilter> userCacheFilter() {
        FilterRegistrationBean<UsersCacheFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new UsersCacheFilter(userDao));
        registrationBean.addUrlPatterns("/users/*"); // Apply filter to /users/*
        registrationBean.setOrder(3); // Set filter execution order
        return registrationBean;
    }
}
