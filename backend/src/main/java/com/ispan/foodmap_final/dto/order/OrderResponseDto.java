package com.ispan.foodmap_final.dto.order;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.Orders;
import com.ispan.foodmap_final.model.Stores;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class OrderResponseDto {
	
	
	private static final Hashids hashids = new Hashids("ZSOFKDJIAJDJ1245", 6);
	
	private String orderId; // 裡面放hashid
	
//	private String hashId;

	private Integer memberId;

	private Integer storeId;
	
	private String storeName;
	
	private byte[] storeImg;

	private LocalTime pickupTime;

	private LocalDate pickupDate;
	
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime orderTime;

	private Integer orderTotalAmount;

	private String orderNotes;

	private Orders.orderStatus status;

	private List<OrderDetailResponseDto> orderDetails;

	private boolean isActive = true;
	
	
	
	

	/**
	 * 這個建構子是為了讓 Service 層能從 Orders 實體映射資料到 DTO。 
	 * 這是無法用 Lombok 註解自動生成的，需要手動撰寫。
	 */
	public OrderResponseDto(Orders order) {
//		this.orderId = order.getId();
		this.orderId = hashids.encode(order.getId());
		this.memberId = order.getMembers().getMemberId(); 
		this.storeId = order.getStores().getId(); 
		this.storeName = order.getStores().getName();
		this.storeImg = order.getStores().getPhoto();
		this.pickupTime = order.getPickupTime();
		this.pickupDate = order.getPickupDate();
		this.orderTime = order.getOrderTime();
		this.orderTotalAmount = order.getOrderTotalAmount();
		this.orderNotes = order.getOrderNotes();
		this.status = order.getStatus();
		this.isActive = order.isActive();
		// 如果有 OrderDetails，也應該在這裡進行映射
		if(order.getOrderDetails()!=null) {
			this.orderDetails = order.getOrderDetails()
					.stream()
					.map(detail -> {
						OrderDetailResponseDto detailDto = new OrderDetailResponseDto();
						detailDto.setDetailId(detail.getId());
						detailDto.setOrderId(orderId);
						detailDto.setProductName(detail.getProducts().getName());
						detailDto.setProductImg(detail.getProducts().getImage());
						detailDto.setQuantity(detail.getQuantity());
						detailDto.setUnitPrice(detail.getUnitPrice());
						return detailDto;
						
					})
					.collect(Collectors.toList());
		}
	}
}
