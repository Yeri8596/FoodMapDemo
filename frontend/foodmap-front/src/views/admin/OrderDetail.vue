<script setup>
import { useOrderStore } from "@/stores/order";
import { storeToRefs } from "pinia";
import { computed, onMounted, ref } from "vue";
import { useRoute } from "vue-router";

const orderStore = useOrderStore();
const route = useRoute();
const orderId = route.params.id;
const { adminNotes } = storeToRefs(orderStore);
const currentStatus = ref('');

const detail = computed(() => {
    return orderStore.order;
})

onMounted(async () => {
    // 檢查store是否有資料，避免重複請求
    await orderStore.findOrderByOrderId(orderId);
});

console.log(detail);

</script>
<template>
    <div class="order-detail-container">
        <h2>單筆訂單明細</h2>
        <hr>

        <div v-if="orderStore.loading" class="loading-state">
            <p>載入中，請稍候</p>
        </div>

        <div v-else-if="detail" class="detail-content">
            <div class="detail-section order-info">
                <div class="info-item">
                    <span class="info-label">訂單編號：</span>
                    <span class="info-value">{{ detail.orderId }}</span>
                </div>
                <div class="info-item">
                    <span class="info-label">商店名稱：</span>
                    <span class="info-value">{{ detail.storeName }}</span>
                </div>
                <div class="info-item">
                    <span class="info-label">總金額：</span>
                    <span class="info-value price">${{ detail.orderTotalAmount }} 元</span>
                </div>
                <div class="info-item">
                    <span class="info-label">訂單成立日期：</span>
                    <span class="info-value">{{ detail.orderTime }}</span>
                </div>
                <div class="info-item">
                    <span class="info-label">預定取貨日期：</span>
                    <span class="info-value">{{ detail.pickupDate }}</span>
                </div>
                <div class="info-item">
                    <span class="info-label">預定取貨時間：</span>
                    <span class="info-value">{{ detail.pickupTime }}</span>
                </div>
                <div class="info-item status-control">
                    <span class="info-label">訂單狀態：</span>
                    <select v-model="detail.status" class="form-select status-select">
                        <option value="Pending">訂單待確認</option>
                        <option value="StoreConfirmed">店家已接單</option>
                        <option value="Paid">訂單已付款</option>
                        <option value="Completed">訂單已完成</option>
                        <option value="Cancelled">訂單已取消</option>
                    </select>
                </div>
                <div class="info-item">
                    <span class="info-label">訂單備註：</span>
                    <span class="info-value">{{ detail.orderNotes }}</span>
                </div>
            </div>

            <hr>

            <div class="detail-section order-items">
                <h5>訂單明細</h5>
                <table class="item-table">
                    <thead>
                        <tr>
                            <th>產品名稱</th>
                            <th>產品圖片</th>
                            <th>產品數量</th>
                            <th>產品價格</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="item in detail.orderDetails" :key="item.detailId">
                            <td>{{ item.productName }}</td>
                            <td>
                                <img v-if="item.productImg" :src="`data:image/jpeg;base64,${item.productImg}`"
                                    class="product-img" alt="產品圖片">
                                <img v-else
                                    src="https://shadow.elemecdn.com/app/element/hamburger.9cf7b091-55e9-11e9-a976-7f4d0b07eef6.png"
                                    class="product-img placeholder-img" alt="預設圖片">
                            </td>
                            <td>{{ item.quantity }}</td>
                            <td>{{ item.unitPrice }}</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <hr>

            <div class="detail-section admin-notes">
                <h5>管理員備註：</h5>
                <textarea id="comments" name="user_comments" rows="5" placeholder="在這裡寫下處理進度..." maxlength="200"
                    v-model="adminNotes"></textarea>
                <button type="submit" class="submit-btn"
                    @click="orderStore.updateOrderStatus(orderId, detail.status, adminNotes)">送出</button>
            </div>
        </div>

        <div v-else class="not-found-state">
            <p>找不到該筆訂單資料。</p>
        </div>
    </div>
</template>
<style scoped>
/* 主要容器與標題 */
.order-detail-container {
    padding: 2rem;
    font-family: Arial, sans-serif;
    color: #333;
    max-width: 1000px;
    margin: 0 auto;
}

h2 {
    font-size: 1.8rem;
    font-weight: bold;
    color: #444;
}

h5 {
    font-size: 1.2rem;
    font-weight: 600;
    color: #555;
    margin-top: 1rem;
    margin-bottom: 0.8rem;
}

hr {
    border: 0;
    border-top: 1px solid #eee;
    margin: 1.5rem 0;
}

/* .form-select {
    width: 300px;
} */

/* 訂單資訊區塊 */
.detail-section {
    background: #f9f9f9;
    border-radius: 8px;
    padding: 1.5rem;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.order-info {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: 1rem;
}

.info-item {
    display: flex;
    align-items: center;
    gap: 0.5rem;
}

.info-label {
    font-weight: 600;
    color: #666;
}

.info-value {
    color: #333;
}

.price {
    font-weight: bold;
    color: #d9534f;
    /* 使用一個醒目的顏色 */
}

/* 狀態選擇框 */
.status-control {
    align-items: flex-start;

}

.status-select {
    width: 150px;
    /* 讓寬度自適應 */
    padding: 0.5rem;
    border: 1px solid #ccc;
    border-radius: 4px;
    font-size: 1rem;
    transition: all 0.3s ease;
}

.status-select:focus {
    border-color: orange;
    box-shadow: 0 0 0 0.2rem rgba(0, 123, 255, 0.25);
    outline: none;
}

/* 訂單明細表格 */
.item-table {
    width: 100%;
    border-collapse: collapse;
    background-color: #fff;
    border-radius: 8px;
    overflow: hidden;
    /* 確保圓角效果 */
}

.item-table th,
.item-table td {
    text-align: left;
    padding: 1rem;
    border-bottom: 1px solid #eee;
}

.item-table thead th {
    background-color: #f5f5f5;
    font-weight: bold;
    color: #555;
}

.item-table tbody tr:last-child td {
    border-bottom: none;
}

.product-img {
    width: 80px;
    height: 80px;
    object-fit: cover;
    border-radius: 4px;
}

.placeholder-img {
    border: 1px solid #ddd;
    padding: 5px;
}

/* 管理員備註區塊 */
.admin-notes textarea {
    width: 100%;
    padding: 1rem;
    border: 1px solid #ccc;
    border-radius: 8px;
    font-size: 1rem;
    margin-top: 0.5rem;
    resize: vertical;
    min-height: 120px;
}

.submit-btn {
    background-color: orange;
    color: #fff;
    border: none;
    padding: 0.75rem 1.5rem;
    border-radius: 5px;
    font-size: 1rem;
    cursor: pointer;
    transition: background-color 0.3s ease;
    margin-top: 1rem;
}

.submit-btn:hover {
    background-color: #0056b3;
}

/* 載入與找不到資料的狀態 */
.loading-state,
.not-found-state {
    text-align: center;
    padding: 2rem;
    color: #888;
}
</style>