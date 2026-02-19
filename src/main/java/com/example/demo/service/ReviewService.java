package com.example.demo.service;

import com.example.demo.entity.Review;
import com.example.demo.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public List<Review> findAll() {
        return reviewRepository.findAll();
    }

    public Optional<Review> findById(Long id) {
        return reviewRepository.findById(id);
    }

    public Review save(Review review) {
        return reviewRepository.save(review);
    }

    public void deleteById(Long id) {
        reviewRepository.deleteById(id);
    }

    public Optional<Review> findByClienteId(Long clienteId) {
        return reviewRepository.findByClienteId(clienteId);
    }

    public boolean existsByClienteId(Long clienteId) {
        return reviewRepository.existsByClienteId(clienteId);
    }

    // Metodos para informes
    public List<Object[]> countByValoracion() {
        return reviewRepository.countByValoracion();
    }

    public Double getPromedioValoracion() {
        return reviewRepository.getPromedioValoracion();
    }

    public long count() {
        return reviewRepository.count();
    }
}
