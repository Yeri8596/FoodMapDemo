<template>
    <nav class="sidebar">
        <div class="sidebar-header">
            <a href="/" class="sidebar-brand">
                食時相伴
            </a>
        </div>

        <ul class="nav flex-column">
            <li class="nav-item">
                <RouterLink to="/admin" class="nav-link">
                    首頁
                </RouterLink>
            </li>

            <li class="nav-item">
                <a href="#" class="nav-link" @click.prevent="toggleMenu('orders')">
                    訂單
                    <span v-if="pending > 0" class="badge rounded-pill bg-danger ms-auto">{{ pending }}</span>
                    <i class="bi bi-chevron-down ms-auto"></i>
                </a>
                <ul class="submenu collapse" :class="{ show: openMenu === 'orders' }">
                    <li class="nav-item">
                        <RouterLink to="/admin/storeadminorders" class="nav-link">
                            今日訂單總覽
                            <span v-if="pending > 0" class="badge rounded-pill bg-danger ms-auto">{{ pending }}</span>
                        </RouterLink>
                    </li>
                    <li class="nav-item">
                        <RouterLink to="/admin/storeadminordershistory" class="nav-link">歷史訂單</RouterLink>
                    </li>
                </ul>
            </li>

            <li class="nav-item">
                <RouterLink to="/admin/editstore" class="nav-link">
                    商家資訊
                </RouterLink>
            </li>

            <li class="nav-item">
                <a href="#" class="nav-link" @click.prevent="toggleMenu('menu')">
                    菜單管理
                    <i class="bi bi-chevron-down ms-auto"></i>
                </a>
                <ul class="submenu collapse" :class="{ show: openMenu === 'menu' }">
                    <li class="nav-item">
                        <RouterLink to="/admin/products" class="nav-link">總覽</RouterLink>
                    </li>
                    <li class="nav-item">
                        <RouterLink to="/admin/productsunavailable" class="nav-link">已停賣或下架產品</RouterLink>
                    </li>
                    <li class="nav-item">
                        <RouterLink to="/admin/deletedproducts" class="nav-link">已刪除產品</RouterLink>
                    </li>
                </ul>
            </li>

            <!-- 訂位管理 -->
            <li class="nav-item">
                <RouterLink to="/admin/storeadminreservations" class="nav-link">訂位管理</RouterLink>
            </li>
        </ul>
    </nav>
</template>

<script>
import axios from '@/plugins/axios'
import { mapState, mapActions } from 'pinia'
import { useBadgeStore } from '@/stores/badge'

export default {
  name: 'AppSidebar',
  data() {
    return {
      openMenu: null,
      _poller: null, // setInterval id
    }
  },
  computed: {
    // ← 從 Pinia 讀 pending（不再用本地 data 的 pending）
    ...mapState(useBadgeStore, ['pending']),
  },
  methods: {
    ...mapActions(useBadgeStore, ['setPending']),
    toggleMenu(menuName) {
      this.openMenu = this.openMenu === menuName ? null : menuName
    },
    // ✅ 用後端真實數據初始化 / 更新徽章
    async fetchBadges() {
      try {
        // 建議由你的 dashboard 或「今日訂單」API 取值
        // 1) 直接拿 pendingOrders：
        const { data } = await axios.get('/api/stores/GET/dashboard')
        const n = Number(data?.pendingOrders) || 0

        // 若你希望「可接單＝Pending + Paid」且 dashboard 沒算，也可改打今日訂單，前端自行統計：
        // const { data } = await axios.get('/api/stores/GET/today/orders')
        // const n = Array.isArray(data) ? data.filter(o => ['Pending','Paid'].includes(o.status)).length : 0

        this.setPending(n)
      } catch (e) {
        // 失敗時避免亂數或殘值
        this.setPending(0)
        // console.error('fetchBadges failed:', e)
      }
    },
  },
  async mounted() {
    await this.fetchBadges()                         // 首次載入抓一次真正數字
    this._poller = setInterval(this.fetchBadges, 15000) // 每 15 秒輪詢更新
  },
  beforeUnmount() {
    clearInterval(this._poller)
    this._poller = null
  },
}
</script>
<style>
:root {
    --sidebar-bg-color: #fff9e6;
    /* 柔和米黃色 */
    --sidebar-border-color: #f0e5d8;
    /* 溫和邊框 */
    --text-color-primary: #3D3D3D;
    --text-color-secondary: #757575;
    --hover-bg-color: #fef5dc;
    --active-bg-color: #f7ccda;
    /* 活躍連結背景 */
    --active-text-color: #d63384;
    /* 活躍連結文字 */
    --submenu-bg-color: #fffdf6;
}
</style>

