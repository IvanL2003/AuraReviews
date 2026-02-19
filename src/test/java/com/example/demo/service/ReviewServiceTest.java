package com.example.demo.service;

import com.example.demo.entity.Cliente;
import com.example.demo.entity.Review;
import com.example.demo.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * TEST UNITARIO - ReviewService
 *
 * Tipo: Test unitario con Mockito (sin contexto Spring).
 * Objetivo: Verificar la logica del servicio ReviewService de forma aislada,
 *           simulando (mock) el repositorio para no depender de la base de datos.
 * Se testean las operaciones de guardado y la verificacion de existencia
 * de review por cliente (regla de negocio clave: 1 cliente = 1 review).
 */
@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository; // Repositorio simulado

    @InjectMocks
    private ReviewService reviewService; // Servicio bajo test con el mock inyectado

    private Review testReview;
    private Cliente testCliente;

    /**
     * Configuracion previa a cada test.
     * Crea un cliente y una review de prueba con datos conocidos.
     */
    @BeforeEach
    void setUp() {
        testCliente = new Cliente();
        testCliente.setId(1L);
        testCliente.setNombre("Juan Perez");
        testCliente.setEdad(30);
        testCliente.setGenero("Masculino");
        testCliente.setIntolerancia(false);

        testReview = new Review();
        testReview.setId(1L);
        testReview.setDescripcion("Excelente servicio");
        testReview.setValoracion(5);
        testReview.setCliente(testCliente);
    }

    /**
     * Test Case: save debe guardar y devolver la review.
     * Simula que el repositorio guarda correctamente la review
     * y verifica que los datos devueltos son correctos.
     */
    @Test
    void testSave_ShouldSaveAndReturnReview() {
        // Arrange: el mock devuelve la review al guardar
        when(reviewRepository.save(any(Review.class))).thenReturn(testReview);

        // Act
        Review result = reviewService.save(testReview);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getDescripcion()).isEqualTo("Excelente servicio");
        assertThat(result.getValoracion()).isEqualTo(5);
        verify(reviewRepository, times(1)).save(testReview);
    }

    /**
     * Test Case: existsByClienteId devuelve true cuando el cliente ya tiene review.
     * Verifica la regla de negocio: un cliente no puede tener mas de una review.
     */
    @Test
    void testExistsByClienteId_WhenExists_ShouldReturnTrue() {
        // Arrange: el mock indica que el cliente 1 ya tiene review
        when(reviewRepository.existsByClienteId(1L)).thenReturn(true);

        // Act
        boolean result = reviewService.existsByClienteId(1L);

        // Assert
        assertThat(result).isTrue();
        verify(reviewRepository, times(1)).existsByClienteId(1L);
    }

    /**
     * Test Case: existsByClienteId devuelve false cuando el cliente no tiene review.
     * Caso complementario: el cliente 999 no existe o no tiene review asignada.
     */
    @Test
    void testExistsByClienteId_WhenNotExists_ShouldReturnFalse() {
        // Arrange: el mock indica que el cliente 999 no tiene review
        when(reviewRepository.existsByClienteId(999L)).thenReturn(false);

        // Act
        boolean result = reviewService.existsByClienteId(999L);

        // Assert
        assertThat(result).isFalse();
        verify(reviewRepository, times(1)).existsByClienteId(999L);
    }
}
