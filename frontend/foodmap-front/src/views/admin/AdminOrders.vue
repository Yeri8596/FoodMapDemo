<script setup>
import { useOrderStore } from "@/stores/order";
import { onMounted } from "vue";
import { RouterLink } from "vue-router";

const orderStore = useOrderStore();
const updateStatus = (orderId, newStatus) => {
    orderStore.updateOrderStatus(orderId, newStatus);
}

onMounted(() => {
    orderStore.findAllOrders();
});

</script>
<template>
    <h2>所有訂單列表</h2>
    <div>
        <table class="table table-hover">
            <thead>
                <tr>
                    <th>訂單編號</th>
                    <th>會員ID</th>
                    <th>商店ID</th>
                    <th>商品名稱</th>
                    <th>預定取貨日期</th>
                    <th>預定取貨時間</th>
                    <th>總金額</th>
                    <th>訂單狀態</th>
                    <th>訂單是否存在</th>
                    <th>詳情</th>
                    <th>更新</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="order in orderStore.orders" :key="order.orderId" :value="order.orderId">
                    <td>{{ order.orderId }}</td>
                    <td>{{ order.memberId }}</td>
                    <td>{{ order.storeId }}</td>
                    <td>{{ order.orderDetails[0].productName }}</td>
                    <td>{{ order.pickupDate }}</td>
                    <td>{{ order.pickupTime }}</td>
                    <td>{{ order.orderTotalAmount }}</td>
                    <select v-model="order.status" class="form-select">
                        <option value="Pending">Pending</option>
                        <option value="StoreConfirmed">StoreConfirmed</option>
                        <option value="Paid">Paid</option>
                        <option value="Completed">Completed</option>
                        <option value="Cancelled">Cancelled</option>
                    </select>
                    <td>{{ order.active }}</td>
                    <td>
                        <RouterLink :to="{ name: 'OrderDetail', params: { id: order.orderId } }">
                            <button class="btn btn-secondary">詳情</button>
                        </RouterLink>
                    </td>
                    <td>
                        <button @click="updateStatus(order.orderId, order.status)" class="btn btn-secondary">
                            更新
                        </button>
                    </td>
                </tr>
            </tbody>
        </table>
    </div>
</template>
<style scoped></style>