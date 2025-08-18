<script setup>
import { useOrderStore } from "@/stores/order";
import { computed, onMounted, ref } from "vue";
import { useRoute } from "vue-router";

const orderStore = useOrderStore();
const route = useRoute();
const orderId = Number(route.params.id);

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
        <div>訂單狀態：{{ detail.status }}</div>
        <div>訂單備註：{{ detail.orderNotes }}</div>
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
    </div>
    <div v-else>
        <p>找不到該筆訂單資料。</p>
    </div>
</template>
<style scoped></style>