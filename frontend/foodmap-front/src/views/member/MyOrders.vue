<script setup>
import { useAuthStore } from "@/stores/auth";
import { useOrderStore } from "@/stores/order";
import { storeToRefs } from "pinia";
import { onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import axiosapi from "@/plugins/axios";

const orderStore = useOrderStore();
const authStore = useAuthStore();
const memberId = authStore.memberId;

// 頁碼
const size = ref(10);
const page = ref(1);

onMounted(() => {
    orderStore.findMemberOrders(memberId, page.value, size.value);
});

const expandedOrders = ref({});

const isExpanded = (orderId) => {
    return !!expandedOrders.value[orderId];
};

const toggleCollapse = (orderId) => {
    expandedOrders.value[orderId] = !expandedOrders.value[orderId];
};

const { totalOrders } = storeToRefs(orderStore);

const handlePageChange = (newPage) => {
    page.value = newPage;
    orderStore.findMemberOrders(memberId, page.value, size.value);
};

// 評論相關
const isReviewVisible = ref(false); // 控制彈窗開關
const currentOrder = ref(null); // 暫存目前要評論的訂單
const newReview = ref({
    rating: 5,
    content: ""
});

const submitReview = async () => {
    if (!currentOrder.value) return;

    try {
        await axiosapi.post("/api/reviews", {
            storeId: currentOrder.value.storeId,
            memberId: authStore.memberId,
            hashId: currentOrder.value.orderId,
            rating: newReview.value.rating,
            content: newReview.value.content
        });

        ElMessage.success("評論成功！");
        closeReview();
        newReview.value = { rating: 5, content: "" };
    } catch (err) {
        console.error("送出評論失敗", err);
        ElMessage.error("評論失敗，請稍後再試");
    }
};

const openReview = (order) => {
    console.log("你點擊的訂單：", order);
    currentOrder.value = order; // 把當前訂單存起來
    isReviewVisible.value = true; // 開啟評論彈窗
};

const closeReview = () => {
    isReviewVisible.value = false; // 關閉評論彈窗
    currentOrder.value = null; // 清空暫存
};

</script>

<template>
    <div class="order-page-container">
        <h2 class="page-title">會員訂單列表</h2>
        <div class="order-cards-wrapper">
            <div class="order-card" v-for="(order, index) in orderStore.orders" :key="order.orderId">
                <div class="card-header">
                    <img v-if="order.storeImg" class="product-image-placeholder" :class="`image-bg`"
                        :src="`data:image/jpeg;base64,${order.storeImg}`" alt="商店圖片" />
                    <img v-else="" class="product-image-placeholder" :class="`image-bg`" />
                    <div class="card-info">
                        <div class="store-name">{{ order.storeName }}</div>
                        <div class="main-product-name">訂單編號：{{ order.orderId }}</div>
                        <div>
                            <span class="detail-label">取貨時間：</span>
                            <span class="detail-value">{{ order.pickupDate }} {{ order.pickupTime }}</span>
                        </div>

                        <div>
                            <span class="detail-label">訂單狀態：</span>
                            <span class="detail-value">{{ orderStore.getChineseStatus(order.status) }}</span>
                        </div>
                    </div>
                    <div class="order-amount">
                        <span class="label">總金額</span>
                        <span class="amount-value">${{ order.orderTotalAmount }}</span>

                        <!-- 顯示評論按鈕 -->
                        <div v-if="order.status.toLowerCase() === 'completed'" class="review-bottom">
                            <el-button class="review-btn" size="small" @click="openReview(order)">評論</el-button>
                        </div>
                    </div>
                </div>

                <div class="order-status-and-toggle">
                    <span :class="['order-status', 'status-' + order.status]">
                        {{ orderStore.getChineseStatus(order.status) }}
                    </span>
                    <button class="toggle-button" @click="toggleCollapse(order.orderId)">
                        <i class="bi" :class="{
                            'bi-chevron-down': !isExpanded(order.orderId),
                            'bi-chevron-up': isExpanded(order.orderId)
                        }"></i>
                    </button>
                </div>

                <div class="order-details-expanded" v-if="isExpanded(order.orderId)">
                    <table class="details-table">
                        <thead>
                            <tr class="tr-2">
                                <th>圖片</th>
                                <th>商品</th>
                                <th>價格</th>
                                <th>數量</th>
                                <th>小計</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="item in order.orderDetails" :key="item.productId">
                                <img v-if="item.productImg" :src="`data:image/jpeg;base64,${item.productImg}`"
                                    style="width: 100px;" />
                                <img v-else=""
                                    src="https://shadow.elemecdn.com/app/element/hamburger.9cf7b091-55e9-11e9-a976-7f4d0b07eef6.png"
                                    style="width: 100px;" />
                                <td>{{ item.productName }}</td>
                                <td>${{ item.unitPrice }}</td>
                                <td>{{ item.quantity }}</td>
                                <td>${{ item.unitPrice * item.quantity }}</td>
                            </tr>
                        </tbody>
                    </table>
                    <div class="additional-info">
                        <p class="notes">備註: {{ order.orderNotes }}</p>
                        <p class="order-time">訂單成立: {{ order.orderTime }}</p>
                    </div>
                </div>
            </div>
        </div>

        <div class="pagination-container">
            <el-pagination background layout="prev, pager, next" :total="totalOrders" :current-page="page"
                :page-size="size" @current-change="handlePageChange" />
        </div>
    </div>

    <!-- 評論彈窗 -->
    <el-dialog v-model="isReviewVisible" width="60%" center>
        <template #header>
            <h4>店家評論</h4>
        </template>


        <!-- 自己的留言表單 -->
        <div class="card p-3 mb-4 shadow-sm">
            <div class="d-flex align-items-center mb-2">
                <span class="me-2">給星星：</span>
                <div>
                    <i v-for="n in 5" :key="n" :class="[
                        'bi',
                        n <= newReview.rating ? 'bi-star-fill text-warning' : 'bi-star text-muted',
                        'fs-4',
                        'me-1',
                    ]" role="button" @click="newReview.rating = n"></i>
                </div>
            </div>

            <textarea v-model="newReview.content" class="form-control" rows="3" placeholder="寫下你的評論..."></textarea>

            <div class="text-end mt-2">
                <button @click="submitReview" class="btn btn-primary">送出評論</button>
            </div>
        </div>

        <template #footer>
            <el-button @click="closeReview">關閉</el-button>
        </template>
    </el-dialog>
