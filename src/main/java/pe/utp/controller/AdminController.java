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
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CelularService celularService;
    
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElse(null);
        model.addAttribute("user", user);
        
        // Estadísticas
        model.addAttribute("totalCelulares", celularService.listarTodos().size());
        model.addAttribute("totalUsuarios", userRepository.count());
        model.addAttribute("ultimosCelulares", celularService.listarTodos()
                .stream().limit(5).toList());
        
        return "admin/dashboard";
    }
    
    @GetMapping("/celulares")
    public String listarCelulares(Model model) {
        model.addAttribute("celulares", celularService.listarTodos());
        model.addAttribute("esAdmin", true);  // ✅ ADMIN ve todos los botones
        return "lista";  // ✅ Reutiliza lista.html
    }
    
    @GetMapping("/usuarios")
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", userRepository.findAll());
        return "admin/usuarios";
    }
}