package com.ispan.foodmap_final.controller;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import com.ispan.foodmap_final.FoodmapFinalApplication;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.service.StoresService;

@Controller
public class StoresController {

    private final FoodmapFinalApplication foodmapFinalApplication;

	private final List<String> contentTypes;

	@Autowired
	private StoresService storesService;

	public StoresController(StoresService storesService, FoodmapFinalApplication foodmapFinalApplication) {
		this.storesService = storesService;
		this.contentTypes = Arrays.asList("image/png", "image/jpeg", "image/gif");
		this.foodmapFinalApplication = foodmapFinalApplication;
	}

	@GetMapping("/stores/list") // 顯示所有店家&關鍵字查詢
	public String listStores(@RequestParam(required = false) String keyword, Model model) {
		List<Stores> stores;
		if (keyword != null && !keyword.trim().isEmpty()) {
			stores = storesService.searchStoresByKeyword(keyword);
		} else {

			stores = storesService.findAllStores();

		}

		model.addAttribute("storesList", stores);
		model.addAttribute("currentKeyword", keyword); // 將當前查詢的關鍵字也傳遞給模板，方便在搜尋框中顯示
		return "stores/storeListView";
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

	@PostMapping("/stores/addPost") // 新增店家
	public String addStorePost(@ModelAttribute("store") Stores store, // 接收表單資料的目標物件，自動填充到store物件
								@RequestParam MultipartFile photo, 
								@RequestParam List<String> dayOff, Model model)
			throws IOException {

		String photoContentType = photo.getContentType();
		System.out.println("photoContentType:" + photoContentType);

		byte[] photoBytes = null;// 宣告byte[] photoBytes並初始化為null，用於儲存照片原始位元組資料

		if (contentTypes.contains(photoContentType)) {
			photoBytes = photo.getBytes();
			store.setPhoto(photoBytes);
		} else {
			model.addAttribute("contentTypeError", "檔案形式不正確，請使用 png, jpeg, gif");
			return "stores/addStoreView";
		}

		storesService.addStore(store);

		model.addAttribute("uploadOK", "店家資料新增成功!");

		return "stores/addStoreView";

	}

	@GetMapping("/stores/edit/{storeId}") // 左邊網址上的storeId，不是javabean
	public String editStore(@PathVariable Integer storeId, Model model) {
		Optional<Stores> storesop = storesService.findStoresById(storeId);

		if (storesop.isEmpty()) {
			model.addAttribute("errorMsg", "查無此資料，請再重試一次");
			return "stores/storeListView";
		}

		Stores stores = storesop.get();

		// 轉換 dayOff 字串為 List，供 checkbox 綁定
		if (stores.getDayOff() != null && !stores.getDayOff().isEmpty()) {
			List<String> dayOffList = Arrays.asList(stores.getDayOff().split(","));
			model.addAttribute("dayOff", dayOffList);
		}
		
		// 公休日：把字串分割成 List 傳給畫面
		if (stores.getOpeningTime() != null) {
						stores.setOpeningTime(stores.getOpeningTime());
		}

		if (stores.getClosingTime() != null) {
						stores.setClosingTime(stores.getClosingTime());
		}
		

		model.addAttribute("store", stores);
		return "stores/storeUpdateView";
	}

	@PostMapping("/stores/edit/{storeId}")
	public String editStorePost(@PathVariable Integer storeId,//以實際ID為準，前端傳進來的ID不一定是實際ID
			@ModelAttribute("store") Stores store, // 接收表單資料的目標物件，自動填充到store物件
			@RequestParam MultipartFile photo,
			Model model) {
				
		try {// 找到要更新的現有店家// 找到要更新的現有店家
			Optional<Stores> storeFromDb = storesService.findStoresById(storeId);//為了防止錯誤資料寫入DB，所以要先確認DB有沒有這筆ID
			if (storeFromDb.isEmpty()) {
				model.addAttribute("errorMsg", "找不到要更新的店家。");
				return "stores/storeUpdateView"; // 或重新導向到錯誤頁面
			}
			
			 if (!photo.isEmpty()) {//如果不為空
		            try {
		                // 將 MultipartFile 轉換為位元組陣列
		                byte[] photoBytes = photo.getBytes();
		                store.setPhoto(photoBytes); // 將照片資料設定到 store 物件
		            } catch (IOException e) {
		                e.printStackTrace();
		                model.addAttribute("errorMsg", "照片上傳失敗：" + e.getMessage());
		                return "stores/storeUpdateView";
		            }
		        } else {
		            // 如果沒有上傳新照片，保留資料庫中舊的照片
		            store.setPhoto(storeFromDb.get().getPhoto());
		        }

			
			

			//編輯前端更新的資料
			Stores editStore = storesService.editStoreById(store,storeId).get();
			
			// 儲存從前端更新後的店家
			storesService.saveStore(editStore);
			model.addAttribute("uploadOK", "店家資料更新成功！");

			return "redirect:/store/list";// 假設您的服務中有 save 或 update 方法

		} catch (Exception e) {
			model.addAttribute("errorMsg", "更新店家資料失敗：" + e.getMessage());
			e.printStackTrace();
			return "stores/storeUpdateView";
		}

	}
	@PostMapping("/stores/delete") // 左邊網址上的storeId，不是javabean
	public String deleteStore(Integer id) {
		
		storesService.deleteStoresById(id);
		
		return "redirect:/stores/list";
	
	}
	
	@InitBinder
	public void initBinder(WebDataBinder binder) {
		binder.setDisallowedFields("photo");
	}

}
