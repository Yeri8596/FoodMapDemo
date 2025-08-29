<script setup>
import { useOrderStore } from "@/stores/order";
import { onMounted, ref } from "vue";

const orderStore = useOrderStore();
const storeId = 1; // 先預設storeId=1

onMounted(() => {
    orderStore.findStoreOrders(storeId);
})

// const searchOrders = () => {
//     if (storeId.value) {
//         orderStore.findStoreOrders(storeId.value);
//     }
// }



const expandedOrderId = ref(null);
const activeCollapseName = ref('details');
// 點擊操作按鈕觸發函式
const toggleDetails = (orderId) => {
    if (expandedOrderId.value === orderId) {
        expandedOrderId.value = null;
    } else {
        expandedOrderId.value = orderId;
    }
}

</script>
<template>
    <h2>商店訂單列表 -- 商店預設ID：{{ storeId }}</h2>

    <!-- 請輸入商店ID: <input type="number" v-model="storeId">
    <button @click="searchOrders">查詢</button> -->

    <div>
        <table class="table table-hover">
            <thead>
                <tr>

                    <th>訂單編號</th>
                    <!-- <th>會員ID</th> -->
                    <th>商品名稱</th>

                    <!-- <th>訂單成立日期</th> -->
                    <th>預定取貨日期</th>
                    <th>預定取貨時間</th>
                    <th>訂單狀態</th>
                    <th>總金額</th>
                    <th>訂單附註</th>
                    <th>詳情</th>

                </tr>
            </thead>
            <tbody>
                <template v-for="order in orderStore.orders" :key="order.id">
                    <tr>
                        <td>{{ order.orderId }}</td>
                        <!-- <td>{{ order.memberId }}</td> -->
                        <td>{{ order.orderDetails[0].productName }}</td>
                        <!-- <td>{{ order.orderTime }}</td> -->
                        <td>{{ order.pickupDate }}</td>
                        <td>{{ order.pickupTime }}</td>
                        <td>{{ order.status }}</td>
                        <td>{{ order.orderTotalAmount }}</td>
                        <td>{{ order.orderNotes }}</td>
                        <!-- <td>
                        <RouterLink :to="{ name: 'StoreOrdersDetail', params: { id: order.orderId } }">
                            <button class="btn btn-secondary">操作</button>
                        </RouterLink>
                    </td> -->
                        <td>
                            <!-- <button class="btn btn-secondary" @click="toggleDetails(order.orderId)">
                                {{ expandedOrderId === order.orderId ? '收合' : '展開' }}
                            </button> -->
                            <el-collapse v-model="expandedOrderId" accordion>
                                <el-collapse-item :name="order.orderId">
                                    <template #title>
                                        <button class="btn btn-secondary">
                                            {{ expandedOrderId === order.orderId ? '收合' : '展開' }}
                                        </button>

                                    </template>
                                </el-collapse-item>
                            </el-collapse>
                        </td>
                    </tr>

                    <tr v-if="expandedOrderId === order.orderId">
                        <td :colspan="8">
                            <h5>商品清單</h5>
                            <div v-for="item in order.orderDetails" :key="item.productId">
                                <li> {{ item.productName }} x {{ item.quantity }} </li>
                            </div>
                        </td>
                    </tr>
                </template>
            </tbody>
        </table>
    </div>
</template>
<style scoped></style>