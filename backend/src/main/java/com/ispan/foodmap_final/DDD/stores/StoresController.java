package com.ispan.foodmap_final.DDD.stores;

import java.io.IOException;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ssl.SslProperties.Bundles.Watch.File;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class StoresController {

	private final List<String> contentTypes;

	@Autowired
	private StoresService storesService;

	public StoresController(StoresService storesService) {
		this.storesService = storesService;
		this.contentTypes = Arrays.asList("image/png", "image/jpeg", "image/gif");
	}

	@GetMapping("/store/list") // 顯示所有店家&關鍵字查詢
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

	@GetMapping("/store/photo/{storeId}") // 顯示店家照片
	public ResponseEntity<byte[]> showStorePhoto(@PathVariable Integer storeId) {

		Optional<Stores> storeOptional = storesService.findStoresById(storeId);

		if (storeOptional.isPresent()) {

			Stores stores = storeOptional.get();
			byte[] photo = stores.getPhoto();

			if (photo != null && photo.length > 0) {

				HttpHeaders httpHeaders = new HttpHeaders();
				httpHeaders.setContentType(MediaType.IMAGE_JPEG);
				return new ResponseEntity<>(photo, httpHeaders, HttpStatus.OK);

			}

		}
		return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	}

	@GetMapping("/store/add")
	public String addStore() {
		return "stores/addStoreView";

	}

	@PostMapping("/store/addPost") // 新增店家
	public String addStorePost(String name, String description, String address, String phone, MultipartFile photo,
			LocalTime openingTime, LocalTime closingTime, @RequestParam List<String> dayOff, Model model)
			throws IOException {

		String photoContentType = photo.getContentType();
		System.out.println("photoContentType:" + photoContentType);

		byte[] photoBytes = null;// 宣告byte[] photoBytes並初始化為null，用於儲存照片原始位元組資料

		if (contentTypes.contains(photoContentType)) {
			photoBytes = photo.getBytes();
		} else {
			model.addAttribute("contentTypeError", "檔案形式不正確，請使用 png, jpeg, gif");
			return "stores/addStoreView";
		}

		storesService.addStore(name, description, address, phone, openingTime, closingTime, dayOff, photoBytes);

		model.addAttribute("uploadOK", "店家資料新增成功!");

		return "stores/addStoreView";

	}

	@GetMapping("/store/edit/{storeId}")
	public String updateStore(@PathVariable Integer storeId, Model model) {
		Optional<Stores> storesById = storesService.findStoresById(storeId);

		if (storesById.isPresent()) {// 如果有東西
			model.addAttribute("store", storesById.get());// 有此物件的話就get出來
		} else {
			model.addAttribute("errorMsg", "查無此資料，請再重試一次");
			return "stores/storeListView";

		}

		return "stores/storeUpdateView";
	}

	@PostMapping("/store/edit/{storeId}")
	public String handleUpdateStore(@PathVariable Integer storeId, 
									@ModelAttribute("store") Stores store,
									@RequestParam(value = "photo", required = false) MultipartFile photo,
									@RequestParam("holidays")List<String> holidays,
								Model model) {
		try {
			// 找到要更新的現有店家
			Optional<Stores> updateStore = storesService.findStoresById(storeId);

			if (updateStore.isEmpty()) {
				model.addAttribute("errorMsg", "找不到要更新的店家。");
				return "stores/storeUpdateView"; // 或重新導向到錯誤頁面
			}

			Stores stores = updateStore.get();

			// 將表單提交的欄位更新到現有店家
			stores.setName(store.getName());
			stores.setDescription(store.getDescription());
			stores.setAddress(store.getAddress());
			stores.setPhone(store.getPhone());
			stores.setOpeningTime(store.getOpeningTime());
			stores.setClosingTime(store.getClosingTime());
			stores.setDayOff(store.getDayOff()); // 假設 dayOff 已由 Thymeleaf 複選框綁定正確處理
			model.addAttribute("allHolidays", List.of("星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日", "全年無休", "固定假日"));

			// 處理照片上傳 (只有在提供了新照片時)
			if (photo != null && !photo.isEmpty()) {
				stores.setPhoto(photo.getBytes());
			} else {

			}
			// 儲存更新後的店家
			storesService.saveStore(stores);
			model.addAttribute("uploadOK", "店家資料更新成功！");
			return "redirect:/store/list";// 假設您的服務中有 save 或 update 方法

		} catch (Exception e) {
			model.addAttribute("errorMsg", "更新店家資料失敗：" + e.getMessage());
			e.printStackTrace();
			return "stores/storeUpdateView";
		}

	}

	@GetMapping("/store/photo/{id}")
	@ResponseBody
	public ResponseEntity<byte[]> getPhoto(@PathVariable Integer id) {
		Optional<Stores> storeop = storesService.findStoresById(id);
		if (storeop.isPresent() && storeop.get().getPhoto() != null) {
			byte[] photo = storeop.get().getPhoto();
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.IMAGE_PNG); // 或 IMAGE_PNG 依實際圖片格式
			return new ResponseEntity<>(photo, headers, HttpStatus.OK);
		} else {
			return ResponseEntity.notFound().build();
		}
	}

}
