package pe.utp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Nota: ya no se mapea /logout aquí. Spring Security intercepta esa ruta
    // antes de llegar al DispatcherServlet y usa JwtLogoutSuccessHandler
    // (ver SecurityConfig) para borrar la cookie del JWT y redirigir.
}