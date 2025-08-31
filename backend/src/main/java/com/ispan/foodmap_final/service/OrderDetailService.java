package com.ispan.foodmap_final.service;

import java.util.ArrayList;
import java.util.List;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ispan.foodmap_final.dto.order.OrderDetailResponseDto;
import com.ispan.foodmap_final.model.OrderDetails;
import com.ispan.foodmap_final.repository.OrderDetailsRepository;
import com.ispan.foodmap_final.repository.OrdersRepositoy;
import com.ispan.foodmap_final.repository.ProductsRespository;
import com.ispan.foodmap_final.utils.AuthUtils;

@Service
public class OrderDetailService {

	@Autowired
	private OrderDetailsRepository odRepo;

	@Autowired
	private Hashids hashids;

	// od 通常沒有新稱、更新、刪除功能，通常寫在order中

	// 新增
	public OrderDetails createOrderDetail(OrderDetails od) {
		return odRepo.save(od);
	}

	// 查詢訂單內的明細
//	public List<OrderDetailResponseDto> findODByOrderId(Integer orderId) {
//		// 用orderid找od
//		List<OrderDetails> detailList = odRepo.findODByOrderId(orderId);
//
//		List<OrderDetailResponseDto> dtoList = new ArrayList<>();
//
//		for (OrderDetails detail : detailList) {
//			OrderDetailResponseDto dto = new OrderDetailResponseDto();
//
//			dto.setDetailId(detail.getId());
//			dto.setOrderId(hashids.encode(detail.getOrders().getId()));
//			dto.setProductImg(detail.getProducts().getImage());
//			dto.setUnitPrice(detail.getProducts().getPrice());
//			dto.setQuantity(detail.getQuantity());
//			dtoList.add(dto);
//		}
//
//		return dtoList;

//	}

	// 查詢店家自有訂單內的明細 亭雅
//	public List<OrderDetailResponseDto> findStoreOrderDeatils(Integer orderId) {
//		// 用orderid找od
//
//		Integer storeId = AuthUtils.getCurrentStoreId();
//
//		List<OrderDetails> detailList = odRepo.findByStoreIdAndOrderId(storeId, orderId);
//
//		List<OrderDetailResponseDto> dtoList = new ArrayList<>();
//
//		for (OrderDetails detail : detailList) {
//			OrderDetailResponseDto dto = new OrderDetailResponseDto();
//			dto.setDetailId(detail.getId());
//			dto.setOrderId(detail.getOrders().getId());
//			dto.setProductName(detail.getProducts().getName());
//			dto.setProductImg(detail.getProducts().getImage());
//			dto.setUnitPrice(detail.getProducts().getPrice());
//			dto.setQuantity(detail.getQuantity());
//			dtoList.add(dto);
//		}
//
//		return dtoList;
//
//	}
	
	// 0831苔英修改，前個版本先註解，修改為此版
	public List<OrderDetailResponseDto> findStoreOrderDeatils(String hashId) {
		// 用orderid找od

		Integer storeId = AuthUtils.getCurrentStoreId();
		// hashId 要先解碼變成orderId，再去資料庫查詢
		long[] decodeLongIds = hashids.decode(hashId);
		Integer orderId = null;
		if (decodeLongIds.length > 0) {
			long originLongId = decodeLongIds[0];
			orderId = (int) originLongId;
		}

		List<OrderDetails> detailList = odRepo.findByStoreIdAndOrderId(storeId, orderId);

		List<OrderDetailResponseDto> dtoList = new ArrayList<>();

		for (OrderDetails detail : detailList) {
			OrderDetailResponseDto dto = new OrderDetailResponseDto();
			dto.setDetailId(detail.getId());
			dto.setOrderId(hashids.encode(detail.getOrders().getId())); //查詢後的資料要先加鹽出去變hashId
			dto.setProductName(detail.getProducts().getName());
			dto.setProductImg(detail.getProducts().getImage());
			dto.setUnitPrice(detail.getProducts().getPrice());
			dto.setQuantity(detail.getQuantity());
			dtoList.add(dto);
		}

		return dtoList;

	}

	// 查詢特定產品存在在哪些訂單 for 銷售(後台)
	public List<OrderDetails> findOdByProductId(Integer productId) {
		return odRepo.findODByProductId(productId);
	}

	// 查詢所有訂單中某項商品的銷售數量(也可用sql寫)
	public Integer getProductTotalSales(Integer productId) {
		Integer totalSales = 0;
		List<OrderDetails> od = odRepo.findODByProductId(productId);
		for (OrderDetails item : od) {
			totalSales += item.getQuantity();
		}
		return totalSales;
	}

}