<style scoped>
.sidebar {
    width: 250px;
    height: 100vh;
    position: fixed;
    top: 0;
    left: 0;
    background-color: var(--sidebar-bg-color);
    border-right: 1px solid var(--sidebar-border-color);
    padding: 1.5rem 1rem;
    overflow-y: auto;
    font-family: 'Segoe UI', 'Helvetica Neue', Arial, sans-serif;
    box-shadow: 2px 0 6px rgba(0, 0, 0, 0.05);
}

.sidebar-header {
    margin-bottom: 1.5rem;
    border-bottom: 1px solid var(--sidebar-border-color);
    padding-bottom: 1rem;
}

.sidebar-brand {
    font-size: 1.75rem;
    font-weight: bold;
    color: #444;
    text-decoration: none;
    display: block;
    transition: color 0.3s;
}

.sidebar-brand:hover {
    color: var(--active-text-color);
}

.nav-link {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0.75rem 1rem;
    color: var(--text-color-primary);
    font-weight: 500;
    border-radius: 6px;
    transition: background-color 0.2s, color 0.2s;
}

.nav-link:hover {
    background-color: var(--hover-bg-color);
    color: #000;
}

.router-link-exact-active {
    background-color: var(--active-bg-color);
    color: var(--active-text-color);
    position: relative;
}

.router-link-exact-active::before {
    content: '';
    position: absolute;
    left: 0;
    top: 50%;
    transform: translateY(-50%);
    width: 4px;
    height: 24px;
    background-color: var(--active-text-color);
    border-radius: 0 4px 4px 0;
}

.submenu {
    padding-left: 1.5rem;
    background-color: var(--submenu-bg-color);
    margin-top: 0.5rem;
    border-radius: 6px;
    transition: all 0.3s ease-in-out;
    overflow: hidden;
}

.submenu .nav-link {
    padding: 0.5rem 1rem;
    font-size: 0.9rem;
    color: var(--text-color-secondary);
}

.submenu .nav-link:hover {
    background-color: var(--hover-bg-color);
    color: #000;
}

.nav-link .bi-chevron-down {
    margin-left: auto;
    transition: transform 0.3s ease;
}

.nav-item.open>.nav-link .bi-chevron-down {
    transform: rotate(180deg);
}

.table>tbody>tr {
    vertical-align: middle;
    transition: background-color 0.2s ease;
}

.table-hover>tbody>tr:hover {
    background-color: #fef6e9;
}

/* ✅ 商品圖片加陰影與動畫 */
.product-image-wrapper {
    width: 80px;
    height: 80px;
    overflow: hidden;
    border-radius: 10px;
    background-color: #fff;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
    transition: transform 0.3s;
}

.product-image-wrapper:hover {
    transform: scale(1.05);
}

.product-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: 10px;
}

/* ✅ 名稱加上字重與陰影 */
.product-name strong {
    font-weight: 600;
    color: #333;
    text-shadow: 0 1px 1px rgba(0, 0, 0, 0.05);
}

/* ✅ 按鈕樣式微調（更圓滑） */
.btn {
    border-radius: 6px;
    transition: all 0.2s ease;
}

.btn-outline-primary:hover {
    background-color: #0d6efd;
    color: #fff;
}

.btn-outline-danger:hover {
    background-color: #dc3545;
    color: #fff;
}

/* ✅ 搜尋框統一大小與間距 */
form input.form-control {
    height: 42px;
}

form .btn {
    height: 42px;
}

/* ✅ 篩選器與搜尋條上下間距一致 */
.row.g-3.mb-4.align-items-end {
    margin-bottom: 1.5rem;
}
</style>