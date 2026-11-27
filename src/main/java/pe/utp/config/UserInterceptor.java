package pe.utp.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.utp.model.User;
import pe.utp.repository.UserRepository;

@Component
public class UserInterceptor implements HandlerInterceptor {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           ModelAndView modelAndView) throws Exception {
        
        // Si hay una vista y no es una redirección
        if (modelAndView != null && !modelAndView.getViewName().startsWith("redirect:")) {
            // Obtener autenticación
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication != null && authentication.isAuthenticated() 
                && !authentication.getPrincipal().equals("anonymousUser")) {
                
                // Buscar usuario en base de datos
                User user = userRepository.findByUsername(authentication.getName()).orElse(null);
                if (user != null) {
                    modelAndView.addObject("user", user);
                }
                
                // Añadir flag esAdmin
                boolean esAdmin = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                modelAndView.addObject("esAdmin", esAdmin);
            }
        }
    }
}