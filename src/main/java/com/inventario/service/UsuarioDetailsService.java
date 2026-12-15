package com.inventario.service;

import com.inventario.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService implements UserDetailsService {
    private final UsuarioRepository usuarios;
    public UsuarioDetailsService(UsuarioRepository usuarios){this.usuarios=usuarios;}
    @Override public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var usuario=usuarios.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return User.withUsername(usuario.getEmail()).password(usuario.getPassword())
            .disabled(!usuario.isActivo())
            .authorities(usuario.getRoles().stream().map(r -> new SimpleGrantedAuthority("ROLE_"+r.name())).toList())
            .build();
    }
}
