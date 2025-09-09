package com.ispan.foodmap_final.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ispan.foodmap_final.dto.order.OrderResponseDto;
import com.ispan.foodmap_final.model.Orders;

public interface OrdersRepositoy extends JpaRepository<Orders, Integer> {

	// 根據店名找訂單(sa)
	@Query("from Orders o where o.stores.name = ?1")
	List<Orders> findOrdersByStoreName(String storeName);

	// 根據店id找訂單(sa、store)
	@Query("from Orders o where o.stores.id = ?1")
	List<Orders> findOrdersByStoreId(Integer storeId);

	// 找出store的訂單，用最新下單時間排序(member)
	@Query("from Orders o where o.stores.Id=?1 order by o.orderTime DESC")
	List<Orders> findOrdersByStoreIdAndTime(Integer storeId, Pageable pageable);

	// 找出store的歷史訂單
	@Query("from Orders o where o.stores.Id=?1 AND o.pickupDate < ?2 ")
	List<Orders> findPastOrdersByStoreId(Integer storeId, LocalDate date);

	// 找出store的今天訂單
	@Query("from Orders o where o.stores.Id=?1 AND o.pickupDate = ?2 ")
	List<Orders> findTodayOrdersByStoreId(Integer storeId, LocalDate date);

	// 根據會員id找訂單(sa、member)
	@Query("from Orders o where o.members.memberId = ?1")
	List<Orders> findOrdersByMemberId(Integer memberId);

	@Query("from Orders o where o.members.memberId = ?1 order by o.orderTime DESC")
	Page<Orders> findOrdersByMemberId(Integer memberId, Pageable pgb);

	// 用產品名稱找訂單(member)
	@Query("from Orders o join o.orderDetails od where od.products.name like %?1%")
	List<Orders> findOrdersByProductNameLike(String productName);

	// 用訂單編號找訂單(sa)
	List<Orders> findOrdersById(Integer id);

	// 根據訂單時間排序(sa)
	@Query("from Orders")
	Page<Orders> findLatestOrder(Pageable pgb);

	// 找出member的訂單，用最新時間排序(member)
	@Query("from Orders o where o.members.memberId=?1 order by o.orderTime DESC")
	List<Orders> findOrdersByMemberIdAndTime(Integer memberId, Pageable pageable);

	// 根據訂單狀態尋找
	@Query("from Orders o where o.status=?1 order by o.orderTime DESC")
	List<Orders> findOrdersByStatus(Orders.orderStatus status);

	@Query("from Orders o " + " JOIN o.stores s" + " JOIN o.orderDetails od" + " JOIN od.products p"
			+ " WHERE o.id = ?1" + " OR s.name LIKE %?2%" + " OR p.name LIKE %?3%")
	List<Orders> findOrdersByIdOrStoreName(Integer orderId, String storeNameLike, String productNameLike);

	// 包含起始日和結束日
	List<Orders> findByOrderTimeBetween(LocalDateTime startDate, LocalDateTime endDate);

	@Query("from Orders o " + " JOIN o.stores s" + " JOIN o.orderDetails od" + " JOIN od.products p" + " WHERE"
			+ " (?1 IS NULL OR o.id = ?1) AND"
			+ "((?2 IS NULL AND ?3 IS NULL) OR s.name LIKE %?2% OR p.name LIKE %?3%) AND "
			+ " (?4 IS NULL OR o.status = ?4) AND" + " (?5 IS NULL OR o.orderTime >= ?5) AND"
			+ " (?6 IS NULL OR o.orderTime <= ?6)")
	Page<Orders> findOrdersCombind(Integer orderId, String storeNameLike, String productNameLike,
			Orders.orderStatus status, LocalDateTime startDate, LocalDateTime endDate, Pageable pgb);

	// 今日訂單且狀態不是已完成 亭雅
	 @Query("""
		        SELECT o
		        FROM Orders o
		        WHERE o.stores.id = :storeId
		          AND o.pickupDate = :today
		          AND o.status <> com.ispan.foodmap_final.model.Orders.orderStatus.Completed
		        ORDER BY o.pickupTime
		    """)
		    List<Orders> findTodayOrders(@Param("storeId") Integer storeId,
		                                 @Param("today") LocalDate today);

	// 分辨歷史訂單->店家今天過後的訂單或狀態是已完成&已取消 亭雅
	@Query("""
			    SELECT o FROM Orders o
			    WHERE o.stores.id = :storeId
			      AND o.pickupDate < CURRENT_DATE
			""")
	List<OrderResponseDto> findHistoryOrders(@Param("storeId") Integer storeId);

	// 儀錶板7天內銷售數據顯示
	@Query(value = """
			  SELECT
			    CAST(o.order_time AS date)           AS d,
			    COUNT(o.order_id)                    AS orders,
			    COALESCE(SUM(o.order_total_amount),0) AS revenue
			  FROM orders o
			  WHERE o.store_id = :storeId
			    AND o.order_time >= :start
			  GROUP BY CAST(o.order_time AS date)
			  ORDER BY d
			""", nativeQuery = true)
	List<Object[]> findLast7DaysSalesNative(@Param("storeId") Integer storeId,
			@Param("start") java.time.LocalDateTime start);

	Page<Orders> findAll(Pageable pgb);
}
