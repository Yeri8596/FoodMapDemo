<script setup>
import { useOrderStore } from "@/stores/order";
import { dayjs } from "element-plus";
import { storeToRefs } from "pinia";
import { onMounted, ref, watch } from "vue";
import { RouterLink } from "vue-router";
import { Search } from "@element-plus/icons-vue";

const orderStore = useOrderStore();
const updateStatus = (orderId, newStatus) => {
    orderStore.updateOrderStatus(orderId, newStatus);
}
const selectStatus = ref('All');
const searchText = ref('');
const searchDate = ref(null);
const { totalOrders } = storeToRefs(orderStore);

// 頁碼
const size = ref(10);
const page = ref(1);

// 處理頁碼變更
const handlePageChange = (newPage) => {
    page.value = newPage;
    handleCombineSearch();
}

onMounted(() => {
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

// 統一搜尋方式
const handleCombineSearch = async () => {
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
    page.value = 1;
    handleCombineSearch();
}
</script>
<template>
    <div class="order-list-container">
        <h2>所有訂單列表</h2>

        <div class="search-bar-wrapper">
            <div class="search-inputs">
                <el-input v-model="searchText" placeholder="搜尋訂單編號、商店名稱、產品名稱" @keyup.enter="handleCombineSearch">
                    <template #prefix>
                        <el-icon>
                            <Search />
                        </el-icon>
                    </template>
                </el-input>

                <el-date-picker v-model="searchDate" type="daterange" range-separator="到" start-placeholder="起始日"
                    end-placeholder="結束日" format="YYYY-MM-DD" />

                <el-select v-model="selectStatus" placeholder="所有狀態">
                    <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
            </div>

            <div class="search-actions">
                <el-button type="primary" @click="handleCombineSearch">搜尋</el-button>
                <el-button @click="clearSearch">清除</el-button>
            </div>
        </div>

        <hr>

        <div v-if="orderStore.orders && orderStore.orders.length > 0" class="order-table-wrapper">
            <table class="order-table">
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
                    <tr v-for="order in orderStore.orders" :key="order.orderId">
                        <td data-label="訂單編號">{{ order.orderId }}</td>
                        <td data-label="會員ID">{{ order.memberId }}</td>
                        <td data-label="商店名稱">{{ order.storeName }}</td>
                        <td data-label="商品名稱">{{ order.orderDetails[0].productName }}</td>
                        <td data-label="取貨日期">{{ order.pickupDate }}</td>
                        <td data-label="取貨時間">{{ order.pickupTime }}</td>
                        <td data-label="總金額" class="amount">${{ order.orderTotalAmount }}</td>
                        <td data-label="訂單狀態">
                            <span
                                :class="{ 'status-pending': order.status === 'Pending', 'status-paid': order.status === 'Paid', 'status-completed': order.status === 'Completed', 'status-cancelled': order.status === 'Cancelled' }">{{
                                    orderStore.getChineseStatus(order.status) }}</span>
                        </td>
                        <td data-label="操作">
                            <RouterLink :to="{ name: 'OrderDetail', params: { id: order.orderId } }">
                                <el-button type="primary" link>查看</el-button>
                            </RouterLink>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>

        <div v-else class="no-data">
            <h5>查無資料</h5>
        </div>

        <div class="pagination-container">
            <el-pagination background layout="prev, pager, next" :total="totalOrders" :current-page="page"
                :page-size="size" @current-change="handlePageChange" />
        </div>
    </div>
</template>

<style scoped>
/* 頁面主要容器與標題 */
.order-list-container {
    padding: 2rem;
    font-family: Arial, sans-serif;
    color: #333;
    max-width: 1200px;
    margin: 0 auto;
}

h2 {
    font-size: 1.8rem;
    font-weight: bold;
    color: #444;
    margin-bottom: 1.5rem;
}

hr {
    border: 0;
    border-top: 1px solid #eee;
    margin: 1.5rem 0;
}

/* 搜尋列 */
.search-bar-wrapper {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 1rem;
    flex-wrap: wrap;
    /* 保留這個以應對小螢幕 */
}

/* 調整搜尋輸入框的容器 */
.search-inputs {
    display: flex;
    align-items: center;
    gap: 1rem;
    flex-wrap: nowrap;
    /* 關鍵：讓所有元件維持在同一列 */
    flex-grow: 1;
}

/* 讓文字輸入框寬一點，佔據更多的空間 */
.search-inputs .el-input {
    flex-grow: 2;
    /* 比例設為 2，讓它佔據兩倍空間 */
    flex-shrink: 1;
    flex-basis: 0;
    min-width: 180px;
    /* 確保在極窄時不會太小 */
}

/* 讓日期選擇器窄一點 */
.search-inputs .el-date-editor--daterange {
    flex-grow: 1;
    /* 比例設為 1，佔據較少空間 */
    flex-shrink: 1;
    flex-basis: 0;
    display: flex;
    gap: 0.5rem;
}

/* 讓下拉選單也一起等比縮放 */
.search-inputs .el-select {
    flex-grow: 1;
    flex-shrink: 1;
    flex-basis: 0;
    min-width: 120px;
}

/* 讓按鈕區塊也對齊 */
.search-actions {
    display: flex;
    gap: 0.5rem;
}

/* 表格樣式 */
.order-table-wrapper {
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.05);
    overflow: hidden;
}

.order-table {
    width: 100%;
    border-collapse: collapse;
}

.order-table th,
.order-table td {
    padding: 1rem;
    text-align: left;
    border-bottom: 1px solid #f0f0f0;
}

.order-table thead th {
    background-color: #f5f5f5;
    font-weight: 600;
    color: #555;
    text-transform: uppercase;
}

.order-table tbody tr:hover {
    background-color: #f9f9f9;
}

.order-table tbody tr:last-child td {
    border-bottom: none;
}

/* 總金額樣式 */
.order-table .amount {
    font-weight: bold;
    color: #d9534f;
}

/* 狀態標籤 */
.order-table .status-pending {
    color: #f0ad4e;
    font-weight: bold;
}

.order-table .status-paid {
    color: #5cb85c;
    font-weight: bold;
}

.order-table .status-completed {
    color: #337ab7;
    font-weight: bold;
}

.order-table .status-cancelled {
    color: #777;
    font-weight: bold;
}

/* 找不到資料的提示 */
.no-data {
    text-align: center;
    padding: 2rem;
    color: #888;
}

/* 分頁器 */
.pagination-container {
    display: flex;
    justify-content: center;
    margin-top: 2rem;
}

/* RWD 響應式設計 */
@media (max-width: 768px) {
    .order-table-wrapper {
        overflow-x: auto;
    }

    .order-table,
    .order-table tbody,
    .order-table tr,
    .order-table td {
        display: block;
    }

    .order-table thead {
        display: none;
    }

    .order-table tr {
        border: 1px solid #f0f0f0;
        margin-bottom: 1rem;
        background-color: #fff;
        border-radius: 8px;
        box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
    }

    .order-table td {
        text-align: right;
        padding-left: 50%;
        position: relative;
    }

    .order-table td::before {
        content: attr(data-label);
        position: absolute;
        left: 1rem;
        width: calc(50% - 1.5rem);
        text-align: left;
        font-weight: bold;
        color: #777;
    }
}
</style>