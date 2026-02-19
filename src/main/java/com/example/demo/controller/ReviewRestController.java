package com.example.demo.controller;

import com.example.demo.entity.Review;
import com.example.demo.service.ClienteService;
import com.example.demo.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gestionar reviews via API JSON.
 * Convive con el ReviewController (Thymeleaf) sin conflictos
 * gracias al prefijo /api/.
 * Incluye validacion de negocio: un cliente solo puede tener una review.
 */
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewRestController {

    private final ReviewService reviewService;
    private final ClienteService clienteService;

    /**
     * GET /api/reviews - Obtener todas las reviews en formato JSON.
     * @return lista de reviews con HTTP 200
     */
    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews() {
        return ResponseEntity.ok(reviewService.findAll());
    }

    /**
     * GET /api/reviews/{id} - Obtener una review por su ID.
     * @param id identificador de la review
     * @return review encontrada (HTTP 200) o HTTP 404 si no existe
     */
    @GetMapping("/{id}")
    public ResponseEntity<Review> getReviewById(@PathVariable Long id) {
        return reviewService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/reviews/cliente/{clienteId} - Obtener la review asociada a un cliente.
     * @param clienteId identificador del cliente
     * @return review del cliente (HTTP 200) o HTTP 404 si no tiene
     */
    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<Review> getReviewByClienteId(@PathVariable Long clienteId) {
        return reviewService.findByClienteId(clienteId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/reviews - Crear una nueva review.
     * Validaciones de negocio:
     * - El cliente debe existir
     * - El cliente no puede tener ya una review (relacion 1:1)
     * @param review datos de la review con cliente asociado
     * @return review creada (HTTP 201) o HTTP 400 si falla la validacion
     */
    @PostMapping
    public ResponseEntity<?> createReview(@Valid @RequestBody Review review) {
        // Validar que se ha enviado un cliente
        if (review.getCliente() == null || review.getCliente().getId() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Se requiere el ID del cliente"));
        }

        Long clienteId = review.getCliente().getId();

        // Validar que el cliente existe en la BD
        if (clienteService.findById(clienteId).isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Cliente no encontrado con ID: " + clienteId));
        }

        // Validar regla de negocio: un cliente solo puede tener una review
        if (reviewService.existsByClienteId(clienteId)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Este cliente ya tiene una review"));
        }

        // Asociar el cliente completo y guardar
        clienteService.findById(clienteId).ifPresent(review::setCliente);
        review.setId(null);
        Review saved = reviewService.save(review);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * PUT /api/reviews/{id} - Actualizar una review existente.
     * Preserva la relacion con el cliente original.
     * @param id identificador de la review a actualizar
     * @param review datos nuevos de la review
     * @return review actualizada (HTTP 200) o HTTP 404 si no existe
     */
    @PutMapping("/{id}")
    public ResponseEntity<Review> updateReview(@PathVariable Long id,
                                                @Valid @RequestBody Review review) {
        return reviewService.findById(id)
                .map(existing -> {
                    review.setId(id);
                    review.setCliente(existing.getCliente());
                    Review updated = reviewService.save(review);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * DELETE /api/reviews/{id} - Eliminar una review por su ID.
     * @param id identificador de la review a eliminar
     * @return HTTP 204 (No Content) si se elimino, HTTP 404 si no existe
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        if (reviewService.findById(id).isPresent()) {
            reviewService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET /api/reviews/estadisticas - Obtener estadisticas de las reviews.
     * Devuelve: total de reviews, promedio de valoracion y distribucion por estrellas.
     * @return mapa con estadisticas en formato JSON
     */
    @GetMapping("/estadisticas")
    public ResponseEntity<Map<String, Object>> getEstadisticas() {
        return ResponseEntity.ok(Map.of(
                "total", reviewService.count(),
                "promedio", reviewService.getPromedioValoracion() != null
                        ? reviewService.getPromedioValoracion() : 0.0,
                "porValoracion", reviewService.countByValoracion()
        ));
    }
}
