<template>
    <!-- Bootstrap 導覽列 navbar -->
    <nav class="navbar navbar-expand-lg bg-white shadow-sm px-4">

        <!-- 整體容器 -->
        <div class="container-fluid d-flex justify-content-between align-items-center">

            <!-- 左側：LOGO -->
            <RouterLink class="navbar-brand brand-logo" :to="{ name: 'Home' }">
                食<span class="logo-highlight">時</span>相伴
            </RouterLink>

            <!-- 中間：地區選單 + 搜尋框 -->
            <div class="d-flex mx-auto align-items-center w-50">

                <!-- 地區下拉 -->
                <div class="me-2" style="min-width: 150px;">
                    <select class="form-select rounded-pill">
                        <option>高雄市前金區</option>
                        <option>台北市信義區</option>
                        <option>台中市西屯區</option>
                    </select>
                </div>

                <!-- 搜尋框 -->
                <form class="flex-grow-1" @submit.prevent="performSearch">
                    <input
                    class="form-control rounded-pill px-3"
                    type="search"
                    placeholder="搜尋品牌、門市或商品"
                    v-model="keyword"
                    />
                </form>
            </div>

            <!-- 右側：功能列 -->
            <div class="navbar-icons">

                <!-- 訂單管理 -->
                <RouterLink :to="{ name: 'AdminOrders' }">
                    <FileText class="icon-item" stroke-width="2" color="black" />
                </RouterLink>

                <!-- 商家後台 LOGO -->
                <RouterLink :to="{ path: '/admin' }">
                    <Store class="icon-item" stroke-width="2" color="black" />
                </RouterLink>

                <!-- 購物車 -->
                <RouterLink class="cart-icon-wrapper" :to="{ name: 'CartOutside' }"
                    :style="{ '--cart-count': `'${cartStore.memberCartCount}'` }"
                    :class="{ 'has-items': cartStore.memberCartCount > 0 }">
                    <span class="mynaui--cart icon-item"></span>
                </RouterLink>

                <!-- 會員資訊卡片 -->
                <div class="user-info dropdown">

                    <!-- 觸發按鈕 -->
                    <button
                        class="btn dropdown-toggle d-flex align-items-center text-decoration-none border-0 bg-transparent"
                        id="userMenu" data-bs-toggle="dropdown" aria-expanded="false" type="button">

                        <!-- 登入後：顯示頭像 -->
                        <img v-if="auth.isAuthed" class="user-avatar icon-item" :src="auth.profile?.profilePicture
                            ? 'data:image/jpeg;base64,' + auth.profile.profilePicture
                            : '/src/assets/images/no_image_logo.png'" />

                        <!-- 未登入：顯示 icon -->
                        <i v-else class="bi bi-person-circle fs-4 icon-item"></i>
                    </button>

                    <!-- 功能選單連結 -->
                    <ul class="dropdown-menu dropdown-menu-end" aria-labelledby="userMenu">

                        <!-- 未登入才顯示 -->
                        <template v-if="!auth.isAuthed">
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'MemberLogin' }">登入</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'MemberRegister' }">用戶註冊</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'StoreLogin' }">店家登入</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'StoreRegister' }">店家註冊</RouterLink>
                            </li>
                        </template>

                        <!-- 已登入顯示 -->
                        <template v-if="auth.isAuthed">

                            <!-- 頭像 + 名稱 -->
                            <li class="dropdown-header text-center">
                                <img class="rounded-circle mb-2" :src="auth.profile?.profilePicture
                                    ? 'data:image/jpeg;base64,' + auth.profile.profilePicture
                                    : '/src/assets/images/no_image_logo.png'" width="50" height="50" />
                                <div class="fw-bold">{{ auth.profile?.name || '會員' }}</div>
                            </li>

                            <li>
                                <hr class="dropdown-divider" />
                            </li>

                            <!-- 會員功能 -->
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'MemberProfile' }">帳號設定</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'MemberFavorites' }">我的收藏</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'MyOrders' }">訂單管理</RouterLink>
                            </li>
                            <li>
                                <RouterLink class="dropdown-item" :to="{ name: 'MyReservations' }">我的訂位</RouterLink>
                            </li>

                            <!-- 登出 -->
                            <li><a @click="doLogout()" class="dropdown-item text-danger">登出</a></li>
                        </template>
                    </ul>
                </div>
            </div>
        </div>

    </nav>
