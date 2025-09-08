<template>
    <!-- Bootstrap 導覽列 navbar -->
    <nav class="navbar navbar-expand-lg bg-white shadow-sm px-4">

        <!-- 整體容器 -->
        <div class="container-fluid d-flex justify-content-between align-items-center">

            <!-- 左側：LOGO -->
            <RouterLink class="navbar-brand brand-logo d-flex align-items-center" :to="{ name: 'Home' }">
                <img src="@/assets/images/logo1.png" alt="食時相伴 Logo" class="logo-img" />
                <span class="logo-text">食<span class="logo-highlight">時</span>相伴</span>
            </RouterLink>

            <!-- 中間：定位按鈕 + 搜尋框 -->
            <div class="d-flex mx-auto align-items-center w-50">
                <el-button type="primary" round size="large" class="me-2 locate-btn" :loading="mapStoreLoading"
                    @click="handleLocate">
                    我的定位
                </el-button>

                <form class="flex-grow-1 d-flex align-items-center" @submit.prevent="performSearch">
                    <el-input v-model="keyword" placeholder="搜尋品牌、門市或商品" class="search-input" clearable>
                        <template #suffix>
                            <el-icon class="search-icon" @click="performSearch"><i class="bi bi-search"></i></el-icon>
                        </template>
                    </el-input>
                </form>
            </div>

            <!-- 右側：功能列 -->
            <div class="navbar-icons">

                <!-- 商家後台 LOGO -->
                <div class="fix-store-icon">
                    <RouterLink :to="{ path: '/admin' }">
                        <Store class="icon-item" stroke-width="2" color="black" />
                    </RouterLink>
                </div>

                <!-- 購物車 -->
                <div v-if="auth.memberId" class="icon-wrapper">
                    <RouterLink class="cart-icon-wrapper" :to="{ name: 'CartOutside' }"
                        :style="{ '--cart-count': `'${cartStore.memberCartCount}'` }"
                        :class="{ 'has-items': cartStore.memberCartCount > 0 }">
                        <span class="mynaui--cart icon-item"></span>
                    </RouterLink>
                </div>

                <!-- 會員資訊卡片（自製 dropdown） -->
                <div class="user-info position-relative" @click.stop="toggleDropdown">
                    <img v-if="auth.isAuthed" class="user-avatar icon-item"
                        :src="auth.profile?.profilePicture ? 'data:image/jpeg;base64,' + auth.profile.profilePicture : '/src/assets/images/no_image_logo.png'" />

                    <i v-else class="bi bi-person-circle fs-4 icon-item"></i>

                    <div v-if="dropdownOpen" class="custom-dropdown shadow">
                        <template v-if="!auth.isAuthed">

                            <!-- 備用的登入註冊按鈕(錦鴻) -->
                            <!-- <RouterLink class="dropdown-item" :to="{ name: 'MemberLogin' }" @click.stop="closeDropdown">
                                登入</RouterLink>
                            <RouterLink class="dropdown-item" :to="{ name: 'MemberRegister' }"
                                @click.stop="closeDropdown">用戶註冊</RouterLink>
                            <RouterLink class="dropdown-item" :to="{ name: 'StoreLogin' }" @click.stop="closeDropdown">
                                店家登入</RouterLink>
                            <RouterLink class="dropdown-item" :to="{ name: 'StoreRegister' }"
                                @click.stop="closeDropdown">店家註冊</RouterLink> -->

                            <!-- 博文修改的  -->
                            <RouterLink class="dropdown-item" :to="{ name: 'MemberLogin' }" @click.stop="closeDropdown">
                                登入 / 註冊
                            </RouterLink>

                            <RouterLink class="dropdown-item" :to="{ name: 'StoreLogin' }" @click.stop="closeDropdown">
                                店家專區
                            </RouterLink>
                        </template>

                        <template v-else>
                            <div class="dropdown-header text-center">
                                <img class="rounded-circle mb-2"
                                    :src="auth.profile?.profilePicture ? 'data:image/jpeg;base64,' + auth.profile.profilePicture : '/src/assets/images/no_image_logo.png'"
                                    width="50" height="50" />
                                <div class="fw-bold">{{ auth.profile?.name || '會員' }}</div>
                            </div>

                            <hr style="border: none; border-top: 1px solid black; margin: -2px 0 6px 0;" />

                            <RouterLink class="dropdown-item" :to="{ name: 'MemberProfile' }"
                                @click.stop="closeDropdown">帳號設定</RouterLink>
                            <RouterLink class="dropdown-item" :to="{ name: 'MemberFavorites' }"
                                @click.stop="closeDropdown">我的收藏</RouterLink>
                            <RouterLink class="dropdown-item" :to="{ name: 'MyReservations' }"
                                @click.stop="closeDropdown">我的訂位</RouterLink>
                            <RouterLink class="dropdown-item" :to="{ name: 'MyReviews' }" @click.stop="closeDropdown">
                                我的評論</RouterLink>
                            <RouterLink class="dropdown-item" :to="{ name: 'MemberMap' }" @click.stop="closeDropdown">
                                美食地圖
                            </RouterLink>
                            <RouterLink class="dropdown-item" :to="{ name: 'MyOrders' }" @click.stop="closeDropdown">
                                我的訂單</RouterLink>

                            <a class="dropdown-item text-danger" href="#" @click.prevent="handleLogout">登出</a>
                        </template>
                    </div>
                </div>
            </div>
        </div>
    </nav>
