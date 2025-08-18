package com.ispan.foodmap_final.restful;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ispan.foodmap_final.dto.StoresDto;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.service.StoresService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;




@RestController
@RequestMapping("/api/stores")
@Tag(name="店家管理", description="用來管理店家資料")

public class StoresRestController {


	@Autowired
	private StoresService storesService;

	
	//TODO 分頁查詢尚未實作
	@GetMapping 
	@Operation(summary = "顯示所有店家&關鍵字查詢" ,description = "顯示所有店家&關鍵字查詢")
	@ApiResponse(responseCode = "200", description = "顯示所有店家&關鍵字查詢成功")
	public List<StoresDto> getStores (@RequestParam(required = false) String keyword) {
		List<StoresDto> stores;
		if (keyword != null && !keyword.trim().isEmpty()) {
			stores = storesService.searchStoresByKeyword(keyword);
			System.out.println(keyword);
		} else {
			stores = storesService.findAllStores();
		}
		return stores;
	}
	
//	@GetMapping("/{id}")
//	public String findById(@PathVariable Integer id) {
//		
//		JSONArray array = new JSONArray();
//		
//		if(id != null) {
//			
//			Optional<Stores> store = storesService.findStoresById(id);
//			
//			if(store.isPresent()) {
//				
//				Stores storeFromDb = store.get();
//				
//				JSONObject item = (JSONObject) new JSONObject()
//							.put("id",storeFromDb.getId())
//							.put("name",storeFromDb.getName())
//							.put("phone",storeFromDb.getPhone())
//							.put("address",storeFromDb.getAddress())
//							.put("description",storeFromDb.getDescription())
//							.put("photo",storeFromDb.getPhoto())
//							.put("dayOff",storeFromDb.getDayOff())
//							.put("openingTime",storeFromDb.getOpeningTime())
//							.put("closingTime",storeFromDb.getClosingTime());
//							 
//						array = array.put(item);
//				}
//			
//			}
//		
//			return array.toString();
//	}
	
	
	@GetMapping("/GET/stores/{id}") 
	@Operation(summary = "根據ID尋找店家" ,description = "根據ID尋找店家")
	@ApiResponse(responseCode = "200", description = "根據ID尋找店家成功")
	public  ResponseEntity<Stores> findById(@PathVariable Integer id) {
		
			Optional<Stores> store = storesService.findStoresById(id);
			if(store.isPresent()) {
				
				Stores stores = store.get();	
				
				return ResponseEntity.ok(stores);
				
			}
			
			return ResponseEntity.notFound().build();
	}
	
	
	@PostMapping("/POST/stores")
	@Operation(summary = "新增店家" ,description = "新增店家")
	@ApiResponse(responseCode = "200", description = "新增店家成功")
	public ResponseEntity<StoresDto> addStore(
	        @RequestPart("store") StoresDto storeDto,
	        @RequestPart(value = "photo", required = false) MultipartFile photo) throws IOException {
	    Stores store = storesService.addStore(storeDto, photo); // Service 回傳 Entity
	    StoresDto responseDto = storesService.convertToDto(store);// Service 回傳 Entity

	    return ResponseEntity.ok(responseDto);
	}

	@PutMapping("/PUT/stores/{id}") 
	@Operation(summary = "根據ID修改店家資料" ,description = "根據ID修改店家資料")
	@ApiResponse(responseCode = "200", description = "根據ID修改店家資料成功")
	public ResponseEntity<Stores> editStorePost(@PathVariable Integer id,//以實際ID為準，前端傳進來的ID不一定是實際ID
												@RequestBody Stores stores // 接收表單資料的目標物件，自動填充到store物件
			) {
		
		Optional<Stores> storesOp = storesService.findStoresById(id);
				
		if(storesOp.isPresent()) {
			//編輯前端更新的資料
			Stores editStore = storesService.editStoreById(stores,id).get();
			// 儲存從前端更新後的店家
			storesService.saveStore(editStore);
			
			return ResponseEntity.ok(stores);
		}

			return ResponseEntity.notFound().build();

	}
	@DeleteMapping("/DELETE/stores/{id}") // 左邊網址上的storeId，不是javabean
	@Operation(summary = "根據ID刪除店家資料" ,description = "根據ID刪除店家資料")
	@ApiResponse(responseCode = "204", description = "根據ID刪除店家資料成功")
	public ResponseEntity<Void>  deleteStore(@PathVariable Integer id) {
		
		
		Optional<Stores> storesOp = storesService.findStoresById(id);
		
		if(storesOp.isPresent()) {
		storesService.deleteStoresById(id);
		
		return ResponseEntity.noContent().build();
	
	}
	
		return  ResponseEntity.notFound().build();
	}
	

}
