package mx.ipn.upiit.masterboys.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "oferta_componentes")
public class OfertaComponente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false)
    @JoinColumn(name="oferta_id")
    private Oferta oferta;

    @ManyToOne(optional=false)
    @JoinColumn(name="recurso_id")
    private Recurso recurso;

    @Column(name="unidades_consumidas", nullable=false)
    private int unidadesConsumidas = 1;

    public Long getId() { return id; }

    public Oferta getOferta() { return oferta; }
    public void setOferta(Oferta oferta) { this.oferta = oferta; }

    public Recurso getRecurso() { return recurso; }
    public void setRecurso(Recurso recurso) { this.recurso = recurso; }

    public int getUnidadesConsumidas() { return unidadesConsumidas; }
    public void setUnidadesConsumidas(int unidadesConsumidas) { this.unidadesConsumidas = unidadesConsumidas; }
}
