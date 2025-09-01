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
                <form class="flex-grow-1">
                    <input class="form-control rounded-pill px-3" type="search" placeholder="搜尋品牌、門市或商品" />
                </form>
            </div>

            <!-- 右側：功能列 -->
            <div class="d-flex align-items-center">

                <!-- 後台入口 dropdown（集中） -->
                <div class="dropdown me-3">
                    <button class="btn btn-outline-secondary dropdown-toggle" type="button" data-bs-toggle="dropdown">
                        後台入口
                    </button>
                    <ul class="dropdown-menu dropdown-menu-end">

                        <!-- 會員前台 -->
                        <li>
                            <RouterLink class="dropdown-item" to="/">首頁</RouterLink>
                        </li>
                        <li>
                            <RouterLink class="dropdown-item" to="/">瀏覽商品</RouterLink>
                        </li>
                        <li>
                            <RouterLink class="dropdown-item" :to="{ name: 'CartOutside' }">購物車</RouterLink>
                        </li>
                        <li>
                            <RouterLink class="dropdown-item" to="/">會員管理</RouterLink>
                        </li>
                        <li>
                            <RouterLink class="dropdown-item" :to="{ name: 'MyOrders' }">訂單管理</RouterLink>
                        </li>
                        <hr class="dropdown-divider">

                        <!-- 商家後台 -->
                        <li>
                            <RouterLink class="dropdown-item" to="/admin">商家後台</RouterLink>
                        </li>
                        <hr class="dropdown-divider">

                        <!-- 管理員前台 -->
                        <li>
                            <RouterLink class="dropdown-item" :to="{ name: 'Home' }">會員管理</RouterLink>
                        </li>
                        <li>
                            <RouterLink class="dropdown-item" to="/">商家管理</RouterLink>
                        </li>
                        <li>
                            <RouterLink class="dropdown-item" to="/">商品管理</RouterLink>
                        </li>
                        <li>
                            <RouterLink class="dropdown-item" :to="{ name: 'AdminOrders' }">訂單管理</RouterLink>
                        </li>
                        <li>
                            <RouterLink class="dropdown-item" :to="{ name: 'Home' }">評論管理</RouterLink>
                        </li>
                    </ul>
                </div>

                <!-- 購物車 -->
                <div class="me-3">
                    <RouterLink class="cart-icon-wrapper" :to="{ name: 'CartOutside' }"
                        :style="{ '--cart-count': `'${cartStore.memberCartCount}'` }"
                        :class="{ 'has-items': cartStore.memberCartCount > 0 }">
                        <span class="mynaui--cart"></span>
                    </RouterLink>
                </div>

                <!-- 會員資訊卡片 -->
                <div class="user-info dropdown">

                    <!-- 觸發按鈕：頭像 + 名稱 -->
                    <button
                        class="btn dropdown-toggle d-flex align-items-center text-decoration-none border-0 bg-transparent"
                        id="userMenu" data-bs-toggle="dropdown" aria-expanded="false" type="button">

                        <!-- 頭像 -->
                        <img class="rounded-circle me-2" :src="auth.profile?.profilePicture
                            ? 'data:image/jpeg;base64,' + auth.profile.profilePicture
                            : '/src/assets/images/no_image_logo.png'" width="40" height="40" />

                        <!-- 名稱與ID -->
                        <div class="d-flex flex-column text-start">
                            <strong>{{ !auth.isAuthed ? '訪客' : auth.userType }}</strong>
                            <small class="text-muted">{{ auth.email || '未登入' }}</small>
                        </div>
                    </button>

                    <!-- 右上角店家功能 -->
                    <!-- <RouterLink class="d-flex align-items-center me-3 position-relative" :to="{ name: 'StoreLogin' }"
                        style="cursor: pointer;"> -->

                    <!-- 店家專區圖示 -->
                    <!-- <img class="rounded-circle" :src="avatarUrl || '/src/assets/images/storeplace.jpeg'" width="120"
                    height="80" /> -->

                    <!-- 商家專區 -->
                    <!-- <ul class="list-unstyled mb-0 px-2 pb-2">
                        <li><a @click="goTo('user/storeLogin')" class="dropdown-item text-danger">店家登入</a>
                        </li>
                        <li><a @click="goTo('user/storeRegister')" class="dropdown-item text-danger">店家註冊</a></li>
                    </ul> -->
                    <!-- </div> -->



                    <!-- 功能選單 -->
                    <!-- <ul class="list-unstyled mb-0">
                                <li><a @click="goTo('/login/UserLogin')" class="dropdown-item text-danger">登入</a></li> -->
                    <!--未登入 才顯示 -->
                    <!-- <li><a @click="goTo('/member/profile')" class="dropdown-item">帳號設定</a></li>
                                <li><a @click="goTo('/member/favorites')" class="dropdown-item">我的收藏</a></li>
                                <li><a @click="goTo('/member/reservations')" class="dropdown-item">訂單管理</a></li>
                                <li><a @click="doLogout()" class="dropdown-item text-danger">登出</a></li>
                            </ul> -->
                    <!-- </div> -->

                    <!-- 功能選單連結 -->
                    <ul class="dropdown-menu dropdown-menu-end" aria-labelledby="userMenu">
                        <!-- 未登入才顯示 -->
                        <li v-if="!auth.isAuthed">
                            <RouterLink class="dropdown-item" :to="{ name: 'MemberLogin' }">登入</RouterLink>
                        </li>
                        <li v-if="!auth.isAuthed">
                            <RouterLink class="dropdown-item" :to="{ name: 'MemberRegister' }">用戶註冊</RouterLink>
                        </li>
                        <li v-if="!auth.isAuthed">
                            <RouterLink class="dropdown-item" :to="{ name: 'StoreLogin' }">店家登入</RouterLink>
                        </li>
                        <li v-if="!auth.isAuthed">
                            <RouterLink class="dropdown-item" :to="{ name: 'StoreRegister' }">店家註冊</RouterLink>
                        </li>

                        <!-- 已登入才顯示會員功能 -->
                        <li v-if="auth.isAuthed">
                            <RouterLink class="dropdown-item" :to="{ name: 'MemberProfile' }">帳號設定</RouterLink>
                        </li>
                        <li v-if="auth.isAuthed">
                            <RouterLink class="dropdown-item" :to="{ name: 'MemberFavorites' }">我的收藏</RouterLink>
                        </li>
                        <li v-if="auth.isAuthed">
                            <RouterLink class="dropdown-item" :to="{ name: 'MyOrders' }">訂單管理</RouterLink>
                        </li>
                        <li v-if="auth.isAuthed">
                            <RouterLink class="dropdown-item" :to="{ name: 'MyReservations' }">我的訂位</RouterLink>
                        </li>

                        <!-- 登出 -->
                        <li v-if="auth.isAuthed"><a @click="doLogout()" class="dropdown-item text-danger">登出</a></li>
                    </ul>
                </div>
            </div>
        </div>

    </nav>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth';
