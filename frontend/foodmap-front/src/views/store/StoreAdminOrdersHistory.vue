<template>
  <h2>過去訂單總覽</h2>
  <div v-if="loading">載入中…</div>
  <table v-else class="table table-hover">
    <thead>
      <tr>
        <th>訂單編號</th>
        <th>會員ID</th>
        <th>總金額</th>
        <th>成立時間</th>
        <th>取貨日期</th>
        <th>取貨時間</th>
        <th>狀態</th>
        <th>操作</th>
      </tr>
    </thead>

    <tbody>
      <tr v-for="o in orders" :key="o.orderId">
        <td>{{ o.orderId }}</td>
        <td>{{ o.memberId }}</td>
        <td>{{ o.orderTotalAmount }}</td>
        <td>{{ String(o.orderTime).slice(0,16) }}</td>
        <td>{{ String(o.pickupDate).slice(0,10) }}</td>
        <td>{{ String(o.pickupTime).slice(0,5) }}</td>
        <td>
  <span :class="statusClass(o.status)">
    {{ statusMap[o.status] }}
  </span>
</td>
        <td>
          <button class="btn btn-sm btn-outline-primary" @click="openDetails(o)">
            查看明細
          </button>
        </td>
      </tr>
      <tr v-if="orders.length===0">
        <td colspan="8" class="text-center text-muted">目前沒有訂單</td>
      </tr>
    </tbody>
  </table>

  <!-- Modal：訂單明細（保留你的樣式，新增 footer + 接單） -->
  <div v-if="showDetail" class="modal-backdrop">
    <div class="modal-card">
      <div class="modal-header">
        <h5 class="modal-title">訂單明細{{ activeOrder?.orderId }}</h5>
        <button class="btn-close" @click="closeDetails">✕</button>
      </div>

      <div class="modal-body">
        <div v-if="detailLoading">明細載入中…</div>
        <table v-else class="table">
          <thead>
            <tr>
              <th>商品</th>
              <th>單價</th>
              <th>數量</th>
              <th>金額</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="d in orderDetails" :key="d.detailId">
              <td>{{ d.productName }}</td>
              <td>{{ d.unitPrice }}</td>
              <td>{{ d.quantity }}</td>
              <td>{{ d.quantity * d.unitPrice }}</td>
            </tr>
            <tr v-if="orderDetails.length === 0">
              <td colspan="4" class="text-center text-muted">此訂單沒有明細</td>
            </tr>
          </tbody>
          <tfoot>
            <tr>
                <td colspan="3" class="text-end fw-bold">總計</td>
                <td class="fw-bold">{{ detailTotal }}</td>
            </tr>
          </tfoot>
        </table>
      </div>

      <div class="modal-footer">
        <button class="btn btn-secondary" @click="closeDetails">關閉</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import axios from '@/plugins/axios';
import { ref, onMounted,computed } from 'vue';

const orders = ref([]);
const loading = ref(false);

// 明細 modal 的狀態
const showDetail = ref(false);
const detailLoading = ref(false);
const acceptLoading = ref(false);      // ✅ 新增：接單按鈕 loading
const activeOrder = ref(null);

const statusMap = {
  Pending: "待付款",
  Paid: "已付款",
  StoreConfirmed: "商家已確認",
  Completed: "已完成",
  Cancelled: "已取消"
};

const statusClass = (status) => {
  switch (status) {
    case 'Pending':        return 'status-pending'
    case 'Paid':           return 'status-paid'
    case 'StoreConfirmed': return 'status-confirmed'
    case 'Completed':      return 'status-completed'
    case 'Cancelled':      return 'status-cancelled'
    default:               return 'status-default'
  }
}

const orderDetails = ref([]);         //明細列表
const detailTotal = computed(() =>
  orderDetails.value.reduce(
    (sum, d) => sum + (Number(d.unitPrice) || 0) * (Number(d.quantity) || 0),
    0
  )
);

const loadMyOrders = async () => {
  loading.value = true;
  try {
    const { data } = await axios.get('/api/stores/GET/history/orders'); // 不用帶任何參數
    orders.value = Array.isArray(data) ? data : [];
  } finally {
    loading.value = false;
  }
};

const openDetails = async (order) => {
  activeOrder.value = order;
  showDetail.value = true;
  detailLoading.value = true;
  try {
    const { data } = await axios.get(`/api/stores/GET/order/details/${order.orderId}`);
    orderDetails.value = Array.isArray(data) ? data : [];
  } catch (e) {
    orderDetails.value = [];
  } finally {
    detailLoading.value = false;
  }
};

const closeDetails = () => {
  showDetail.value = false;
  activeOrder.value = null;
  orderDetails.value = [];
};

onMounted(loadMyOrders);
</script>

<style scoped>
.store-orders .brand { width:28px; height:28px; opacity:.85; }

/* Tabs（熊貓感：圓角膠囊） */
.tabs { display:flex; gap:8px; flex-wrap:wrap; }
.tab{
    border:1px solid #eee; background:#fff; padding:.35rem .8rem; border-radius:999px;
    font-weight:600; cursor:pointer; transition:.15s; user-select:none;
}
.tab:hover{ background:#fafafa; }
.tab.active{ background:#ff2e63; color:#fff; border-color:#ff2e63; }

/* Modal（純 CSS） */
.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,.5);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
  z-index: 2000;
}
.modal-card {
  background: #fff;
  border-radius: 16px;
  width: min(600px, 95%);
  box-shadow: 0 12px 32px rgba(0,0,0,.25);
  overflow: hidden;
  animation: popup .25s ease-out;
}
.modal-header {
  padding: 1rem;
  background: #ff9e63;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: bold;
}
.modal-title { margin: 0; font-size: 1.1rem; }
.btn-close {
  border: 0; background: transparent; font-size: 1.2rem; color: #fff; cursor: pointer; opacity: .8;
}
.btn-close:hover { opacity: 1; }
.modal-body { padding: 1rem; }
.modal-footer {
  padding: .75rem 1rem;
  background: #fafafa;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.status-badge {
  padding: 0.3rem 0.6rem;
  border-radius: 6px;
  font-weight: 600;
  font-size: 0.85rem;
  display: inline-block;
}

.status-pending {
  color: #d48806;  /* 橘黃色字 */
  font-weight: 600;
}

.status-paid {
  color: #722ed1;  /* 紫色字 */
  font-weight: 600;
}

.status-confirmed {
  color: #1890ff;  /* 藍色字 */
  font-weight: 600;
}

.status-completed {
  color: #52c41a;  /* 綠色字 */
  font-weight: 600;
}

.status-cancelled {
  color: #8c8c8c;  /* 灰色字 */
  font-weight: 600;
}

.status-default {
  color: #595959;  /* 預設灰 */
  font-weight: 600;
}
table tfoot td { border-top: 2px solid #eee; }

@keyframes popup { from { transform: translateY(20px); opacity: 0; } to { transform: translateY(0); opacity: 1; } }
</style>
