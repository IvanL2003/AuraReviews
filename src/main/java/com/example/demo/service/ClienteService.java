package com.example.demo.service;

import com.example.demo.entity.Cliente;
import com.example.demo.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public List<Cliente> findAll() {
        return clienteRepository.findAll();
    }

    public Optional<Cliente> findById(Long id) {
        return clienteRepository.findById(id);
    }

    public Cliente save(Cliente cliente) {
        return clienteRepository.save(cliente);
    }

    public void deleteById(Long id) {
        clienteRepository.deleteById(id);
    }

    public List<Cliente> findClientesSinReview() {
        return clienteRepository.findClientesSinReview();
    }

    // Metodos para informes
    public List<Object[]> countByGenero() {
        return clienteRepository.countByGenero();
    }

    public List<Object[]> countByEdadRange() {
        return clienteRepository.countByEdadRange();
    }

    public List<Object[]> countByIntolerancia() {
        return clienteRepository.countByIntolerancia();
    }

    public long count() {
        return clienteRepository.count();
    }
}
