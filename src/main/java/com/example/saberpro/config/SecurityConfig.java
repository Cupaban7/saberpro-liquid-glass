package com.example.saberpro.config;

import com.example.saberpro.model.Estudiante;
import com.example.saberpro.repository.EstudianteRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**", "/login", "/h2-console/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/coordinacion/**").hasAnyRole("COORDINACION", "ADMINISTRADOR")
                .requestMatchers("/docente/**").hasAnyRole("DOCENTE", "COORDINACION", "ADMINISTRADOR")
                .requestMatchers("/estudiante/**").hasAnyRole("ESTUDIANTE", "COORDINACION", "ADMINISTRADOR")
                .requestMatchers("/beneficios/**").authenticated()
                .anyRequest().authenticated()
            )
            .formLogin(login -> login
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder, EstudianteRepository estudianteRepository) {
        return username -> {
            UserDetails usuarioBase = usuarioDelSistema(username, encoder);
            if (usuarioBase != null) {
                return usuarioBase;
            }

            Estudiante estudiante = estudianteRepository.findByNumeroDocumento(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

            String clave = estudiante.getClaveAcceso();
            if (clave == null || clave.isBlank()) {
                clave = generarClaveEstudiante(estudiante.getNumeroDocumento());
                estudiante.setClaveAcceso(clave);
                estudianteRepository.save(estudiante);
            }

            return User.withUsername(estudiante.getNumeroDocumento())
                    .password(encoder.encode(clave))
                    .roles("ESTUDIANTE")
                    .build();
        };
    }

    private UserDetails usuarioDelSistema(String username, PasswordEncoder encoder) {
        return switch (username) {
            case "admin" -> User.withUsername("admin").password(encoder.encode("admin123")).roles("ADMINISTRADOR").build();
            case "coordinacion" -> User.withUsername("coordinacion").password(encoder.encode("coord123")).roles("COORDINACION").build();
            case "docente" -> User.withUsername("docente").password(encoder.encode("docente123")).roles("DOCENTE").build();
            case "estudiante" -> User.withUsername("estudiante").password(encoder.encode("estudiante123")).roles("ESTUDIANTE").build();
            default -> null;
        };
    }

    public static String generarClaveEstudiante(String numeroDocumento) {
        if (numeroDocumento == null || numeroDocumento.isBlank()) {
            return "Saber0000";
        }
        String limpio = numeroDocumento.replaceAll("\\D", "");
        String ultimos = limpio.length() >= 4 ? limpio.substring(limpio.length() - 4) : String.format("%4s", limpio).replace(' ', '0');
        return "Saber" + ultimos;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
