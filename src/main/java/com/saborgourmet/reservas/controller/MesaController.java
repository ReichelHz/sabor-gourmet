package com.saborgourmet.reservas.controller;

import com.saborgourmet.reservas.entity.Mesa;
import com.saborgourmet.reservas.service.MesaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;

import java.util.List;

/**
 * Controlador para gestionar operaciones CRUD de mesas
 * Proporciona vistas Thymeleaf para listar, crear, editar y eliminar mesas
 */
@Controller
@RequestMapping("/mesas")
@RequiredArgsConstructor
@Slf4j
public class MesaController {

    /**
     * Inyección del servicio de Mesa
     */
    private final MesaService mesaService;

    /**
     * Muestra la lista de todas las mesas
     *
     * @param model modelo para pasar atributos a la vista
     * @return nombre de la plantilla listar-mesas.html
     */
    @GetMapping
    public String listar(Model model) {
        log.info("Accediendo a la lista de mesas");
        try {
            List<Mesa> mesas = mesaService.listar();
            model.addAttribute("mesas", mesas);
            model.addAttribute("titulo", "Gestión de Mesas");
            model.addAttribute("totalMesas", mesas.size());
            model.addAttribute("mesasDisponibles", mesaService.contarDisponibles());
            model.addAttribute("mesasNoDisponibles", mesaService.contarNoDisponibles());
            return "mesas/listar-mesas";
        } catch (Exception e) {
            log.error("Error al listar mesas", e);
            model.addAttribute("error", "Error al cargar la lista de mesas");
            return "error";
        }
    }

    /**
     * Muestra el formulario para crear una nueva mesa
     *
     * @param model modelo para pasar atributos a la vista
     * @return nombre de la plantilla formulario-mesa.html
     */
    @GetMapping("/crear")
    public String mostrarFormularioCrear(Model model) {
        log.info("Mostrando formulario de creación de mesa");
        model.addAttribute("mesa", new Mesa());
        model.addAttribute("titulo", "Crear Nueva Mesa");
        model.addAttribute("accion", "crear");
        return "mesas/formulario-mesa";
    }

    /**
     * Guarda una nueva mesa
     *
     * @param mesa objeto mesa con datos del formulario
     * @param bindingResult resultado de la validación
     * @param redirectAttributes atributos para redirección
     * @return redirección a la lista de mesas o vuelta al formulario si hay errores
     */
    @PostMapping("/crear")
    public String crear(@Valid @ModelAttribute Mesa mesa, 
                       BindingResult bindingResult, 
                       RedirectAttributes redirectAttributes) {
        log.info("Intentando crear mesa número: {}", mesa.getNumeroMesa());
        
        if (bindingResult.hasErrors()) {
            log.warn("Errores de validación en el formulario de mesa");
            return "mesas/formulario-mesa";
        }

        try {
            mesaService.guardar(mesa);
            redirectAttributes.addFlashAttribute("exito", 
                "Mesa creada exitosamente - Mesa #" + mesa.getNumeroMesa());
            log.info("Mesa creada exitosamente con id: {}", mesa.getId());
            return "redirect:/mesas";
        } catch (RuntimeException e) {
            log.error("Error al crear mesa: {}", e.getMessage());
            bindingResult.rejectValue("numeroMesa", "error.numeroMesa", e.getMessage());
            return "mesas/formulario-mesa";
        }
    }

