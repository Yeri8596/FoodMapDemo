//package com.ispan.foodmap_final.repository;
//
//import java.util.List;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//
//import com.ispan.foodmap_final.model.OrderDetails;
//
//public interface OrderDetailsRepository extends JpaRepository<OrderDetails, Integer> {
//
//	@Query("select id from OrderDetails od where od.orders.id = ?1")
//	List<Integer> findODByOrderId(Integer orderId);
//
//	@Query("select id from OrderDetails od where od.products.productName like %?1%")
//	List<Integer> findODByProductNameLike(String productName);
//
//	List<OrderDetails> findOrderDetailsById(Integer id);
//
//}
