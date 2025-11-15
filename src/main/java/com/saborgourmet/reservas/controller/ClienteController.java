package com.saborgourmet.reservas.controller;

import com.saborgourmet.reservas.entity.Cliente;
import com.saborgourmet.reservas.service.ClienteService;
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
 * Controlador para gestionar operaciones CRUD de clientes
 * Proporciona vistas Thymeleaf para listar, crear, editar y eliminar clientes
 */
@Controller
@RequestMapping("/clientes")
@RequiredArgsConstructor
@Slf4j
public class ClienteController {

    /**
     * Inyección del servicio de Cliente
     */
    private final ClienteService clienteService;

    /**
     * Muestra la lista de todos los clientes
     *
     * @param model modelo para pasar atributos a la vista
     * @return nombre de la plantilla listar-clientes.html
     */
    @GetMapping
    public String listar(Model model) {
        log.info("Accediendo a la lista de clientes");
        try {
            List<Cliente> clientes = clienteService.listar();
            model.addAttribute("clientes", clientes);
            model.addAttribute("titulo", "Gestión de Clientes");
            model.addAttribute("totalClientes", clientes.size());
            return "clientes/listar-clientes";
        } catch (Exception e) {
            log.error("Error al listar clientes", e);
            model.addAttribute("error", "Error al cargar la lista de clientes");
            return "error";
        }
    }

    /**
     * Muestra el formulario para crear un nuevo cliente
     *
     * @param model modelo para pasar atributos a la vista
     * @return nombre de la plantilla formulario-cliente.html
     */
    @GetMapping("/crear")
    public String mostrarFormularioCrear(Model model) {
        log.info("Mostrando formulario de creación de cliente");
        model.addAttribute("cliente", new Cliente());
        model.addAttribute("titulo", "Crear Nuevo Cliente");
        model.addAttribute("accion", "crear");
        return "clientes/formulario-cliente";
    }

    /**
     * Guarda un nuevo cliente
     *
     * @param cliente objeto cliente con datos del formulario
     * @param bindingResult resultado de la validación
     * @param redirectAttributes atributos para redirección
     * @return redirección a la lista de clientes o vuelta al formulario si hay errores
     */
    @PostMapping("/crear")
    public String crear(@Valid @ModelAttribute Cliente cliente, 
                       BindingResult bindingResult, 
                       RedirectAttributes redirectAttributes) {
        log.info("Intentando crear cliente: {}", cliente.getNombreCompleto());
        
        if (bindingResult.hasErrors()) {
            log.warn("Errores de validación en el formulario de cliente");
            return "clientes/formulario-cliente";
        }

        try {
            clienteService.guardar(cliente);
            redirectAttributes.addFlashAttribute("exito", 
                "Cliente creado exitosamente: " + cliente.getNombreCompleto());
            log.info("Cliente creado exitosamente con id: {}", cliente.getId());
            return "redirect:/clientes";
        } catch (RuntimeException e) {
            log.error("Error al crear cliente: {}", e.getMessage());
            bindingResult.rejectValue("email", "error.email", e.getMessage());
            return "clientes/formulario-cliente";
        }
    }

    /**
     * Muestra los detalles de un cliente específico
     *
     * @param id identificador del cliente
     * @param model modelo para pasar atributos a la vista
     * @return nombre de la plantilla detalle-cliente.html
     */
    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        log.info("Accediendo a los detalles del cliente con id: {}", id);
        try {
            Cliente cliente = clienteService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
            model.addAttribute("cliente", cliente);
            model.addAttribute("titulo", "Detalles del Cliente");
            return "clientes/detalle-cliente";
        } catch (Exception e) {
            log.error("Error al obtener cliente: {}", e.getMessage());
            model.addAttribute("error", "Cliente no encontrado");
            return "error";
        }
    }

    /**
     * Muestra el formulario para editar un cliente existente
     *
     * @param id identificador del cliente
     * @param model modelo para pasar atributos a la vista
     * @return nombre de la plantilla formulario-cliente.html
     */
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        log.info("Mostrando formulario de edición para cliente con id: {}", id);
        try {
            Cliente cliente = clienteService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
            model.addAttribute("cliente", cliente);
            model.addAttribute("titulo", "Editar Cliente");
            model.addAttribute("accion", "editar");
            return "clientes/formulario-cliente";
        } catch (Exception e) {
            log.error("Error al obtener cliente para editar: {}", e.getMessage());
            model.addAttribute("error", "Cliente no encontrado");
            return "error";
        }
    }

    /**
     * Actualiza un cliente existente
     *
     * @param id identificador del cliente
     * @param cliente objeto cliente con datos actualizados
     * @param bindingResult resultado de la validación
     * @param redirectAttributes atributos para redirección
     * @return redirección a la lista de clientes o vuelta al formulario si hay errores
     */
    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Long id, 
                        @Valid @ModelAttribute Cliente cliente, 
                        BindingResult bindingResult, 
                        RedirectAttributes redirectAttributes) {
        log.info("Intentando actualizar cliente con id: {}", id);
        
        if (bindingResult.hasErrors()) {
            log.warn("Errores de validación en el formulario de actualización");
            cliente.setId(id);
            return "clientes/formulario-cliente";
        }

        try {
            cliente.setId(id);
            clienteService.actualizar(id, cliente);
            redirectAttributes.addFlashAttribute("exito", 
                "Cliente actualizado exitosamente");
            log.info("Cliente actualizado exitosamente con id: {}", id);
            return "redirect:/clientes";
        } catch (RuntimeException e) {
            log.error("Error al actualizar cliente: {}", e.getMessage());
            bindingResult.rejectValue("email", "error.email", e.getMessage());
            return "clientes/formulario-cliente";
        }
    }

    /**
     * Elimina un cliente
     *
     * @param id identificador del cliente
     * @param redirectAttributes atributos para redirección
     * @return redirección a la lista de clientes
     */
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        log.info("Intentando eliminar cliente con id: {}", id);
        try {
            clienteService.eliminar(id);
            redirectAttributes.addFlashAttribute("exito", 
                "Cliente eliminado exitosamente");
            log.info("Cliente eliminado exitosamente con id: {}", id);
            return "redirect:/clientes";
        } catch (Exception e) {
            log.error("Error al eliminar cliente: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", 
                "Error al eliminar el cliente");
            return "redirect:/clientes";
        }
    }

    /**
     * Busca clientes por nombre
     *
     * @param nombre nombre o parte del nombre a buscar
     * @param model modelo para pasar atributos a la vista
     * @return nombre de la plantilla listar-clientes.html
     */
    @GetMapping("/buscar")
    public String buscar(@RequestParam(required = false) String nombre, Model model) {
        log.info("Buscando clientes con nombre: {}", nombre);
        try {
            List<Cliente> clientes;
            if (nombre != null && !nombre.isBlank()) {
                clientes = clienteService.buscarPorNombre(nombre);
                model.addAttribute("criteroBusqueda", nombre);
            } else {
                clientes = clienteService.listar();
            }
            model.addAttribute("clientes", clientes);
            model.addAttribute("titulo", "Gestión de Clientes");
            model.addAttribute("totalClientes", clientes.size());
            return "clientes/listar-clientes";
        } catch (Exception e) {
            log.error("Error al buscar clientes: {}", e.getMessage());
            model.addAttribute("error", "Error en la búsqueda");
            return "error";
        }
    }

}
