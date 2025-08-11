package com.ispan.foodmap_final.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ispan.foodmap_final.model.Orders;
import com.ispan.foodmap_final.repository.OrdersRepositoy;

@Service
public class OrderService {
	
	// 放商業邏輯，不對資料庫下指令(DAO)
	@Autowired
	private OrdersRepositoy orderRepo;
	
	//新增訂單
	public Orders createOrder(Orders orders){
		return orderRepo.save(orders);
	}
	
	// 查詢所有訂單
	public List<Orders> findAllOrder(){
		return orderRepo.findAll();
	}
	
	// 查詢訂單by orderId
	public Optional<Orders> findOrdersByOrderId(Integer orderId){
		return orderRepo.findById(orderId);
	}
	
	// 查詢訂單by memberId
	public Optional<Orders> findOrderByMemberId(Integer memberId){
		return orderRepo.findById(memberId);
	}
	
	// 查詢訂單by storeId
	public List<Orders> findOrderByStoreId(Integer storeId){
		return orderRepo.findOrdersByStoreId(storeId);
	}
	
	// 查詢訂單by storeName
	public List<Orders> findOrderByStoreName(String storeName){
		return orderRepo.findOrdersByStoreName(storeName);
	}
	
	// 查詢訂單by 相似產品名稱
	public List<Orders> findOrderByProductNameLike(String ProductName){
		return orderRepo.findOrdersByProductNameLike(ProductName);
	}
	
	// 以最新訂單排序
	public List<Orders> findLatestOrders(){
		PageRequest pgb = PageRequest.of(0, 5, Sort.Direction.DESC, "orderTime");
		
		Page<Orders> page = orderRepo.findLatestOrder(pgb);
		
		List<Orders> result = page.getContent();
		
		return result;
	}
	
	// 訂單第X頁切換
	public Page<Orders> findOrderByPage(Integer pageNumber){
		PageRequest pgb = PageRequest.of(pageNumber-1, 10, Direction.DESC, "orderTime");
		
		Page<Orders> page = orderRepo.findAll(pgb);
		
		return page;
	}
	
	// 訂單狀態切換
	@Transactional
	public String updateOrderByOrderId(Integer orderId, String inputStates) {
		Orders orders = orderRepo.findById(orderId).get();
		
		if(inputStates =="訂單處理中") {
			orders.setOrderStatus("訂單處理中");
		}else if(inputStates =="店家已接單，備貨中"){
			orders.setOrderStatus("店家已接單，備貨中");
		}else if(inputStates =="餐點已完成，請取餐"){
			orders.setOrderStatus("餐點已完成，請取餐");
		}else if(inputStates =="訂單已完成"){
			orders.setOrderStatus("訂單已完成");
		}else if(inputStates =="訂單已取消"){
			orders.setOrderStatus("訂單已取消");
		}else if(inputStates =="訂單待付款"){
			orders.setOrderStatus("訂單待付款");
		}
		return orders.getOrderStatus();
	}
	
}
