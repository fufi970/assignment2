package com.example.springboot.cart;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CarrelloRigaRepository extends JpaRepository<CarrelloRiga, Long> {

    boolean existsByCarrello_IdAndProdottoId(Long carrelloId, String prodottoId);

    java.util.List<CarrelloRiga> findAllByCarrello_IdOrderByIdAsc(Long carrelloId);

    java.util.Optional<CarrelloRiga> findByCarrello_IdAndProdottoId(
            Long carrelloId,
            String prodottoId
    );
}
