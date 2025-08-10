package com.ispan.foodmap_final.controller;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseEntity.BodyBuilder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ispan.foodmap_final.FoodmapFinalApplication;
import com.ispan.foodmap_final.config.TomcatConfig;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.service.StoresService;




@RestController
@RequestMapping("/api/stores")
public class StoresRestController {

    private final TomcatConfig tomcatConfig;

    private final FoodmapFinalApplication foodmapFinalApplication;

	private final List<String> contentTypes;

	@Autowired
	private StoresService storesService;

	public StoresRestController(StoresService storesService, FoodmapFinalApplication foodmapFinalApplication, TomcatConfig tomcatConfig) {
		this.storesService = storesService;
		this.contentTypes = Arrays.asList("image/png", "image/jpeg", "image/gif");
		this.foodmapFinalApplication = foodmapFinalApplication;
		this.tomcatConfig = tomcatConfig;
	}
	
	//TODO 分頁查詢尚未實作
	@GetMapping // 顯示所有店家&關鍵字查詢
	public List <Stores> getStores (@RequestParam(required = false) String keyword) {
		List<Stores> stores;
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
	
	
	@GetMapping("/{id}")
	public  ResponseEntity<Stores> findById(@PathVariable Integer id) {
		
			Optional<Stores> store = storesService.findStoresById(id);
			if(store.isPresent()) {
				
				Stores stores = store.get();	
				
				return ResponseEntity.ok(stores);
				
			}
			
			return ResponseEntity.notFound().build();
	}
	

	@GetMapping("/stores/photo/{storeId}") // 顯示店家照片
	public ResponseEntity<byte[]> showStorePhoto(@PathVariable Integer storeId) {

		Optional<Stores> storeOp = storesService.findStoresById(storeId);

		if (storeOp.isPresent()) {

			byte[] photo = storeOp.get().getPhoto();

			if (photo != null && photo.length > 0) {

				HttpHeaders httpHeaders = new HttpHeaders();
				try {
					String fileType = URLConnection.guessContentTypeFromStream(new ByteArrayInputStream(photo));
					if (fileType == null) {
						fileType = "image/jpeg"; // fallback 預設類型
					}
					httpHeaders.setContentType(MediaType.parseMediaType(fileType));
					httpHeaders.setContentLength(photo.length);
				} catch (IOException e) {
					e.printStackTrace();
				}

				return new ResponseEntity<>(photo, httpHeaders, HttpStatus.OK);
			}

		}
		return ResponseEntity.notFound().build();
	}

	@GetMapping("/stores/add")
	public String addStore() {
		return "stores/addStoreView";

	}
	
	@PostMapping // 新增店家
	public ResponseEntity<Stores> addStorePost(@RequestBody Stores stores)
			throws IOException {
			
		Stores insert = storesService.addStore(stores);
		
		 return ResponseEntity.ok(stores);

	}

//	@GetMapping("/edit/{storeId}") // 左邊網址上的storeId，不是javabean
//	public String editStore(@PathVariable Integer storeId, Model model) {
//		Optional<Stores> storesop = storesService.findStoresById(storeId);
//
//		if (storesop.isEmpty()) {
//			model.addAttribute("errorMsg", "查無此資料，請再重試一次");
//			return "stores/storeListView";
//		}
//
//		Stores stores = storesop.get();
//
//		// 轉換 dayOff 字串為 List，供 checkbox 綁定
//		if (stores.getDayOff() != null && !stores.getDayOff().isEmpty()) {
//			List<String> dayOffList = Arrays.asList(stores.getDayOff().split(","));
//			model.addAttribute("dayOff", dayOffList);
//		}
//		
//		// 公休日：把字串分割成 List 傳給畫面
//		if (stores.getOpeningTime() != null) {
//						stores.setOpeningTime(stores.getOpeningTime());
//		}
//
//		if (stores.getClosingTime() != null) {
//						stores.setClosingTime(stores.getClosingTime());
//		}
//		
//
//		model.addAttribute("store", stores);
//		return "stores/storeUpdateView";
//	}

	@PostMapping("/edit/{storeId}")
	public ResponseEntity<Stores> editStorePost(@PathVariable Integer storeId,//以實際ID為準，前端傳進來的ID不一定是實際ID
			@RequestBody Stores stores // 接收表單資料的目標物件，自動填充到store物件
			) {
		
		Optional<Stores> storesop = storesService.findStoresById(storeId);
				
		if(storesop.isPresent()) {
			//編輯前端更新的資料
			Stores editStore = storesService.editStoreById(stores,storeId).get();
			// 儲存從前端更新後的店家
			storesService.saveStore(editStore);
			
			return ResponseEntity.ok(stores);
		}

			return ResponseEntity.notFound().build();

	}
	@DeleteMapping("/delete/{storeId}") // 左邊網址上的storeId，不是javabean
	public ResponseEntity<Void>  deleteStore(@PathVariable Integer storeId) {
		
		
		Optional<Stores> storesop = storesService.findStoresById(storeId);
		
		if(storesop.isPresent()) {
		storesService.deleteStoresById(storeId);
		
		return ResponseEntity.noContent().build();
	
	}
	
		return  ResponseEntity.notFound().build();
	}
	
//	@InitBinder
//	public void initBinder(WebDataBinder binder) {
//		binder.setDisallowedFields("photo");
//	}

}
