package com.ispan.foodmap_final.controller;

import java.io.IOException;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.service.StoresService;



	
@Controller
public class StoresController {
	
	 private final List<String> contentTypes;
	
	@Autowired
	private StoresService storesService;
	
	public StoresController(StoresService storesService) {
        this.storesService = storesService;
        this.contentTypes = Arrays.asList("image/png", "image/jpeg", "image/gif");
    }

	
	@GetMapping("/store/list")
	public String listStores(@RequestParam(required = false) String keyword, Model model) {
	    List<Stores> stores; 
        if (keyword != null && !keyword.trim().isEmpty()) {
            stores = storesService.searchStoresByKeyword(keyword);
        } else {
        	
            stores = storesService.findAllStores(); 

       }

        model.addAttribute("storesList", stores);
        model.addAttribute("currentKeyword", keyword); // 將當前查詢的關鍵字也傳遞給模板，方便在搜尋框中顯示
        return "stores/storeListView"; // 
    }

	
	@GetMapping("/store/add")
	public String addStore() {
	    return "stores/addStoreView";
	    
	}
	
	@PostMapping("/store/addPost")
	public String addStorePost(String name, String description, String address, String phone,
			MultipartFile photo,LocalTime openingTime, LocalTime closingTime,@RequestParam List<String> dayOff,Model model) throws IOException {

		
		
		 String photoContentType = photo.getContentType();
		 System.out.println("photoContentType:"+ photoContentType);

		   byte[] photoBytes = null;

		    if(contentTypes.contains(photoContentType)) {
		        photoBytes = photo.getBytes();
		    } else {
		        model.addAttribute("contentTypeError", "檔案形式不正確，請使用 png, jpeg, gif");
		        return "stores/addStoreView";
		    }

		    storesService.addStore(name, description, address, phone, openingTime, closingTime, dayOff, photoBytes);

		    model.addAttribute("uploadOK", "店家資料新增成功!");
		 
		return "stores/addStoreView";

		
	}

	
}
