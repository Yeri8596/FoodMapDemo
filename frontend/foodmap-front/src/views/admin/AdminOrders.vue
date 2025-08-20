<script setup>
import { useOrderStore } from "@/stores/order";
import { onMounted, ref } from "vue";
import { RouterLink } from "vue-router";

const orderStore = useOrderStore();
const updateStatus = (orderId, newStatus) => {
    orderStore.updateOrderStatus(orderId, newStatus);
}

const input4 = ref('');
onMounted(() => {
    orderStore.findAllOrders();
});

const options = [
    {
        value: 'Pending',
        label: '待確認',
    },
    {
        value: 'StoreConfirmed',
        label: '店家已接單',
    },
    {
        value: 'Paid',
        label: '已付款',
    },
    {
        value: 'Completed',
        label: '已完成',
    },
    {
        value: 'Cancelled',
        label: '已取消',
    }]

</script>
<template>
    <h2>所有訂單列表</h2>
    <div class="flex gap-4">
        <el-input v-model="input4" style="width: 240px" placeholder="搜尋訂單編號、商店名稱">
            <template #prefix>
                <el-icon class="el-input__icon">
                    <search />
                </el-icon>
            </template>
        </el-input>
        <el-select v-model="value" placeholder="訂單狀態" style="width: 200px">
            <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
    </div>
    <hr>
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
                    <td>
                        <select v-model="order.status" class="form-select">
                            <option value="Pending">訂單待確認</option>
                            <option value="StoreConfirmed">店家已接單</option>
                            <option value="Paid">訂單已付款</option>
                            <option value="Completed">訂單已完成</option>
                            <option value="Cancelled">訂單已取消</option>
                        </select>
                    </td>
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
    <el-pagination background layout="prev, pager, next" :total="30" />
</template>
<style scoped></style>