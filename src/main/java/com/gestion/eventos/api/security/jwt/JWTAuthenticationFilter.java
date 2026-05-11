package com.gestion.eventos.api.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/*
* Este es el filtro de seguridad más importante cuando usas Tokens. Su trabajo es interceptar cada petición que llega a tu API,
* buscar si trae un token en la "mochila" (el Header), verificar que sea válido y, si todo está bien, abrirle la puerta al usuario.
* Hereda de OncePerRequestFilter, lo que garantiza que este proceso se ejecute exactamente una vez por cada solicitud que reciba el servidor.
 */
@Component
@RequiredArgsConstructor
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    private final JwtGenerator jwtGenerator; // Clase que creaste para validar y leer el token
    private final UserDetailsService userDetailsService; // Tu servicio que busca usuarios en la BD

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1. Extraer el token de la cabecera "Authorization"
        String token = getJwtFromRequest(request);

        // 2. Validaciones clave:
        // - ¿Existe el token?
        // - ¿Es un token válido (no expirado, firma correcta)?
        // - ¿El usuario ya está autenticado en el contexto de Spring? (Si ya está, no hace falta repetir)
        if (StringUtils.hasText(token)
                && jwtGenerator.validateToken(token)
                && SecurityContextHolder.getContext().getAuthentication() == null
        ) {
            // 3. Si el token es válido, extraemos el nombre de usuario que viene dentro
            String username = jwtGenerator.getUsernameFromJwt(token);

            // 4. Cargamos los detalles del usuario desde la base de datos
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // 5. Creamos el objeto de autenticación que entiende Spring Security
            // Contiene el usuario, sus roles (Authorities) y sus detalles.
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities()
            );

            // 6. Le añadimos detalles adicionales de la petición (como la IP o el ID de sesión)
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // 7. ¡ESTE ES EL PASO CLAVE!
            // Guardamos al usuario en el "Contexto de Seguridad".
            // A partir de aquí, Spring sabe quién es el usuario durante toda la petición.
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        }

        // 8. Pase lo que pase, dejamos que la petición siga su camino hacia el Controller
        // o hacia el siguiente filtro en la cadena.
        filterChain.doFilter(request, response);
    }

    /**
     * Método auxiliar para limpiar el String del token.
     * Normalmente viene como "Bearer eyJhbGciOiJIUzUxMi...".
     * Nosotros solo queremos la parte después de "Bearer ".
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7); // Corta los primeros 7 caracteres ("Bearer ")
        }
        return null;
    }
}