package be.kdg.realestate.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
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

    // REST API: stateless, returns 401 instead of a login redirect.
    // CSRF stays on because the AJAX calls are same-origin and send the X-XSRF-TOKEN header.
    @Bean
    @Order(1)
    SecurityFilterChain apiSecurityFilterChain(final HttpSecurity security) throws Exception {
        return security.securityMatcher("/api/**")
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .build();
    }

    // Web application: form login, role-based page access.
    @Bean
    @Order(2)
    SecurityFilterChain webSecurityFilterChain(final HttpSecurity security) throws Exception {
        return security
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.GET, "/webjars/**", "/js/**", "/css/**").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/", "/login",
                                "/properties", "/properties/{id}",
                                "/agents", "/agents/{id}").permitAll()
                        .requestMatchers("/properties/add").hasAnyRole("AGENT", "ADMIN")
                        .requestMatchers("/agents/add").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST,
                                "/agents/*/delete", "/buyers/*/delete").hasRole("ADMIN")
                        .anyRequest().authenticated())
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
