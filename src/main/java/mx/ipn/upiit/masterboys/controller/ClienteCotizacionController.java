package mx.ipn.upiit.masterboys.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import mx.ipn.upiit.masterboys.dto.CotizacionForm;
import mx.ipn.upiit.masterboys.model.Evento;
import mx.ipn.upiit.masterboys.repository.EventoItemRepository;
import mx.ipn.upiit.masterboys.repository.EventoRepository;
import mx.ipn.upiit.masterboys.repository.OfertaRepository;
import mx.ipn.upiit.masterboys.service.CotizacionService;
import mx.ipn.upiit.masterboys.service.DisponibilidadService;

@Controller
public class ClienteCotizacionController {

    private final OfertaRepository ofertaRepository;
    private final CotizacionService cotizacionService;

    private final EventoRepository eventoRepository;
    private final EventoItemRepository eventoItemRepository;
    private final DisponibilidadService disponibilidadService;

    public ClienteCotizacionController(
            OfertaRepository ofertaRepository,
            CotizacionService cotizacionService,
            EventoRepository eventoRepository,
            EventoItemRepository eventoItemRepository,
            DisponibilidadService disponibilidadService
    ) {
        this.ofertaRepository = ofertaRepository;
        this.cotizacionService = cotizacionService;
        this.eventoRepository = eventoRepository;
        this.eventoItemRepository = eventoItemRepository;
        this.disponibilidadService = disponibilidadService;
    }

    @GetMapping("/cliente/cotizar")
    public String form(Model model) {
        model.addAttribute("form", new CotizacionForm());
        model.addAttribute("ofertas", ofertaRepository.findByActivoTrueOrderByIdAsc());
        return "cliente-cotizar";
    }

    @PostMapping("/cliente/cotizar")
    public String cotizar(@ModelAttribute("form") CotizacionForm form,
                          Authentication auth,
                          Model model) {
        try {
            Evento evento = cotizacionService.crearEventoCotizado(auth.getName(), form);
            return "redirect:/cliente/cotizacion/" + evento.getId();
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("ofertas", ofertaRepository.findByActivoTrueOrderByIdAsc());
            return "cliente-cotizar";
        }
    }

    @GetMapping("/cliente/cotizacion/{id}")
    public String verCotizacion(@PathVariable Long id, Authentication auth, Model model) {
        Evento evento = eventoRepository.findById(id).orElseThrow();

        // seguridad: que sea del usuario logueado
        if (!evento.getUsuario().getEmail().equals(auth.getName())) {
            return "redirect:/cliente/panel";
        }

        model.addAttribute("evento", evento);
        model.addAttribute("items", eventoItemRepository.findAllByEventoIdFetchOferta(id));

        var disponibilidad = disponibilidadService.validar(evento);
        model.addAttribute("disp", disponibilidad);

        return "cliente-cotizacion-detalle";
    }

    @PostMapping("/cliente/cotizacion/{id}/confirmar")
    public String confirmar(@PathVariable Long id, Authentication auth, Model model) {

    // 1) Traer el evento DESDE BD (ya tiene ID real, usuario, etc.)
    Evento evento = eventoRepository.findById(id).orElseThrow();

    // 2) Seguridad: que el evento sea del usuario logueado
    if (!evento.getUsuario().getEmail().equals(auth.getName())) {
        return "redirect:/cliente/panel";
    }

    // 3) Validar disponibilidad (reglas + traslapes + inventario)
    var disponibilidad = disponibilidadService.validar(evento);

    // 4) Si NO disponible, regresar al detalle mostrando razones
    if (!disponibilidad.disponible) {
        model.addAttribute("evento", evento);
        model.addAttribute("items", eventoItemRepository.findAllByEventoIdFetchOferta(id));
        model.addAttribute("disp", disponibilidad);
        return "cliente-cotizacion-detalle";
    }

    // 5) Si sí disponible, confirmar y guardar
    evento.setEstatus(Evento.Estatus.CONFIRMADO);
    eventoRepository.save(evento);

    return "redirect:/cliente/cotizacion/" + id + "?ok=true";
}

}
