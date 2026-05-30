package be.kdg.realestate.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder bcrypt() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(final HttpSecurity security) throws Exception {
        return security
                // store token in a cookie that JavaScript can read
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))

                .authorizeHttpRequests(requests -> {

                    // Static resources
                    requests.requestMatchers(HttpMethod.GET,
                            "/webjars/**", "/js/**", "/css/**").permitAll();

                    // Public pages: home, login and browsing listings
                    requests.requestMatchers(HttpMethod.GET,
                            "/", "/login",
                            "/properties", "/properties/{id}",
                            "/agents", "/agents/{id}").permitAll();

                    // Public REST reads
                    requests.requestMatchers(HttpMethod.GET, "/api/**").permitAll();

                    // AGENT or ADMIN only
                    requests.requestMatchers("/properties/add")
                            .hasAnyRole("AGENT", "ADMIN");

                    // ADMIN only
                    requests.requestMatchers("/agents/add")
                            .hasRole("ADMIN");

                    // Deleting agents or buyers is ADMIN only
                    requests.requestMatchers(HttpMethod.POST,
                            "/agents/*/delete", "/buyers/*/delete")
                            .hasRole("ADMIN");

                    // REST
                    requests.requestMatchers(HttpMethod.POST, "/api/**").authenticated();
                    requests.requestMatchers(HttpMethod.PATCH, "/api/**").authenticated();
                    requests.requestMatchers(HttpMethod.DELETE, "/api/**").authenticated();

                    // Everything else buyers etc requires login
                    requests.anyRequest().authenticated();
                })

                .exceptionHandling(handling -> {
                    handling.authenticationEntryPoint((request, response, authException) -> {
                        if (request.getRequestURI().startsWith("/api/")) {
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                        } else {
                            response.sendRedirect(request.getContextPath() + "/login");
                        }
                    });
                    handling.accessDeniedHandler((request, response, accessDeniedException) -> {
                        if (request.getRequestURI().startsWith("/api/")) {
                            response.setStatus(HttpStatus.FORBIDDEN.value());
                        } else {
                            response.sendRedirect(request.getContextPath() + "/login");
                        }
                    });
                })

                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll())

                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())

                .build();
    }
}
