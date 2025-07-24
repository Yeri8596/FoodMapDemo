package com.ispan.foodmap_final.DDD.cart;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CartRepository extends JpaRepository<Carts, Integer> {

	@Query("from Carts c where c.member.id = :mId and c.product.id = :pId")
	Optional<Carts> findMembersAndProducts(@Param("mId") Integer memberId, @Param("pId") Integer prodcutId);
	
	List<Carts> findByMemberId(Integer memberId);
	
	Optional<Carts> findById(Integer Id);
}
