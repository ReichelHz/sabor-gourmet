package com.saborgourmet.reservas.service;

import com.saborgourmet.reservas.entity.Cliente;
import com.saborgourmet.reservas.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Servicio de negocio para la entidad Cliente
 * Gestiona la lógica de negocio relacionada con clientes
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ClienteService {

    /**
     * Inyección del repositorio de Cliente
     */
    private final ClienteRepository clienteRepository;

    /**
     * Obtiene la lista de todos los clientes
     *
     * @return lista de clientes
     */
    @Transactional(readOnly = true)
    public List<Cliente> listar() {
        log.info("Obteniendo lista de todos los clientes");
        return clienteRepository.findAll();
    }

    /**
     * Busca un cliente por su identificador
     *
     * @param id el identificador del cliente
     * @return Optional con el cliente si existe
     * @throws IllegalArgumentException si el id es nulo o menor que 1
     */
    @Transactional(readOnly = true)
    public Optional<Cliente> buscarPorId(Long id) {
        if (id == null || id <= 0) {
            log.warn("Intento de buscar cliente con id inválido: {}", id);
            throw new IllegalArgumentException("El id del cliente debe ser válido");
        }
        log.info("Buscando cliente con id: {}", id);
        return clienteRepository.findById(id);
    }

    /**
     * Busca un cliente por su email
     *
     * @param email el email del cliente
     * @return Optional con el cliente si existe
     * @throws IllegalArgumentException si el email es nulo o vacío
     */
    @Transactional(readOnly = true)
    public Optional<Cliente> buscarPorEmail(String email) {
        if (email == null || email.isBlank()) {
            log.warn("Intento de buscar cliente con email inválido");
            throw new IllegalArgumentException("El email no puede estar vacío");
        }
        log.info("Buscando cliente con email: {}", email);
        return clienteRepository.findByEmail(email);
    }

    /**
     * Busca clientes cuyo nombre contenga el texto especificado
     *
     * @param nombreCompleto el texto a buscar en el nombre
     * @return lista de clientes que coinciden
     * @throws IllegalArgumentException si el nombre es nulo o vacío
     */
    @Transactional(readOnly = true)
    public List<Cliente> buscarPorNombre(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            log.warn("Intento de buscar cliente con nombre inválido");
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        log.info("Buscando clientes por nombre: {}", nombreCompleto);
        return clienteRepository.buscarPorNombre(nombreCompleto);
    }

    /**
     * Guarda un nuevo cliente o actualiza uno existente
     *
     * @param cliente el cliente a guardar
     * @return el cliente guardado
     * @throws IllegalArgumentException si el cliente es nulo o contiene datos inválidos
     * @throws RuntimeException si el email ya existe y es un nuevo cliente
     */
    public Cliente guardar(Cliente cliente) {
        if (cliente == null) {
            log.error("Intento de guardar cliente nulo");
            throw new IllegalArgumentException("El cliente no puede ser nulo");
        }

        // Validar que el email no esté duplicado si es un nuevo cliente
        if (cliente.getId() == null && clienteRepository.existsByEmail(cliente.getEmail())) {
            log.warn("Intento de guardar cliente con email duplicado: {}", cliente.getEmail());
            throw new RuntimeException("El email ya está registrado");
        }

        log.info("Guardando cliente: {}", cliente.getNombreCompleto());
        return clienteRepository.save(cliente);
    }

    /**
     * Actualiza un cliente existente
     *
     * @param id el identificador del cliente a actualizar
     * @param clienteActualizado los datos actualizados del cliente
     * @return el cliente actualizado
     * @throws IllegalArgumentException si el id es inválido
     * @throws RuntimeException si el cliente no existe
     */
    public Cliente actualizar(Long id, Cliente clienteActualizado) {
        if (id == null || id <= 0) {
            log.warn("Intento de actualizar cliente con id inválido: {}", id);
            throw new IllegalArgumentException("El id del cliente debe ser válido");
        }

        Cliente clienteExistente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado con id: {}", id);
                    return new RuntimeException("Cliente no encontrado");
                });

        // Validar que el email no esté duplicado si ha cambiado
        if (!clienteExistente.getEmail().equals(clienteActualizado.getEmail()) &&
            clienteRepository.existsByEmail(clienteActualizado.getEmail())) {
            log.warn("Intento de actualizar cliente con email duplicado: {}", clienteActualizado.getEmail());
            throw new RuntimeException("El email ya está registrado");
        }

        clienteExistente.setNombreCompleto(clienteActualizado.getNombreCompleto());
        clienteExistente.setEmail(clienteActualizado.getEmail());
        clienteExistente.setTelefono(clienteActualizado.getTelefono());

        log.info("Actualizando cliente con id: {}", id);
        return clienteRepository.save(clienteExistente);
    }

    /**
     * Elimina un cliente por su identificador
     *
     * @param id el identificador del cliente a eliminar
     * @throws IllegalArgumentException si el id es inválido
     * @throws RuntimeException si el cliente no existe
     */
    public void eliminar(Long id) {
        if (id == null || id <= 0) {
            log.warn("Intento de eliminar cliente con id inválido: {}", id);
            throw new IllegalArgumentException("El id del cliente debe ser válido");
        }

        if (!clienteRepository.existsById(id)) {
            log.error("Intento de eliminar cliente no existente con id: {}", id);
            throw new RuntimeException("Cliente no encontrado");
        }

        log.info("Eliminando cliente con id: {}", id);
        clienteRepository.deleteById(id);
    }

    /**
     * Cuenta el número total de clientes registrados
     *
     * @return cantidad de clientes
     */
    @Transactional(readOnly = true)
    public long contar() {
        log.info("Contando total de clientes");
        return clienteRepository.count();
    }

}
