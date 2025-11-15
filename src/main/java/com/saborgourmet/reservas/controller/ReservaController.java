package com.saborgourmet.reservas.controller;

import com.saborgourmet.reservas.entity.Reserva;
import com.saborgourmet.reservas.entity.Cliente;
import com.saborgourmet.reservas.entity.Mesa;
import com.saborgourmet.reservas.service.ReservaService;
import com.saborgourmet.reservas.service.ClienteService;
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
 * Controlador para gestionar operaciones CRUD de reservas
 * Proporciona vistas Thymeleaf para listar, crear, editar, cancelar y eliminar reservas
 */
@Controller
@RequestMapping("/reservas")
@RequiredArgsConstructor
@Slf4j
public class ReservaController {

    // Inyección del servicio de Reserva
    private final ReservaService reservaService;

   /// Inyección del servicio de Cliente
    private final ClienteService clienteService;

    // Inyección del servicio de Mesa
    private final MesaService mesaService;

    // Lista todas las reservas
    @GetMapping
    public String listar(Model model) {
        log.info("Accediendo a la lista de reservas");
        try {
            List<Reserva> reservas = reservaService.listar();
            model.addAttribute("reservas", reservas);
            model.addAttribute("titulo", "Gestión de Reservas");
            model.addAttribute("totalReservas", reservas.size());
            model.addAttribute("reservasConfirmadas", reservaService.contarConfirmadas());
            model.addAttribute("reservasPendientes", reservaService.contarPendientes());
            return "reservas/listar-reservas";
        } catch (Exception e) {
            log.error("Error al listar reservas", e);
            model.addAttribute("error", "Error al cargar la lista de reservas");
            return "error";
        }
    }

    // Muestra el formulario para crear una nueva reserva GET
    @GetMapping("/crear")
    public String mostrarFormularioCrear(Model model) {
        log.info("Mostrando formulario de creación de reserva");
        try {
            Reserva reserva = new Reserva();
            List<Cliente> clientes = clienteService.listar();
            List<Mesa> mesas = mesaService.listarMesasDisponibles();

            model.addAttribute("reserva", reserva);
            model.addAttribute("clientes", clientes);
            model.addAttribute("mesas", mesas);
            model.addAttribute("titulo", "Crear Nueva Reserva");
            model.addAttribute("accion", "crear");
            return "reservas/formulario-reserva";
        } catch (Exception e) {
            log.error("Error al mostrar formulario de creación", e);
            model.addAttribute("error", "Error al cargar el formulario");
            return "error";
        }
    }
    // Guarda una nueva reserva POST
    @PostMapping("/crear")
    public String guardar(@Valid @ModelAttribute Reserva reserva, 
                         BindingResult bindingResult, 
                         RedirectAttributes redirectAttributes) {
        log.info("Intentando guardar nueva reserva para cliente: {}", 
                 reserva.getCliente() != null ? reserva.getCliente().getId() : "null");
        
        if (bindingResult.hasErrors()) {
            log.warn("Errores de validación en el formulario de reserva");
            return "redirect:/reservas/crear";
        }

        try {
            reservaService.guardar(reserva);
            redirectAttributes.addFlashAttribute("exito", 
                "Reserva creada exitosamente para el " + 
                reserva.getFechaReserva() + " a las " + reserva.getHoraReserva());
            log.info("Reserva creada exitosamente con id: {}", reserva.getId());
            return "redirect:/reservas";
        } catch (RuntimeException e) {
            log.error("Error al crear reserva: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/reservas/crear";
        }
    }

    // Muestra los detalles de una reserva
    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        log.info("Accediendo a los detalles de la reserva con id: {}", id);
        try {
            Reserva reserva = reservaService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
            model.addAttribute("reserva", reserva);
            model.addAttribute("titulo", "Detalles de la Reserva");
            return "reservas/detalle-reserva";
        } catch (Exception e) {
            log.error("Error al obtener reserva: {}", e.getMessage());
            model.addAttribute("error", "Reserva no encontrada");
            return "error";
        }
    }

