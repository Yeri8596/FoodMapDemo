package com.ispan.foodmap_final.controller;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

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
import com.ispan.foodmap_final.model.Products;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.StoresRepository;
import com.ispan.foodmap_final.service.ProductsService;

@Controller
public class ProductsController {
	
	
	private final List<String> contentTypes;

    
    @Autowired 
    private ProductsService productsService;
    
    private StoresRepository storesRepo;
    
	public ProductsController(ProductsService productsService) {
		this.productsService=productsService;
		this.contentTypes = Arrays.asList("image/png", "image/jpeg", "image/gif");
	
	}
	
	@GetMapping("/products/list")
	public String listProducts(@RequestParam(required = false) String keyword, Model model) {
		List<Products> products;
		
		if(keyword != null && keyword.trim().isEmpty()) {
			products = productsService.searchProductsByKeyword(keyword);
		}else {
			products = productsService.findAllProducts();
		}
		
		model.addAttribute("productsList",products);
		model.addAttribute("currentKeyword",keyword);
		
		return "products/productListView";
	}
	
	@GetMapping("/products/photo/{productId}") // 顯示商品照片
	public ResponseEntity<byte[]> showProductsPhoto(@PathVariable Integer productId) {

		Optional<Products> productOp = productsService.findProductsById(productId);

		if (productOp.isPresent()) {

			byte[] image = productOp.get().getImage();
			if (image != null && image.length > 0) {
				
				HttpHeaders httpHeaders = new HttpHeaders();
				try {
					String fileType = URLConnection.guessContentTypeFromStream(new ByteArrayInputStream(image));
					if (fileType == null) {
						fileType = "image/jpeg"; // fallback 預設類型
					}
					httpHeaders.setContentType(MediaType.parseMediaType(fileType));
					httpHeaders.setContentLength(image.length);
				} catch (IOException e) {
					e.printStackTrace();
				}
				return new ResponseEntity<>(image, httpHeaders, HttpStatus.OK);
			}
		}
		return ResponseEntity.notFound().build();
	}

//	@GetMapping("/products/add")
//	public String addProduct() {
//		return "products/addProductView";
//
//	}
	
	@GetMapping("/products/addPost/{storeId}")
	public String showAddProductForm(@PathVariable Integer storeId, Model model) {
	    model.addAttribute("storeId", storeId);
	    model.addAttribute("product", new Products());
	    return "products/addProductView";
	}


	@PostMapping("/products/addPost/{storeId}")
	public String addProductPost(@ModelAttribute("product") Products product,
								@PathVariable Integer storeId,
								@RequestParam  MultipartFile image,
								Model model)throws IOException
			 {
		
		String imageContentType = image.getContentType();
		
		byte[] imageByte = null;	
		
		if(contentTypes.contains(imageContentType)) {
			
			imageByte=image.getBytes();
			product.setImage(imageByte);
			
		} else {
			
			model.addAttribute("contentTypeError", "檔案形式不正確，請使用 png, jpeg, gif");
			return "products/addProductView";
		}
		
		
		productsService.addProduct(storeId, product);
		System.out.println("Image size: " + product.getImage().length);
		model.addAttribute("uploadOK", "菜單新增成功!");
		return "";
		
	}
	@InitBinder
	public void initBinder(WebDataBinder binder) {
	    binder.setDisallowedFields("image");
	}
	
	
}
