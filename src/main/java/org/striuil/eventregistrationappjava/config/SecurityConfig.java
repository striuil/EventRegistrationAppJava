package org.striuil.eventregistrationappjava.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // public/visitor endpoints, static assets, and forwarded jsp/error paths
                        .requestMatchers("/", "/events", "/events/{id:[0-9]+}", "/login", "/register",
                                "/css/**", "/js/**", "/images/**", "/error", "/WEB-INF/jsp/**").permitAll()
                        // read-only public json endpoints planned for step 8 (described in the project protocol)
                        .requestMatchers(HttpMethod.GET, "/api/events", "/api/events/{id:[0-9]+}").permitAll()
                        // admin management
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        // organizer and admin event management (FR-02, FR-04, NFR-04)
                        .requestMatchers("/organizer/**", "/events/new", "/events/*/edit", "/events/*/delete")
                        .hasAnyRole("ORGANIZER", "ADMIN")
                        // registered user registration actions and personal registrations (FR-03)
                        .requestMatchers("/registrations/**", "/events/*/register")
                        .hasAnyRole("USER", "ORGANIZER", "ADMIN")
                        // role access test (Step 2+3)
                        .requestMatchers("/security-test/user")
                        .hasAnyRole("USER", "ORGANIZER", "ADMIN")
                        .requestMatchers("/security-test/organizer")
                        .hasAnyRole("ORGANIZER", "ADMIN")
                        .requestMatchers("/security-test/admin")
                        .hasRole("ADMIN")

                        .requestMatchers("/403", "/404").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
//                        .defaultSuccessUrl("/events", false)
                        .defaultSuccessUrl("/", false)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .sessionManagement(session -> session
                        .sessionFixation(fix -> fix.changeSessionId())
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/403")
                );

        return http.build();
    }
}