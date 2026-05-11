package com.gestion.eventos.api.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;


/*
* se utiliza automaticamente por spring cuando una peticion a un recurso protegido
* falla la autenticacion
* el usuario aun no ha sido authenticado
* incluye peticiones a un endpoint protegido sin ningun token
* peticion cin un token invalido (de forma incorrecta, expirdo, token mal formado)
* Spring security intercepta la peticion y le dice a JwtAuthEntryPoint
* que esta peticion no esta authenticada
 */

@Component
public class JwtAuthEntryPoint implements AuthenticationEntryPoint {


    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {

        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, authException.getMessage());

    }
}