</template>

<script setup>
import { onMounted, ref,watch } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth';
import { storeToRefs } from 'pinia'
import { useCartStore } from '@/stores/cart';
import { Store, FileText } from "lucide-vue-next";
import api from '@/plugins/axios'
import { useSearchStore } from '@/stores/searchStore';


const router = useRouter()
const searchText = ref('') 
const showDropdown = ref(false)
const memberStore = useAuthStore();
const auth = useAuthStore();
const searchStore = useSearchStore();
const { keyword } = storeToRefs(searchStore); 


// 取 Pinia 狀態
const cartStore = useCartStore();
// const { memberCartCount } = storeToRefs(cartStore);

onMounted(() => {
    cartStore.findCartByMember(auth.memberId);
})

//開始取得token資訊
// onMounted(() => {
//     token.value = localStorage.getItem("token");
// });
const { avatarUrl, memberName, memberId } = storeToRefs(memberStore);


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



// 點選選單後跳轉
function goTo(path) {
    showDropdown.value = false
    router.push(path)
}

// 登出
function doLogout() {
    auth.logout(); // 清掉 token / 狀態
    router.push({ name: 'Home' });  // 轉回首頁
}

watch(() => searchStore.keyword, async (newVal) => {
  if (!newVal.trim()) {
    searchStore.searchResults = [];  // 清空搜尋結果 → 顯示所有店家
  }
});

</script>

<style scoped>
.dropdown-item {
    padding: 10px 16px;
    cursor: pointer;
    font-size: 0.95rem;
    color: #333;
}

.dropdown-item:hover {
    background-color: #f8f9fa;
    border-radius: 4px;
}

.dropdown-box {
    width: 220px;
    top: 48px;
    right: 0;
    background: #fff;
    border-radius: 10px;
    overflow: hidden;
    z-index: 999;
}

.user-info {
    display: flex;
    align-items: center;
}

.text-danger {
    color: #dc3545 !important;
    font-weight: 500;
}

/* LOGO 樣式 */
:deep(.navbar-brand.brand-logo) {
    margin-left: 40px;
    font-size: 1.8rem !important;
    font-weight: 700 !important;
    color: #222 !important;
    font-family: "Microsoft JhengHei", "PingFang TC", sans-serif;
    text-decoration: none !important;
    letter-spacing: 2px;
}

:deep(.navbar-brand.brand-logo:hover) {
    color: burlywood !important;
}

:deep(.navbar-brand .logo-highlight) {
    color: burlywood;
}

/* ================= Navbar 右側統一對齊 ================= */

/* 統一控制右側 icon 區域 */
.navbar-icons {
    display: flex;
    align-items: center;
    gap: 16px;
    /* icon 之間的距離 */
}

/* 每個 icon 統一大小 */
.icon-item {
    width: 24px;
    height: 24px;
    display: flex;
    align-items: center;
    justify-content: center;
}

/* 購物車 icon */
.mynaui--cart {
    width: 24px;
    height: 24px;
    background-repeat: no-repeat;
    background-size: contain;
    background-position: center;
    background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='none' stroke='%23676869' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='M16.5 21a1.5 1.5 0 1 0 0-3a1.5 1.5 0 0 0 0 3m-8 0a1.5 1.5 0 1 0 0-3a1.5 1.5 0 0 0 0 3M3.71 5.4h15.214c1.378 0 2.373 1.27 1.995 2.548l-1.654 5.6C19.01 14.408 18.196 15 17.27 15H8.112c-.927 0-1.742-.593-1.996-1.452zm0 0L3 3'/%3E%3C/svg%3E");
}

/* 購物車數量標籤 */
.cart-icon-wrapper.has-items::after {
    content: var(--cart-count);
    position: absolute;
    top: -5px;
    right: -10px;
    background-color: #f04e4e;
    color: #fff;
    border-radius: 50%;
    padding: 2px 6px;
    font-size: 10px;
    line-height: 1;
    white-space: nowrap;
}

.cart-icon-wrapper {
    position: relative;
    /* 讓 ::after 的絕對定位依附在購物車本身 */
    display: inline-flex;
    /* 保持 icon 水平置中 */
    align-items: center;
    justify-content: center;
}

/* 頭像 */
.user-avatar {
    width: 28px;
    height: 28px;
    border-radius: 50%;
    object-fit: cover;
}
</style>