</template>

<script setup>
import { onMounted, ref, onBeforeUnmount, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth';
import { useCartStore } from '@/stores/cart';
import { Store } from "lucide-vue-next";
import api from '@/plugins/axios'
import { storeToRefs } from 'pinia'
import { useSearchStore } from '@/stores/searchStore'
import { useMapStore } from '@/stores/map'
import { ElInput } from 'element-plus'

const router = useRouter()
const dropdownOpen = ref(false)
const auth = useAuthStore();
const cartStore = useCartStore();
const searchStore = useSearchStore()
const { keyword } = storeToRefs(searchStore);
const searchText = ref('')
const mapStore = useMapStore()
const mapStoreLoading = ref(false)

async function handleLocate() {
    //  若未登入會員，導向登入頁
    if (!auth.isAuthed) {
        router.push({ name: 'MemberLogin' });
        return;
    }

    mapStoreLoading.value = true

    try {
        await mapStore.locateMe().catch(() => { })
    } finally {
        setTimeout(() => {
            mapStoreLoading.value = false
        }, 500) // 模擬定位延遲，避免閃爍
    }
}

onMounted(() => {
    // cartStore.findCartByMember(auth.memberId);
    document.addEventListener('click', onClickOutside);
    document.addEventListener('keydown', onEscClose);

    if (auth.memberId) {
        cartStore.findCartByMember(auth.memberId);
    }
})

onBeforeUnmount(() => {
    document.removeEventListener('click', onClickOutside);
    document.removeEventListener('keydown', onEscClose);
})

function toggleDropdown() {
    dropdownOpen.value = !dropdownOpen.value;
}

function closeDropdown() {
    dropdownOpen.value = false;
}

function onClickOutside(e) {
    if (!e.target.closest('.user-info')) {
        dropdownOpen.value = false;
    }
}

function onEscClose(e) {
    if (e.key === 'Escape') {
        dropdownOpen.value = false;
    }
}

function handleLogout() {
    auth.logout();
    dropdownOpen.value = false;
    router.push({ name: 'Home' });
}

async function fetchStores(kw = '', categoryId = null) {
    try {
        let url = '/api/stores'
        const params = []
        if (kw && kw.trim() !== '') params.push(`keyword=${encodeURIComponent(kw.trim())}`)
        if (categoryId) params.push(`categoryId=${categoryId}`)
        if (params.length > 0) url += `?${params.join('&')}`

        const { data } = await api.get(url)
        console.log('查詢結果:', data)   // 先印出結果；之後可導到列表頁或存到 Pinia
        return data
    } catch (err) {
        console.error('查詢店家失敗:', err)
        return []
    }
}

// ✅ 新增：綁定搜尋框提交（呼叫 fetchStores）
async function performSearch() {
    await searchStore.searchStores();
    // 執行搜尋後，跳轉到首頁或搜尋結果頁來顯示結果
    if (router.currentRoute.value.name !== 'Home') {
        router.push({ name: 'Home' });
    }
}

watch(() => searchStore.keyword, async (newVal) => {
    if (!newVal.trim()) {
        searchStore.searchResults = [];  // 清空搜尋結果 → 顯示所有店家
    }
});
</script>

<style scoped>
.navbar {
    background-color: #fffaf3 !important;
    /* 米白色背景 */
    border-bottom: 1px solid #f3e9d2;
    /* 淡米黃分隔線 */
}

.custom-dropdown {
    position: absolute;
    top: 120%;
    right: 0;
    background-color: #ffffff;
    border: 1px solid #dee2e6;
    border-radius: 10px;
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
    min-width: 200px;
    z-index: 999;
    padding: 10px;
}

.dropdown-item {
    padding: 10px 16px;
    cursor: pointer;
    font-size: 0.95rem;
    color: #333;
    transition: background-color 0.2s;
    display: block;
    text-decoration: none;
}

.dropdown-item:hover {
    background-color: #f8f9fa;
    border-radius: 6px;
}

.dropdown-header {
    padding: 12px 16px;
    font-size: 0.95rem;
}

.text-danger {
    color: #dc3545 !important;
    font-weight: 500;
}

.user-info {
    display: flex;
    align-items: center;
    cursor: pointer;
    position: relative;
}

/* 頭像圖示與大小統一 */
.user-avatar {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    object-fit: cover;
}

/* logo 樣式 */
:deep(.navbar-brand.brand-logo) {
    margin-left: 40px;
    font-size: 1.8rem !important;
    font-weight: 700 !important;
    color: #5c3d2e !important;
    /* 深咖啡字 */
    font-family: "Microsoft JhengHei", "PingFang TC", sans-serif;
    text-decoration: none !important;
    letter-spacing: 2px;
    display: flex;
    align-items: center;
    height: 60px;
}

:deep(.navbar-brand.brand-logo:hover) {
    color: burlywood !important;
}

:deep(.navbar-brand .logo-highlight) {
    color: burlywood;
}

/* 對整個 icon 容器統一設定 */
.navbar-icons {
    display: flex;
    align-items: center;
    gap: 12px;
    height: 60px;
}

.icon-item {
    width: 24px;
    height: 24px;
    display: flex;
    align-items: center;
    justify-content: center;
}

/* 每個 icon 外層強制一致尺寸與對齊 */
.icon-wrapper {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 40px;
    height: 40px;
}

/* 商家圖示 lucide-icon 尺寸調整 */
.icon-wrapper svg {
    width: 24px;
    height: 24px;
}

.mynaui--cart {
    width: 24px;
    height: 24px;
    background-repeat: no-repeat;
    background-size: contain;
    background-position: center;
    background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='none' stroke='%23676869' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='M16.5 21a1.5 1.5 0 1 0 0-3a1.5 1.5 0 0 0 0 3m-8 0a1.5 1.5 0 1 0 0-3a1.5 1.5 0 0 0 0 3M3.71 5.4h15.214c1.378 0 2.373 1.27 1.995 2.548l-1.654 5.6C19.01 14.408 18.196 15 17.27 15H8.112c-.927 0-1.742-.593-1.996-1.452zm0 0L3 3'/%3E%3C/svg%3E");
}

.cart-icon-wrapper.has-items::after {
    content: var(--cart-count);
    position: absolute;
    top: -1px;
    right: -2px;
    background-color: #f04e4e;
    color: #fff;
    border-radius: 999px;
    padding: 1px 4px;
    font-size: 11px;
    font-weight: bold;
    min-width: 14px;
    height: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.2s ease;
}

/* 購物車圖示自帶的 span 尺寸也一致 */
.cart-icon-wrapper {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    height: 32px;
    width: 32px;
}

/* 商家 icon（最左邊）不動 */
.fix-store-icon {
    margin-top: 2px;
}

/*logo*/
.brand-logo {
    display: flex;
    align-items: center;
    gap: 4px;
    /* 圖文距離：想更貼可改 2px */
    white-space: nowrap;
    /* 品牌不斷行 */
}

/* 放大圖示（想再大可改 64px） */
.logo-img {
    height: 54px;
    /* 原 48 → 60 */
    width: auto;
    object-fit: contain;
}

/* 調整字距，避免看起來太疏 */
.logo-text {
    letter-spacing: 0.5px;
    /* 之前有 2px，會顯鬆 */
}

/* 定位按鈕 */
:deep(.el-button.locate-btn) {
    background-color: burlywood !important;
    border-color: burlywood !important;
    color: white !important;
    font-weight: bold;
    height: 30px;
    line-height: 1;
    display: flex;
    align-items: center;
}

:deep(.el-button.locate-btn:hover),
:deep(.el-button.locate-btn:focus) {
    background-color: #d1a768 !important;
    border-color: #d1a768 !important;
}

:deep(.el-button.locate-btn.is-loading) {
    background-color: #d1a768 !important;
    border-color: #d1a768 !important;
}

:deep(.el-input.search-input .el-input__wrapper) {
    height: 30px;
    border-radius: 18px;
    font-size: 14px;
    display: flex;
    align-items: center;
}

/* 搜尋 icon 對齊 */
.search-icon {
    color: #a08c74;
    font-size: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: color 0.2s;
}

.search-icon:hover {
    color: #5c3d2e;
}
</style>