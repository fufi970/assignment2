package com.example.springboot.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UtenteRepository extends JpaRepository<Utente, Long> {

    boolean existsByEmailIgnoreCase(String email);

    Optional<Utente> findByEmailIgnoreCase(String email);
}
