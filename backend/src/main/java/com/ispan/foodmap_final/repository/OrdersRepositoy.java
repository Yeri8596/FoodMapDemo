//package com.ispan.foodmap_final.repository;
//
//import java.util.List;
//
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//
//import com.ispan.foodmap_final.model.Orders;
//
//public interface OrdersRepositoy extends JpaRepository<Orders, Integer> {
//
//	// 根據店名找訂單(sa)
//	@Query("from Orders o where o.stores.name = ?1")
//	List<Orders> findOrdersByStoreName(String storeName);
//
//	// 根據店id找訂單(sa、store)
//	@Query("select id from Orders o where o.stores.id = ?1")
//	List<Integer> findOrdersByStoreId(Integer storeId);
//
//	// 根據會員id找訂單(sa、member)
//	@Query("select id from Orders o where o.members.memberId = ?1")
//	List<Integer> findOrdersByMemberId(Integer memberId);
//
//
//	// 用產品名稱找訂單(member)
//	@Query("from Orders o join o.orderDetails od where od.products.name like %?1%")
//	List<Orders> findOrdersByProductNameLike(String productName);
//
//	// 用訂單編號找訂單(sa)
//	List<Orders> findOrdersById(Integer id);
//
//	// 根據訂單時間排序(sa)
//	@Query("from Orders")
//	Page<Orders> findLatestOrder(Pageable pgb);
//
//	// 找出member的訂單，用最新時間排序(member)
//	@Query("from Orders o where o.members.memberId=?1 order by o.time DESC")
//	List<Orders> findOrdersByMemberIdAndTime(Integer memberId, Pageable pageable);
//
//	// 找出store的訂單，用最新下單時間排序(member)
//	@Query("from Orders o where o.stores.Id=?1 order by o.time DESC")
//	List<Orders> findOrdersByStoreIdAndTime(Integer storeId, Pageable pageable);
//
//	// 用取貨時間 + storeid找訂單(store)
//
//}