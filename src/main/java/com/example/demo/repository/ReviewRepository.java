package com.example.demo.repository;

import com.example.demo.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Buscar review por cliente
    Optional<Review> findByClienteId(Long clienteId);

    // Verificar si un cliente ya tiene review
    boolean existsByClienteId(Long clienteId);

    // Contar reviews por valoracion (estrellas)
    @Query("SELECT r.valoracion, COUNT(r) FROM Review r GROUP BY r.valoracion ORDER BY r.valoracion")
    List<Object[]> countByValoracion();

    // Promedio de valoraciones
    @Query("SELECT AVG(r.valoracion) FROM Review r")
    Double getPromedioValoracion();
}
