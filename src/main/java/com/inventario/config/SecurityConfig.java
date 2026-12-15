package com.inventario.config;

import com.inventario.service.UsuarioDetailsService;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder(); }

    @Bean SecurityFilterChain securityFilterChain(HttpSecurity http, UsuarioDetailsService users) throws Exception {
        return http
            .userDetailsService(users)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login","/css/**","/js/**","/images/**").permitAll()
                .requestMatchers("/usuarios/**", "/auditoria/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/compras/**", "/cuentas-pagar/**", "/gastos/**", "/caja/**").hasAnyRole("ADMINISTRADOR","COMPRAS")
                .requestMatchers("/ventas/**", "/clientes/**").hasAnyRole("ADMINISTRADOR","VENDEDOR")
                .requestMatchers("/devoluciones/**").hasAnyRole("ADMINISTRADOR","COMPRAS","VENDEDOR")
                .requestMatchers("/depositos/**","/inventario/**","/transferencias/**","/movimientos/**").hasAnyRole("ADMINISTRADOR","ENCARGADO_DEPOSITO")
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/",true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())
            .build();
    }
}
