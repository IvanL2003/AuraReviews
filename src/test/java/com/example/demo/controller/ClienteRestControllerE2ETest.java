package com.example.demo.controller;

import com.example.demo.entity.Cliente;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.ReviewRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * TEST E2E (End-to-End) - ClienteRestController
 *
 * Tipo: Test E2E con @SpringBootTest + MockMvc (contexto Spring completo).
 * Objetivo: Verificar el flujo completo de las peticiones HTTP REST sobre
 *           /api/clientes, desde la peticion HTTP hasta la respuesta JSON,
 *           pasando por controller -> service -> repository -> BD H2.
 * Anotaciones clave:
 *   - @SpringBootTest: levanta toda la aplicacion Spring Boot.
 *   - @AutoConfigureMockMvc: configura MockMvc para simular peticiones HTTP.
 *   - @ActiveProfiles("test"): usa BD H2 en memoria en vez de MySQL.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClienteRestControllerE2ETest {

    @Autowired
    private MockMvc mockMvc; // Simula peticiones HTTP sin servidor real

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ObjectMapper objectMapper; // Serializa objetos Java a JSON

    /**
     * Limpia la BD antes de cada test para garantizar aislamiento.
     * Se eliminan primero las reviews (FK) y luego los clientes.
     */
    @BeforeEach
    void setUp() {
        reviewRepository.deleteAll();
        clienteRepository.deleteAll();
    }

    /**
     * Test Case: GET /api/clientes devuelve la lista de clientes como JSON.
     * Inserta 2 clientes en la BD y verifica que la respuesta HTTP
     * es 200 OK con un array JSON de tamanio 2.
     */
    @Test
    void testGetAllClientes_ShouldReturnListAsJson() throws Exception {
        // Arrange: insertar clientes en la BD real (H2)
        Cliente c1 = new Cliente();
        c1.setNombre("Juan Perez");
        c1.setEdad(30);
        c1.setGenero("Masculino");
        c1.setIntolerancia(false);
        clienteRepository.save(c1);

        Cliente c2 = new Cliente();
        c2.setNombre("Maria Lopez");
        c2.setEdad(25);
        c2.setGenero("Femenino");
        c2.setIntolerancia(true);
        c2.setDetalleIntolerancia("Lactosa");
        clienteRepository.save(c2);

        // Act & Assert: hacer GET y verificar respuesta HTTP + JSON
        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nombre", notNullValue()))
                .andExpect(jsonPath("$[1].nombre", notNullValue()));
    }

    /**
     * Test Case: POST /api/clientes crea un cliente y devuelve HTTP 201.
     * Envia un JSON con los datos del cliente y verifica que la respuesta
     * incluye el ID generado y los datos correctos.
     */
    @Test
    void testCreateCliente_ShouldReturn201WithCreatedCliente() throws Exception {
        // Arrange: crear objeto cliente para enviar como JSON
        Cliente newCliente = new Cliente();
        newCliente.setNombre("Pedro Gomez");
        newCliente.setEdad(45);
        newCliente.setGenero("Masculino");
        newCliente.setIntolerancia(false);

        // Act & Assert: hacer POST con JSON y verificar HTTP 201 + datos
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newCliente)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.nombre", is("Pedro Gomez")))
                .andExpect(jsonPath("$.edad", is(45)))
                .andExpect(jsonPath("$.genero", is("Masculino")));
    }
}
