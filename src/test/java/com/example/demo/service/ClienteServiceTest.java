package com.example.demo.service;

import com.example.demo.entity.Cliente;
import com.example.demo.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * TEST UNITARIO - ClienteService
 *
 * Tipo: Test unitario con Mockito (sin contexto Spring).
 * Objetivo: Verificar la logica del servicio ClienteService de forma aislada,
 *           simulando (mock) el repositorio para no depender de la base de datos.
 * Anotaciones clave:
 *   - @ExtendWith(MockitoExtension.class): activa Mockito sin levantar Spring.
 *   - @Mock: crea un mock del repositorio.
 *   - @InjectMocks: inyecta el mock en el servicio bajo test.
 */
@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository; // Repositorio simulado

    @InjectMocks
    private ClienteService clienteService; // Servicio bajo test con el mock inyectado

    private Cliente testCliente;

    /**
     * Configuracion previa a cada test.
     * Crea un cliente de prueba con datos conocidos.
     */
    @BeforeEach
    void setUp() {
        testCliente = new Cliente();
        testCliente.setId(1L);
        testCliente.setNombre("Juan Perez");
        testCliente.setEdad(30);
        testCliente.setGenero("Masculino");
        testCliente.setIntolerancia(false);
    }

    /**
     * Test Case: findAll debe devolver todos los clientes.
     * Simula que el repositorio devuelve 2 clientes y verifica
     * que el servicio los retorna correctamente.
     */
    @Test
    void testFindAll_ShouldReturnAllClientes() {
        // Arrange: preparar segundo cliente y configurar mock
        Cliente cliente2 = new Cliente();
        cliente2.setId(2L);
        cliente2.setNombre("Maria Lopez");
        cliente2.setEdad(25);
        cliente2.setGenero("Femenino");
        cliente2.setIntolerancia(true);

        when(clienteRepository.findAll()).thenReturn(Arrays.asList(testCliente, cliente2));

        // Act: ejecutar el metodo del servicio
        List<Cliente> result = clienteService.findAll();

        // Assert: verificar resultado y que el mock fue invocado
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getNombre()).isEqualTo("Juan Perez");
        assertThat(result.get(1).getNombre()).isEqualTo("Maria Lopez");
        verify(clienteRepository, times(1)).findAll();
    }

    /**
     * Test Case: findById debe devolver el cliente cuando existe.
     * Simula que el repositorio encuentra el cliente con id=1
     * y verifica que los datos son correctos.
     */
    @Test
    void testFindById_WhenExists_ShouldReturnCliente() {
        // Arrange: el mock devuelve el cliente de prueba
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(testCliente));

        // Act
        Optional<Cliente> result = clienteService.findById(1L);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getNombre()).isEqualTo("Juan Perez");
        assertThat(result.get().getEdad()).isEqualTo(30);
        verify(clienteRepository, times(1)).findById(1L);
    }

    /**
     * Test Case: findById debe devolver Optional vacio cuando no existe.
     * Simula que el repositorio no encuentra ningún cliente con id=999.
     */
    @Test
    void testFindById_WhenNotExists_ShouldReturnEmpty() {
        // Arrange: el mock devuelve vacio
        when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Cliente> result = clienteService.findById(999L);

        // Assert
        assertThat(result).isEmpty();
        verify(clienteRepository, times(1)).findById(999L);
    }
}
