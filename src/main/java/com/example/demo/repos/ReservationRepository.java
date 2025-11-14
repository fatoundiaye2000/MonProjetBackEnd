package com.example.demo.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entities.Reservation;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    // Méthodes spécifiques si nécessaires
}