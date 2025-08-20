package com.ispan.foodmap_final.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ispan.foodmap_final.model.Carts;

public interface CartRepository extends JpaRepository<Carts, Integer> {

	@Query("from Carts c where c.members.id = :mId and c.products.id = :pId")
	List<Carts> findByMembersAndProducts(@Param("mId") Integer memberId, @Param("pId") Integer prodcutId);

//	List<Carts> findByMembers_MemberId(Integer memberId);
	@Query("from Carts c where c.members.id=?1")
	List<Carts> findByMemberId(Integer memberId);
	
	@Query("from Carts c where c.members.id = :mid and c.stores.id = :sid")
	List<Carts> findByMemberAndStore(@Param("mid") Integer memberId, @Param("sid") Integer storeId);

	Optional<Carts> findById(Integer Id);
}
