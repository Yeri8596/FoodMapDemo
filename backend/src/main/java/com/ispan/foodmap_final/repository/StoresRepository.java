package com.ispan.foodmap_final.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ispan.foodmap_final.dto.store.StoreApprovalDto;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.model.Stores.ApprovalStatus;

public interface StoresRepository extends JpaRepository<Stores,Integer>{
	
	//關鍵字查詢店家
	@Query("SELECT s FROM Stores s WHERE s.name LIKE %:keyword% OR s.description LIKE %:keyword% OR s.address LIKE %:keyword%")
	List <Stores> searchStoresByKeyword(@Param("keyword") String keyword);
	
	//查看類別底下有哪些店家
	@Query(" SELECT s FROM Stores s WHERE s.storeCategory.id = :categoryId ")
	List<Stores> searchStoreByCategory(@Param("categoryId") Integer categoryId);
	
	
	//同時查詢類別&關鍵字
	@Query("SELECT s FROM Stores s WHERE s.storeCategory.id = :categoryId AND( s.name LIKE %:keyword% OR s.description LIKE %:keyword% OR s.address LIKE %:keyword%)")
    List<Stores> searchByCategoryAndKeyword(@Param("categoryId") Integer categoryId, @Param("keyword") String keyword);

	// 今日營業額 (coalesce會把null值回傳 0)
	@Query("SELECT COALESCE(SUM(o.orderTotalAmount), 0) FROM Orders o "+ 
			"WHERE o.stores.id = :storeId AND o.orderTime >= CURRENT_DATE")
	Long findTodayRevenueByStoreId(@Param("storeId") Integer storeId);

   // 今日訂單數 (沒有訂單則回傳 0)
	@Query("SELECT COUNT(o.id) FROM Orders o WHERE o.stores.id = :storeId AND o.orderTime >= CURRENT_DATE")
	Long countTodayOrdersByStoreId(@Param("storeId") Integer storeId);
	
    // 待處理訂單數 (沒有待處理訂單則回傳 0)
	@Query("SELECT COUNT(o.id) FROM Orders o WHERE o.stores.id = :storeId AND o.status = 'PENDING'")
	Long countOrdersByStatus(@Param("storeId") Integer storeId);

//	 USERID查詢STORE
	
    @Query("select s.id from Stores s where s.user.id = :userId")
	Integer findStoreIdByUserId(@Param("userId") Integer userId);

    
    //查看目前有哪些店家申請
    int countByApprovalStatus(ApprovalStatus status);

    @Query("""
    		  select new com.ispan.foodmap_final.dto.store.StoreApprovalDto(s.id, s.name)
    		  from Stores s
    		  where s.approvalStatus = :status
    		""")
    		List<StoreApprovalDto> findByApprovalStatus(@Param("status") ApprovalStatus status);
    
    
}

