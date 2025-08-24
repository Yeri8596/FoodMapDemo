<template>
    <div>
        <h1 class="h2">總覽</h1>
        <p class="text-muted">歡迎回來！這裡是您今日的店家營運狀況摘要。</p>

        <div class="row g-4 mt-4">
            <div class="col-md-6 col-lg-3">
                <div class="card h-100">
                <div class="card-body text-center">
                    <i class="bi bi-cash-coin fs-1 text-success"></i>
                    <h6 class="card-title text-muted mt-3">今日營業額</h6>
                    <p class="card-text fs-4 fw-bold">NT$ {{ summary.revenue }}</p>
                </div>
                </div>
            </div>
        <div class="col-md-6 col-lg-3">
            <div class="card h-100">
                <div class="card-body text-center">
                    <i class="bi bi-receipt fs-1 text-primary"></i>
                    <h6 class="card-title text-muted mt-3">今日訂單數</h6>
                    <p class="card-text fs-4 fw-bold">{{ summary.orders }}</p>
                </div>
            </div>
        </div>
        <div class="col-md-6 col-lg-3">
            <div class="card h-100 bg-warning bg-opacity-10 border-warning">
                <div class="card-body text-center">
                    <i class="bi bi-bell-fill fs-1 text-warning"></i>
                    <h6 class="card-title text-muted mt-3">待處理訂單</h6>
                    <p class="card-text fs-4 fw-bold">{{ summary.pendingOrders }}</p>
                </div>
            </div>
        </div>
        <div class="col-md-6 col-lg-3">
            <div class="card h-100">
                <div class="card-body text-center">
                    <i class="bi bi-star-half fs-1 text-info"></i>
                    <h6 class="card-title text-muted mt-3">平均顧客評價</h6>
                    <p class="card-text fs-4 fw-bold">{{ summary.rating }} ★</p>
                </div>
            </div>
        </div>
        </div>

        <div class="row g-4 mt-4">
        <div class="col-lg-4">
            <div class="card">
            <div class="card-header"><h5 class="mb-0">快速操作</h5></div>
            <div class="list-group list-group-flush">

                <button type="button" class="list-group-item list-group-item-action" @click="openAddProductModal">
                    <i class="bi bi-plus-lg me-2"></i> 新增菜單項目
                </button>

                <Modal :show="isAddModalVisible" @close="closeAddProductModal">
                    <template #header>
                        <h5 class="modal-title">新增菜單項目</h5>
                    </template>
                    <template #body>
                        <AddProductForm
                            ref="addProductForm"
                            :categories="productCategories"
                            @product-added="handleAddProduct"
                        />
                        </template>
                        <template #footer>
                        <button type="button" class="btn btn-secondary" @click="openAddProductModal = false">取消</button>
                        <button type="button" class="btn btn-primary" @click="submitAddForm">確認新增</button>
                    </template>
                </Modal>
                
                <a href="#" class="list-group-item list-group-item-action">
                <i class="bi bi-power me-2"></i> 暫停線上營業
                </a>
                <a href="#" class="list-group-item list-group-item-action">
                <i class="bi bi-chat-dots me-2"></i> 回覆顧客評論
                </a>
            </div>
            </div>
        </div>
        <div class="col-lg-8">
            <div class="card">
            <div class="card-header"><h5 class="mb-0">近 7 日銷售趨勢</h5></div>
            <div class="card-body">
                <p class="text-center text-muted py-5">圖表顯示區塊</p>
            </div>
            </div>
        </div>
        </div>
    </div>
</template>

<script>
import axios from '@/plugins/axios';
import Swal from 'sweetalert2';
import Modal from '@/components/Modal.vue'; // 通用 Modal 元件
import AddProductForm from '@/components/products/AddProductForm.vue';



export default {

name: 'DashboardHome',
components: {
        Modal,
        AddProductForm,
},

data() {
    return {
        // 資料從後端 API 獲取
    summary: {
        revenue: 0,
        orders: 0,
        pendingOrders: 0,
        rating: 4.8,
    },
    isAddModalVisible: false,
    productCategories: [], 
    isLoading: true,
    };
},

mounted() {
    this.fetchDashboardData();
    this.getProductCategories();
},

methods: {

async fetchDashboardData() {
        this.isLoading = true; // 開始讀取
        try {
            const response = await axios.get("/api/stores/dashboard"); //之後這裡要改，等寫完過濾器後要改控制跟邏輯，先暫時寫死了
            this.summary = response.data;
        } catch (error) {
            console.error("載入總覽數據失敗:", error);
            Swal.fire('錯誤', '無法載入總覽數據，請稍後再試。', 'error');
        } finally {
            this.isLoading = false; // 結束讀取
        }
    },

openAddProductModal() {
    this.isAddModalVisible = true;
},

closeAddProductModal() {
    this.isAddModalVisible = false;
},

submitAddForm() {
    if (this.$refs.addProductForm) {
        this.$refs.addProductForm.submitForm();
    }
},

async getProductCategories() {
    try {
        const res = await axios.get("/api/product-categories");
        this.productCategories = res.data;
    } catch (error) {
        console.error("載入產品類別失敗:", error);
        Swal.fire('錯誤', '無法載入產品類別，新增功能可能無法正常使用。', 'error');
    }
},

handleAddProduct() {
    this.closeAddProductModal();
    Swal.fire({
        icon: 'success',
        title: '新增成功！',
        text: '新的菜單項目已成功建立。',
        timer: 1500,
        showConfirmButton: false,
        });
        }
    }
}
</script>