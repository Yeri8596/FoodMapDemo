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
            <i class="bi bi-chevron-down ms-auto"></i>
            </a>
            <ul class="submenu collapse" :class="{ show: openMenu === 'orders' }">
            <li class="nav-item">
                <RouterLink to="/orders/overview" class="nav-link">總覽</RouterLink>
            </li>
            <li class="nav-item">
                <RouterLink to="/orders/history" class="nav-link">歷史訂單</RouterLink>
            </li>
            </ul>
        </li>

        <li class="nav-item">
            <RouterLink to="/business-management" class="nav-link">
            商家管理
            </RouterLink>
        </li>
        
        <li class="nav-item">
            <RouterLink to="/admin/stores" class="nav-link">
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
                <RouterLink to="/menu-management/categories" class="nav-link">餐點分類</RouterLink>
            </li>
            </ul>
        </li>
        </ul>
    </nav>
</template>

<script>
export default {
    name: 'AppSidebar',
    data() {
        return {
        // 用來追蹤當前哪個子選單是展開的
        openMenu: null,
        };
    },
    methods: {
        // 點擊主選單時，切換對應子選單的展開/收合狀態
        toggleMenu(menuName) {
        if (this.openMenu === menuName) {
            this.openMenu = null; // 如果點擊的是已經展開的，就收合
        } else {
            this.openMenu = menuName; // 否則就展開點擊的那個
        }
        },
    },
};
</script>

<style scoped>

:root {
  --sidebar-bg-color: #FDFBF5; /* 主要暖色背景 */
  --sidebar-border-color: #EFEBE5; /* 邊框顏色 */
  --text-color-primary: #3D3D3D; /* 主要文字顏色 */
  --text-color-secondary: #757575; /* 次要文字顏色 */
  --hover-bg-color: #F5F1E9; /* 滑鼠懸停背景色 */
  --active-bg-color: #FFF0F5; /* 活躍連結背景 (維持粉色系) */
  --active-text-color: #D63384; /* 活躍連結文字 (維持粉色系) */
}

.sidebar {
    width: 250px; /* 側邊欄寬度 */
    height: 100vh; /* 佔滿整個螢幕高度 */
    position: fixed; /* 固定在畫面上 */
    top: 0;
    left: 0;
    background-color: var(--sidebar-bg-color); /* [修改] 使用新的背景色 */
     border-right: 1px solid var(--sidebar-border-color); /* [修改] 使用新的邊框色 */
    border-right: 1px solid #e0e0e0;
    padding: 1rem;
    overflow-y: auto; /* 當內容過多時顯示滾動條 */
    font-family: 'Helvetica Neue', Arial, sans-serif;
}

.sidebar-header {
    padding-bottom: 1rem;
    margin-bottom: 1rem;
    border-bottom: 1px solid #e0e0e0;
}

.sidebar-brand {
    font-size: 1.5rem;
    font-weight: bold;
    color: #333;
    text-decoration: none;
}

.nav-link {
    display: flex;
    align-items: center;
    padding: 0.75rem 1rem;
    color: #555;
    font-weight: 500;
    border-radius: 6px;
    transition: background-color 0.2s, color 0.2s;
}

.nav-link:hover {
    background-color: #f5f5f5;
    color: #000;
}

/* Vue Router 會為當前活躍的連結自動加上這個 class */
.router-link-exact-active {
    background-color: #fff0f5; /* 粉色背景 */
    color: #d63384; /* 粉色文字 */
    position: relative;
}

/* 用偽元素來製作左邊的粉色指示條 */
.router-link-exact-active::before {
    content: '';
    position: absolute;
    left: 0;
    top: 50%;
    transform: translateY(-50%);
    width: 4px;
    height: 24px;
    background-color: #d63384;
    border-radius: 0 4px 4px 0;
}

.submenu {
    padding-left: 1.5rem;
    background-color: #fafafa;
    margin: 0.5rem 0;
    border-radius: 6px;
}

.submenu .nav-link {
    padding: 0.5rem 1rem;
    font-size: 0.9rem;
}

/* 讓箭頭旋轉 */
.nav-link .bi-chevron-down {
    transition: transform 0.3s ease;
}

.submenu.show ~ .nav-link .bi-chevron-down {
    transform: rotate(180deg);
}

</style>