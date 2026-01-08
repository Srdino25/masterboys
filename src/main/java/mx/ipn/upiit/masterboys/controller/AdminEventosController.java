package mx.ipn.upiit.masterboys.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import mx.ipn.upiit.masterboys.model.Evento;
import mx.ipn.upiit.masterboys.model.EventoCambio;
import mx.ipn.upiit.masterboys.repository.EventoCambioRepository;
import mx.ipn.upiit.masterboys.repository.EventoItemRepository;
import mx.ipn.upiit.masterboys.repository.EventoRepository;
import mx.ipn.upiit.masterboys.service.DisponibilidadService;

@Controller
@RequestMapping("/admin/eventos")
public class AdminEventosController {

    private final EventoRepository eventoRepository;
    private final EventoItemRepository eventoItemRepository;
    private final EventoCambioRepository eventoCambioRepository;
    private final DisponibilidadService disponibilidadService;

    public AdminEventosController(EventoRepository eventoRepository,
                                  EventoItemRepository eventoItemRepository,
                                  EventoCambioRepository eventoCambioRepository,
                                  DisponibilidadService disponibilidadService) {
        this.eventoRepository = eventoRepository;
        this.eventoItemRepository = eventoItemRepository;
        this.eventoCambioRepository = eventoCambioRepository;
        this.disponibilidadService = disponibilidadService;
    }

    @GetMapping
    public String agenda(Model model) {
        var estatuses = List.of(Evento.Estatus.COTIZADO, Evento.Estatus.PENDIENTE, Evento.Estatus.CONFIRMADO);
        model.addAttribute("eventos", eventoRepository.findAgenda(estatuses));
        return "admin-eventos";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id,
                          @RequestParam(required=false) String ok,
                          @RequestParam(required=false) String error,
                          Model model) {

        Evento evento = eventoRepository.findById(id).orElseThrow();

        model.addAttribute("evento", evento);
        model.addAttribute("items", eventoItemRepository.findAllByEventoIdFetchOferta(id));
        model.addAttribute("disp", disponibilidadService.validar(evento));
        model.addAttribute("ok", ok);
        model.addAttribute("error", error);

        return "admin-evento-detalle";
    }

    // ✅ CONFIRMAR: cuando se confirma YA ES UN HECHO
    @PostMapping("/{id}/confirmar")
    public String confirmar(@PathVariable Long id) {
        Evento evento = eventoRepository.findById(id).orElseThrow();

        var disp = disponibilidadService.validar(evento);
        if (!disp.disponible) {
            return "redirect:/admin/eventos/" + id + "?error=No+hay+disponibilidad";
        }

        evento.setEstatus(Evento.Estatus.CONFIRMADO);
        eventoRepository.save(evento);

        return "redirect:/admin/eventos/" + id + "?ok=Confirmado";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id,
                           @RequestParam(defaultValue = "") String motivo,
                           @RequestParam(defaultValue = "0") BigDecimal multa) {

        Evento evento = eventoRepository.findById(id).orElseThrow();

        EventoCambio c = new EventoCambio();
        c.setEvento(evento);
        c.setTipo(EventoCambio.Tipo.CANCELACION);
        c.setFechaAnterior(evento.getFecha());
        c.setHoraInicioAnterior(evento.getHoraInicio());
        c.setHoraFinAnterior(evento.getHoraFin());
        c.setMotivo(motivo);
        c.setMultaMxn(multa);
        eventoCambioRepository.save(c);

        evento.setEstatus(Evento.Estatus.CANCELADO);
        eventoRepository.save(evento);

        return "redirect:/admin/eventos/" + id + "?ok=Cancelado";
    }

    @PostMapping("/{id}/reprogramar")
    public String reprogramar(@PathVariable Long id,
                              @RequestParam LocalDate fechaNueva,
                              @RequestParam LocalTime horaInicioNueva,
                              @RequestParam LocalTime horaFinNueva,
                              @RequestParam(defaultValue = "") String motivo,
                              @RequestParam(defaultValue = "0") BigDecimal multa,
                              Model model) {

        Evento evento = eventoRepository.findById(id).orElseThrow();
        Evento.Estatus estatusOriginal = evento.getEstatus(); // ✅ para NO mandarlo a PENDIENTE si era CONFIRMADO

        EventoCambio c = new EventoCambio();
        c.setEvento(evento);
        c.setTipo(EventoCambio.Tipo.REPROGRAMACION);
        c.setFechaAnterior(evento.getFecha());
        c.setHoraInicioAnterior(evento.getHoraInicio());
        c.setHoraFinAnterior(evento.getHoraFin());
        c.setFechaNueva(fechaNueva);
        c.setHoraInicioNueva(horaInicioNueva);
        c.setHoraFinNueva(horaFinNueva);
        c.setMotivo(motivo);
        c.setMultaMxn(multa);
        eventoCambioRepository.save(c);

        // aplicar cambios
        evento.setFecha(fechaNueva);
        evento.setHoraInicio(horaInicioNueva);
        evento.setHoraFin(horaFinNueva);

        // revalidar disponibilidad
        var disp = disponibilidadService.validar(evento);
        if (!disp.disponible) {
            model.addAttribute("evento", evento);
            model.addAttribute("items", eventoItemRepository.findAllByEventoIdFetchOferta(id));
            model.addAttribute("disp", disp);
            model.addAttribute("error", "No se puede reprogramar: no hay disponibilidad.");
            return "admin-evento-detalle";
        }

        // ✅ Mantener estatus: si era CONFIRMADO, se queda CONFIRMADO
        evento.setEstatus(estatusOriginal);
        eventoRepository.save(evento);

        return "redirect:/admin/eventos/" + id + "?ok=Reprogramado";
    }

    // ✅ LIQUIDAR: marcar FINALIZADO (libera stock y lo saca de agenda)
    @PostMapping("/{id}/liquidar")
    public String liquidar(@PathVariable Long id,
                           @RequestParam(defaultValue = "") String motivo) {

        Evento evento = eventoRepository.findById(id).orElseThrow();

        // Solo tiene sentido liquidar si ya está CONFIRMADO (opcional)
        if (evento.getEstatus() != Evento.Estatus.CONFIRMADO) {
            return "redirect:/admin/eventos/" + id + "?error=Solo+se+puede+liquidar+si+est%C3%A1+CONFIRMADO";
        }

        EventoCambio c = new EventoCambio();
        c.setEvento(evento);
        c.setTipo(EventoCambio.Tipo.LIQUIDACION);
        c.setFechaAnterior(evento.getFecha());
        c.setHoraInicioAnterior(evento.getHoraInicio());
        c.setHoraFinAnterior(evento.getHoraFin());
        c.setMotivo(motivo);
        c.setMultaMxn(BigDecimal.ZERO);
        eventoCambioRepository.save(c);

        // ✅ Esto “libera stock” porque tus queries solo cuentan COTIZADO/PENDIENTE/CONFIRMADO
        evento.setEstatus(Evento.Estatus.FINALIZADO);
        eventoRepository.save(evento);

        // regresa a agenda
        return "redirect:/admin/eventos?ok=Evento+liquidado";
    }

    // (Opcional) Si alguien entra por GET a /liquidar, lo regresamos al detalle
    @GetMapping("/{id}/liquidar")
    public String liquidarGet(@PathVariable Long id) {
        return "redirect:/admin/eventos/" + id + "?error=Liquidar+debe+ser+POST";
    }
}
