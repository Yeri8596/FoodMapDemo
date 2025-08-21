<script setup>
import { useOrderStore } from "@/stores/order";
import { storeToRefs } from "pinia";
import { computed, onMounted, ref } from "vue";
import { useRoute } from "vue-router";

const orderStore = useOrderStore();
const route = useRoute();
const orderId = Number(route.params.id);
const { adminNotes } = storeToRefs(orderStore);
const currentStatus = ref('');

const detail = computed(() => {
    return orderStore.order;
})

onMounted(async () => {
    // 檢查store是否有資料，避免重複請求
    await orderStore.findOrderByOrderId(orderId);
});



</script>
<template>
    <h2>單筆訂單明細</h2>
    <hr>
    <div v-if="orderStore.loading">
        <p>載入中，請稍候</p>
    </div>

    <div v-else-if="detail">

        <div>訂單編號：{{ detail.orderId }}</div>
        <div>商店名稱：{{ detail.storeName }}</div>
        <div>總金額：{{ detail.orderTotalAmount }}</div>
        <div>訂單成立日期：{{ detail.orderTime }}</div>
        <div>預定取貨日期：{{ detail.pickupDate }}</div>
        <div>預定取貨時間：{{ detail.pickupTime }}</div>
        <div>訂單狀態：
            <select v-model="detail.status" class="form-select">
                <option value="Pending">訂單待確認</option>
                <option value="StoreConfirmed">店家已接單</option>
                <option value="Paid">訂單已付款</option>
                <option value="Completed">訂單已完成</option>
                <option value="Cancelled">訂單已取消</option>
            </select>
        </div>
        <div>訂單備註：{{ detail.orderNotes }}</div>
        <hr>
        <h5>訂單明細</h5>
        <table class="table table-hover">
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
                    <td>{{ item.productImg }}</td>
                    <td>{{ item.quantity }}</td>
                    <td>{{ item.unitPrice }}</td>
                </tr>
            </tbody>
        </table>
        <hr>
        <div>

            <h5>管理員備註：</h5>
            <textarea id="comments" name="user_comments" rows="5" cols="40" placeholder="在這裡寫下處理進度..." maxlength="200"
                v-model="adminNotes"></textarea>
            <br>
            <button type="submit" class="btn btn-primary"
                @click="orderStore.updateOrderStatus(orderId, detail.status, adminNotes)">送出</button>

        </div>
    </div>
    <div v-else>
        <p>找不到該筆訂單資料。</p>
    </div>
</template>
<style scoped>
.form-select {
    width: 200px;
}
</style>