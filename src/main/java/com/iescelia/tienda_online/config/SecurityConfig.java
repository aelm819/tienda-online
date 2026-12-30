package com.iescelia.tienda_online.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Desactiva CSRF en /api/** y permite todos los métodos para que POST/PUT/PATCH/DELETE
                // lleguen a Spring MVC y devuelvan 405 Method Not Allowed (JSON) en lugar de 403/login
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .authorizeHttpRequests(auth -> auth
                        // Rutas públicas (cualquiera, incluso anónimos)
                        .requestMatchers("/", "/login", "/registro", "/acceso-denegado", "/error").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/products", "/categories", "/brands", "/tags").permitAll()
                        .requestMatchers("/api/**").permitAll()

                        // Solo ADMIN: eliminar catálogo y administración de usuarios
                        .requestMatchers(
                                "/products/eliminar/**",
                                "/categories/eliminar/**",
                                "/brands/eliminar/**",
                                "/tags/eliminar/**")
                        .hasRole("ADMIN")
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // ADMIN o GESTOR: crear/editar catálogo, ver todos los pedidos y cambiar
                        // estado
                        .requestMatchers(
                                "/products/nuevo", "/products/editar/**", "/products/guardar",
                                "/categories/nuevo", "/categories/editar/**", "/categories/guardar",
                                "/brands/nuevo", "/brands/editar/**", "/brands/guardar",
                                "/tags/nuevo", "/tags/editar/**", "/tags/guardar")
                        .hasAnyRole("ADMIN", "GESTOR")
                        .requestMatchers(HttpMethod.GET, "/pedidos").hasAnyRole("ADMIN", "GESTOR")
                        .requestMatchers(HttpMethod.POST, "/pedidos/*/estado").hasAnyRole("ADMIN", "GESTOR")

                        // Solo CLIENTE: hacer pedidos y ver sus propios pedidos
                        // (Debe ir ANTES de /pedidos/* para que no se solapen)
                        .requestMatchers(HttpMethod.GET, "/pedidos/nuevo", "/pedidos/mis").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.POST, "/pedidos/guardar").hasRole("CLIENTE")

                        // 5. Detalle y cancelación: autenticado (la propiedad se comprueba en
                        // OrderController)
                        .requestMatchers(HttpMethod.GET, "/pedidos/*").authenticated()
                        .requestMatchers(HttpMethod.POST, "/pedidos/*/cancelar").authenticated()

                        // 6. Cualquier otra ruta requiere autenticación
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/acceso-denegado"));

        return http.build();
    }
}
