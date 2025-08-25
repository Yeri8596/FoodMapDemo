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
            <div class="col-lg-4">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0">快速操作</h5>
                    </div>
                    <div class="list-group list-group-flush">
                        <a href="#" class="list-group-item list-group-item-action">
                            <i class="bi bi-plus-lg me-2"></i> 新增菜單項目
                        </a>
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

export default {
    name: 'DashboardHome',
    data() {
        return {
            summary: {
                revenue: '8,750',
                orders: 42,
                pendingOrders: 3,
                rating: 0.0, // 一開始設為 0.0
            }
        };
    },
    mounted() {
        const storeId = 1; // 實際上要用登入店家的 ID

        api.get(`/api/reviews/store/${storeId}/average-rating`)
            .then(res => {
                if (res.data.success) {
                    this.summary.rating = res.data.data;
                } else {
                    this.summary.rating = 0.0; // 沒有評分就顯示 0.0
                }
            })
            .catch(err => {
                console.error('取得平均評分失敗', err);
                this.summary.rating = 0.0;
            });
    }
}
</script>