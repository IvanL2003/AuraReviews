package com.example.demo.repository;

import com.example.demo.entity.Cliente;
import com.example.demo.entity.Review;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TEST DE INTEGRACION - ReviewRepository
 *
 * Tipo: Test de integracion con @DataJpaTest (contexto JPA real con BD H2).
 * Objetivo: Verificar que las queries personalizadas del ReviewRepository
 *           funcionan correctamente contra una base de datos real (H2 en memoria).
 * Se testean: busqueda de review por cliente y calculo del promedio de valoraciones.
 */
@DataJpaTest
@ActiveProfiles("test")
class ReviewRepositoryIntegrationTest {

    @Autowired
    private TestEntityManager entityManager; // Para insertar datos de prueba directamente

    @Autowired
    private ReviewRepository reviewRepository; // Repositorio real bajo test

    private Cliente cliente1;
    private Cliente cliente2;

    /**
     * Configuracion previa: inserta 2 clientes y 2 reviews en la BD H2.
     * Las reviews tienen valoraciones 5 y 3, con promedio esperado de 4.0.
     */
    @BeforeEach
    void setUp() {
        // Crear clientes
        cliente1 = new Cliente();
        cliente1.setNombre("Juan Perez");
        cliente1.setEdad(30);
        cliente1.setGenero("Masculino");
        cliente1.setIntolerancia(false);
        entityManager.persist(cliente1);

        cliente2 = new Cliente();
        cliente2.setNombre("Maria Lopez");
        cliente2.setEdad(25);
        cliente2.setGenero("Femenino");
        cliente2.setIntolerancia(false);
        entityManager.persist(cliente2);

        // Crear reviews asociadas a cada cliente
        Review review1 = new Review();
        review1.setDescripcion("Excelente servicio");
        review1.setValoracion(5);
        review1.setCliente(cliente1);
        entityManager.persist(review1);

        Review review2 = new Review();
        review2.setDescripcion("Buen servicio");
        review2.setValoracion(3);
        review2.setCliente(cliente2);
        entityManager.persist(review2);

        entityManager.flush();
    }

    /**
     * Test Case: findByClienteId devuelve la review correcta para un cliente existente.
     * Busca la review asociada al cliente1 y verifica que la descripcion
     * y la valoracion coinciden con los datos insertados.
     */
    @Test
    void testFindByClienteId_WhenExists_ShouldReturnReview() {
        // Act: buscar review del cliente1 por su ID real en la BD
        Optional<Review> result = reviewRepository.findByClienteId(cliente1.getId());

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getDescripcion()).isEqualTo("Excelente servicio");
        assertThat(result.get().getValoracion()).isEqualTo(5);
    }

    /**
     * Test Case: getPromedioValoracion calcula correctamente el promedio.
     * Con valoraciones de 5 y 3, el promedio esperado es 4.0.
     * Verifica la query JPQL: SELECT AVG(r.valoracion) FROM Review r.
     */
    @Test
    void testGetPromedioValoracion_ShouldReturnCorrectAverage() {
        // Act: calcular promedio de todas las valoraciones
        Double promedio = reviewRepository.getPromedioValoracion();

        // Assert: (5 + 3) / 2 = 4.0
        assertThat(promedio).isNotNull();
        assertThat(promedio).isEqualTo(4.0);
    }
}
