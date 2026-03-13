package be.kdg.realestate.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder bcrypt() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(final HttpSecurity security) {
        return security
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(requests -> {

                    // Static resources
                    requests.requestMatchers(HttpMethod.GET, "/webjars/**", "/js/**").permitAll();

                    // Public pages — anyone can browse listings
                    requests.requestMatchers(HttpMethod.GET, "/","/login","/properties","/properties/{id}", "/agents","/agents/{id}").permitAll();

                    // Public REST reads
                    requests.requestMatchers(HttpMethod.GET, "/api/**").permitAll();
                    /*
                    requires authentication:
                       - /buyers/**
                       - /agents/add
                       - /properties/add
                       - POST/PATCH/DELETE on /api/**
                    */

                    requests.anyRequest().authenticated();

                })
                .exceptionHandling(handling -> {
                    handling.authenticationEntryPoint((requests, response, authException) -> {

                        if (requests.getRequestURI().startsWith("/api/")) {
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                        } else {
                            response.sendRedirect(
                                    requests.getContextPath() + "/login");
                        }
                    });
                })

                .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/",true).permitAll())

                .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())

                .build();
    }


}
