<template>
    <div class="container my-5">
        <div class="d-flex align-items-center mb-4">
            <i class="bi bi-card-checklist me-3" style="font-size: 2.5rem; color: var(--bs-primary);"></i>
            <h1 class="h2 mb-0">美味菜單管理</h1>
    </div>

    <div class="mt-5">
        <div class="d-flex align-items-center mb-3">
            <i class="bi bi-table me-2" style="font-size: 1.5rem; color: var(--bs-secondary);"></i>
            <h3 class="h4 mb-0">現有菜單列表</h3>
        </div>
    <ProductsCategory 
            :categories="categories"
            v-model="selectedCategory"/>
        <div class="table-responsive">
            <table class="table table-hover table-striped align-middle">
                    <thead class="table-light">
                        <tr>
                        <th scope="col">#</th>
                        <th scope="col">菜單名稱</th>
                        <th scope="col">所屬店家</th>
                        <th scope="col">描述</th>
                        <th scope="col" class="text-end">價格</th>
                        <th scope="col" class="text-center">操作</th>
                        </tr>
                    </thead>
                <tbody>
                    <tr v-if="isLoading">
                        <td colspan="6" class="text-center p-4">
                            <div class="spinner-border text-primary" role="status">
                            <span class="visually-hidden">Loading...</span>
                            </div>
                            <p class="mt-2 text-muted">正在載入菜單...</p>
                        </td>
                    </tr>
                    <tr v-else-if="products.length === 0">
                        <td colspan="6" class="text-center p-4 text-muted">
                            <i class="bi bi-cup-straw fs-4"></i>
                            <p class="mt-2 mb-0">目前沒有任何菜單項目</p>
                        </td>
                    </tr>
                    <tr v-for="(product, index) in products" :key="product.id">
                        <th scope="row">{{ index + 1 }}</th>
                        <td><strong>{{ product.name }}</strong></td>
                        <td>{{ product.stores || 'N/A' }}</td>
                        <td class="text-muted">{{ product.description || '-' }}</td>
                        <td class="text-end fw-bold">${{ product.price }}</td>
                        <td class="text-center">
                            <button class="btn btn-outline-primary btn-sm me-2">
                            <i class="bi bi-pencil-square"></i> 編輯
                            </button>
                            <button class="btn btn-outline-danger btn-sm">
                            <i class="bi bi-trash"></i> 刪除
                            </button>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>
    </div>
    </div>
</template>

<script>
import axios from '@/plugins/axios';
import ProductsCategory from '@/components/products/ProductsCategory.vue'

export default {
    components: {
    ProductsCategory,
    },
    data() {
        return {
        products: [],
        newProduct: { name: "", description: "", price: null },
        categories:[],
        selectedCategory: null,
        errorMessage: "",
        isLoading: false, // 新增一個載入狀態，提升使用者體驗
        };
    },
    watch: { // 4. 監聽 selectedCategory 的變化
    // 當子元件更新了 selectedCategory 的值，這個 watch 就會被觸發
    selectedCategory(newCategory, oldCategory) {
      // 避免初始載入時重複呼叫
        if (newCategory !== oldCategory) {
        this.getProducts();
        }
    }
},

methods: {
    async getProducts() {
    this.isLoading = true; // 開始載入
    this.errorMessage = "";
        try {
            let apiUrl = "";
        if (this.selectedCategory) {
            apiUrl = `/api/product-categories/GET/product-categories/${this.selectedCategory}`;
        }else{
            apiUrl = "/api/products";
        }
        const res = await axios.get(apiUrl);
        console.log(`從 API (${apiUrl}) 收到的產品資料:`, res.data);
        this.products = res.data;
        }catch(error) {
            console.error("載入菜單失敗:", error);
            this.errorMessage = "載入菜單失敗，請稍後再試。";
        }finally{
            this.isLoading = false; // 結束載入
            }
    },

async getCategories() {
    try {
        const res = await axios.get("/api/product-categories");
        this.categories = res.data;
        console.log('分類'+this.categories);
    } catch (error) {
        console.error("載入類別失敗:", error);
        this.errorMessage = "無法載入商品類別。";
        }
    },
},

mounted() {
    this.getProducts();
    this.getCategories();
    },
};
</script>

<style>
/* 載入 Bootstrap 圖示 */
@import "https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css";
@import "https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css";

/* 可選：增加一些全局樣式調整 */
body {
    background-color: #f8f9fa;
}
</style>