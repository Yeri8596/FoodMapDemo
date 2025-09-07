<template>
    <div>
        <h1 class="h2">總覽</h1>
        <p class="text-muted">歡迎回來！這裡是您今日的店家營運狀況摘要。</p>
        <div class="row g-4 mt-4">
        <!-- 營業額 -->
        <div class="col-md-6 col-lg-3">
            <div class="card h-100 dashboard-card">
                <div class="card-body text-center">
                <i class="bi bi-cash-coin fs-1 text-success"></i>
                <h6 class="card-title text-muted mt-3">今日營業額</h6>
                <p class="card-text fs-4 fw-bold">NT$ {{ summary.revenue }}</p>
                </div>
            </div>
        </div>

            <!-- 訂單數 -->
        <div class="col-md-6 col-lg-3">
            <div class="card h-100 dashboard-card">
                <div class="card-body text-center">
                <i class="bi bi-receipt fs-1 text-primary"></i>
                <h6 class="card-title text-muted mt-3">今日訂單數</h6>
                <p class="card-text fs-4 fw-bold">{{ summary.orders }}</p>
                </div>
            </div>
        </div>

            <!-- 待處理訂單 -->
        <div class="col-md-6 col-lg-3">
        <RouterLink
            to="/admin/storeadminorders"
            class="card h-100 dashboard-card is-clickable text-reset text-decoration-none bg-warning bg-opacity-10 border-warning"
            aria-label="前往接單頁"
        >
        <div class="card-body text-center">
            <i class="bi bi-bell-fill fs-1 text-warning"></i>
            <h6 class="card-title text-muted mt-3">待處理訂單</h6>
            <p class="card-text fs-4 fw-bold">{{ summary.pendingOrders }}</p>
            </div>
        </RouterLink>
        </div>

            <!-- 平均顧客評價 -->
        <div class="col-md-6 col-lg-3">
            <div
                class="card h-100 dashboard-card is-clickable"
                role="button"
                aria-label="前往評論管理頁"
                @click="$router.push('/store/reviews')"
            >
                <div class="card-body text-center">
                <i class="bi bi-star-half fs-1 text-info"></i>
                <h6 class="card-title text-muted mt-3">平均顧客評價</h6>
                <p class="card-text fs-4 fw-bold">{{ summary.rating }} ★</p>
                </div>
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
                                    @click="closeAddProductModal">取消</button>
                                <button type="button" class="btn btn-primary" @click="submitAddForm">確認新增</button>
                            </template>
                        </Modal>
                            <button type="button"
                                class="list-group-item list-group-item-action d-flex align-items-center"
                                :disabled="isTogglingOpen" @click="toggleOpenStatus">
                                <i class="bi me-2" :class="openActionIcon"></i>
                                {{ openActionText }}
                            </button>
                        <router-link
                            to="/store/reviews"
                            custom
                            v-slot="{ navigate }">
                            <button
                                type="button"
                                class="list-group-item list-group-item-action d-flex align-items-center"
                                @click="navigate">
                                <i class="bi bi-chat-dots me-2"></i> 回覆顧客評論
                            </button>
                        </router-link>
                    </div>
                </div>
            </div>

            <div class="col-lg-8">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0">近 7 日銷售趨勢</h5>
                    </div>
                    <div class="card-body">
                        <canvas ref="salesChart"></canvas>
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
import Chart from 'chart.js/auto'
import { onMounted, onUnmounted } from 'vue'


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
            chart: null, // 保存圖表實例
            isAddModalVisible: false,
            productCategories: [],
            isLoading: true,
            isOpen: true,
            isTogglingOpen: false,
        };

    },

    computed: {
        openActionText() {
            return this.isOpen ? '暫停線上營業' : '恢復線上營業';
        },
        openActionIcon() {
            return this.isOpen ? 'bi-power' : 'bi-play-fill';
        }
    },

    // 第一次進入會跑 mounted
    mounted() {
        this.initDashboard();
        this.$nextTick(() => this.loadSalesChart())

    },

    

    // 切頁回來（keep-alive）會跑 activated
    activated() {
        this.initDashboard();
        this.loadSalesChart()
    },

    beforeUnmount() {              // ✅ 組件卸載時銷毀圖表
        if (this.chart) this.chart.destroy()

    },

    deactivated() {                // ✅ keep-alive 離開時銷毀，避免重複綁定
        if (this.chart) this.chart.destroy()
    },

    methods: {
        // 把初始化流程整合
        async initDashboard() {
            await this.fetchOpenStatus();
            await this.fetchDashboardData();
            await this.getAverageRating();
            await this.getProductCategories();
        },

        // 總覽數據

        async fetchDashboardData() {
            this.isLoading = true
            try {
                const { data } = await api.get('/api/stores/GET/dashboard')
                this.summary = { ...this.summary, ...data }

            } catch (err) {
                console.error('載入總覽數據失敗:', err)
                Swal.fire('錯誤', '無法載入總覽數據，請稍後再試。', 'error')
            } finally {
                this.isLoading = false
            }
        },

        async loadSalesChart() {
            try {
                const { data } = await api.get('/api/stores/GET/analytics/last7days')
                const labels = data.map(d => d.date)
                const revenue = data.map(d => d.revenue)

                // 等待 DOM 有 canvas
                await this.$nextTick()
                const canvas = this.$refs.salesChart
                if (!canvas || !(canvas instanceof HTMLCanvasElement)) {
                    console.error('找不到 canvas，ref:', canvas)
                    return
                }
                const ctx = canvas.getContext('2d')
                if (!ctx) {
                    console.error('無法取得 2D context')
                    return
                }

                // 先銷毀舊圖表
                if (this.chart) { this.chart.destroy(); this.chart = null }

                this.chart = new Chart(ctx, {
                    type: 'line',
                    data: {
                        labels,
                        datasets: [{
                            label: '營收',
                            data: revenue,
                            borderColor: 'blue',
                            fill: false
                        }]
                    },
                    options: {
                        responsive: true,
                        plugins: { legend: { display: true } }
                    }
                })
            } catch (e) {
                console.error('載入銷售圖表失敗', e)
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

        //營業狀態
        async fetchOpenStatus() {
            try {
                const resp = await api.get('/api/stores/GET/status', {
                headers: { 'Cache-Control': 'no-cache' },
                });
                const d = resp.data;

                // 兼容兩種回傳形狀：{ open, published } 或 { isOpen: { open, published } }
                const payload = d?.isOpen ?? d;

                this.isOpen = !!payload?.open;
                this.isPublished = !!payload?.published;
            } catch (e) {
                console.error('讀取營業狀態失敗', e);
                this.isOpen = false; // 安全預設
            }
        },

        async toggleOpenStatus() {
            if (this.isTogglingOpen) return;
            const goingToOpen = !this.isOpen;
            const confirm = await Swal.fire({
                title: goingToOpen ? '要恢復線上營業嗎？' : '要暫停線上營業嗎？',
                text: goingToOpen ? '顧客將重新看到並可下單。' : '暫停期間顧客將無法下單。',
                icon: 'question',
                showCancelButton: true,
                confirmButtonText: goingToOpen ? '恢復' : '暫停',
                cancelButtonText: '取消',
            });
            if (!confirm.isConfirmed) return;
            this.isTogglingOpen = true;
            try {
                const url = goingToOpen ? '/api/stores/PUT/open' : '/api/stores/PUT/close';
                await api.put(url);
                this.isOpen = goingToOpen; // 前端狀態同步
                Swal.fire({
                    icon: 'success',
                    title: this.isOpen ? '已恢復營業' : '已暫停營業',
                    timer: 1200,
                    showConfirmButton: false
                });
            } catch (e) {
                console.error('切換營業狀態失敗', e);
                Swal.fire('錯誤', '操作失敗，請稍後再試。', 'error');
            } finally {
                this.isTogglingOpen = false;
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
            const f = this.$refs.addProductForm;
            if (f && typeof f.submitForm === 'function') {
                // 子元件內部驗證&組 FormData 後，會 emit('product-added', formData)
                f.submitForm();
            }
        },
        async handleAddProduct(formData) {
            this.isLoading = true;
            try {
                await api.post('/api/products/POST/products', formData, {
                    headers: { 'Content-Type': 'multipart/form-data' },
                });

                this.closeAddProductModal();

                Swal.fire({
                    icon: 'success',
                    title: '新增成功！',
                    timer: 1500,
                    showConfirmButton: false,
                });
            } catch (error) {
                Swal.fire({
                    icon: 'error',
                    title: '新增失敗',
                    text: error?.response?.data?.message || '請稍後再試。',
                });
            } finally {
                this.isLoading = false;
            }
        },
    }
}
</script>

<style scoped>

.dashboard-card {
  transition: transform .18s ease, box-shadow .18s ease, background-color .18s ease, border-color .18s ease;
  border-radius: 12px;
}

.dashboard-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0,0,0,.08);
  background-color: #fffdf8; /* 微亮 */
}

.is-clickable { cursor: pointer; }
.is-clickable:hover {
  box-shadow: 0 10px 28px rgba(0,0,0,.12);
  border-color: #ffd666;     /* 讓可點擊的卡片 hover 更明顯 */
}

</style>