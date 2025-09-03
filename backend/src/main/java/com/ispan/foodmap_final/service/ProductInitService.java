package com.ispan.foodmap_final.service;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ispan.foodmap_final.model.Products;
import com.ispan.foodmap_final.repository.ProductsRespository;

import jakarta.annotation.PostConstruct;

@Service
public class ProductInitService {

	@Autowired
	private ProductsRespository productRepo;

	@Autowired
	private ResourceLoader resourceLoader;
	
	// 初始化 匯入JSON + 圖片
	@PostConstruct
	@Transactional
	public void initProductData() {
		if (productRepo.count() == 0) { // 避免重複寫入

			try {
				// 從 classpath 讀取 JSON 檔案(未加入檔案)
				Resource resource = resourceLoader.getResource("");
				InputStream inputStream = resource.getInputStream();

				// 使用 Jackson 轉換 JSON 檔案為 Java 物件列表
				ObjectMapper mapper = new ObjectMapper();
				List<Products> products = mapper.readValue(inputStream, new TypeReference<List<Products>>() {
				});
				
//				for (Products item:products) {
//					if(item.getImage()!=null) {
//						byte[] image = item.getImage();
//					}
//				}

				productRepo.saveAll(products);

				System.out.println("成功匯入" + products.size() + "幾筆商品資料");

			} catch (Exception e) {
				System.err.println("匯入商品資料時發生錯誤: " + e.getMessage());
			}

		}
	}
	
	// 更新現有資料的圖片
	@Transactional
	public void batchUpdateProductImages() {
		try {
			Resource resource = resourceLoader.getResource("");
			InputStream inputStream = resource.getInputStream();
			
			ObjectMapper mapper = new ObjectMapper();
			List<Products> imageUpdates = mapper.readValue(inputStream, new TypeReference<List<Products>>() {});
			System.out.println("開始批次更新:" + imageUpdates.size()+ "筆商品圖片...");
			
			for (Products item:imageUpdates) {
				Optional<Products> opProduct = productRepo.findById(item.getId());
				
				if(opProduct.isPresent()) {
					Products product = opProduct.get();
					product.setImage(item.getImage());
					productRepo.save(product);
				}else { 
					System.out.println("找不到ID為" + item.getId() + "的商品，跳過更新");
				}
			}
			
			System.out.println("批次完成更新");
			
		} catch (Exception e) {
			System.err.println("讀取圖片資料時發生錯誤: " + e.getMessage());
		}
	}

}
