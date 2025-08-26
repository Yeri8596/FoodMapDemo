<template>
    <div>
        <h1 class="h2">總覽</h1>
        <p class="text-muted">歡迎回來！這裡是您今日的店家營運狀況摘要。</p>

        <!-- 營業額 -->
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

            <!-- 訂單數 -->
            <div class="col-md-6 col-lg-3">
                <div class="card h-100">
                    <div class="card-body text-center">
                        <i class="bi bi-receipt fs-1 text-primary"></i>
                        <h6 class="card-title text-muted mt-3">今日訂單數</h6>
                        <p class="card-text fs-4 fw-bold">{{ summary.orders }}</p>
                    </div>
                </div>
            </div>

            <!-- 待處理訂單 -->
            <div class="col-md-6 col-lg-3">
                <div class="card h-100 bg-warning bg-opacity-10 border-warning">
                    <div class="card-body text-center">
                        <i class="bi bi-bell-fill fs-1 text-warning"></i>
                        <h6 class="card-title text-muted mt-3">待處理訂單</h6>
                        <p class="card-text fs-4 fw-bold">{{ summary.pendingOrders }}</p>
                    </div>
                </div>
            </div>

            <!-- 平均顧客評價 -->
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

            <!-- 左側快速操作 -->
            <div class="col-lg-4">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0">快速操作</h5>
                    </div>
                    <div class="list-group list-group-flush">
                        <button type="button" class="list-group-item list-group-item-action"
                            @click="openAddProductModal">
                            <i class="bi bi-plus-lg me-2"></i> 新增菜單項目
                        </button>

                        <Modal :show="isAddModalVisible" @close="closeAddProductModal">
                            <template #header>
                                <h5 class="modal-title">新增菜單項目</h5>
                            </template>
                            <template #body>
                                <AddProductForm ref="addProductForm" :categories="productCategories"
                                    @product-added="handleAddProduct" />
                            </template>
                            <template #footer>
                                <button type="button" class="btn btn-secondary"
                                    @click="openAddProductModal = false">取消</button>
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

            <!-- 右側銷售趨勢 -->
            <div class="col-lg-8">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0">近 7 日銷售趨勢</h5>
                    </div>
                    <div class="card-body">
                        <p class="text-center text-muted py-5">圖表顯示區塊</p>
                    </div>
                </div>
            </div>

        </div>
    </div>
</template>

<script>
import api from '@/plugins/axios'
import Swal from 'sweetalert2'
import Modal from '@/components/Modal.vue'
import AddProductForm from '@/components/products/AddProductForm.vue'

export default {
    name: 'DashboardHome',
    components: {
        Modal,
        AddProductForm,
    },

    data() {
        return {
            summary: {
                revenue: 0,
                orders: 0,
                pendingOrders: 0,
                rating: 0.0, // 初始為 0.0
            },
            isAddModalVisible: false,
            productCategories: [],
            isLoading: true,
        };
    },

    // 第一次進入會跑 mounted
    mounted() {
        this.initDashboard();
    },

    // 切頁回來（keep-alive）會跑 activated
    activated() {
        this.initDashboard();
    },

    methods: {
        // 把初始化流程整合
        async initDashboard() {
            await this.fetchDashboardData();
            await this.getAverageRating();
            await this.getProductCategories();
        },

        // 總覽數據
        async fetchDashboardData() {
            this.isLoading = true;
            try {
                const response = await api.get("/api/stores/dashboard");
                this.summary = { ...this.summary, ...response.data };
            } catch (error) {
                console.error("載入總覽數據失敗:", error);
                Swal.fire('錯誤', '無法載入總覽數據，請稍後再試。', 'error');
            } finally {
                this.isLoading = false;
            }
        },

        // 平均評分
        async getAverageRating() {
            try {
                const storeId = 1; // TODO: 之後改成登入店家的 ID
                const res = await api.get(`/api/reviews/store/${storeId}/average-rating`);

                // 支援兩種格式：純數字 or { success, data }
                if (typeof res.data === "number") {
                    this.summary.rating = res.data;
                } else if (res.data.success) {
                    this.summary.rating = res.data.data;
                } else {
                    this.summary.rating = 0.0;
                }
            } catch (err) {
                console.error("取得平均評分失敗", err);
                this.summary.rating = 0.0;
            }
        },

        // 產品分類
        async getProductCategories() {
            try {
                const res = await api.get("/api/product-categories");
                this.productCategories = res.data;
            } catch (error) {
                console.error("載入產品類別失敗:", error);
                Swal.fire('錯誤', '無法載入產品類別，新增功能可能無法正常使用。', 'error');
            }
        },

        // Modal 操作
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
