package mx.ipn.upiit.masterboys.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import mx.ipn.upiit.masterboys.model.OfertaComponente;

public interface OfertaComponenteRepository extends JpaRepository<OfertaComponente, Long> {

    @Query("select oc from OfertaComponente oc join fetch oc.recurso where oc.oferta.id = :ofertaId")
    List<OfertaComponente> findAllByOfertaIdFetchRecurso(Long ofertaId);

    void deleteAllByOfertaId(Long ofertaId);
}
