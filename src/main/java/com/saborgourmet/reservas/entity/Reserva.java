package com.saborgourmet.reservas.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;


@Entity
@Table(name = "reservas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reserva {

   //identificador único de la reserva
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Fecha de la reserva
    @Column(name = "fecha_reserva", nullable = false)
    @NotNull(message = "La fecha de reserva no puede ser nula")
    @FutureOrPresent(message = "La fecha de reserva debe ser hoy o una fecha futura")
    private LocalDate fechaReserva;

    //Hora de la reserva
    @Column(name = "hora_reserva", nullable = false)
    @NotNull(message = "La hora de reserva no puede ser nula")
    private LocalTime horaReserva;

    //Cantidad de personas para la reserva
    @Column(name = "cantidad_personas", nullable = false)
    @NotNull(message = "La cantidad de personas no puede ser nula")
    @Positive(message = "La cantidad de personas debe ser mayor a 0")
    @Max(value = 20, message = "La cantidad máxima de personas es 20")
    private Integer cantidadPersonas;

   //Estado de la reserva
    @Column(name = "estado", nullable = false, length = 20)
    @NotBlank(message = "El estado no puede estar vacío")
    @Builder.Default
    private String estado = "PENDIENTE";

    //Observaciones o comentarios especiales de la reserva
    @Column(name = "observaciones", length = 500)
    @Size(max = 500, message = "Las observaciones no pueden exceder los 500 caracteres")
    private String observaciones;

    //cliente que realiza la reserva - Relación ManyToOne
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false, foreignKey = @ForeignKey(name = "fk_reservas_cliente"))
    @NotNull(message = "La reserva debe estar asociada a un cliente")
    private Cliente cliente;

    // Mesa reservada - Relación ManyToOne
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mesa_id", nullable = false, foreignKey = @ForeignKey(name = "fk_reservas_mesa"))
    @NotNull(message = "La reserva debe estar asociada a una mesa")
    private Mesa mesa;

    // Fecha y hora de creación del registro
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime fechaCreacion;
    
    // Fecha y hora de la última actualización del registro
    @Column(name = "fecha_actualizacion")
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime fechaActualizacion;

    // Método que se ejecuta antes de persistir la entidad
    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
        if (this.estado == null) {
            this.estado = "PENDIENTE";
        }
    }

   // Método que se ejecuta antes de actualizar la entidad
    @PreUpdate
    protected void onUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

}
