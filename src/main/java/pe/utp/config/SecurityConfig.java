package pe.utp.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import pe.utp.security.JwtAuthenticationFilter;
import pe.utp.security.JwtAuthenticationSuccessHandler;
import pe.utp.security.JwtLogoutSuccessHandler;
import pe.utp.service.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private JwtAuthenticationSuccessHandler jwtAuthenticationSuccessHandler;

    @Autowired
    private JwtLogoutSuccessHandler jwtLogoutSuccessHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // La app ya no depende de HttpSession para mantener la autenticación:
            // cada request se autentica sola a partir del JWT en la cookie.
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // CSRF clásico depende de que el token viva en la sesión; al ser stateless
            // se desactiva. La cookie del JWT es HttpOnly (no accesible por JS) y
            // SameSite=Lax (ver JwtCookieUtil) para mitigar CSRF.
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize
                // Recursos estáticos (todos pueden acceder)
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                // Páginas públicas (sin autenticación)
                .requestMatchers("/login", "/registro").permitAll()

                // ✅ RUTAS PARA ADMIN (solo rol ADMIN)
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/celulares/nuevo").hasRole("ADMIN")
                .requestMatchers("/celulares/editar/**").hasRole("ADMIN")
                .requestMatchers("/celulares/actualizar").hasRole("ADMIN")
                .requestMatchers("/celulares/eliminar/**").hasRole("ADMIN")
                .requestMatchers("/celulares/guardar").hasRole("ADMIN")

                // ✅ RUTAS PARA USER (cualquier usuario autenticado)
                .requestMatchers("/celulares/lista").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/celulares/ver/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")

                // Cualquier otra ruta requiere autenticación
                .anyRequest().authenticated()
            )
            .userDetailsService(userDetailsService)
            .formLogin(form -> form
                .loginPage("/login")
                // En vez de defaultSuccessUrl, este handler genera el JWT,
                // lo guarda en cookie y redirige según el rol.
                .successHandler(jwtAuthenticationSuccessHandler)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                // Borra la cookie del JWT (ya no hay sesión que invalidar)
                .logoutSuccessHandler(jwtLogoutSuccessHandler)
                .permitAll()
            )
            // Este filtro corre en cada request ANTES del filtro de login por
            // formulario: si ya viene un JWT válido en la cookie, autentica
            // directamente sin pasar de nuevo por usuario/contraseña.
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}