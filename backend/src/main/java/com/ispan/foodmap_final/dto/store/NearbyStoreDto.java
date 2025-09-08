package com.ispan.foodmap_final.dto.store;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 顯示附近店家清單（含地圖標記）
 * 
 * <p>
 * 此類別用於 API 回應，包含店家的基本資訊與與會員距離。 若使用大學分類（非定位），distance 可為 0。
 * </p>
 * 
 * @param id        店家 ID
 * @param storeName 店名
 * @param address   地址
 * @param latitude  緯度
 * @param longitude 經度
 * @param distance  距離（單位：公里）
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NearbyStoreDto {

	private Integer id;

	private String storeName;

	private String address;

	private Double latitude;

	private Double longitude;

	private Double distance; // 公里
	
	private String photoBase64;
}