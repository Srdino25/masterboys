package mx.ipn.upiit.masterboys.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import mx.ipn.upiit.masterboys.model.Evento;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    @Query("""
        select e
        from Evento e
        join fetch e.usuario u
        where e.estatus in :estatuses
        order by e.fecha asc, e.horaInicio asc, e.id asc
    """)
    List<Evento> findAgenda(List<Evento.Estatus> estatuses);
}
