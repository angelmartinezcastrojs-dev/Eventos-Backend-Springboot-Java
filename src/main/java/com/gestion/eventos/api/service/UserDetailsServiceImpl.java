package com.gestion.eventos.api.service;

import com.gestion.eventos.api.domain.Role;
import com.gestion.eventos.api.domain.User;
import com.gestion.eventos.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    // Repositorio para interactuar con la tabla de usuarios en la BD
    private final UserRepository userRepository;

    /**
     * Este método es el corazón de la autenticación.
     * Spring Security lo llama automáticamente cuando alguien intenta hacer login.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // 1. Buscamos al usuario en la base de datos por su username
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con ese username: " + username));

        // 2. Convertimos nuestro modelo 'User' al modelo 'User' que entiende Spring Security
        // Le pasamos: username, password y la lista de permisos (Authorities)
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                mapRolesToAuthorities(user.getRoles()) // Convertimos Set<Role> a permisos de Spring
        );
    }

    /**
     * Método auxiliar para convertir nuestros Roles (entidad JPA)
     * en Authorities (objetos que Spring Security reconoce).
     */
    private Collection<? extends GrantedAuthority> mapRolesToAuthorities(Set<Role> roles) {
        return roles.stream()
                // Por cada 'Role', creamos un 'SimpleGrantedAuthority' con el nombre del rol (ej: "ROLE_ADMIN")
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                // Lo agrupamos todo en una lista
                .collect(Collectors.toList());
    }
}
