package mx.ipn.upiit.masterboys.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Service;

import mx.ipn.upiit.masterboys.dto.CotizacionForm;
import mx.ipn.upiit.masterboys.model.Evento;
import mx.ipn.upiit.masterboys.model.EventoItem;
import mx.ipn.upiit.masterboys.model.Oferta;
import mx.ipn.upiit.masterboys.model.Usuario;
import mx.ipn.upiit.masterboys.repository.EventoItemRepository;
import mx.ipn.upiit.masterboys.repository.EventoRepository;
import mx.ipn.upiit.masterboys.repository.OfertaRepository;
import mx.ipn.upiit.masterboys.repository.UsuarioRepository;

@Service
public class CotizacionService {

    private final OfertaRepository ofertaRepository;
    private final EventoRepository eventoRepository;
    private final EventoItemRepository eventoItemRepository;
    private final UsuarioRepository usuarioRepository;

    public CotizacionService(OfertaRepository ofertaRepository,
                             EventoRepository eventoRepository,
                             EventoItemRepository eventoItemRepository,
                             UsuarioRepository usuarioRepository) {
        this.ofertaRepository = ofertaRepository;
        this.eventoRepository = eventoRepository;
        this.eventoItemRepository = eventoItemRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Evento crearEventoCotizado(String emailUsuario, CotizacionForm form) {

        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        if (form.getFecha() == null || form.getHoraInicio() == null || form.getHoraFin() == null) {
            throw new IllegalArgumentException("Fecha y horas son obligatorias");
        }
        if (!form.getHoraFin().isAfter(form.getHoraInicio())) {
            throw new IllegalArgumentException("La hora fin debe ser mayor a la hora inicio");
        }
        if (form.getDireccion() == null || form.getDireccion().trim().isEmpty()) {
            throw new IllegalArgumentException("Dirección obligatoria");
        }
        if (form.getOfertasSeleccionadas() == null || form.getOfertasSeleccionadas().isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un servicio");
        }

        // --- cargar ofertas reales de BD
        List<Long> ids = form.getOfertasSeleccionadas();
        List<Oferta> ofertas = ofertaRepository.findAllById(ids);

        // ✅ a prueba de trampa: si mandan ids inventados
        if (ofertas.size() != new HashSet<>(ids).size()) {
            throw new IllegalArgumentException("Hay servicios inválidos en la selección.");
        }

        // ✅ a prueba de trampa: exclusión Audio / Iluminación (solo 1 de cada grupo)
        int audio = 0;
        int ilum = 0;

        for (Oferta o : ofertas) {
            String n = normaliza(o.getNombre());
            if (n.contains("audio")) audio++;
            if (n.contains("ilumin")) ilum++;
        }
        if (audio > 1) {
            throw new IllegalArgumentException("Solo puedes elegir un tipo de Audio (básico o completo).");
        }
        if (ilum > 1) {
            throw new IllegalArgumentException("Solo puedes elegir un tipo de Iluminación (básica o completa).");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (Oferta o : ofertas) {
            subtotal = subtotal.add(o.getPrecioBase());
        }

        // descuento: 2% por cada cosa agregada, max 20%
        int cantidadCosas = ofertas.size();
        BigDecimal descuentoPct = BigDecimal.valueOf(Math.min(cantidadCosas * 2, 20));

        BigDecimal descuentoMxn = subtotal
                .multiply(descuentoPct)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal total = subtotal.subtract(descuentoMxn);

        Evento evento = new Evento();
        evento.setUsuario(usuario);
        evento.setFecha(form.getFecha());
        evento.setHoraInicio(form.getHoraInicio());
        evento.setHoraFin(form.getHoraFin());
        evento.setTipoEvento(form.getTipoEvento());
        evento.setDireccion(form.getDireccion().trim());
        evento.setReferencia(form.getReferencia());
        evento.setEstatus(Evento.Estatus.COTIZADO);
        evento.setSubtotal(subtotal);
        evento.setDescuentoPorcentaje(descuentoPct);
        evento.setDescuentoMxn(descuentoMxn);
        evento.setTotal(total);

        evento = eventoRepository.save(evento);

        for (Oferta o : ofertas) {
            EventoItem item = new EventoItem();
            item.setEvento(evento);
            item.setOferta(o);
            item.setCantidad(1);
            item.setPrecioUnitario(o.getPrecioBase());
            item.setSubtotal(o.getPrecioBase());
            eventoItemRepository.save(item);
        }

        return evento;
    }

    private String normaliza(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD);
        n = n.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return n.toLowerCase();
    }
}
