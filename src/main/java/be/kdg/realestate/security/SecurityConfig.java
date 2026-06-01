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
import org.springframework.security.config.Customizer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Two security filter chains: a stateless one for /api/** and a form-login one for the web pages.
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
                // Allow the separate week-10 client (a different origin) to call the API.
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                        // CSRF off for this one endpoint so the separate client project can post without a token.
                        // (Only POST exists for /api/agents besides the GET search, and GET isn't CSRF-checked.)
                        .ignoringRequestMatchers("/api/agents"))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                        // permitAll so the separate client project (week 10) can create an agent without logging in.
                        .requestMatchers(HttpMethod.POST, "/api/agents").permitAll()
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

    // CORS: only the week-10 client's dev-server origin may call /api/**.
    @Bean
    WebMvcConfigurer corsConfig() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(final CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("http://localhost:9000")
                        .allowedMethods("GET", "POST", "PATCH", "DELETE", "OPTIONS");
            }
        };
    }
}
