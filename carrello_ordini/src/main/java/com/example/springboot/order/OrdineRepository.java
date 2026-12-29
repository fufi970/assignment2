package com.example.springboot.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrdineRepository extends JpaRepository<Ordine, Long> {

    List<Ordine> findAllByUtente_IdOrderByCreatedAtDesc(Long utenteId);

    Optional<Ordine> findByIdAndUtente_Id(Long ordineId, Long utenteId);
}
