//package com.ispan.foodmap_final.DDD.orderDetail;
//
//import java.util.List;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//
//public interface OrderDetailsRepository extends JpaRepository<OrderDetails, Integer>{
//	
//	@Query("select id from OrderDetails od where od.orders.id = ?1")
//	List<Integer> findOrderDetailsByOrderId(Integer orderId);
//	
//	@Query("select id from OrderDetails od where od.products.productName = ?1")
//	List<Integer> findOrderDetailsByProductName(String productName);
//}
package com.ispan.foodmap_final.repository;