</template>

<style scoped>
/* 使用提供的色板 */
:root {
    --color-dark: #0f0f0f;
    --color-gray: #9f9f9f;
    --color-orange: #f49851;
    --color-light-bg: #fef3ea;
    --color-card-bg: #ffffff;
}

/* 頁面背景與字體 */
body {
    background-color: var(--color-light-bg);
    color: var(--color-dark);
}

.order-page-container {
    background-color: var(--color-light-bg);
    min-height: 100vh;
    padding: 3rem 1.5rem;
}

.page-title {
    color: #f49851;
    text-align: center;
    font-size: 2.5rem;
    font-weight: bold;
    margin-bottom: 2rem;
}

/* 訂單卡片 */
.order-cards-wrapper {
    display: grid;
    gap: 2rem;
}

.order-card {
    background-color: var(--color-card-bg);
    border-radius: 20px;
    padding: 1.5rem;
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.08);
    transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.order-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 12px 20px rgba(0, 0, 0, 0.1);
}

.card-header {
    display: flex;
    align-items: flex-start;
    gap: 1.5rem;
    margin-bottom: 1rem;
}

/* 圖片佔位符樣式 */
.product-image-placeholder {
    width: 100px;
    height: 100px;
    border-radius: 16px;
    flex-shrink: 0;
}

/* 根據索引號碼隨機給予背景色，模擬不同的圖片 */
.image-bg {
    background-color: #beb3aa;
    /* 橘色 */
}



.card-info {
    flex-grow: 1;
}

.store-name {
    font-size: 1.25rem;
    font-weight: bold;
    color: var(--color-dark);
}

.main-product-name {
    font-size: 1rem;
    color: var(--color-gray);
    margin-top: 0.25rem;
}

.pickup-details {
    font-size: 0.9rem;
    color: var(--color-gray);
    margin-top: 0.5rem;
}

.detail-label {
    font-weight: bold;
    color: var(--color-dark);
}

.order-amount {
    text-align: right;
}

.order-amount .label {
    display: block;
    color: var(--color-gray);
    font-size: 0.9rem;
}

.order-amount .amount-value {
    color: #f49851;
    font-size: 1.75rem;
    font-weight: bold;
    margin-top: 0.25rem;
    display: block;
}

.order-status-and-toggle {
    display: flex;
    justify-content: space-between;
    align-items: center;
    border-top: 0.5px solid #e0e0e0;
    padding-top: 0.3rem;
    padding-bottom: 0.3rem;
}

.order-status {
    padding: 0.5rem 1rem;
    border-radius: 50px;
    font-size: 0.8rem;
    font-weight: bold;
    color: white;
}

.status-CONFIRMED {
    background-color: #f49851;
}

.status-PAID {
    background-color: #4CAF50;
}

.status-CANCELLED {
    background-color: #f44336;
}

.toggle-button {
    background: none;
    border: none;
    cursor: pointer;
    font-size: 1.5rem;
    color: var(--color-orange);
}

.bi {
    transition: transform 0.3s ease;
}

.bi-chevron-up {
    transform: rotate(180deg);
}

.order-details-expanded {
    margin-top: 1rem;
    padding: 1rem;
    background-color: rgba(255, 255, 255, 0.527);
    backdrop-filter: blur(5px);
    border-radius: 16px;
    border: 1px solid rgba(240, 240, 240, 0.5);

}

.details-table {
    width: 100%;
    border-collapse: collapse;
}

.details-table th,
.details-table td {
    padding: 0.5rem 0;
    text-align: left;
    border-bottom: 1px solid #f0f0f0;
}

.details-table th {
    color: var(--color-dark);
    font-weight: bold;
    padding-bottom: 0.75rem;
}

.details-table td {
    color: var(--color-gray);
}

.additional-info {
    margin-top: 1rem;
    font-size: 0.9rem;
    color: var(--color-gray);
}

.additional-info p {
    margin-bottom: 0.5rem;
}

/* 分頁器 */
.pagination-container {
    display: flex;
    justify-content: center;
    margin-top: 3rem;
}

/* 針對行動裝置優化 */
@media (max-width: 768px) {
    .order-card {
        padding: 1rem;
    }

    .card-header {
        flex-direction: column;
        align-items: center;
        text-align: center;
    }

    .order-amount {
        text-align: center;
        display: flex;
        flex-direction: column;
        align-items: flex-end;
    }

    .order-amount .amount-value {
        font-size: 1.5rem;
    }

    .order-status-and-toggle {
        flex-direction: column;
        gap: 1rem;
    }
}

.tr-2 {
    background-color: rgba(255, 255, 255);

}

/* 評論按鈕 */
.review-bottom {
    margin-top: 0.75rem;
}

.review-btn {
    background-color: #f49851 !important;
    border-color: #f49851 !important;
    color: white !important;
    font-weight: bold;
    padding: 4px 16px;
    border-radius: 20px;
    font-size: 0.85rem;
    transition: all 0.2s ease;
}

.review-btn:hover {
    background-color: #d97f38 !important;
    border-color: #d97f38 !important;
}
</style>