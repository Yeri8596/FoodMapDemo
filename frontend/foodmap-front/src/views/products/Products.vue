<template>
    <div class="container my-5">
        <div class="d-flex align-items-center mb-4">
            <i class="bi bi-card-checklist me-3" style="font-size: 2.5rem; color: var(--bs-primary);"></i>
            <h1 class="h2 mb-0">美味菜單管理</h1>
        </div>
        <!-- 新增菜單 -->
        <div class="mt-5">
            <div class="d-flex align-items-center mb-3">
                <i class="bi bi-table me-2" style="font-size: 1.5rem; color: var(--bs-secondary);"></i>
                <h3 class="h4 mb-0">現有菜單列表</h3>
                <button style="margin: 50px;" class="btn btn-primary btn-lg" @click="isAddModalVisible = true">
                    <i class="bi bi-plus-lg me-2"></i> 新增菜單
                </button>
            </div>
            <Modal :show="isAddModalVisible" @close="isAddModalVisible = false">
                <template #header>
                    <h5 class="modal-title">新增菜單項目</h5>
                </template>
                <template #body>
                    <AddProductForm ref="addProductForm" :categories="categories" @product-added="handleAddProduct" />
                </template>
                <template #footer>
                    <button type="button" class="btn btn-secondary" @click="isAddModalVisible = false">取消</button>
                    <button type="button" class="btn btn-primary" @click="submitAddForm">確認新增</button>
                </template>
            </Modal>

            <!-- 編輯菜單 -->
            <Modal :show="isEditModalVisible" @close="closeEditModal">
                <template #header>
                    <h5 class="modal-title">編輯菜單項目</h5>
                </template>
                <template #body>
                    <EditProductForm v-if="productToEdit" ref="editProductForm" :categories="categories"
                        :initial-data="productToEdit" @product-updated="handleUpdateProduct" />
                </template>
                <template #footer>
                    <button type="button" class="btn btn-secondary" @click="closeEditModal">取消</button>
                    <button type="button" class="btn btn-primary" @click="submitEditForm">儲存更新</button>
                </template>
            </Modal>


            <div class="row gx-3 gy-2 align-items-end mb-4">
                <!-- 類別選單 -->
                <div class="col-md-3">
                    <ProductsCategory :categories="categories" v-model="selectedCategory" />
                </div>
                <!-- 關鍵字搜尋 -->
                <div class="col-md-9">
                    <form @submit.prevent="getProducts">
                        <div class="input-group align-items-stretch">
                            <input style="border-radius: 6px;" type="text" class="form-control me-2"
                                placeholder="輸入商品名稱、介紹等關鍵字..." v-model="searchKeyword" />
                            <button style="border-radius: 6px; margin-right: 7px;" type="submit"
                                class="btn btn-primary">
                                <i class="bi bi-search"></i>
                            </button>
                            <button style="border-radius: 6px;" type="button" class="btn btn-outline-secondary"
                                @click="clearSearch">
                                清除
                            </button>
                        </div>
                    </form>
                </div>
            </div>

            <div class="table-responsive">
                <table class="table table-hover table-striped align-middle">
                    <thead class="table-light">
                        <tr>
                            <th scope="col">產品ID</th>
                            <th scope="col">產品圖片</th>
                            <th scope="col">菜單名稱</th>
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
                            <td class="product-info-cell">
                                <div class="product-image-wrapper">
                                    <img :src="product.imageUrl
                                        ? product.imageUrl + (cacheBusters[product.id]
                                            ? (product.imageUrl.includes('?') ? '&' : '?') + 'v=' + cacheBusters[product.id]
                                            : '')
                                        : NoImage" :key="product.id + '-' + (cacheBusters[product.id] || 0)" :alt="product.imageUrl ? '產品照片' : '沒有圖片'"
                                        :class="['product-image', { 'contain-fit': !product.imageUrl }]" />
                                </div>
                            </td>
                            <td>
                                <div class="product-name">
                                    <strong>{{ product.name }}</strong>
                                </div>
                            </td>
                            <td class="text-muted">{{ product.description || '-' }}</td>
                            <td class="text-end fw-bold">${{ product.price }}</td>
                            <td class="text-center">
                                <button class="btn btn-outline-primary btn-sm me-2" @click="openEditModal(product)">
                                    <i class="bi bi-pencil-square"></i> 編輯
                                </button>
                                <button class="btn btn-outline-secondary btn-sm me-2"
                                    @click="setProductUnavailable(product)">
                                    <i class="bi bi-eye-slash"></i> 下架
                                </button>
                                <button class="btn btn-outline-danger btn-sm me-2"
                                    @click="confirmDeleteProduct(product)">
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
            categories: [],
            selectedCategory: null,
            errorMessage: "",
            isLoading: false, // 新增一個載入狀態，提升使用者體驗
            NoImage: NoImage, // 引入無圖片顯示的預設圖片
            isAddModalVisible: false, // 控制新增菜單的模態框顯示
            isEditModalVisible: false,
            productToEdit: null, // 存放當前正在編輯的產品資料
            searchKeyword: '',
            cacheBusters: {},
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
                    const trimmedKeyword = this.searchKeyword.trim();
                    params.push(`keyword=${encodeURIComponent(this.searchKeyword.trim())}`);
                    console.log('搜尋關鍵字為：', trimmedKeyword);
                }

                // 5. 如果有任何查詢參數，就將它們用 '&' 組合起來並附加到 URL 後面
                if (params.length > 0) {
                    apiUrl += `?${params.join('&')}`;
                }

                // 發送最終組合好的請求
                console.log(`正在請求 API: ${apiUrl}`);
                const res = await axios.get(apiUrl);
                this.products = res.data;

            } catch (error) {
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

        async handleAddProduct(formData) {
            this.isLoading = true;
            this.errorMessage = "";
            try {
                const apiUrl = `/api/products/POST/products`;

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
                const productId = this.productToEdit.id;
                const apiUrl = `/api/products/PUT/products/${productId}`;

                await axios.put(apiUrl, formData)
                this.closeEditModal();
                this.cacheBusters[productId] = Date.now();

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
                text: "此商品將移至【已刪除產品】頁面",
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


        async setProductUnavailable(product) {
            if (!product || !product.id) return;

            // 二次確認
            const confirm = await Swal.fire({
                title: `確定要下架「${product.name}」嗎？`,
                text: "此商品將無法再被顧客看到。",
                icon: 'warning',
                showCancelButton: true,
                confirmButtonText: '下架',
                cancelButtonText: '取消',
                confirmButtonColor: '#d33',
                cancelButtonColor: '#6c757d',
            });

            if (confirm.isConfirmed) {
                try {
                    this.isLoading = true;
                    await axios.put(`/api/products/PUT/${product.id}/unavailability`);
                    await this.getProducts(); // 重新載入商品清單

                    Swal.fire({
                        icon: 'success',
                        title: '商品已下架',
                        timer: 1500,
                        showConfirmButton: false,
                    });
                } catch (error) {
                    console.error("下架失敗:", error);
                    Swal.fire({
                        icon: 'error',
                        title: '下架失敗',
                        text: error.response?.data?.message || '請稍後再試。',
                    });
                } finally {
                    this.isLoading = false;
                }
            }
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
    background-color: #f9fafc;
    color: #333;
}

/* 表格 */
.table-hover tbody tr:hover {
    background-color: #fef6e9;
    transition: background-color 0.2s ease-in-out;
}

.table td,
.table th {
    vertical-align: middle;
    padding: 1rem;
}

/* 商品圖片區域 */
.product-info-cell {
    display: flex;
    align-items: center;
    gap: 10px;
    min-height: 100px;
}

.product-image-wrapper {
    width: 80px;
    height: 80px;
    border-radius: 10px;
    overflow: hidden;
    border: 1px solid #e5e5e5;
    background-color: #fff;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
    transition: transform 0.3s ease;
    flex-shrink: 0;
}

.product-image-wrapper:hover {
    transform: scale(1.05);
}

.product-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.contain-fit {
    object-fit: contain !important;
    background-color: #fff;
}

/* 商品名稱 */
.product-name strong {
    font-size: 1rem;
    font-weight: 600;
    color: #2b2b2b;
    text-shadow: 0 1px 1px rgba(0, 0, 0, 0.04);
}

/* 按鈕 */
.btn {
    border-radius: 6px;
    transition: all 0.2s ease-in-out;
}

.btn-outline-primary:hover {
    background-color: #0d6efd;
    color: white;
}

.btn-outline-danger:hover {
    background-color: #dc3545;
    color: white;
}

/* 搜尋區塊 spacing 統一 */
form input.form-control {
    height: 42px;
    font-size: 0.95rem;
}

form .btn {
    height: 42px;
}


/* 空資料提示 */
.table tbody tr td.text-muted {
    font-size: 1rem;
    padding: 2rem;
    color: #999;
}

/* Spinner 美化 */
.spinner-border {
    width: 2rem;
    height: 2rem;
}

.text-muted p {
    margin: 0.5rem 0 0;
    font-size: 0.95rem;
}

.input-group .btn {
    white-space: nowrap;
    font-size: 0.9rem;
    padding: 0 14px;
    height: 42px;
    display: flex;
    align-items: center;
    border-radius: 0;
}

.input-group .form-control {
    height: 42px;
    font-size: 0.95rem;
}

.product-filter-select {
    height: 42px !important;
    font-size: 0.95rem;
}
</style>