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
	
	private static final List<String> contentTypes =Arrays.asList("image/png","image/jpeg","image/gif");

	
	@Autowired
	private StoresService storesService;
	
	@GetMapping("/store/list")
	public List<Stores> searchStores(@RequestParam String keyword,Model model) {
        List<Stores> stores = storesService.searchStoresByKeyword(keyword);
        model.addAttribute("storesList", stores);
        
        return null;//這裡晚點要改，做一個HTML
    }
	
	
	@GetMapping("/store/add")
	public String addStore() {
	    return "stores/addStoreView";
	    
	}
	
	@PostMapping("/store/addPost")
	public String addStorePost(String name, String description, String address, String phone,
			MultipartFile photo,LocalTime openingTime, LocalTime closingTime,List<String> dayOff,Model model) throws IOException {

		
		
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
