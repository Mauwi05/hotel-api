package com.hotel.api.security;

import com.hotel.api.entity.User;
import com.hotel.api.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementación de UserDetailsService: es el "puente" entre nuestra tabla
 * de usuarios y Spring Security. Spring la usa tanto en el login como en el
 * filtro JWT para cargar el usuario por su nombre de usuario (aquí el email).
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Buscar el usuario; si no existe, lanzar la excepción propia de Spring.
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        // Convertir nuestra entidad User al UserDetails que espera Spring.
        // Se le pasan email, contraseña cifrada y la lista de permisos
        // (el rol como SimpleGrantedAuthority, ej. ROLE_ADMIN).
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority(user.getRole()))
        );
    }
}
