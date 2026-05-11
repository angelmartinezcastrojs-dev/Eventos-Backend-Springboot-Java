package com.gestion.eventos.api.security;

import com.gestion.eventos.api.security.jwt.JWTAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final JwtAuthEntryPoint jwtAuthEntryPoint;
    private final JWTAuthenticationFilter jwtAuthenticationFilter;



    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. Deshabilitar CSRF
                // Como usamos JWT y no cookies, no necesitamos esta protección.
                // Esto permite que el frontend envíe datos en el cuerpo de la petición.
                .csrf(AbstractHttpConfigurer::disable)

                // 2. Manejo de excepciones personalizadas
                .exceptionHandling(exception ->
                        // Si alguien intenta entrar sin token a una ruta protegida,
                        // 'jwtAuthEntryPoint' enviará una respuesta clara (ej. 401 Unauthorized).
                        exception.authenticationEntryPoint(jwtAuthEntryPoint)
                )

                // 3. Política de sesión: STATELESS (Sin estado)
                .sessionManagement(session ->
                        // ¡CRUCIAL! Le dice a Spring que NO cree una sesión en el servidor.
                        // Cada petición debe traer su propio token; el servidor no "recuerda" a nadie.
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 4. Reglas de acceso (El mapa de tu API)
                .authorizeHttpRequests(auth ->
                        auth
                                // Permitir todo lo que esté en la ruta de autenticación (Login/Registro)
                                .requestMatchers("/api/v1/auth/**").permitAll()

                                // Permitir que CUALQUIERA vea los eventos (solo peticiones GET)
                                // Pero para crear o borrar eventos, se necesitará token.
                                .requestMatchers(HttpMethod.GET, "/api/v1/events/**").permitAll()

                                // Bloqueo total para el resto de las rutas
                                .anyRequest().authenticated()
                );

        // 5. Inyectar el filtro de JWT
        // Le decimos a Spring: "Antes de que intentes buscar usuario/contraseña tradicionales,
        // ejecuta mi filtro 'jwtAuthenticationFilter' para ver si viene un Token".
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        // 6. Construir la configuración
        return http.build();
    }


    //componentes que facilitan el login y la encriptacion de la contraseña
    // ayuda a encriptar la contraseña
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    // el cerebro del proceso del login en spring security
    // resive un usuario y una contraseña y usando userDetailsService y el passwordEncoder deside si son validos
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

}
