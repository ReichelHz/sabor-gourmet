package com.saborgourmet.reservas.repository;

import com.saborgourmet.reservas.entity.Mesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

/**
 * Repositorio JPA para la entidad Mesa
 * Proporciona operaciones CRUD y consultas personalizadas para mesas
 */
@Repository
public interface MesaRepository extends JpaRepository<Mesa, Long> {

    /**
     * Busca una mesa por su número
     *
     * @param numeroMesa el número de la mesa
     * @return Optional con la mesa si existe
     */
    Optional<Mesa> findByNumeroMesa(Integer numeroMesa);

    /**
     * Busca todas las mesas disponibles
     *
     * @return lista de mesas disponibles
     */
    List<Mesa> findByDisponibleTrue();

    /**
     * Busca todas las mesas no disponibles
     *
     * @return lista de mesas no disponibles
     */
    List<Mesa> findByDisponibleFalse();

    /**
     * Busca mesas por capacidad exacta
     *
     * @param capacidad la capacidad requerida
     * @return lista de mesas con esa capacidad
     */
    List<Mesa> findByCapacidad(Integer capacidad);

    /**
     * Busca mesas disponibles con capacidad mayor o igual a la especificada
     *
     * @param capacidad la capacidad mínima requerida
     * @return lista de mesas disponibles con la capacidad especificada
     */
    List<Mesa> findByDisponibleTrueAndCapacidadGreaterThanEqual(Integer capacidad);

    /**
     * Consulta personalizada para buscar mesas disponibles con capacidad mínima
     *
     * @param capacidad la capacidad mínima requerida
     * @return lista de mesas que cumplen los criterios
     */
    @Query("SELECT m FROM Mesa m WHERE m.disponible = true AND m.capacidad >= :capacidad ORDER BY m.capacidad ASC")
    List<Mesa> buscarMesasDisponiblesPorCapacidad(@Param("capacidad") Integer capacidad);

    /**
     * Verifica si existe una mesa con el número especificado
     *
     * @param numeroMesa el número de la mesa
     * @return true si existe, false en caso contrario
     */
    boolean existsByNumeroMesa(Integer numeroMesa);

    /**
     * Cuenta el número de mesas disponibles
     *
     * @return cantidad de mesas disponibles
     */
    long countByDisponibleTrue();

}
