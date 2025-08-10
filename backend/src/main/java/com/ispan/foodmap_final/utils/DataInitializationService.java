package com.ispan.foodmap_final.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import com.ispan.foodmap_final.model.Products;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.ProductsRespository;
import com.ispan.foodmap_final.repository.StoresRepository;

@Service
public class DataInitializationService implements ApplicationRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializationService.class);
    
    @Autowired
    private DataInitializationConfig config;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private StoresRepository storesRepository;
    
    @Autowired
    private ProductsRespository productsRepository;
    
    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!config.isEnabled()) {
            logger.info("資料初始化功能已停用");
            return;
        }
        
        logger.info("開始執行資料初始化...");
        
        try {
            // 檢查是否需要初始化
            if (shouldInitializeData()) {
                initializeStoreData();
                initializeProductData();
                logger.info("資料初始化完成！");
            } else {
                logger.info("資料庫已有資料，跳過初始化");
            }
        } catch (Exception e) {
            logger.error("資料初始化失敗：", e);
        }
    }
    
    private boolean shouldInitializeData() { //檢查模式
        String mode = config.getMode();
        
        switch (mode.toLowerCase()) {
            case "always":
                return true;
            case "if-empty":
                // 檢查 stores 表是否為空，空的就會寫資料進去
                long storeCount = storesRepository.count();
                return storeCount == 0; //如果storeCount為空，就會寫進去
            case "never":
            default:
                return false;
        }
    }
    
    private void initializeStoreData() throws IOException {
        logger.info("初始化 Store 資料...");
        
        // 方法1：使用 JPA Repository 直接建立物件
        createStoreTestData();
        
        // 方法2：也可以執行 SQL 腳本（如果需要的話）
        // executeSqlScript("sql/store-test-data.sql");
    }
    
    private void initializeProductData() throws IOException {
        logger.info("初始化 Product 資料...");
        
        // 方法1：使用 JPA Repository 直接建立物件
        createProductTestData();
        
        // 方法2：也可以執行 SQL 腳本（如果需要的話）
        // executeSqlScript("sql/product-test-data.sql");
    }
    
    private void createStoreTestData() {
        // 清理現有資料（如果是 always 模式）
        if ("always".equals(config.getMode())) {
            productsRepository.deleteAll();//如果是 always就清掉
            storesRepository.deleteAll();
        }
        
        // 建立測試店家
        Stores store1 = new Stores();
        store1.setName("阿明餐廳");
        store1.setDescription("傳統台菜餐廳，提供美味的家常菜");
        store1.setAddress("台北市中正區中山南路1號");
        store1.setPhone("02-23456789");
        store1.setOpeningTime(LocalTime.of(11, 0));
        store1.setClosingTime(LocalTime.of(21, 0));
        store1.setDayOff("星期一");
        storesRepository.save(store1);
        
        Stores store2 = new Stores();
        store2.setName("星巴克咖啡");
        store2.setDescription("國際連鎖咖啡品牌");
        store2.setAddress("台北市信義區信義路五段7號");
        store2.setPhone("02-27012345");
        store2.setOpeningTime(LocalTime.of(7, 0));
        store2.setClosingTime(LocalTime.of(22, 0));
        store2.setDayOff("");
        storesRepository.save(store2);
        
        Stores store3 = new Stores();
        store3.setName("50嵐");
        store3.setDescription("手搖飲料專賣店");
        store3.setAddress("台北市大安區忠孝東路四段181號");
        store3.setPhone("02-27717890");
        store3.setOpeningTime(LocalTime.of(10, 0));
        store3.setClosingTime(LocalTime.of(23, 0));
        store3.setDayOff("");
        storesRepository.save(store3);
        
        Stores store4 = new Stores();
        store4.setName("吳寶春麵包店");
        store4.setDescription("獲獎麵包師傅的精緻麵包");
        store4.setAddress("高雄市前金區中正四路261號");
        store4.setPhone("07-2015566");
        store4.setOpeningTime(LocalTime.of(8, 0));
        store4.setClosingTime(LocalTime.of(21, 0));
        store4.setDayOff("星期二");
        storesRepository.save(store4);
        
        Stores store5 = new Stores();
        store5.setName("逢甲夜市臭豆腐");
        store5.setDescription("台中知名夜市小吃");
        store5.setAddress("台中市西屯區文華路逢甲夜市內");
        store5.setPhone("04-24511234");
        store5.setOpeningTime(LocalTime.of(17, 0));
        store5.setClosingTime(LocalTime.of(2, 0));
        store5.setDayOff("");
        storesRepository.save(store5);
        
        logger.info("已建立 {} 筆 Store 測試資料", 5);
    }
    
    private void createProductTestData() {
        // 取得已建立的店家
        List<Stores> stores = storesRepository.findAll();
        if (stores.isEmpty()) {
            logger.warn("找不到店家資料，無法建立商品測試資料");
            return;
        }
        
        // 為每個店家建立商品
        for (Stores store : stores) {
            createProductsForStore(store);
        }
        
        logger.info("已建立 Product 測試資料");
    }
    
    private void createProductsForStore(Stores store) {
        switch (store.getName()) {
            case "阿明餐廳":
                createProduct("宮保雞丁", store, "經典川菜，香辣下飯", 280);
                createProduct("麻婆豆腐", store, "四川傳統家常菜", 220);
                createProduct("酸辣湯", store, "開胃湯品", 120);
                createProduct("白飯", store, "香Q白米飯", 30);
                break;
                
            case "星巴克咖啡":
                createProduct("美式咖啡", store, "經典黑咖啡，香醇濃郁", 110);
                createProduct("拿鐵咖啡", store, "濃縮咖啡加蒸奶", 140);
                createProduct("焦糖瑪奇朵", store, "甜美焦糖風味", 160);
                createProduct("藍莓馬芬", store, "新鮮藍莓製作", 90);
                break;
                
            case "50嵐":
                createProduct("珍珠奶茶", store, "經典手搖飲料", 60);
                createProduct("茉香綠茶", store, "清香茉莉花茶", 35);
                createProduct("檸檬蜂蜜", store, "酸甜檸檬蜂蜜茶", 50);
                createProduct("布丁奶茶", store, "加料奶茶系列", 70);
                break;
                
            case "吳寶春麵包店":
                createProduct("荔枝玫瑰麵包", store, "獲獎創意麵包", 180);
                createProduct("紅豆吐司", store, "傳統紅豆口味", 120);
                createProduct("奶油可頌", store, "法式酥脆可頌", 80);
                createProduct("咖啡麵包", store, "濃郁咖啡香味", 100);
                break;
                
            case "逢甲夜市臭豆腐":
                createProduct("炸臭豆腐", store, "台灣經典小吃", 60);
                createProduct("蚵仔煎", store, "新鮮蚵仔製作", 80);
                createProduct("滷肉飯", store, "傳統台式滷肉飯", 50);
                createProduct("四神湯", store, "養生湯品", 70);
                break;
        }
    }
    
    private void createProduct(String name, Stores store, String description, Integer price) {
        Products product = new Products();
        product.setName(name);
        product.setStores(store);
        product.setDescription(description);
        product.setPrice(price);
        product.setAvailable(true);
        productsRepository.save(product);
    }
    
    // 如果需要執行 SQL 腳本的方法
    private void executeSqlScript(String scriptPath) throws IOException {
        ClassPathResource resource = new ClassPathResource(scriptPath);
        if (resource.exists()) {
            String script = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            
            // 分割 SQL 語句並執行
            String[] statements = script.split(";");
            for (String statement : statements) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                    try {
                        jdbcTemplate.execute(trimmed);
                    } catch (Exception e) {
                        logger.warn("執行 SQL 語句失敗: {}, 錯誤: {}", trimmed, e.getMessage());
                    }
                }
            }
            logger.info("已執行 SQL 腳本: {}", scriptPath);
        } else {
            logger.warn("找不到 SQL 腳本: {}", scriptPath);
        }
    }
}
