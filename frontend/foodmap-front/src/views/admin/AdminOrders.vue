<script setup>
import { useOrderStore } from "@/stores/order";
import { dayjs } from "element-plus";
import { storeToRefs } from "pinia";
import { onMounted, ref, watch } from "vue";
import { RouterLink } from "vue-router";

const orderStore = useOrderStore();
const updateStatus = (orderId, newStatus) => {
    orderStore.updateOrderStatus(orderId, newStatus);
}
const selectStatus = ref('All'); // 下拉式選單綁定的變數
const searchText = ref('');
const searchDate = ref(null);
const { totalOrders } = storeToRefs(orderStore);


//頁碼
const size = ref(10);
const page = ref(1);

// 處理頁碼變更
const handlePageChange = (newPage) => {
    page.value = newPage;
    handleCombineSearch();
}


onMounted(() => {
    // orderStore.findAllOrders();
    handleCombineSearch();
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
// watch(selectedStatus, (newValue) => {
//     if (newValue === 'All') {
//         orderStore.findAllOrders();
//     } else {
//         orderStore.findOrderByStatus(newValue);
//     }
// })




// 當日期改變時，觸發搜尋
// watch(searchDate, (newDate) => {
//     if (newDate && newDate.length === 2) {
//         const startDate = dayjs(newDate[0]).format('YYYY-MM-DDTHH:mm:ss');
//         const endDate = dayjs(newDate[1]).format('YYYY-MM-DDTHH:mm:ss');
//         orderStore.findOrderByDate(startDate, endDate);
//     }
// })

// 統一搜尋方式
const handleCombineSearch = async () => {
    // 若沒有輸入找全部orders

    if (searchText.value.trim() === '' &&
        (!searchDate.value || searchDate.value.length === 0) &&
        selectStatus.value === 'All') {
        orderStore.findAllOrders(page.value, size.value);
        return;
    }

    try {
        await orderStore.findOrderCombined({
            searchText: searchText.value.trim(),
            searchDate: searchDate.value,
            selectStatus: selectStatus.value,
            page: page.value,
            size: size.value
        })
    } catch (error) {
        console.error('執行多條件搜尋時發生錯誤:', error);
    }
}

// 清除搜尋
function clearSearch() {
    selectStatus.value = 'All';
    searchText.value = '';
    searchDate.value = null;
    //重新載入
    page.value = 1;
    handleCombineSearch();
}

// 將status改成中文
// const getChineseStatus = (status) => {
//     const statusMap = {
//         'Pending': '待確認',
//         'StoreConfirmed': '店家已接單',
//         'Paid': '已付款',
//         'Completed': '已完成',
//         'Cancelled': '已取消',
//     };
//     return statusMap[status] || status;
// }

</script>
<template>
    <h2>所有訂單列表</h2>
    <div class="flex gap-4">
        <div class="search-bar-container">
            <el-input v-model="searchText" style="width: 300px" placeholder="搜尋訂單編號、商店名稱、產品名稱"
                @keyup.enter="handleCombineSearch">
                <template #prefix>
                    <el-icon class="el-input__icon">
                        <search />
                    </el-icon>
                </template>
            </el-input>

            <el-date-picker v-model="searchDate" type="daterange" range-separator="到" start-placeholder="起始日"
                end-placeholder="結束日" format="YYYY-MM-DD" />

            <el-select v-model="selectStatus" placeholder="訂單狀態" style="width: 200px">
                <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value" />

            </el-select>
            <el-button type="primary" plain @click="handleCombineSearch">搜尋</el-button>
            <el-button type="secondary" plain @click="clearSearch">清除</el-button>
        </div>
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
                    <td>{{ orderStore.getChineseStatus(order.status) }} </td>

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
    <div class="pagination-container">
        <el-pagination background layout="prev, pager, next" :total="totalOrders" :current-page="page" :page-size="size"
            @current-change="handlePageChange" />
    </div>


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

.pagination-container {
    display: flex;
    justify-content: center;
}

.search-bar-container {
    width: 80%;
    display: flex;
    gap: 1rem;
}
</style>