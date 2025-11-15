package com.saborgourmet.reservas.repository;

import com.saborgourmet.reservas.entity.Reserva;
import com.saborgourmet.reservas.entity.Cliente;
import com.saborgourmet.reservas.entity.Mesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad Reserva
 * Proporciona operaciones CRUD y consultas personalizadas para reservas
 */
@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /**
     * Busca todas las reservas de un cliente específico
     *
     * @param cliente el cliente
     * @return lista de reservas del cliente
     */
    List<Reserva> findByCliente(Cliente cliente);

    /**
     * Busca todas las reservas de una mesa específica
     *
     * @param mesa la mesa
     * @return lista de reservas de la mesa
     */
    List<Reserva> findByMesa(Mesa mesa);

    /**
     * Busca reservas por estado
     *
     * @param estado el estado de la reserva
     * @return lista de reservas con ese estado
     */
    List<Reserva> findByEstado(String estado);

    /**
     * Busca reservas para una fecha específica
     *
     * @param fechaReserva la fecha de la reserva
     * @return lista de reservas en esa fecha
     */
    List<Reserva> findByFechaReserva(LocalDate fechaReserva);

    /**
     * Busca reservas de un cliente en una fecha específica
     *
     * @param cliente el cliente
     * @param fechaReserva la fecha de la reserva
     * @return lista de reservas del cliente en esa fecha
     */
    List<Reserva> findByClienteAndFechaReserva(Cliente cliente, LocalDate fechaReserva);

    /**
     * Busca reservas de una mesa en una fecha específica
     *
     * @param mesa la mesa
     * @param fechaReserva la fecha de la reserva
     * @return lista de reservas de la mesa en esa fecha
     */
    List<Reserva> findByMesaAndFechaReserva(Mesa mesa, LocalDate fechaReserva);

    /**
     * Busca reservas activas (no canceladas ni completadas) de una mesa en una fecha y hora
     *
     * @param mesa la mesa
     * @param fechaReserva la fecha de la reserva
     * @param horaReserva la hora de la reserva
     * @return lista de reservas que coinciden
     */
    @Query("SELECT r FROM Reserva r WHERE r.mesa = :mesa AND r.fechaReserva = :fechaReserva " +
           "AND r.horaReserva = :horaReserva AND r.estado NOT IN ('CANCELADA', 'COMPLETADA')")
    List<Reserva> buscarReservasEnConflicto(@Param("mesa") Mesa mesa, 
                                            @Param("fechaReserva") LocalDate fechaReserva,
                                            @Param("horaReserva") LocalTime horaReserva);

    /**
     * Busca todas las reservas confirmadas
     *
     * @return lista de reservas confirmadas
     */
    List<Reserva> findByEstadoIgnoreCase(String estado);

    /**
     * Busca reservas para un rango de fechas
     *
     * @param fechaInicio la fecha de inicio
     * @param fechaFin la fecha de fin
     * @return lista de reservas en ese rango
     */
    @Query("SELECT r FROM Reserva r WHERE r.fechaReserva BETWEEN :fechaInicio AND :fechaFin ORDER BY r.fechaReserva ASC, r.horaReserva ASC")
    List<Reserva> buscarReservasPorRangoFechas(@Param("fechaInicio") LocalDate fechaInicio, 
                                               @Param("fechaFin") LocalDate fechaFin);

    /**
     * Busca reservas pendientes para una mesa
     *
     * @param mesa la mesa
     * @return lista de reservas pendientes de la mesa
     */
    List<Reserva> findByMesaAndEstado(Mesa mesa, String estado);

    /**
     * Busca reservas de un cliente con un estado específico
     *
     * @param cliente el cliente
     * @param estado el estado de la reserva
     * @return lista de reservas que coinciden
     */
    List<Reserva> findByClienteAndEstado(Cliente cliente, String estado);

    /**
     * Cuenta el número de reservas activas para una mesa en una fecha
     *
     * @param mesa la mesa
     * @param fechaReserva la fecha de la reserva
     * @return cantidad de reservas activas
     */
    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.mesa = :mesa AND r.fechaReserva = :fechaReserva " +
           "AND r.estado NOT IN ('CANCELADA', 'COMPLETADA')")
    long contarReservasActivasPorMesaYFecha(@Param("mesa") Mesa mesa, 
                                             @Param("fechaReserva") LocalDate fechaReserva);

}
