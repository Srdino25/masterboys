package mx.ipn.upiit.masterboys.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import mx.ipn.upiit.masterboys.model.EventoItem;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface EventoItemRepository extends JpaRepository<EventoItem, Long> {

    @Query("select ei from EventoItem ei join fetch ei.oferta where ei.evento.id = :eventoId")
    List<EventoItem> findAllByEventoIdFetchOferta(Long eventoId);

    @Modifying
    @Transactional
    @Query("delete from EventoItem ei where ei.evento.id = :eventoId")
    void deleteAllByEventoId(Long eventoId);
}

