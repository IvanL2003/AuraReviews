package com.example.demo.controller;

import com.example.demo.entity.Cliente;
import com.example.demo.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    // Listar todos los clientes
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clientes", clienteService.findAll());
        model.addAttribute("activePage", "clientes");
        return "clientes/lista";
    }

    // Mostrar formulario para nuevo cliente
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("cliente", new Cliente());
        model.addAttribute("activePage", "clientes");
        return "clientes/formulario";
    }

    // Guardar nuevo cliente
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Cliente cliente,
                          BindingResult result,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (result.hasErrors()) {
            model.addAttribute("activePage", "clientes");
            return "clientes/formulario";
        }

        clienteService.save(cliente);
        redirectAttributes.addFlashAttribute("mensaje", "Cliente guardado correctamente");
        redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        return "redirect:/clientes";
    }

    // Mostrar formulario para editar cliente
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return clienteService.findById(id)
                .map(cliente -> {
                    model.addAttribute("cliente", cliente);
                    model.addAttribute("activePage", "clientes");
                    return "clientes/formulario";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("mensaje", "Cliente no encontrado");
                    redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
                    return "redirect:/clientes";
                });
    }

    // Eliminar cliente
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (clienteService.findById(id).isPresent()) {
            clienteService.deleteById(id);
            redirectAttributes.addFlashAttribute("mensaje", "Cliente eliminado correctamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } else {
            redirectAttributes.addFlashAttribute("mensaje", "Cliente no encontrado");
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
        }
        return "redirect:/clientes";
    }
}
