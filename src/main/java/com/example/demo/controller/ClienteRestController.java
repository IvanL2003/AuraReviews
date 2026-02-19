package com.example.demo.controller;

import com.example.demo.entity.Cliente;
import com.example.demo.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestionar clientes via API JSON.
 * Convive con el ClienteController (Thymeleaf) sin conflictos
 * gracias al prefijo /api/.
 * Reutiliza la capa de servicio existente (ClienteService).
 */
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteRestController {

    private final ClienteService clienteService;

    /**
     * GET /api/clientes - Obtener todos los clientes en formato JSON.
     * @return lista de clientes con HTTP 200
     */
    @GetMapping
    public ResponseEntity<List<Cliente>> getAllClientes() {
        return ResponseEntity.ok(clienteService.findAll());
    }

    /**
     * GET /api/clientes/{id} - Obtener un cliente por su ID.
     * @param id identificador del cliente
     * @return cliente encontrado (HTTP 200) o HTTP 404 si no existe
     */
    @GetMapping("/{id}")
    public ResponseEntity<Cliente> getClienteById(@PathVariable Long id) {
        return clienteService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/clientes - Crear un nuevo cliente.
     * Se fuerza id=null para garantizar que sea una insercion nueva.
     * @param cliente datos del cliente validados con @Valid
     * @return cliente creado con HTTP 201 (Created)
     */
    @PostMapping
    public ResponseEntity<Cliente> createCliente(@Valid @RequestBody Cliente cliente) {
        cliente.setId(null);
        Cliente saved = clienteService.save(cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * PUT /api/clientes/{id} - Actualizar un cliente existente.
     * Preserva la relacion con Review si existe.
     * @param id identificador del cliente a actualizar
     * @param cliente datos nuevos del cliente
     * @return cliente actualizado (HTTP 200) o HTTP 404 si no existe
     */
    @PutMapping("/{id}")
    public ResponseEntity<Cliente> updateCliente(@PathVariable Long id,
                                                  @Valid @RequestBody Cliente cliente) {
        return clienteService.findById(id)
                .map(existing -> {
                    cliente.setId(id);
                    cliente.setReview(existing.getReview());
                    Cliente updated = clienteService.save(cliente);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * DELETE /api/clientes/{id} - Eliminar un cliente por su ID.
     * @param id identificador del cliente a eliminar
     * @return HTTP 204 (No Content) si se elimino, HTTP 404 si no existe
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCliente(@PathVariable Long id) {
        if (clienteService.findById(id).isPresent()) {
            clienteService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET /api/clientes/sin-review - Obtener clientes que aun no tienen review.
     * @return lista de clientes sin review asignada con HTTP 200
     */
    @GetMapping("/sin-review")
    public ResponseEntity<List<Cliente>> getClientesSinReview() {
        return ResponseEntity.ok(clienteService.findClientesSinReview());
    }
}
