package org.example.minispotify.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import javax.sql.DataSource;

@Configuration
public class WebSecurityConfig {

    private final DataSource dataSource;

    public WebSecurityConfig(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * UserDetailsManager que consulta directamente a la BD usando
     * el esquema del SQL del laboratorio (users + roles).
     */
    @Bean
    public UserDetailsManager users(DataSource dataSource) {
        JdbcUserDetailsManager users = new JdbcUserDetailsManager(dataSource);

        // username | password | enabled  (tabla users)
        String sqlAuth = "SELECT username, password, enabled FROM users WHERE username = ?";

        String sqlAuthRoles = "SELECT u.username, r.name AS authority " +
                "FROM users u INNER JOIN roles r ON u.role_id = r.id " +
                "WHERE u.username = ?";

        users.setUsersByUsernameQuery(sqlAuth);
        users.setAuthoritiesByUsernameQuery(sqlAuthRoles);

        return users;
    }

    /**
     * Helper: redirige segun el rol del usuario autenticado.
     */
    private void redirectByRole(jakarta.servlet.http.HttpServletResponse response,
                                org.springframework.security.core.Authentication authentication) throws java.io.IOException {
        String rol = "";
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            rol = authority.getAuthority();
            break;
        }
        if ("ROLE_ADMIN".equals(rol)) {
            response.sendRedirect("/admin");
        } else {
            response.sendRedirect("/user");
        }
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/login", "/registro", "/registro/**",
                                "/css/**", "/js/**", "/webjars/**", "/images/**", "/favicon.ico"
                        ).permitAll()
                        // Vistas por rol (pregunta 2 / 3 / 4 / 5 del lab)
                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                        .requestMatchers("/user", "/user/**").hasRole("USER")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/submitLoginForm")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        // ==== FIX 3: cuando un usuario YA autenticado intenta ir a /login,
                        //              Spring Security lo manda a esta "defaultSuccessUrl".
                        //              Apuntamos a una ruta que SIEMPRE redirige segun rol
                        //              (no a "/" porque "/" redirige a "/login" → loop). ====
                        .defaultSuccessUrl("/postLogin", true)
                        .successHandler((request, response, authentication) -> {
                            redirectByRole(response, authentication);
                        })
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.sendRedirect("/login");
                        })
                )
                .logout(logout -> logout
                        .logoutRequestMatcher(new AntPathRequestMatcher("/logout", "POST"))
                        .logoutSuccessUrl("/login?logout=true")
                        .deleteCookies("JSESSIONID", "SESSION")
                        .invalidateHttpSession(true)   // limpia canciones / playlist / historial
                        .permitAll()
                )
                .sessionManagement(sm -> sm
                        .sessionFixation().none()
                )
                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}