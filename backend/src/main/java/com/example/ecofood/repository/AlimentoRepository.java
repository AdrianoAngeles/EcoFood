package com.example.ecofood.repository;

import com.example.ecofood.domain.Alimento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlimentoRepository extends JpaRepository<Alimento, Long> {
    List<Alimento> findByIdUsuarioOrderByFechaVencimientoAsc(Long idUsuario);
}