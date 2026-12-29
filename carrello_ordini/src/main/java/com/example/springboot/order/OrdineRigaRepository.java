package com.example.springboot.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrdineRigaRepository extends JpaRepository<OrdineRiga, Long> {

    List<OrdineRiga> findAllByOrdine_IdOrderByIdAsc(Long ordineId);
}
