package com.rede.inventario.service;

import com.rede.inventario.entity.MovimientoLote;
import com.rede.inventario.repository.MovimientoLoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MovimientoLoteService {
    @Autowired
    private MovimientoLoteRepository movimientoLoteRepository;

    public List<MovimientoLote> findAll() {
        return movimientoLoteRepository.findAll();
    }

    public Optional<MovimientoLote> findById(Long id) {
        return movimientoLoteRepository.findById(id);
    }

    public MovimientoLote save(MovimientoLote movimientoLote) {
        return movimientoLoteRepository.save(movimientoLote);
    }

    public void deleteById(Long id) {
        movimientoLoteRepository.deleteById(id);
    }
}
