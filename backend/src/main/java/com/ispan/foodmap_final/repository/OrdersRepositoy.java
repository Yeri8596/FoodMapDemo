package com.ispan.foodmap_final.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ispan.foodmap_final.model.Orders;

public interface OrdersRepositoy extends JpaRepository<Orders, Integer>{

}
