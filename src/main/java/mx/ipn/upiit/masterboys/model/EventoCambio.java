package mx.ipn.upiit.masterboys.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "evento_cambios")
public class EventoCambio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "evento_id")
    private Evento evento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Tipo tipo;

    @Column(name = "fecha_anterior")
    private LocalDate fechaAnterior;

    @Column(name = "hora_inicio_anterior")
    private LocalTime horaInicioAnterior;

    @Column(name = "hora_fin_anterior")
    private LocalTime horaFinAnterior;

    @Column(name = "fecha_nueva")
    private LocalDate fechaNueva;

    @Column(name = "hora_inicio_nueva")
    private LocalTime horaInicioNueva;

    @Column(name = "hora_fin_nueva")
    private LocalTime horaFinNueva;

    @Column(name = "multa_mxn", nullable = false)
    private BigDecimal multaMxn = BigDecimal.ZERO;

    @Column(length = 220)
    private String motivo;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum Tipo { CANCELACION, REPROGRAMACION, LIQUIDACION }


    // getters/setters
    public Long getId() { return id; }
    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }
    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }

    public LocalDate getFechaAnterior() { return fechaAnterior; }
    public void setFechaAnterior(LocalDate fechaAnterior) { this.fechaAnterior = fechaAnterior; }
    public LocalTime getHoraInicioAnterior() { return horaInicioAnterior; }
    public void setHoraInicioAnterior(LocalTime horaInicioAnterior) { this.horaInicioAnterior = horaInicioAnterior; }
    public LocalTime getHoraFinAnterior() { return horaFinAnterior; }
    public void setHoraFinAnterior(LocalTime horaFinAnterior) { this.horaFinAnterior = horaFinAnterior; }

    public LocalDate getFechaNueva() { return fechaNueva; }
    public void setFechaNueva(LocalDate fechaNueva) { this.fechaNueva = fechaNueva; }
    public LocalTime getHoraInicioNueva() { return horaInicioNueva; }
    public void setHoraInicioNueva(LocalTime horaInicioNueva) { this.horaInicioNueva = horaInicioNueva; }
    public LocalTime getHoraFinNueva() { return horaFinNueva; }
    public void setHoraFinNueva(LocalTime horaFinNueva) { this.horaFinNueva = horaFinNueva; }

    public BigDecimal getMultaMxn() { return multaMxn; }
    public void setMultaMxn(BigDecimal multaMxn) { this.multaMxn = multaMxn; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
}
