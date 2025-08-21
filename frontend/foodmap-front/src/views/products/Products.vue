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
            <button  style="margin: 50px;" class="btn btn-primary btn-lg" @click="isAddModalVisible = true">
                <i class="bi bi-plus-lg me-2"></i> 新增菜單
            </button>
        </div>
    <Modal :show="isAddModalVisible" @close="isAddModalVisible = false">
        <template #header>
            <h5 class="modal-title">新增菜單項目</h5>
        </template>
        <template #body>
            <AddProductForm
                ref="addProductForm"
                :categories="categories"
                @product-added="handleAddProduct"
            />
            </template>
            <template #footer>
            <button type="button" class="btn btn-secondary" @click="isAddModalVisible = false">取消</button>
            <button type="button" class="btn btn-primary" @click="submitAddForm">確認新增</button>
        </template>
    </Modal>

    <Modal :show="isEditModalVisible" @close="closeEditModal">
        <template #header>
            <h5 class="modal-title">編輯菜單項目</h5>
        </template>
        <template #body>
            <EditProductForm 
                v-if="productToEdit"
                ref="editProductForm"
                :categories="categories"
                :initial-data="productToEdit"
                @product-updated="handleUpdateProduct"
            />
        </template>
        <template #footer>
            <button type="button" class="btn btn-secondary" @click="closeEditModal">取消</button>
            <button type="button" class="btn btn-primary" @click="submitEditForm">儲存更新</button>
        </template>
    </Modal>


    <div class="row g-3 mb-4 align-items-end">
        <div class="col-md-4">
            <ProductsCategory 
                :categories="categories"
                v-model="selectedCategory"/>
        </div>
        <div class="col-md-8">
            <form @submit.prevent="getStores" class="d-flex">
                <input 
                    type="text" 
                    class="form-control me-2" 
                    placeholder="輸入店家名稱、介紹等關鍵字..."
                    v-model="searchKeyword">
                <button type="submit" class="btn btn-primary me-2">
                    <i class="bi bi-search"></i>
                </button>
                <button type="button" class="btn btn-outline-secondary" @click="clearSearch">
                    清除
                </button>
            </form>
        </div>
    </div>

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
                        <td>
                            <img v-if="product.imageUrl" :src="product.imageUrl" alt="產品照片" style="max-width:80px; border-radius:8px; margin-right: 10px; max-height: 70px;" />
                            <span v-else class="text-muted"><img :src="NoImage" style="max-width:80px; border-radius:8px; margin-right: 10px; max-height: 70px;" alt="沒有圖片"></span>
                            <strong>{{ product.name }}</strong>
                        </td>
                        <td>{{ product.storesName|| 'N/A' }}</td>
                        <td class="text-muted">{{ product.description || '-' }}</td>
                        <td class="text-end fw-bold">${{ product.price }}</td>
                        <td class="text-center">
                            <button class="btn btn-outline-primary btn-sm me-2" @click="openEditModal(product)">
                                <i class="bi bi-pencil-square"></i> 編輯
                            </button>
                            <button class="btn btn-outline-danger btn-sm" @click="confirmDeleteProduct(product)">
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
import 'sweetalert2/dist/sweetalert2.min.css';
import Swal from 'sweetalert2';
import NoImage from '@/assets/images/no_image_logo.png';
import Modal from '@/components/Modal.vue';
import AddProductForm from '@/components/products/AddProductForm.vue';
import EditProductForm from '@/components/products/EditProductForm.vue';

