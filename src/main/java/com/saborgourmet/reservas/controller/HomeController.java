package com.saborgourmet.reservas.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controlador principal de la aplicación
 * Gestiona las rutas relacionadas con la página de inicio
 */
@Controller
@RequestMapping("/")
@Slf4j
public class HomeController {

    /**
     * Ruta raíz que muestra la página de inicio
     *
     * @param model modelo para pasar atributos a la vista Thymeleaf
     * @return nombre de la plantilla a renderizar (index.html)
     */
    @GetMapping
    public String inicio(Model model) {
        log.info("Accediendo a la página de inicio");
        
        // Agregar atributos al modelo para la vista
        model.addAttribute("titulo", "Sabor Gourmet - Sistema de Reservas");
        model.addAttribute("bienvenida", "Bienvenido a Sabor Gourmet");
        model.addAttribute("descripcion", "Sistema profesional de reservas de mesas para restaurantes");
        
        return "index";
    }

    /**
     * Ruta alternativa para acceder a la página de inicio
     *
     * @param model modelo para pasar atributos a la vista Thymeleaf
     * @return nombre de la plantilla a renderizar (index.html)
     */
    @GetMapping("/index")
    public String index(Model model) {
        log.info("Accediendo a /index");
        return inicio(model);
    }

}
