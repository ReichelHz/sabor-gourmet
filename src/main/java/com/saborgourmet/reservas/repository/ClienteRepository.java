package com.saborgourmet.reservas.repository;

import com.saborgourmet.reservas.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

/**
 * Repositorio JPA para la entidad Cliente
 * Proporciona operaciones CRUD y consultas personalizadas para clientes
 */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /**
     * Busca un cliente por su email
     *
     * @param email el email del cliente
     * @return Optional con el cliente si existe
     */
    Optional<Cliente> findByEmail(String email);

    /**
     * Busca clientes cuyo nombre contenga el texto especificado (sin considerar mayúsculas/minúsculas)
     *
     * @param nombreCompleto el texto a buscar en el nombre
     * @return lista de clientes que coinciden
     */
    List<Cliente> findByNombreCompletoIgnoreCaseContaining(String nombreCompleto);

    /**
     * Verifica si existe un cliente con el email especificado
     *
     * @param email el email a verificar
     * @return true si existe, false en caso contrario
     */
    boolean existsByEmail(String email);

    /**
     * Busca clientes por parte del teléfono
     *
     * @param telefono el teléfono o parte del teléfono
     * @return lista de clientes que coinciden
     */
    List<Cliente> findByTelefonoContaining(String telefono);

    /**
     * Consulta personalizada para buscar clientes por nombre usando JPQL
     *
     * @param nombreCompleto el nombre completo a buscar
     * @return lista de clientes que coinciden
     */
    @Query("SELECT c FROM Cliente c WHERE LOWER(c.nombreCompleto) LIKE LOWER(CONCAT('%', :nombreCompleto, '%'))")
    List<Cliente> buscarPorNombre(@Param("nombreCompleto") String nombreCompleto);

}
