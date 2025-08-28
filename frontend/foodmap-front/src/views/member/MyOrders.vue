<script setup>
import { useAuthStore } from "@/stores/auth";
import { useOrderStore } from "@/stores/order";
import { onMounted, ref } from "vue";

const orderStore = useOrderStore();
const memberId = ref(1); //預設是1
// const memberJWT = useAuthStore();


onMounted(() => {
    orderStore.findMemberOrders(memberId.value);
})

// const searchOrders = () => {
//     if (memberId.value) {
//         orderStore.findMemberOrders(memberId.value);
//     }
// }

const expandedOrders = ref({});
// 檢查訂單是否展開
const isExpanded = (orderId) => {
    return !!expandedOrders.value[orderId];
}
// 切換訂單展開
const toggleCollapse = (orderId) => {
    expandedOrders.value[orderId] = !expandedOrders.value[orderId];

}

</script>
<template>
    <h2>會員訂單列表 會員ID:{{ memberId }}</h2>
    <div>
        <!-- <span>請輸入會員ID：</span>
        <input type="number" v-model="memberId">
        <button @click="searchOrders" class="btn btn-primary">查詢</button> -->
    </div>
    <div>
        <table class="table table-hover">
            <thead>
                <tr>
                    <th>訂單編號</th>
                    <th>商店名稱</th>
                    <th>商品</th>
                    <th>預定取貨日期</th>
                    <th>預定取貨時間</th>
                    <th>訂單狀態</th>
                    <th>總金額</th>
                    <th>詳情</th>

                </tr>
            </thead>
            <tbody>
                <template v-for="order in orderStore.orders" :key="order.id">
                    <tr>
                        <td>{{ order.orderId }}</td>
                        <td>{{ order.storeName }}</td>
                        <td>{{ order.orderDetails[0].productName }}</td>

                        <td>{{ order.pickupDate }}</td>
                        <td>{{ order.pickupTime }}</td>
                        <td>{{ orderStore.getChineseStatus(order.status) }}</td>
                        <td>{{ order.orderTotalAmount }}</td>
                        <td>
                            <button class="accordion-button" :data-bs-toggle="'collapse'"
                                :data-bs-target="'#collapse-' + order.orderId" :aria-expanded="'false'"
                                :aria-controls="'collapse' + order.orderId" @click="toggleCollapse(order.orderId)">
                                <i class="bi" :class="{
                                    'bi-chevron-down': !isExpanded(order.orderId),
                                    'bi-chevron-up': isExpanded(order.orderId)
                                }"></i>
                            </button>
                        </td>
                    </tr>

                    <tr>
                        <td colspan="9" class="p-0">
                            <div class="collapse" :id="'collapse-' + order.orderId">
                                <div class="p-3">
                                    <table class="table table-bordered table-striped mt-3">
                                        <thead>
                                            <tr>
                                                <th>圖片</th>
                                                <th>商品名稱</th>

                                                <th>$ 價格</th>
                                                <th>數量</th>
                                                <th>$ 小計</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <tr v-for="item in order.orderDetails" :key="item.productId">
                                                <td>{{ item.productIng }}</td>
                                                <td>{{ item.productName }}</td>
                                                <td>${{ item.unitPrice }}</td>
                                                <td>{{ item.quantity }}</td>
                                                <td>${{ item.unitPrice * item.quantity }}</td>
                                            </tr>
                                        </tbody>
                                    </table>
                                    <!-- <ul class="list-group">
                                        <li class="list-group-item" "
                                            >
                                            {{ item.productName }} , ${{ item.unitPrice
                                            }}元 x {{ item.quantity }} 份 , 小計：{{ item.unitPrice * item.quantity }} 元
                                        </li>
                                    </ul> -->
                                    <div>
                                        <p></p>
                                        <p>訂單備註：{{ order.orderNotes }}</p>
                                        <p>訂單成立日期：{{ order.orderTime }}</p>
                                    </div>
                                    <div class="text-end">
                                        <strong>訂單金額：{{ order.orderTotalAmount }}</strong>
                                    </div>
                                </div>
                            </div>

                        </td>

                    </tr>
                </template>
            </tbody>
        </table>
    </div>
</template>
<style scoped>
/* 確保箭頭有轉場動畫 */
.bi {
    transition: transform 0.2s ease-in-out;
    display: inline-block;
    /* 讓 transform 效果更穩定 */
}

/* 箭頭朝上時的旋轉 */
.bi-chevron-up {
    transform: rotate(180deg);
    /* 這裡設定為180度，如果預設是朝右 */
}

/* 箭頭朝下時的旋轉 */
.bi-chevron-down {
    transform: rotate(270deg);
    /* 這裡設定為270度，讓它從朝下變成朝右 */
}

.text-end {
    text-align: end !important;
    /* 將文字靠右對齊 */
}
</style>