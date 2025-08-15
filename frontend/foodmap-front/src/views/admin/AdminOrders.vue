<script setup>
import { useOrderStore } from "@/stores/order";
import { onMounted } from "vue";

const orderStore = useOrderStore();

onMounted(() => {
    orderStore.findAllOrders();
});

</script>
<template>
    <h2>所有訂單列表</h2>
    <div>
        <table class="table">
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