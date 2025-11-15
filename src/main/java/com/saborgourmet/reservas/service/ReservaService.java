package com.saborgourmet.reservas.service;

import com.saborgourmet.reservas.entity.Reserva;
import com.saborgourmet.reservas.entity.Cliente;
import com.saborgourmet.reservas.entity.Mesa;
import com.saborgourmet.reservas.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de negocio para la entidad Reserva
 * Gestiona la lógica de negocio relacionada con reservas de mesas
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ReservaService {

    /**
     * Inyección del repositorio de Reserva
     */
    private final ReservaRepository reservaRepository;

    /**
     * Inyección del servicio de Mesa para validar disponibilidad
     */
    private final MesaService mesaService;

    /**
     * Inyección del servicio de Cliente para validar existencia
     */
    private final ClienteService clienteService;

    /**
     * Obtiene la lista de todas las reservas
     *
     * @return lista de reservas
     */
    @Transactional(readOnly = true)
    public List<Reserva> listar() {
        log.info("Obteniendo lista de todas las reservas");
        return reservaRepository.findAll();
    }

    /**
     * Busca una reserva por su identificador
     *
     * @param id el identificador de la reserva
     * @return Optional con la reserva si existe
     * @throws IllegalArgumentException si el id es nulo o menor que 1
     */
    @Transactional(readOnly = true)
    public Optional<Reserva> buscarPorId(Long id) {
        if (id == null || id <= 0) {
            log.warn("Intento de buscar reserva con id inválido: {}", id);
            throw new IllegalArgumentException("El id de la reserva debe ser válido");
        }
        log.info("Buscando reserva con id: {}", id);
        return reservaRepository.findById(id);
    }

    /**
     * Obtiene todas las reservas de un cliente específico
     *
     * @param cliente el cliente
     * @return lista de reservas del cliente
     * @throws IllegalArgumentException si el cliente es nulo
     */
    @Transactional(readOnly = true)
    public List<Reserva> buscarPorCliente(Cliente cliente) {
        if (cliente == null) {
            log.warn("Intento de buscar reservas con cliente nulo");
            throw new IllegalArgumentException("El cliente no puede ser nulo");
        }
        log.info("Buscando reservas para cliente: {}", cliente.getId());
        return reservaRepository.findByCliente(cliente);
    }

    /**
     * Obtiene todas las reservas de una mesa específica
     *
     * @param mesa la mesa
     * @return lista de reservas de la mesa
     * @throws IllegalArgumentException si la mesa es nula
     */
    @Transactional(readOnly = true)
    public List<Reserva> buscarPorMesa(Mesa mesa) {
        if (mesa == null) {
            log.warn("Intento de buscar reservas con mesa nula");
            throw new IllegalArgumentException("La mesa no puede ser nula");
        }
        log.info("Buscando reservas para mesa: {}", mesa.getId());
        return reservaRepository.findByMesa(mesa);
    }

    /**
     * Obtiene reservas por estado específico
     *
     * @param estado el estado de la reserva
     * @return lista de reservas con ese estado
     * @throws IllegalArgumentException si el estado es nulo o vacío
     */
    @Transactional(readOnly = true)
    public List<Reserva> buscarPorEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            log.warn("Intento de buscar reservas con estado inválido");
            throw new IllegalArgumentException("El estado no puede estar vacío");
        }
        log.info("Buscando reservas con estado: {}", estado);
        return reservaRepository.findByEstadoIgnoreCase(estado);
    }

    /**
     * Obtiene reservas para una fecha específica
     *
     * @param fechaReserva la fecha de la reserva
     * @return lista de reservas en esa fecha
     * @throws IllegalArgumentException si la fecha es nula
     */
    @Transactional(readOnly = true)
    public List<Reserva> buscarPorFecha(LocalDate fechaReserva) {
        if (fechaReserva == null) {
            log.warn("Intento de buscar reservas con fecha nula");
            throw new IllegalArgumentException("La fecha no puede ser nula");
        }
        log.info("Buscando reservas para fecha: {}", fechaReserva);
        return reservaRepository.findByFechaReserva(fechaReserva);
    }

    /**
     * Obtiene reservas para un rango de fechas
     *
     * @param fechaInicio la fecha de inicio
     * @param fechaFin la fecha de fin
     * @return lista de reservas en ese rango
     * @throws IllegalArgumentException si las fechas son nulas o la fecha final es anterior a la inicial
     */
    @Transactional(readOnly = true)
    public List<Reserva> buscarPorRangoFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio == null || fechaFin == null) {
            log.warn("Intento de buscar reservas con fechas nulas");
            throw new IllegalArgumentException("Las fechas no pueden ser nulas");
        }
        if (fechaFin.isBefore(fechaInicio)) {
            log.warn("Intento de buscar reservas con fechas inválidas");
            throw new IllegalArgumentException("La fecha de fin debe ser posterior a la de inicio");
        }
        log.info("Buscando reservas entre {} y {}", fechaInicio, fechaFin);
        return reservaRepository.buscarReservasPorRangoFechas(fechaInicio, fechaFin);
    }

    /**
     * Guarda una nueva reserva o actualiza una existente
     *
     * @param reserva la reserva a guardar
     * @return la reserva guardada
     * @throws IllegalArgumentException si la reserva es nula o contiene datos inválidos
     * @throws RuntimeException si hay conflicto de disponibilidad
     */
    public Reserva guardar(Reserva reserva) {
        if (reserva == null) {
            log.error("Intento de guardar reserva nula");
            throw new IllegalArgumentException("La reserva no puede ser nula");
        }

        // Validaciones básicas
        if (reserva.getCliente() == null || reserva.getCliente().getId() == null) {
            log.error("Intento de guardar reserva sin cliente válido");
            throw new IllegalArgumentException("La reserva debe tener un cliente válido");
        }

        if (reserva.getMesa() == null || reserva.getMesa().getId() == null) {
            log.error("Intento de guardar reserva sin mesa válida");
            throw new IllegalArgumentException("La reserva debe tener una mesa válida");
        }

        if (reserva.getFechaReserva() == null) {
            log.error("Intento de guardar reserva sin fecha");
            throw new IllegalArgumentException("La reserva debe tener una fecha");
        }

        if (reserva.getHoraReserva() == null) {
            log.error("Intento de guardar reserva sin hora");
            throw new IllegalArgumentException("La reserva debe tener una hora");
        }

        // Validar disponibilidad si es una nueva reserva
        if (reserva.getId() == null) {
            boolean disponible = validarDisponibilidadMesa(reserva.getFechaReserva(), 
                                                           reserva.getHoraReserva(), 
                                                           reserva.getMesa());
            if (!disponible) {
                log.warn("Intento de guardar reserva en mesa no disponible: {}", reserva.getMesa().getId());
                throw new RuntimeException("La mesa no está disponible en la fecha y hora especificada");
            }
        }

        log.info("Guardando reserva para cliente {} en mesa {} para {}", 
                 reserva.getCliente().getId(), reserva.getMesa().getId(), reserva.getFechaReserva());
        return reservaRepository.save(reserva);
    }

    /**
     * Actualiza una reserva existente
     *
     * @param id el identificador de la reserva a actualizar
     * @param reservaActualizada los datos actualizados de la reserva
     * @return la reserva actualizada
     * @throws IllegalArgumentException si el id es inválido
     * @throws RuntimeException si la reserva no existe
     */
    public Reserva actualizar(Long id, Reserva reservaActualizada) {
        if (id == null || id <= 0) {
            log.warn("Intento de actualizar reserva con id inválido: {}", id);
            throw new IllegalArgumentException("El id de la reserva debe ser válido");
        }

        Reserva reservaExistente = reservaRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Reserva no encontrada con id: {}", id);
                    return new RuntimeException("Reserva no encontrada");
                });

        // Validar disponibilidad si cambió mesa, fecha u hora
        if (!reservaExistente.getMesa().getId().equals(reservaActualizada.getMesa().getId()) ||
            !reservaExistente.getFechaReserva().equals(reservaActualizada.getFechaReserva()) ||
            !reservaExistente.getHoraReserva().equals(reservaActualizada.getHoraReserva())) {
            
            boolean disponible = validarDisponibilidadMesa(reservaActualizada.getFechaReserva(),
                                                           reservaActualizada.getHoraReserva(),
                                                           reservaActualizada.getMesa());
            if (!disponible) {
                log.warn("Intento de actualizar reserva en mesa no disponible");
                throw new RuntimeException("La mesa no está disponible en la fecha y hora especificada");
            }
        }

        reservaExistente.setCliente(reservaActualizada.getCliente());
        reservaExistente.setMesa(reservaActualizada.getMesa());
        reservaExistente.setFechaReserva(reservaActualizada.getFechaReserva());
        reservaExistente.setHoraReserva(reservaActualizada.getHoraReserva());
        reservaExistente.setCantidadPersonas(reservaActualizada.getCantidadPersonas());
        reservaExistente.setEstado(reservaActualizada.getEstado());
        reservaExistente.setObservaciones(reservaActualizada.getObservaciones());

        log.info("Actualizando reserva con id: {}", id);
        return reservaRepository.save(reservaExistente);
    }

    /**
     * Cambia el estado de una reserva
     *
     * @param id el identificador de la reserva
     * @param nuevoEstado el nuevo estado
     * @return la reserva con el estado actualizado
     * @throws RuntimeException si la reserva no existe
     */
    public Reserva cambiarEstado(Long id, String nuevoEstado) {
        if (id == null || id <= 0) {
            log.warn("Intento de cambiar estado con id inválido: {}", id);
            throw new IllegalArgumentException("El id de la reserva debe ser válido");
        }

        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            log.warn("Intento de cambiar a estado inválido");
            throw new IllegalArgumentException("El estado no puede estar vacío");
        }

        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Reserva no encontrada con id: {}", id);
                    return new RuntimeException("Reserva no encontrada");
                });

        reserva.setEstado(nuevoEstado);
        log.info("Cambiando estado de reserva {} a: {}", id, nuevoEstado);
        return reservaRepository.save(reserva);
    }

    /**
     * Valida si una mesa está disponible para una fecha y hora específica
     *
     * @param fecha la fecha de la reserva
     * @param hora la hora de la reserva
     * @param mesa la mesa a verificar
     * @return true si la mesa está disponible, false en caso contrario
     * @throws IllegalArgumentException si los parámetros son nulos
     */
    @Transactional(readOnly = true)
    public boolean validarDisponibilidadMesa(LocalDate fecha, LocalTime hora, Mesa mesa) {
        if (fecha == null) {
            log.warn("Intento de validar disponibilidad con fecha nula");
            throw new IllegalArgumentException("La fecha no puede ser nula");
        }

        if (hora == null) {
            log.warn("Intento de validar disponibilidad con hora nula");
            throw new IllegalArgumentException("La hora no puede ser nula");
        }

        if (mesa == null || mesa.getId() == null) {
            log.warn("Intento de validar disponibilidad con mesa inválida");
            throw new IllegalArgumentException("La mesa no puede ser nula");
        }

        // Verificar que la mesa esté disponible
        if (!mesa.getDisponible()) {
            log.warn("Mesa no disponible: {}", mesa.getId());
            return false;
        }

        // Verificar conflictos de reservas
        List<Reserva> reservasEnConflicto = reservaRepository.buscarReservasEnConflicto(mesa, fecha, hora);
        
        if (!reservasEnConflicto.isEmpty()) {
            log.warn("Existe conflicto de reserva para mesa {} en {} a las {}", mesa.getId(), fecha, hora);
            return false;
        }

        log.info("Mesa {} disponible para {} a las {}", mesa.getId(), fecha, hora);
        return true;
    }

    /**
     * Elimina una reserva por su identificador
     *
     * @param id el identificador de la reserva a eliminar
     * @throws IllegalArgumentException si el id es inválido
     * @throws RuntimeException si la reserva no existe
     */
    public void eliminar(Long id) {
        if (id == null || id <= 0) {
            log.warn("Intento de eliminar reserva con id inválido: {}", id);
            throw new IllegalArgumentException("El id de la reserva debe ser válido");
        }

        if (!reservaRepository.existsById(id)) {
            log.error("Intento de eliminar reserva no existente con id: {}", id);
            throw new RuntimeException("Reserva no encontrada");
        }

        log.info("Eliminando reserva con id: {}", id);
        reservaRepository.deleteById(id);
    }

    /**
     * Cancela una reserva por su identificador
     *
     * @param id el identificador de la reserva a cancelar
     * @return la reserva cancelada
     * @throws RuntimeException si la reserva no existe
     */
    public Reserva cancelar(Long id) {
        log.info("Cancelando reserva con id: {}", id);
        return cambiarEstado(id, "CANCELADA");
    }

    /**
     * Confirma una reserva por su identificador
     *
     * @param id el identificador de la reserva a confirmar
     * @return la reserva confirmada
     * @throws RuntimeException si la reserva no existe
     */
    public Reserva confirmar(Long id) {
        log.info("Confirmando reserva con id: {}", id);
        return cambiarEstado(id, "CONFIRMADA");
    }

    /**
     * Cuenta el número total de reservas
     *
     * @return cantidad de reservas
     */
    @Transactional(readOnly = true)
    public long contar() {
        log.info("Contando total de reservas");
        return reservaRepository.count();
    }

    /**
     * Cuenta el número de reservas en estado confirmado
     *
     * @return cantidad de reservas confirmadas
     */
    @Transactional(readOnly = true)
    public long contarConfirmadas() {
        log.info("Contando reservas confirmadas");
        return buscarPorEstado("CONFIRMADA").size();
    }

    /**
     * Cuenta el número de reservas en estado pendiente
     *
     * @return cantidad de reservas pendientes
     */
    @Transactional(readOnly = true)
    public long contarPendientes() {
        log.info("Contando reservas pendientes");
        return buscarPorEstado("PENDIENTE").size();
    }

}
