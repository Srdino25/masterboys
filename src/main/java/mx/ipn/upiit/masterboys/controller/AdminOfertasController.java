package mx.ipn.upiit.masterboys.controller;

import java.math.BigDecimal;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import mx.ipn.upiit.masterboys.model.Oferta;
import mx.ipn.upiit.masterboys.model.OfertaComponente;
import mx.ipn.upiit.masterboys.repository.OfertaComponenteRepository;
import mx.ipn.upiit.masterboys.repository.OfertaRepository;
import mx.ipn.upiit.masterboys.repository.RecursoRepository;

@Controller
@RequestMapping("/admin/ofertas")
public class AdminOfertasController {

    private final OfertaRepository ofertaRepository;
    private final OfertaComponenteRepository ofertaComponenteRepository;
    private final RecursoRepository recursoRepository;

    public AdminOfertasController(OfertaRepository ofertaRepository,
                                  OfertaComponenteRepository ofertaComponenteRepository,
                                  RecursoRepository recursoRepository) {
        this.ofertaRepository = ofertaRepository;
        this.ofertaComponenteRepository = ofertaComponenteRepository;
        this.recursoRepository = recursoRepository;
    }

    @GetMapping
    public String lista(Model model,
                        @RequestParam(required=false) String ok,
                        @RequestParam(required=false) String error) {
        model.addAttribute("ofertas", ofertaRepository.findAllByOrderByIdAsc());
        model.addAttribute("ok", ok);
        model.addAttribute("error", error);
        return "admin-ofertas";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("oferta", new Oferta());
        model.addAttribute("modo", "nuevo");
        return "admin-oferta-form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Oferta oferta = ofertaRepository.findById(id).orElseThrow();
        model.addAttribute("oferta", oferta);
        model.addAttribute("modo", "editar");
        model.addAttribute("componentes", ofertaComponenteRepository.findAllByOfertaIdFetchRecurso(id));
        model.addAttribute("recursos", recursoRepository.findAll());
        return "admin-oferta-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Oferta oferta) {
        if (oferta.getNombre() == null || oferta.getNombre().trim().isEmpty()) {
            return "redirect:/admin/ofertas?error=Nombre+obligatorio";
        }
        if (oferta.getPrecioBase() == null) {
            oferta.setPrecioBase(BigDecimal.ZERO);
        }
        if (oferta.getDuracionHoras() <= 0) {
            return "redirect:/admin/ofertas?error=Duraci%C3%B3n+inv%C3%A1lida";
        }

        oferta.setNombre(oferta.getNombre().trim());
        ofertaRepository.save(oferta);
        return "redirect:/admin/ofertas?ok=Guardado";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id) {
        try {
            ofertaComponenteRepository.deleteAllByOfertaId(id);
            ofertaRepository.deleteById(id);
            return "redirect:/admin/ofertas?ok=Eliminado";
        } catch (DataIntegrityViolationException ex) {
            return "redirect:/admin/ofertas?error=No+se+puede+eliminar:+est%C3%A1+en+uso";
        }
    }

    // Agregar componente a oferta
    @PostMapping("/{id}/componentes/agregar")
    public String agregarComponente(@PathVariable Long id,
                                    @RequestParam Long recursoId,
                                    @RequestParam(defaultValue="1") int unidades) {
        if (unidades <= 0) unidades = 1;

        Oferta oferta = ofertaRepository.findById(id).orElseThrow();
        var recurso = recursoRepository.findById(recursoId).orElseThrow();

        OfertaComponente oc = new OfertaComponente();
        oc.setOferta(oferta);
        oc.setRecurso(recurso);
        oc.setUnidadesConsumidas(unidades);

        ofertaComponenteRepository.save(oc);
        return "redirect:/admin/ofertas/" + id + "/editar";
    }

    @PostMapping("/{ofertaId}/componentes/{compId}/eliminar")
    public String eliminarComponente(@PathVariable Long ofertaId,
                                    @PathVariable Long compId) {
        ofertaComponenteRepository.deleteById(compId);
        return "redirect:/admin/ofertas/" + ofertaId + "/editar";
    }
}
