package pe.utp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import pe.utp.model.User;
import pe.utp.repository.UserRepository;
import pe.utp.service.CelularService;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private CelularService celularService;
    
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        // Obtener usuario actual
        User user = userRepository.findByUsername(authentication.getName()).orElse(null);
        model.addAttribute("user", user);
        
        // Redirigir a la lista con flag esAdmin = false
        model.addAttribute("celulares", celularService.listarTodos());
        model.addAttribute("esAdmin", false);  // ✅ IMPORTANTE: oculta botones de admin
        
        return "lista";  // ✅ Reutiliza lista.html
    }
}