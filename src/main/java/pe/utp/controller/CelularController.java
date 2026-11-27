package pe.utp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import pe.utp.model.Celular;
import pe.utp.service.CelularService;

@Controller
@RequestMapping("/celulares")
public class CelularController {

	@Autowired
	private CelularService celularService;

	@GetMapping("/lista")
	public String listarCelulares(Model model) {
		model.addAttribute("celulares", celularService.listarTodos());
		return "lista";
	}

	@GetMapping("/nuevo")
	public String mostrarFormularioNuevo(Model model) {
		model.addAttribute("celular", new Celular());
		model.addAttribute("accion", "nuevo");
		return "formulario";
	}

    @PostMapping("/guardar")
    public String guardarCelular(
            @Valid @ModelAttribute("celular") Celular celular,  //Agregar @Valid
            BindingResult result,  // Agregar BindingResult (SIEMPRE junto a @Valid)
            Model model,
            RedirectAttributes redirectAttributes) {
        
        // Verificar errores de validación
        if (result.hasErrors()) {
            model.addAttribute("accion", "nuevo");
            return "formulario";  // Vuelve al formulario mostrando los errores
        }
        
        // Verificar si ya existe
        if (celularService.existe(celular.getNumeroSerie())) {
            result.rejectValue("numeroSerie", "error.celular", "Ya existe un celular con ese número de serie");
            model.addAttribute("accion", "nuevo");
            return "formulario";
        }

        //Guardar si todo está bien
        celularService.guardar(celular);
        redirectAttributes.addFlashAttribute("mensaje", "Celular guardado exitosamente");
        return "redirect:/celulares/lista";
    }

	@GetMapping("/editar/{numeroSerie}")
	public String mostrarFormularioEditar(@PathVariable String numeroSerie, Model model) {
		Celular celular = celularService.buscarPorNumeroSerie(numeroSerie)
				.orElseThrow(() -> new IllegalArgumentException("Celular no encontrado: " + numeroSerie));
		model.addAttribute("celular", celular);
		model.addAttribute("accion", "editar");
		return "formulario";
	}

    @PostMapping("/actualizar")
    public String actualizarCelular(
            @Valid @ModelAttribute("celular") Celular celular,  //Agregar @Valid
            BindingResult result,  //Agregar BindingResult
            RedirectAttributes redirectAttributes) {
        
        // Verificar errores de validación
        if (result.hasErrors()) {
            return "formulario";  // Vuelve al formulario mostrando los errores
        }
        
        celularService.actualizar(celular);
        redirectAttributes.addFlashAttribute("mensaje", "Celular actualizado exitosamente");
        return "redirect:/celulares/lista";
    }

	@GetMapping("/eliminar/{numeroSerie}")
	public String eliminarCelular(@PathVariable String numeroSerie, RedirectAttributes redirectAttributes) {
		celularService.eliminar(numeroSerie);
		redirectAttributes.addFlashAttribute("mensaje", "Celular eliminado exitosamente");
		return "redirect:/celulares/lista";
	}

	@GetMapping("/ver/{numeroSerie}")
	public String verDetalle(@PathVariable String numeroSerie, Model model) {
		Celular celular = celularService.buscarPorNumeroSerie(numeroSerie)
				.orElseThrow(() -> new IllegalArgumentException("Celular no encontrado: " + numeroSerie));
		model.addAttribute("celular", celular);
		return "ver";
	}
}