   // Muestra el formulario para editar una reserva existente
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        log.info("Mostrando formulario de edición para reserva con id: {}", id);
        try {
            Reserva reserva = reservaService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
            List<Cliente> clientes = clienteService.listar();
            List<Mesa> mesas = mesaService.listar();

            model.addAttribute("reserva", reserva);
            model.addAttribute("clientes", clientes);
            model.addAttribute("mesas", mesas);
            model.addAttribute("titulo", "Editar Reserva");
            model.addAttribute("accion", "editar");
            return "reservas/formulario-reserva";
        } catch (Exception e) {
            log.error("Error al obtener reserva para editar: {}", e.getMessage());
            model.addAttribute("error", "Reserva no encontrada");
            return "error";
        }
    }

    // Actualiza una reserva existente
    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, 
                            @Valid @ModelAttribute Reserva reserva, 
                            BindingResult bindingResult, 
                            RedirectAttributes redirectAttributes) {
        log.info("Intentando actualizar reserva con id: {}", id);
        
        if (bindingResult.hasErrors()) {
            log.warn("Errores de validación en el formulario de actualización");
            return "redirect:/reservas/" + id + "/editar";
        }

        try {
            reserva.setId(id);
            reservaService.actualizar(id, reserva);
            redirectAttributes.addFlashAttribute("exito", 
                "Reserva actualizada exitosamente");
            log.info("Reserva actualizada exitosamente con id: {}", id);
            return "redirect:/reservas";
        } catch (RuntimeException e) {
            log.error("Error al actualizar reserva: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/reservas/" + id + "/editar";
        }
    }

    // Cancela una reserva (cambia estado a "CANCELADA")
    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        log.info("Intentando cancelar reserva con id: {}", id);
        try {
            reservaService.cancelar(id);
            redirectAttributes.addFlashAttribute("exito", 
                "Reserva cancelada exitosamente");
            log.info("Reserva cancelada exitosamente con id: {}", id);
            return "redirect:/reservas";
        } catch (Exception e) {
            log.error("Error al cancelar reserva: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", 
                "Error al cancelar la reserva: " + e.getMessage());
            return "redirect:/reservas";
        }
    }

    // Elimina una reserva
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        log.info("Intentando eliminar reserva con id: {}", id);
        try {
            reservaService.eliminar(id);
            redirectAttributes.addFlashAttribute("exito", 
                "Reserva eliminada exitosamente");
            log.info("Reserva eliminada exitosamente con id: {}", id);
            return "redirect:/reservas";
        } catch (Exception e) {
            log.error("Error al eliminar reserva: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", 
                "Error al eliminar la reserva");
            return "redirect:/reservas";
        }
    }

    // Filtra reservas por estado
    @GetMapping("/filtrar-por-estado")
    public String filtrarPorEstado(@RequestParam(required = false) String estado, Model model) {
        log.info("Filtrando reservas por estado: {}", estado);
        try {
            List<Reserva> reservas;
            if (estado != null && !estado.isBlank()) {
                reservas = reservaService.buscarPorEstado(estado);
                model.addAttribute("criteroBusqueda", "Estado: " + estado);
            } else {
                reservas = reservaService.listar();
            }
            model.addAttribute("reservas", reservas);
            model.addAttribute("titulo", "Gestión de Reservas");
            model.addAttribute("totalReservas", reservas.size());
            return "reservas/listar-reservas";
        } catch (Exception e) {
            log.error("Error al filtrar reservas: {}", e.getMessage());
            model.addAttribute("error", "Error en el filtrado");
            return "error";
        }
    }

   // Filtra reservas por cliente
    @GetMapping("/cliente/{clienteId}")
    public String buscarPorCliente(@PathVariable Long clienteId, Model model) {
        log.info("Buscando reservas para cliente con id: {}", clienteId);
        try {
            Cliente cliente = clienteService.buscarPorId(clienteId)
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
            List<Reserva> reservas = reservaService.buscarPorCliente(cliente);
            model.addAttribute("reservas", reservas);
            model.addAttribute("titulo", "Reservas de " + cliente.getNombreCompleto());
            model.addAttribute("totalReservas", reservas.size());
            model.addAttribute("criteroBusqueda", "Cliente: " + cliente.getNombreCompleto());
            return "reservas/listar-reservas";
        } catch (Exception e) {
            log.error("Error al buscar reservas del cliente: {}", e.getMessage());
            model.addAttribute("error", "Error en la búsqueda");
            return "error";
        }
    }

    // Confirma una reserva (cambia estado a "CONFIRMADA")
    @PostMapping("/{id}/confirmar")
    public String confirmar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        log.info("Intentando confirmar reserva con id: {}", id);
        try {
            reservaService.confirmar(id);
            redirectAttributes.addFlashAttribute("exito", 
                "Reserva confirmada exitosamente");
            log.info("Reserva confirmada exitosamente con id: {}", id);
            return "redirect:/reservas";
        } catch (Exception e) {
            log.error("Error al confirmar reserva: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", 
                "Error al confirmar la reserva");
            return "redirect:/reservas";
        }
    }

}
