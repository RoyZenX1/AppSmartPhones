package pe.utp.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Se ejecuta justo después de que Spring Security valida usuario/contraseña
 * en el formulario de login (mismo flujo de formLogin que ya existía).
 * En vez de dejar la autenticación en la HttpSession, genera un JWT con el
 * rol del usuario y lo entrega en una cookie HttpOnly, y luego redirige
 * según el rol, igual que hacía el defaultSuccessUrl original.
 */
@Component
public class JwtAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private JwtCookieUtil cookieUtil;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                         Authentication authentication) throws IOException, ServletException {

        String username = authentication.getName();

        String rol = authentication.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.replace("ROLE_", ""))
                .orElse("USER");

        String token = jwtUtil.generarToken(username, rol);
        int maxAgeSegundos = (int) (jwtUtil.getExpirationMs() / 1000);

        response.addCookie(cookieUtil.crearCookie(token, maxAgeSegundos));

        // Redirección según rol, equivalente al defaultSuccessUrl("/dashboard", true) anterior
        if ("ADMIN".equals(rol)) {
            response.sendRedirect("/admin/dashboard");
        } else {
            response.sendRedirect("/user/dashboard");
        }
    }
}
