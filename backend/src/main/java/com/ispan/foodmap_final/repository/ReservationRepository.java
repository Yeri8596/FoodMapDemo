package com.ispan.foodmap_final.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ispan.foodmap_final.model.Reservations;

public interface ReservationRepository extends JpaRepository<Reservations, Integer> {

}
