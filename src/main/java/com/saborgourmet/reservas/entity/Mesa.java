package com.saborgourmet.reservas.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Entidad que representa una mesa en el restaurante
 * Contiene la información de disponibilidad y características de cada mesa
 */
@Entity
@Table(name = "mesas", uniqueConstraints = {
    @UniqueConstraint(columnNames = "numero_mesa", name = "uk_mesas_numero")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mesa {

    /**
     * Identificador único de la mesa
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Número de identificación de la mesa en el restaurante
     */
    @Column(name = "numero_mesa", nullable = false, unique = true)
    @NotNull(message = "El número de mesa no puede ser nulo")
    @Positive(message = "El número de mesa debe ser un número positivo")
    private Integer numeroMesa;

    /**
     * Capacidad de personas que puede acomodar la mesa
     */
    @Column(name = "capacidad", nullable = false)
    @NotNull(message = "La capacidad no puede ser nula")
    @Positive(message = "La capacidad debe ser mayor a 0")
    @Max(value = 20, message = "La capacidad máxima es de 20 personas")
    private Integer capacidad;

    /**
     * Indica si la mesa está disponible para reservas
     */
    @Column(name = "disponible", nullable = false)
    @NotNull(message = "El estado de disponibilidad no puede ser nulo")
    @Builder.Default
    private Boolean disponible = true;

    /**
     * Ubicación de la mesa en el restaurante
     */
    @Column(name = "ubicacion", length = 50, nullable = false)
    @NotBlank(message = "La ubicación no puede estar vacía")
    @Builder.Default
    private String ubicacion = "Interior";

    /**
     * Estado actual de la mesa
     * Valores: DISPONIBLE, OCUPADA, RESERVADA, MANTENIMIENTO
     */
    @Column(name = "estado", length = 20, nullable = false)
    @NotBlank(message = "El estado no puede estar vacío")
    @Builder.Default
    private String estado = "DISPONIBLE";

    /**
     * Descripción o características especiales de la mesa
     */
    @Column(name = "descripcion", length = 500)
    private String descripcion;

    /**
     * Fecha y hora de creación del registro
     */
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime fechaCreacion;

    /**
     * Fecha y hora de última actualización del registro
     */
    @Column(name = "fecha_actualizacion")
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime fechaActualizacion;

    /**
     * Método que se ejecuta antes de persistir la entidad
     */
    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
        if (this.disponible == null) {
            this.disponible = true;
        }
    }

    /**
     * Método que se ejecuta antes de actualizar la entidad
     */
    @PreUpdate
    protected void onUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

}
