package mx.ipn.upiit.masterboys.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import mx.ipn.upiit.masterboys.model.Recurso;
import mx.ipn.upiit.masterboys.repository.RecursoRepository;

@Controller
@RequestMapping("/admin/recursos")
public class AdminRecursosController {

    private final RecursoRepository recursoRepository;

    public AdminRecursosController(RecursoRepository recursoRepository) {
        this.recursoRepository = recursoRepository;
    }

    // LISTA
    @GetMapping
    public String lista(Model model,
                        @RequestParam(required = false) String ok,
                        @RequestParam(required = false) String error) {
        model.addAttribute("recursos", recursoRepository.findAll());
        model.addAttribute("ok", ok);
        model.addAttribute("error", error);

        return "admin-recursos";
    }

    // FORM NUEVO
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("recurso", new Recurso());
        model.addAttribute("modo", "nuevo");
        return "admin-recurso-form";
    }

    // FORM EDITAR
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Recurso recurso = recursoRepository.findById(id).orElseThrow();
        model.addAttribute("recurso", recurso);
        model.addAttribute("modo", "editar");
        return "admin-recurso-form";
    }

    // GUARDAR (nuevo o editar)
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Recurso recurso) {
        // Validaciones rápidas
        if (recurso.getClave() == null || recurso.getClave().trim().isEmpty()) {
            return "redirect:/admin/recursos?error=La+clave+es+obligatoria";
        }
        if (recurso.getNombre() == null || recurso.getNombre().trim().isEmpty()) {
            return "redirect:/admin/recursos?error=El+nombre+es+obligatorio";
        }
        if (recurso.getStockTotal() < 0) {
            return "redirect:/admin/recursos?error=Stock+no+puede+ser+negativo";
        }

        try {
            recurso.setClave(recurso.getClave().trim());
            recurso.setNombre(recurso.getNombre().trim());
            recursoRepository.save(recurso);
            return "redirect:/admin/recursos?ok=Guardado";
        } catch (DataIntegrityViolationException ex) {
            // por la clave unique
            return "redirect:/admin/recursos?error=Ya+existe+un+recurso+con+esa+clave";
        }
    }

    // ELIMINAR
    @PostMapping("/{id}/eliminar")
public String eliminar(@PathVariable Long id) {
    try {
        recursoRepository.deleteById(id);
        return "redirect:/admin/recursos?ok=Eliminado";
    } catch (org.springframework.dao.DataIntegrityViolationException ex) {
        return "redirect:/admin/recursos?error=No+se+puede+eliminar:+est%C3%A1+en+uso+en+una+oferta";
    }
}

}
