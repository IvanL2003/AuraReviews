package com.example.demo.repository;

import com.example.demo.entity.Cliente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TEST DE INTEGRACION - ClienteRepository
 *
 * Tipo: Test de integracion con @DataJpaTest (contexto JPA real con BD H2).
 * Objetivo: Verificar que las queries JPQL personalizadas del repositorio
 *           funcionan correctamente contra una base de datos real (H2 en memoria).
 * Anotaciones clave:
 *   - @DataJpaTest: levanta solo la capa JPA (no el servidor web completo).
 *   - @ActiveProfiles("test"): usa application-test.properties con H2.
 *   - TestEntityManager: permite insertar datos directamente en la BD de test.
 */
@DataJpaTest
@ActiveProfiles("test")
class ClienteRepositoryIntegrationTest {

    @Autowired
    private TestEntityManager entityManager; // Para insertar datos de prueba directamente

    @Autowired
    private ClienteRepository clienteRepository; // Repositorio real bajo test

    /**
     * Configuracion previa: inserta 3 clientes de prueba en la BD H2.
     * flush() fuerza la escritura a BD, clear() limpia la cache de JPA
     * para que las queries JPQL lean de la BD real.
     */
    @BeforeEach
    void setUp() {
        Cliente cliente1 = new Cliente();
        cliente1.setNombre("Juan Perez");
        cliente1.setEdad(30);
        cliente1.setGenero("Masculino");
        cliente1.setIntolerancia(false);
        entityManager.persist(cliente1);

        Cliente cliente2 = new Cliente();
        cliente2.setNombre("Maria Lopez");
        cliente2.setEdad(25);
        cliente2.setGenero("Femenino");
        cliente2.setIntolerancia(true);
        cliente2.setDetalleIntolerancia("Lactosa");
        entityManager.persist(cliente2);

        Cliente cliente3 = new Cliente();
        cliente3.setNombre("Pedro Gomez");
        cliente3.setEdad(45);
        cliente3.setGenero("Masculino");
        cliente3.setIntolerancia(false);
        entityManager.persist(cliente3);

        entityManager.flush();
        entityManager.clear();
    }

    /**
     * Test Case: countByGenero agrupa correctamente los clientes por genero.
     * Verifica la query JPQL personalizada que cuenta clientes agrupados
     * por su campo genero. Esperado: 2 Masculino, 1 Femenino.
     */
    @Test
    void testCountByGenero_ShouldGroupByGender() {
        // Act: ejecutar la query JPQL de agrupacion
        List<Object[]> result = clienteRepository.countByGenero();

        // Assert: verificar que hay 2 grupos y las cantidades son correctas
        assertThat(result).isNotEmpty();

        long masculinoCount = result.stream()
                .filter(row -> "Masculino".equals(row[0]))
                .mapToLong(row -> (Long) row[1])
                .sum();
        assertThat(masculinoCount).isEqualTo(2);

        long femeninoCount = result.stream()
                .filter(row -> "Femenino".equals(row[0]))
                .mapToLong(row -> (Long) row[1])
                .sum();
        assertThat(femeninoCount).isEqualTo(1);
    }

    /**
     * Test Case: findAll devuelve todos los clientes persistidos.
     * Verifica que la operacion basica CRUD de JpaRepository funciona
     * correctamente con la BD H2 de test.
     */
    @Test
    void testFindAll_ShouldReturnAllPersistedClientes() {
        // Act
        List<Cliente> result = clienteRepository.findAll();

        // Assert: los 3 clientes insertados en setUp deben estar presentes
        assertThat(result).hasSize(3);
        assertThat(result).extracting("nombre")
                .containsExactlyInAnyOrder("Juan Perez", "Maria Lopez", "Pedro Gomez");
    }
}
