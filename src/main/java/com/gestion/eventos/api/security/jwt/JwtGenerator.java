package com.gestion.eventos.api.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/*
* Esta clase es la fábrica de llaves de tu aplicación.
* Es la encargada de tres cosas fundamentales:
* crear el token cuando el usuario se loguea, leer qué dice el token y verificar que nadie lo haya manipulado.
*/
@Component
public class JwtGenerator {

    // 1. Inyecta los valores desde tu archivo application.properties
    @Value("${jwt.secret}")
    private String jwtSecret; // La clave de 512 bits que generamos antes

    @Value("${jwt.expiration}")
    private long jwtExpiration; // Tiempo de vida del token (en milisegundos)

    /**
     * Convierte tu String secreto en una llave criptográfica real
     * usando el algoritmo HMAC-SHA.
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * CREAR EL TOKEN: Se llama cuando el usuario hace login con éxito.
     */
    public String generateToken(Authentication authentication) {
        String username = authentication.getName(); // Obtenemos el nombre del usuario
        Date currentDate = new Date();
        Date expireDate = new Date(currentDate.getTime() + jwtExpiration); // Calculamos cuándo caduca

        // Construcción del JWT
        String token = Jwts.builder()
                .subject(username) // "Sujeto" del token (el dueño)
                .issuedAt(new Date()) // Fecha de creación
                .expiration(expireDate) // Fecha de vencimiento
                .signWith(getSigningKey(), Jwts.SIG.HS512) // Firma digital con el algoritmo de 512 bits
                .compact(); // Lo comprime en el String final que enviamos al cliente

        return token;
    }

    /**
     * LEER EL TOKEN: Abre el token para ver quién es el dueño.
     */
    public String getUsernameFromJwt(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey()) // Primero verifica que la firma sea válida
                .build()
                .parseSignedClaims(token) // Abre el cuerpo del token
                .getPayload();

        return claims.getSubject(); // Retorna el username
    }

    /**
     * VALIDAR EL TOKEN: Revisa que el token sea legítimo y no haya caducado.
     */
    public boolean validateToken(String token) {
        try {
            // Intenta parsear y verificar el token. Si algo falla, lanza una excepción.
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true; // Si llegamos aquí, el token es 100% confiable
        }
        // Bloques catch para identificar EXACTAMENTE por qué falló el token:
        catch (MalformedJwtException e) {
            System.out.println("Token mal formado o corrupto." + e.getMessage());
        } catch (ExpiredJwtException e) {
            System.out.println("El token ya caducó (el tiempo de expiración pasó)." + e.getMessage());
        } catch (UnsupportedJwtException e) {
            System.out.println("Formato de token no soportado." + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("El token está vacío." + e.getMessage());
        } catch (SignatureException e) {
            System.out.println("La firma no coincide. ¡Alguien intentó hackear el token!" + e.getMessage());
        }
        return false; // Si entró en cualquier catch, el token no es válido
    }
}
