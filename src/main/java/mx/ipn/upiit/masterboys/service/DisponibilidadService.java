package mx.ipn.upiit.masterboys.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import mx.ipn.upiit.masterboys.model.Evento;
import mx.ipn.upiit.masterboys.model.Recurso;
import mx.ipn.upiit.masterboys.repository.DisponibilidadRepository;
import mx.ipn.upiit.masterboys.repository.RecursoRepository;

@Service
public class DisponibilidadService {

    public static class Resultado {
        public boolean disponible;
        public List<String> razones = new ArrayList<>();
    }

    private final DisponibilidadRepository disponibilidadRepository;
    private final RecursoRepository recursoRepository;

    public DisponibilidadService(DisponibilidadRepository disponibilidadRepository,
                                 RecursoRepository recursoRepository) {
        this.disponibilidadRepository = disponibilidadRepository;
        this.recursoRepository = recursoRepository;
    }

    public Resultado validar(Evento evento) {
        Resultado res = new Resultado();

        // 🔥 IMPORTANTE: ID seguro (si es null, usamos -1)
        long selfId = (evento.getId() == null) ? -1L : evento.getId();

        // regla: max 2 eventos/día
        long activos = disponibilidadRepository.countEventosActivosEnDia(evento.getFecha(), selfId);
        if (activos >= 2) {
            res.disponible = false;
            res.razones.add("Ya hay 2 eventos activos (cotizado/pendiente/confirmado) ese día.");
            return res;
        }

        // requerido por recurso (lo que pide esta cotización)
        Map<Long, Integer> req = new HashMap<>();
        for (Object[] row : disponibilidadRepository.requeridosPorRecurso(selfId)) {
            Long recursoId = ((Number) row[0]).longValue();
            int cantidad = ((Number) row[1]).intValue();
            req.put(recursoId, cantidad);
        }

        // usado por recurso (otros eventos traslapados)
        Map<Long, Integer> usados = new HashMap<>();
        for (Object[] row : disponibilidadRepository.usadosEnTraslape(
                evento.getFecha(), evento.getHoraInicio(), evento.getHoraFin(), selfId)) {
            Long recursoId = ((Number) row[0]).longValue();
            int cantidad = ((Number) row[1]).intValue();
            usados.put(recursoId, cantidad);
        }

        // comparar contra stock_total
        boolean ok = true;
        for (Map.Entry<Long, Integer> e : req.entrySet()) {
            Long recursoId = e.getKey();
            int pedido = e.getValue();
            int yaUsado = usados.getOrDefault(recursoId, 0);

            Recurso recurso = recursoRepository.findById(recursoId)
                    .orElseThrow(() -> new IllegalStateException("Recurso no encontrado: " + recursoId));

            int disponible = recurso.getStockTotal() - yaUsado;
            if (pedido > disponible) {
                ok = false;
                res.razones.add("No hay disponibilidad de: " + recurso.getNombre()
                        + " (pides " + pedido + ", disponible " + disponible + ").");
            }
        }

        res.disponible = ok;
        return res;
    }
}