    /**
     * Muestra los detalles de una mesa específica
     *
     * @param id identificador de la mesa
     * @param model modelo para pasar atributos a la vista
     * @return nombre de la plantilla detalle-mesa.html
     */
    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        log.info("Accediendo a los detalles de la mesa con id: {}", id);
        try {
            Mesa mesa = mesaService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Mesa no encontrada"));
            model.addAttribute("mesa", mesa);
            model.addAttribute("titulo", "Detalles de la Mesa");
            model.addAttribute("estadoDisponibilidad", mesa.getDisponible() ? "Disponible" : "No Disponible");
            return "mesas/detalle-mesa";
        } catch (Exception e) {
            log.error("Error al obtener mesa: {}", e.getMessage());
            model.addAttribute("error", "Mesa no encontrada");
            return "error";
        }
    }

    /**
     * Muestra el formulario para editar una mesa existente
     *
     * @param id identificador de la mesa
     * @param model modelo para pasar atributos a la vista
     * @return nombre de la plantilla formulario-mesa.html
     */
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        log.info("Mostrando formulario de edición para mesa con id: {}", id);
        try {
            Mesa mesa = mesaService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Mesa no encontrada"));
            model.addAttribute("mesa", mesa);
            model.addAttribute("titulo", "Editar Mesa");
            model.addAttribute("accion", "editar");
            return "mesas/formulario-mesa";
        } catch (Exception e) {
            log.error("Error al obtener mesa para editar: {}", e.getMessage());
            model.addAttribute("error", "Mesa no encontrada");
            return "error";
        }
    }

    /**
     * Actualiza una mesa existente
     *
     * @param id identificador de la mesa
     * @param mesa objeto mesa con datos actualizados
     * @param bindingResult resultado de la validación
     * @param redirectAttributes atributos para redirección
     * @return redirección a la lista de mesas o vuelta al formulario si hay errores
     */
    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Long id, 
                        @Valid @ModelAttribute Mesa mesa, 
                        BindingResult bindingResult, 
                        RedirectAttributes redirectAttributes) {
        log.info("Intentando actualizar mesa con id: {}", id);
        
        if (bindingResult.hasErrors()) {
            log.warn("Errores de validación en el formulario de actualización");
            mesa.setId(id);
            return "mesas/formulario-mesa";
        }

        try {
            mesa.setId(id);
            mesaService.actualizar(id, mesa);
            redirectAttributes.addFlashAttribute("exito", 
                "Mesa actualizada exitosamente");
            log.info("Mesa actualizada exitosamente con id: {}", id);
            return "redirect:/mesas";
        } catch (RuntimeException e) {
            log.error("Error al actualizar mesa: {}", e.getMessage());
            bindingResult.rejectValue("numeroMesa", "error.numeroMesa", e.getMessage());
            return "mesas/formulario-mesa";
        }
    }

    /**
     * Cambia el estado de disponibilidad de una mesa
     *
     * @param id identificador de la mesa
     * @param disponible nuevo estado de disponibilidad
     * @param redirectAttributes atributos para redirección
     * @return redirección a la lista de mesas
     */
    @PostMapping("/{id}/disponibilidad")
    public String cambiarDisponibilidad(@PathVariable Long id, 
                                       @RequestParam Boolean disponible,
                                       RedirectAttributes redirectAttributes) {
        log.info("Cambiando disponibilidad de mesa con id: {} a {}", id, disponible);
        try {
            mesaService.cambiarDisponibilidad(id, disponible);
            String estado = disponible ? "Disponible" : "No Disponible";
            redirectAttributes.addFlashAttribute("exito", 
                "Estado de disponibilidad actualizado a: " + estado);
            log.info("Disponibilidad de mesa actualizada exitosamente");
            return "redirect:/mesas";
        } catch (Exception e) {
            log.error("Error al cambiar disponibilidad: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", 
                "Error al cambiar el estado de disponibilidad");
            return "redirect:/mesas";
        }
    }

    /**
     * Elimina una mesa
     *
     * @param id identificador de la mesa
     * @param redirectAttributes atributos para redirección
     * @return redirección a la lista de mesas
     */
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        log.info("Intentando eliminar mesa con id: {}", id);
        try {
            mesaService.eliminar(id);
            redirectAttributes.addFlashAttribute("exito", 
                "Mesa eliminada exitosamente");
            log.info("Mesa eliminada exitosamente con id: {}", id);
            return "redirect:/mesas";
        } catch (Exception e) {
            log.error("Error al eliminar mesa: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", 
                "Error al eliminar la mesa");
            return "redirect:/mesas";
        }
    }

    /**
     * Busca mesas por capacidad
     *
     * @param capacidad capacidad mínima requerida
     * @param model modelo para pasar atributos a la vista
     * @return nombre de la plantilla listar-mesas.html
     */
    @GetMapping("/buscar-por-capacidad")
    public String buscarPorCapacidad(@RequestParam(required = false) Integer capacidad, Model model) {
        log.info("Buscando mesas con capacidad mínima: {}", capacidad);
        try {
            List<Mesa> mesas;
            if (capacidad != null && capacidad > 0) {
                mesas = mesaService.listarMesasDisponiblesPorCapacidad(capacidad);
                model.addAttribute("criteroBusqueda", "Capacidad mínima: " + capacidad);
            } else {
                mesas = mesaService.listar();
            }
            model.addAttribute("mesas", mesas);
            model.addAttribute("titulo", "Gestión de Mesas");
            model.addAttribute("totalMesas", mesas.size());
            model.addAttribute("mesasDisponibles", mesas.stream().filter(Mesa::getDisponible).count());
            return "mesas/listar-mesas";
        } catch (Exception e) {
            log.error("Error al buscar mesas: {}", e.getMessage());
            model.addAttribute("error", "Error en la búsqueda");
            return "error";
        }
    }

    /**
     * Filtra mesas por disponibilidad
     *
     * @param disponible estado de disponibilidad a filtrar
     * @param model modelo para pasar atributos a la vista
     * @return nombre de la plantilla listar-mesas.html
     */
    @GetMapping("/filtrar")
    public String filtrar(@RequestParam(required = false) Boolean disponible, Model model) {
        log.info("Filtrando mesas por disponibilidad: {}", disponible);
        try {
            List<Mesa> mesas;
            String filtroNombre;
            if (disponible != null) {
                mesas = disponible ? mesaService.listarMesasDisponibles() : mesaService.listarMesasNoDisponibles();
                filtroNombre = disponible ? "Disponibles" : "No Disponibles";
            } else {
                mesas = mesaService.listar();
                filtroNombre = "Todas";
            }
            model.addAttribute("mesas", mesas);
            model.addAttribute("titulo", "Gestión de Mesas");
            model.addAttribute("totalMesas", mesas.size());
            model.addAttribute("criteroBusqueda", filtroNombre);
            model.addAttribute("mesasDisponibles", mesaService.contarDisponibles());
            return "mesas/listar-mesas";
        } catch (Exception e) {
            log.error("Error al filtrar mesas: {}", e.getMessage());
            model.addAttribute("error", "Error en el filtrado");
            return "error";
        }
    }

}