export default {
    components: {
        ProductsCategory,
        Modal,
        AddProductForm,
        EditProductForm,
    },
    data() {
        return {
        products: [],
        categories:[],
        selectedCategory: null,
        errorMessage: "",
        isLoading: false, // 新增一個載入狀態，提升使用者體驗
        NoImage:NoImage, // 引入無圖片顯示的預設圖片
        isAddModalVisible: false, // 控制新增菜單的模態框顯示
        isEditModalVisible: false, 
        productToEdit: null, // 存放當前正在編輯的產品資料
        searchKeyword: '',
        };
    },
    watch: { // 監聽 selectedCategory 的變化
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
    this.isLoading = true;
    this.errorMessage = "";
    try {
        // 1. 基本的 API 路徑
        let apiUrl = "/api/products";

        // 2. 建立一個陣列來存放所有的查詢參數
        const params = [];

        // 3. 檢查是否有選擇類別，如果有，就加入參數陣列
        if (this.selectedCategory) {
            params.push(`categoryId=${this.selectedCategory}`);
        }

        // 4. 檢查是否有輸入關鍵字，如果有，就加入參數陣列
        //    encodeURIComponent 可以確保特殊字元 (如空格) 被正確編碼
        if (this.searchKeyword && this.searchKeyword.trim() !== '') {
            params.push(`keyword=${encodeURIComponent(this.searchKeyword.trim())}`);
            console.log();
        }
        
        // 5. 如果有任何查詢參數，就將它們用 '&' 組合起來並附加到 URL 後面
        if (params.length > 0) {
            apiUrl += `?${params.join('&')}`;
        }
        
        // 發送最終組合好的請求
        console.log(`正在請求 API: ${apiUrl}`);
        const res = await axios.get(apiUrl);
        this.products = res.data;

    } catch(error) {
        console.error("載入菜單失敗:", error);
        this.errorMessage = "載入菜單失敗，請稍後再試。";
    } finally {
        this.isLoading = false;
    }
},

async getCategories() {
    try {
        const res = await axios.get("/api/product-categories"); // TODO: 確認路徑
        this.categories = res.data;
    } catch (error) {
        console.error("載入類別失敗:", error);
        this.errorMessage = "無法載入商品類別。";
    }
},
    // [新增] 控制 Modal 的方法
openAddModal() {
    this.isAddModalVisible = true;
},

closeAddModal() {
    this.isAddModalVisible = false;
},

closeEditModal() {
    this.isEditModalVisible = false;
    this.productToEdit = null;
},
        
    // [新增] 觸發子元件提交的方法
submitAddForm() {
    if (this.$refs.addProductForm) {
        this.$refs.addProductForm.submitForm();
        }
    },

submitEditForm() {
    if (this.$refs.editProductForm) {
        this.$refs.editProductForm.submitForm();
    }
},

        // [新增] 處理新增 API 呼叫的方法
async handleAddProduct(formData) {
    this.isLoading = true;
    this.errorMessage = "";
    try {
        // TODO: 請確認「新增商品」的後端 API 路徑
        const apiUrl = `/api/products/POST/products/${storeId}`;

        await axios.post(apiUrl, formData, {
            headers: { 'Content-Type': 'multipart/form-data' },
        });

        this.closeAddModal();
        await this.getProducts();

            Swal.fire({
            icon: 'success',
            title: '新增成功！',
            timer: 1500,
            showConfirmButton: false,
            });

        } catch (error) {
        console.error("新增菜單失敗:", error);
            Swal.fire({
            icon: 'error',
            title: '新增失敗',
            text: error.response?.data?.message || '請稍後再試。',
            });
        } finally {
            this.isLoading = false;
        }
    },

async openEditModal(product) {
    this.errorMessage = "";
        try {
            // TODO: 請確認您「獲取單筆產品詳細資料」的 API 路徑
            const response = await axios.get(`/api/products/GET/products/${product.id}`);
                
            // 將從 API 獲取到的「完整」產品資料存起來
            this.productToEdit = response.data;
                
            // 資料準備好後，再打開 Modal
            this.isEditModalVisible = true;

            } catch (error) {
                console.error("獲取產品詳細資料失敗:", error);
                this.errorMessage = "無法獲取產品詳細資料。";
            }
        },

async handleUpdateProduct(formData) {
    this.isLoading = true;
    try {
        // TODO: 請確認您「更新/修改產品」的後端 API 路徑 (通常是 PUT /api/products/{id})
        const productId = this.productToEdit.id;
        const apiUrl = `/api/products/PUT/products/${productId}`;

    await axios.put(apiUrl, formData)
                
    this.closeEditModal();

    await this.getProducts();

        Swal.fire({
        icon: 'success',
        title: '更新成功！',
        timer: 1500,
        showConfirmButton: false,
    });

    } catch (error) {
        console.error("更新菜單失敗:", error);
            
        Swal.fire({
        icon: 'error',
        title: '更新失敗',
        text: error.response?.data?.message || '請稍後再試。',
    });

    } finally {
        this.isLoading = false;
    }
},

async confirmDeleteProduct(product) {
            if (!product) return; // 安全檢查

            // 1. 使用 SweetAlert2 跳出確認視窗
            Swal.fire({
                title: `您確定要刪除菜單「${product.name}」嗎？`,
                text: "這個操作將無法復原！",
                icon: 'warning',
                showCancelButton: true,
                confirmButtonColor: '#d33',
                cancelButtonColor: '#6c757d',
                confirmButtonText: '是的，刪除它！',
                cancelButtonText: '取消'
            }).then(async (result) => {
                // 2. 只有在使用者點擊「確認刪除」按鈕時，才執行後續的刪除邏輯
                if (result.isConfirmed) {
                    this.isLoading = true;
                    this.errorMessage = "";
                    try {
                        // 從傳入的 product 物件中取得 ID
                        const productId = product.id;
                        const productName = product.name; // 先把名字存起來，用於成功訊息

                        // TODO: 請確認您「刪除產品」的後端 API 路徑
                        // 標準的 RESTful API 通常是 DELETE /api/products/{id}
                        const apiUrl = `/api/products/DELETE/products/${productId}`;

                        // 3. 發送 axios.delete 請求
                        await axios.delete(apiUrl);
                        
                        // 4. 刪除成功後，刷新列表
                        await this.getProducts();
                        
                        // 5. 顯示刪除成功的提示
                        Swal.fire(
                            '已刪除！',
                            `菜單項目「${productName}」已被成功刪除。`,
                            'success'
                        )
                    } catch (error) {
                        console.error("刪除菜單失敗:", error);
                        Swal.fire(
                            '刪除失敗！',
                            error.response?.data?.message || '請稍後再試。',
                            'error'
                        );
                    } finally {
                        this.isLoading = false;
                    }
                }
            })
        },
    





clearSearch() {
            this.searchKeyword = '';
            this.getProducts();
        }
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