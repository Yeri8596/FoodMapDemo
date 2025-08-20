<script setup>
import { useOrderStore } from "@/stores/order";
import { onMounted, ref } from "vue";

const orderStore = useOrderStore();
const memberId = ref('');

const searchOrders = () => {
    if (memberId.value) {
        orderStore.findMemberOrders(memberId.value);
    }
}


</script>
<template>
    <h2>會員訂單列表</h2>
    <div>
        <span>請輸入會員ID：</span>
        <input type="number" v-model="memberId">
        <button @click="searchOrders" class="btn btn-primary">查詢</button>
    </div>
    <div>
        <table class="table table-hover">
            <thead>
                <tr>
                    <th>訂單編號</th>
                    <th>會員ID</th>
                    <th>商店ID</th>
                    <th>總金額</th>
                    <th>訂單成立日期</th>
                    <th>預定取貨日期</th>
                    <th>預定取貨時間</th>
                    <th>訂單狀態</th>
                    <th>訂單附註</th>
                    <th>訂單是否存在</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="order in orderStore.orders" :key="order.id">
                    <td>{{ order.orderId }}</td>
                    <td>{{ order.memberId }}</td>
                    <td>{{ order.storeId }}</td>
                    <td>{{ order.orderTotalAmount }}</td>
                    <td>{{ order.orderTime }}</td>
                    <td>{{ order.pickupDate }}</td>
                    <td>{{ order.pickupTime }}</td>
                    <td>{{ order.status }}</td>
                    <td>{{ order.orderNotes }}</td>
                    <td>{{ order.active }}</td>
                </tr>
            </tbody>
        </table>
    </div>
</template>
<style scoped></style>