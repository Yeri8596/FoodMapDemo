package com.ispan.foodmap_final.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ispan.foodmap_final.model.Favorites;

public interface FavoritesRepository extends JpaRepository<Favorites, Integer> {

}
