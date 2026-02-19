package com.example.demo.config;

import com.example.demo.entity.Cliente;
import com.example.demo.entity.Review;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final ClienteRepository clienteRepository;
    private final ReviewRepository reviewRepository;

    @Override
    public void run(String... args) {
        // Crear clientes de ejemplo
        Cliente cliente1 = new Cliente();
        cliente1.setNombre("Juan Garcia");
        cliente1.setEdad(28);
        cliente1.setGenero("Masculino");
        cliente1.setIntolerancia(false);
        clienteRepository.save(cliente1);

        Cliente cliente2 = new Cliente();
        cliente2.setNombre("Maria Lopez");
        cliente2.setEdad(35);
        cliente2.setGenero("Femenino");
        cliente2.setIntolerancia(true);
        cliente2.setDetalleIntolerancia("Intolerancia a la lactosa");
        clienteRepository.save(cliente2);

        Cliente cliente3 = new Cliente();
        cliente3.setNombre("Carlos Martinez");
        cliente3.setEdad(42);
        cliente3.setGenero("Masculino");
        cliente3.setIntolerancia(false);
        clienteRepository.save(cliente3);

        Cliente cliente4 = new Cliente();
        cliente4.setNombre("Ana Rodriguez");
        cliente4.setEdad(22);
        cliente4.setGenero("Femenino");
        cliente4.setIntolerancia(true);
        cliente4.setDetalleIntolerancia("Celiaca - Intolerancia al gluten");
        clienteRepository.save(cliente4);

        Cliente cliente5 = new Cliente();
        cliente5.setNombre("Pedro Sanchez");
        cliente5.setEdad(55);
        cliente5.setGenero("Masculino");
        cliente5.setIntolerancia(false);
        clienteRepository.save(cliente5);

        Cliente cliente6 = new Cliente();
        cliente6.setNombre("Laura Fernandez");
        cliente6.setEdad(19);
        cliente6.setGenero("Femenino");
        cliente6.setIntolerancia(false);
        clienteRepository.save(cliente6);

        Cliente cliente7 = new Cliente();
        cliente7.setNombre("Miguel Torres");
        cliente7.setEdad(31);
        cliente7.setGenero("Masculino");
        cliente7.setIntolerancia(true);
        cliente7.setDetalleIntolerancia("Alergia a frutos secos");
        clienteRepository.save(cliente7);

        Cliente cliente8 = new Cliente();
        cliente8.setNombre("Sofia Ruiz");
        cliente8.setEdad(67);
        cliente8.setGenero("Femenino");
        cliente8.setIntolerancia(false);
        clienteRepository.save(cliente8);

        // Crear reviews de ejemplo
        Review review1 = new Review();
        review1.setDescripcion("Excelente servicio, muy recomendable. El personal es muy amable y atento.");
        review1.setValoracion(5);
        review1.setCliente(cliente1);
        reviewRepository.save(review1);

        Review review2 = new Review();
        review2.setDescripcion("Buen servicio en general, aunque el tiempo de espera fue un poco largo.");
        review2.setValoracion(4);
        review2.setCliente(cliente2);
        reviewRepository.save(review2);

        Review review3 = new Review();
        review3.setDescripcion("Servicio correcto, nada destacable. Cumplio con lo esperado.");
        review3.setValoracion(3);
        review3.setCliente(cliente3);
        reviewRepository.save(review3);

        Review review4 = new Review();
        review4.setDescripcion("Me encanto la experiencia! Volvere sin duda. Todo perfecto.");
        review4.setValoracion(5);
        review4.setCliente(cliente4);
        reviewRepository.save(review4);

        Review review5 = new Review();
        review5.setDescripcion("Regular. El producto estaba bien pero el servicio podria mejorar.");
        review5.setValoracion(2);
        review5.setCliente(cliente5);
        reviewRepository.save(review5);

        System.out.println("Datos de ejemplo cargados correctamente.");
        System.out.println("Clientes creados: " + clienteRepository.count());
        System.out.println("Reviews creadas: " + reviewRepository.count());
    }
}
