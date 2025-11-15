package com.saborgourmet.reservas.service;

import com.saborgourmet.reservas.entity.Mesa;
import com.saborgourmet.reservas.repository.MesaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Servicio de negocio para la entidad Mesa
 * Gestiona la lógica de negocio relacionada con mesas del restaurante
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class MesaService {

    /**
     * Inyección del repositorio de Mesa
     */
    private final MesaRepository mesaRepository;

    /**
     * Obtiene la lista de todas las mesas
     *
     * @return lista de mesas
     */
    @Transactional(readOnly = true)
    public List<Mesa> listar() {
        log.info("Obteniendo lista de todas las mesas");
        return mesaRepository.findAll();
    }

    /**
     * Busca una mesa por su identificador
     *
     * @param id el identificador de la mesa
     * @return Optional con la mesa si existe
     * @throws IllegalArgumentException si el id es nulo o menor que 1
     */
    @Transactional(readOnly = true)
    public Optional<Mesa> buscarPorId(Long id) {
        if (id == null || id <= 0) {
            log.warn("Intento de buscar mesa con id inválido: {}", id);
            throw new IllegalArgumentException("El id de la mesa debe ser válido");
        }
        log.info("Buscando mesa con id: {}", id);
        return mesaRepository.findById(id);
    }

    /**
     * Busca una mesa por su número
     *
     * @param numeroMesa el número de la mesa
     * @return Optional con la mesa si existe
     * @throws IllegalArgumentException si el número es nulo o menor que 1
     */
    @Transactional(readOnly = true)
    public Optional<Mesa> buscarPorNumeroMesa(Integer numeroMesa) {
        if (numeroMesa == null || numeroMesa <= 0) {
            log.warn("Intento de buscar mesa con número inválido: {}", numeroMesa);
            throw new IllegalArgumentException("El número de mesa debe ser válido");
        }
        log.info("Buscando mesa con número: {}", numeroMesa);
        return mesaRepository.findByNumeroMesa(numeroMesa);
    }

    /**
     * Obtiene todas las mesas disponibles
     *
     * @return lista de mesas disponibles
     */
    @Transactional(readOnly = true)
    public List<Mesa> listarMesasDisponibles() {
        log.info("Obteniendo lista de mesas disponibles");
        return mesaRepository.findByDisponibleTrue();
    }

    /**
     * Obtiene todas las mesas no disponibles
     *
     * @return lista de mesas no disponibles
     */
    @Transactional(readOnly = true)
    public List<Mesa> listarMesasNoDisponibles() {
        log.info("Obteniendo lista de mesas no disponibles");
        return mesaRepository.findByDisponibleFalse();
    }

    /**
     * Obtiene mesas disponibles con capacidad mínima especificada
     *
     * @param capacidad la capacidad mínima requerida
     * @return lista de mesas disponibles que cumplen con la capacidad
     * @throws IllegalArgumentException si la capacidad es nula o menor que 1
     */
    @Transactional(readOnly = true)
    public List<Mesa> listarMesasDisponiblesPorCapacidad(Integer capacidad) {
        if (capacidad == null || capacidad <= 0) {
            log.warn("Intento de buscar mesas con capacidad inválida: {}", capacidad);
            throw new IllegalArgumentException("La capacidad debe ser mayor a 0");
        }
        log.info("Obteniendo mesas disponibles con capacidad mínima: {}", capacidad);
        return mesaRepository.buscarMesasDisponiblesPorCapacidad(capacidad);
    }

    /**
     * Obtiene mesas por capacidad exacta
     *
     * @param capacidad la capacidad exacta
     * @return lista de mesas con esa capacidad
     * @throws IllegalArgumentException si la capacidad es nula o menor que 1
     */
    @Transactional(readOnly = true)
    public List<Mesa> buscarPorCapacidad(Integer capacidad) {
        if (capacidad == null || capacidad <= 0) {
            log.warn("Intento de buscar mesas con capacidad inválida: {}", capacidad);
            throw new IllegalArgumentException("La capacidad debe ser mayor a 0");
        }
        log.info("Buscando mesas con capacidad: {}", capacidad);
        return mesaRepository.findByCapacidad(capacidad);
    }

    /**
     * Guarda una nueva mesa o actualiza una existente
     *
     * @param mesa la mesa a guardar
     * @return la mesa guardada
     * @throws IllegalArgumentException si la mesa es nula o contiene datos inválidos
     * @throws RuntimeException si el número de mesa ya existe en una nueva mesa
     */
    public Mesa guardar(Mesa mesa) {
        if (mesa == null) {
            log.error("Intento de guardar mesa nula");
            throw new IllegalArgumentException("La mesa no puede ser nula");
        }

        if (mesa.getNumeroMesa() == null || mesa.getNumeroMesa() <= 0) {
            log.error("Intento de guardar mesa con número inválido");
            throw new IllegalArgumentException("El número de mesa debe ser válido");
        }

        if (mesa.getCapacidad() == null || mesa.getCapacidad() <= 0) {
            log.error("Intento de guardar mesa con capacidad inválida");
            throw new IllegalArgumentException("La capacidad debe ser mayor a 0");
        }

        // Validar que el número de mesa no esté duplicado si es una nueva mesa
        if (mesa.getId() == null && mesaRepository.existsByNumeroMesa(mesa.getNumeroMesa())) {
            log.warn("Intento de guardar mesa con número duplicado: {}", mesa.getNumeroMesa());
            throw new RuntimeException("Ya existe una mesa con este número");
        }

        log.info("Guardando mesa número: {}", mesa.getNumeroMesa());
        return mesaRepository.save(mesa);
    }

    /**
     * Actualiza una mesa existente
     *
     * @param id el identificador de la mesa a actualizar
     * @param mesaActualizada los datos actualizados de la mesa
     * @return la mesa actualizada
     * @throws IllegalArgumentException si el id es inválido
     * @throws RuntimeException si la mesa no existe
     */
    public Mesa actualizar(Long id, Mesa mesaActualizada) {
        if (id == null || id <= 0) {
            log.warn("Intento de actualizar mesa con id inválido: {}", id);
            throw new IllegalArgumentException("El id de la mesa debe ser válido");
        }

        Mesa mesaExistente = mesaRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Mesa no encontrada con id: {}", id);
                    return new RuntimeException("Mesa no encontrada");
                });

        // Validar que el número de mesa no esté duplicado si ha cambiado
        if (!mesaExistente.getNumeroMesa().equals(mesaActualizada.getNumeroMesa()) &&
            mesaRepository.existsByNumeroMesa(mesaActualizada.getNumeroMesa())) {
            log.warn("Intento de actualizar mesa con número duplicado: {}", mesaActualizada.getNumeroMesa());
            throw new RuntimeException("Ya existe una mesa con este número");
        }

        mesaExistente.setNumeroMesa(mesaActualizada.getNumeroMesa());
        mesaExistente.setCapacidad(mesaActualizada.getCapacidad());
        mesaExistente.setDisponible(mesaActualizada.getDisponible());

        log.info("Actualizando mesa con id: {}", id);
        return mesaRepository.save(mesaExistente);
    }

    /**
     * Cambia el estado de disponibilidad de una mesa
     *
     * @param id el identificador de la mesa
     * @param disponible true si la mesa estará disponible, false en caso contrario
     * @return la mesa con el estado actualizado
     * @throws RuntimeException si la mesa no existe
     */
    public Mesa cambiarDisponibilidad(Long id, Boolean disponible) {
        if (id == null || id <= 0) {
            log.warn("Intento de cambiar disponibilidad con id inválido: {}", id);
            throw new IllegalArgumentException("El id de la mesa debe ser válido");
        }

        Mesa mesa = mesaRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Mesa no encontrada con id: {}", id);
                    return new RuntimeException("Mesa no encontrada");
                });

        mesa.setDisponible(disponible);
        log.info("Cambiando disponibilidad de mesa {} a: {}", id, disponible);
        return mesaRepository.save(mesa);
    }

    /**
     * Elimina una mesa por su identificador
     *
     * @param id el identificador de la mesa a eliminar
     * @throws IllegalArgumentException si el id es inválido
     * @throws RuntimeException si la mesa no existe
     */
    public void eliminar(Long id) {
        if (id == null || id <= 0) {
            log.warn("Intento de eliminar mesa con id inválido: {}", id);
            throw new IllegalArgumentException("El id de la mesa debe ser válido");
        }

        if (!mesaRepository.existsById(id)) {
            log.error("Intento de eliminar mesa no existente con id: {}", id);
            throw new RuntimeException("Mesa no encontrada");
        }

        log.info("Eliminando mesa con id: {}", id);
        mesaRepository.deleteById(id);
    }

    /**
     * Cuenta el número total de mesas registradas
     *
     * @return cantidad de mesas
     */
    @Transactional(readOnly = true)
    public long contar() {
        log.info("Contando total de mesas");
        return mesaRepository.count();
    }

    /**
     * Cuenta el número de mesas disponibles
     *
     * @return cantidad de mesas disponibles
     */
    @Transactional(readOnly = true)
    public long contarDisponibles() {
        log.info("Contando mesas disponibles");
        return mesaRepository.countByDisponibleTrue();
    }

    /**
     * Cuenta el número de mesas no disponibles
     *
     * @return cantidad de mesas no disponibles
     */
    @Transactional(readOnly = true)
    public long contarNoDisponibles() {
        long total = contar();
        long disponibles = contarDisponibles();
        return total - disponibles;
    }

}
