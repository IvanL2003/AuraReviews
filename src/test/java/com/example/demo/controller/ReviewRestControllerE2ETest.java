package com.example.demo.controller;

import com.example.demo.entity.Cliente;
import com.example.demo.entity.Review;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * TEST E2E (End-to-End) - ReviewRestController
 *
 * Tipo: Test E2E con @SpringBootTest + MockMvc (contexto Spring completo).
 * Objetivo: Verificar el flujo completo de las peticiones HTTP REST sobre
 *           /api/reviews, desde la peticion HTTP hasta la respuesta JSON,
 *           pasando por controller -> service -> repository -> BD H2.
 * Se testean: obtencion de review por ID y respuesta 404 al eliminar
 * una review que no existe.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReviewRestControllerE2ETest {

    @Autowired
    private MockMvc mockMvc; // Simula peticiones HTTP sin servidor real

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    private Cliente testCliente;
    private Review testReview;

    /**
     * Configuracion previa: limpia la BD e inserta un cliente con su review.
     * Esto garantiza datos conocidos para cada test.
     */
    @BeforeEach
    void setUp() {
        reviewRepository.deleteAll();
        clienteRepository.deleteAll();

        // Crear cliente de prueba
        testCliente = new Cliente();
        testCliente.setNombre("Juan Perez");
        testCliente.setEdad(30);
        testCliente.setGenero("Masculino");
        testCliente.setIntolerancia(false);
        testCliente = clienteRepository.save(testCliente);

        // Crear review asociada al cliente
        testReview = new Review();
        testReview.setDescripcion("Excelente servicio");
        testReview.setValoracion(5);
        testReview.setCliente(testCliente);
        testReview = reviewRepository.save(testReview);
    }

    /**
     * Test Case: GET /api/reviews/{id} devuelve la review correcta en JSON.
     * Hace una peticion GET con el ID de la review creada en setUp
     * y verifica HTTP 200 con los datos esperados (descripcion, valoracion).
     */
    @Test
    void testGetReviewById_ShouldReturnReviewAsJson() throws Exception {
        // Act & Assert: hacer GET y verificar respuesta HTTP + JSON
        mockMvc.perform(get("/api/reviews/{id}", testReview.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(testReview.getId().intValue())))
                .andExpect(jsonPath("$.descripcion", is("Excelente servicio")))
                .andExpect(jsonPath("$.valoracion", is(5)));
    }

    /**
     * Test Case: DELETE /api/reviews/{id} devuelve HTTP 404 para ID inexistente.
     * Verifica que el endpoint responde correctamente cuando se intenta
     * eliminar una review que no existe en la base de datos.
     */
    @Test
    void testDeleteReview_WhenNotExists_ShouldReturn404() throws Exception {
        // Act & Assert: intentar eliminar review con ID que no existe
        mockMvc.perform(delete("/api/reviews/{id}", 99999L))
                .andExpect(status().isNotFound());
    }
}
