package mx.ipn.upiit.masterboys.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import mx.ipn.upiit.masterboys.model.EventoCambio;

public interface EventoCambioRepository extends JpaRepository<EventoCambio, Long> {

    @Modifying
    @Transactional
    @Query("delete from EventoCambio ec where ec.evento.id = :eventoId")
    void deleteAllByEventoId(Long eventoId);
}

