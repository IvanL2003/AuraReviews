package com.example.demo.controller;

import com.example.demo.entity.Review;
import com.example.demo.service.ClienteService;
import com.example.demo.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final ClienteService clienteService;

    // Listar todas las reviews
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("reviews", reviewService.findAll());
        model.addAttribute("activePage", "reviews");
        return "reviews/lista";
    }

    // Mostrar formulario para nueva review
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("review", new Review());
        model.addAttribute("clientesSinReview", clienteService.findClientesSinReview());
        model.addAttribute("activePage", "reviews");
        return "reviews/formulario";
    }

    // Guardar nueva review
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Review review,
                          BindingResult result,
                          @RequestParam("clienteId") Long clienteId,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (result.hasErrors()) {
            model.addAttribute("clientesSinReview", clienteService.findClientesSinReview());
            model.addAttribute("activePage", "reviews");
            return "reviews/formulario";
        }

        // Verificar si el cliente ya tiene review (solo para nuevas reviews)
        if (review.getId() == null && reviewService.existsByClienteId(clienteId)) {
            redirectAttributes.addFlashAttribute("mensaje", "Este cliente ya tiene una review");
            redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
            return "redirect:/reviews/nuevo";
        }

        clienteService.findById(clienteId).ifPresent(review::setCliente);
        reviewService.save(review);
        redirectAttributes.addFlashAttribute("mensaje", "Review guardada correctamente");
        redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        return "redirect:/reviews";
    }

    // Mostrar formulario para editar review
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return reviewService.findById(id)
                .map(review -> {
                    model.addAttribute("review", review);
                    model.addAttribute("clientesSinReview", clienteService.findClientesSinReview());
                    model.addAttribute("clienteActual", review.getCliente());
                    model.addAttribute("activePage", "reviews");
                    return "reviews/formulario";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("mensaje", "Review no encontrada");
                    redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
                    return "redirect:/reviews";
                });
    }

    // Eliminar review
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (reviewService.findById(id).isPresent()) {
            reviewService.deleteById(id);
            redirectAttributes.addFlashAttribute("mensaje", "Review eliminada correctamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } else {
            redirectAttributes.addFlashAttribute("mensaje", "Review no encontrada");
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
        }
        return "redirect:/reviews";
    }
}
