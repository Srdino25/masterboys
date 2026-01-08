package mx.ipn.upiit.masterboys.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import mx.ipn.upiit.masterboys.model.Oferta;

public interface OfertaRepository extends JpaRepository<Oferta, Long> {
    List<Oferta> findAllByOrderByIdAsc();
    List<Oferta> findByActivoTrueOrderByIdAsc();
}
