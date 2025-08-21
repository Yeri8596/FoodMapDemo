<script setup>
import { useOrderStore } from "@/stores/order";
import { dayjs } from "element-plus";
import { onMounted, ref, watch } from "vue";
import { RouterLink } from "vue-router";

const orderStore = useOrderStore();
const updateStatus = (orderId, newStatus) => {
    orderStore.updateOrderStatus(orderId, newStatus);
}
const selectedStatus = ref(''); // 下拉式選單綁定的變數
const searchText = ref('');
const searchDate = ref(null);

onMounted(() => {
    orderStore.findAllOrders();
});

const options = [
    {
        value: 'All',
        label: '所有狀態',
    },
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
    }];

// 當selectedStatus改變時，觸發搜尋
watch(selectedStatus, (newValue) => {
    if (newValue === 'All') {
        orderStore.findAllOrders();
    } else {
        orderStore.findOrderByStatus(newValue);
    }
})

// 當日期改變時，觸發搜尋
watch(searchDate, (newDate) => {
    if (newDate && newDate.length === 2) {
        const startDate = dayjs(newDate[0]).format('YYYY-MM-DDTHH:mm:ss');
        const endDate = dayjs(newDate[1]).format('YYYY-MM-DDTHH:mm:ss');
        orderStore.findOrderByDate(startDate, endDate);
    }
})

// 清除搜尋
function clearSearch() {
    selectedStatus.value = 'All';
    searchText.value = '';
    searchDate.value = null;
    //重新載入
    orderStore.findAllOrders();
}

</script>
<template>
    <h2>所有訂單列表</h2>
    <div class="flex gap-4">
        <el-input v-model="searchText" style="width: 300px" placeholder="搜尋訂單編號、商店名稱、產品名稱"
            @keyup.enter="orderStore.findOrderByOrderIdOrStoreName(searchText)">
            <template #prefix>
                <el-icon class="el-input__icon">
                    <search />
                </el-icon>
            </template>
        </el-input>

        <el-date-picker v-model="searchDate" type="daterange" range-separator="到" start-placeholder="起始日"
            end-placeholder="結束日" :size="size" format="YYYY-MM-DD" />

        <el-select v-model="selectedStatus" placeholder="訂單狀態" style="width: 200px">
            <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button type="primary" plain @click="clearSearch">清除</el-button>
    </div>
    <hr>
    <div v-if="orderStore.orders && orderStore.orders.length > 0">
        <table class="table table-hover">
            <thead>
                <tr>
                    <th>訂單編號</th>
                    <th>會員ID</th>
                    <th>商店名稱</th>
                    <th>商品名稱</th>
                    <th>預定取貨日期</th>
                    <th>預定取貨時間</th>
                    <th>總金額</th>
                    <th>訂單狀態</th>
                    <th>操作</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="order in orderStore.orders" :key="order.orderId" :value="order.orderId">
                    <td>{{ order.orderId }}</td>
                    <td>{{ order.memberId }}</td>
                    <td>{{ order.storeName }}</td>
                    <td>{{ order.orderDetails[0].productName }}</td>
                    <td>{{ order.pickupDate }}</td>
                    <td>{{ order.pickupTime }}</td>
                    <td>{{ order.orderTotalAmount }}</td>
                    <td>{{ order.status }} </td>

                    <td>
                        <RouterLink :to="{ name: 'OrderDetail', params: { id: order.orderId } }">
                            <button class="btn btn-secondary">操作</button>
                        </RouterLink>
                    </td>

                </tr>
            </tbody>
        </table>
    </div>
    <div v-else>
        <h5>查無資料</h5>
    </div>
    <el-pagination background layout="prev, pager, next" :total="30" />


</template>
<style scoped>
.demo-date-picker {
    display: flex;
    width: 100%;
    padding: 0;
    flex-wrap: wrap;
}

.demo-date-picker .block {
    padding: 30px 0;
    text-align: center;
    border-right: solid 1px var(--el-border-color);
    flex: 1;
}

.demo-date-picker .block:last-child {
    border-right: none;
}

.demo-date-picker .demonstration {
    display: block;
    color: var(--el-text-color-secondary);
    font-size: 14px;
    margin-bottom: 20px;
}
</style>