import { storeToRefs } from 'pinia'
import { useCartStore } from '@/stores/cart';

const router = useRouter()
const showDropdown = ref(false)
const memberStore = useAuthStore();
const auth = useAuthStore();

// 取 Pinia 狀態
const cartStore = useCartStore();
const { memberCartCount } = storeToRefs(cartStore);

// onMounted(() => {
//     cartStore.findCartByMember(1); //先預設memberId=1
// })

//開始取得token資訊
// onMounted(() => {
//     token.value = localStorage.getItem("token");
// });

const { avatarUrl, memberName, memberId } = storeToRefs(memberStore);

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

.mynaui--cart {
    display: inline-block;
    width: 24px;
    height: 24px;
    background-repeat: no-repeat;
    background-size: 100% 100%;
    background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='none' stroke='%23676869' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='M16.5 21a1.5 1.5 0 1 0 0-3a1.5 1.5 0 0 0 0 3m-8 0a1.5 1.5 0 1 0 0-3a1.5 1.5 0 0 0 0 3M3.71 5.4h15.214c1.378 0 2.373 1.27 1.995 2.548l-1.654 5.6C19.01 14.408 18.196 15 17.27 15H8.112c-.927 0-1.742-.593-1.996-1.452zm0 0L3 3'/%3E%3C/svg%3E");
}

.cart-icon-wrapper {
    position: relative;
    display: inline-block;
    padding: 0;
}

/* 購物車數量標籤樣式（使用偽元素） */
.cart-icon-wrapper.has-items::after {
    /* 使用 var() 函式來讀取 Vue 動態設定的 CSS 變數 */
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
</style>
