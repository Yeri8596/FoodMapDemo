<template>
    <!-- Bootstrap 導覽列 navbar -->
    <nav class="navbar navbar-expand-lg bg-body-tertiary">

        <!-- 整體容器（左右分區） -->
        <div class="container-fluid  d-flex justify-content-between align-items-center">

            <!-- 左側：LOGO + 漢堡選單 + 下拉選單群組 -->
            <div class="d-flex align-items-center">

                <!-- 網站 LOGO（點選回首頁） -->
                <RouterLink class="navbar-brand" to="/">食時相伴</RouterLink>

                <!-- Bootstrap 漢堡選單（小螢幕收合用） -->
                <button class="navbar-toggler" type="button" data-bs-toggle="collapse"
                    data-bs-target="#navbarNavDropdown" aria-controls="navbarNavDropdown" aria-expanded="false"
                    aria-label="Toggle navigation">
                    <span class="navbar-toggler-icon"></span>
                </button>

                <!-- 收合選單區塊（預設展開） -->
                <div class="collapse navbar-collapse" id="navbarNavDropdown">
                    <ul class="navbar-nav">

                        <!-- 會員前台選單 -->
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown"
                                aria-expanded="false">
                                會員前台
                            </a>
                            <ul class="dropdown-menu">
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

                                <li>
                                    <RouterLink class="dropdown-item" to="/">我的收藏店家</RouterLink>
                                </li>
                            </ul>
                        </li>

                        <!--  商家前台（單一頁） -->
                        <li class="nav-item dropdown">
                            <RouterLink class="nav-link dropdown-toggle" to="/admin">商家前台</RouterLink>
                        </li>

                        <!--  管理員後台選單 -->
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown"
                                aria-expanded="false">
                                管理員前台
                            </a>
                            <ul class="dropdown-menu">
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
                        </li>
                    </ul>
                </div>
            </div>

            
            <!-- 右上角店家功能 -->
            <RouterLink class="d-flex align-items-center me-3 position-relative" :to="{ name: 'StoreLogin' }" 
                style="cursor: pointer;">

                <!-- 店家專區圖示 -->
                <img class="rounded-circle" :src="avatarUrl || '/src/assets/images/storeplace.jpeg'" width="120"
                    height="80" />
            
                <!-- 商家專區 -->
                <!-- <ul class="list-unstyled mb-0 px-2 pb-2">
                    <li><a @click="goTo('user/storeLogin')" class="dropdown-item text-danger">店家登入</a></li> 
                    <li><a @click="goTo('user/storeRegister')" class="dropdown-item text-danger">店家註冊</a></li> 
                </ul> -->
            </RouterLink>       

            <!-- 右上角會員頭像 -->
            <div class="d-flex align-items-center me-4 position-relative" @click="toggleDropdown"
                style="cursor: pointer;">

                <!-- 頭像圖示 -->
                <img class="rounded-circle" :src="avatarUrl || '/src/assets/images/no_image_logo.png'" width="36"
                    height="36" />

                <!-- Dropdown 展開選單（從頭像下方展開 -->
                <div v-if="showDropdown" class="position-absolute bg-white shadow rounded dropdown-box">

                    <!-- 顯示會員資訊（暱稱與 ID） -->
                    <div class="d-flex align-items-center mb-2 px-2 pt-2">
                        <img class="rounded-circle me-2" :src="avatarUrl || '/src/assets/images/no_image_logo.png'"
                            width="36" height="36" />
                        <div>
                            <strong>test</strong><br />
                            <small>test123</small>
                        </div>
                    </div>
                    <hr class="my-1" />>
                    


                    <!-- 功能選單連結 -->
                    <ul class="list-unstyled mb-0 px-2 pb-2">
                        <li><RouterLink class="dropdown-item" :to="{ name: 'MemberLogin' }">登入</RouterLink></li> 
                        <li><RouterLink class="dropdown-item" :to="{ name: 'MemberRegister' }">用戶註冊</RouterLink></li>
                        <li><RouterLink class="dropdown-item" :to="{ name: 'StoreLogin' }">店家登入</RouterLink></li> 
                        <li><RouterLink class="dropdown-item" :to="{ name: 'StoreRegister' }">店家註冊</RouterLink></li>

                        <!--未登入 才顯示 -->
                        <li><a @click="goTo('/member/profile')" class="dropdown-item">帳號設定</a></li>
                        <li><a @click="goTo('/member/favorites')" class="dropdown-item">我的收藏</a></li>
                        <li><a @click="goTo('/member/reservations')" class="dropdown-item">訂單管理</a></li>
                        <li><a @click="doLogout()" class="dropdown-item text-danger">登出</a></li>
                    </ul>
                </div>
            </div>

        </div>
    </nav>

</template>

<script setup>
import Home from './Home.vue';
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth';
import { storeToRefs } from 'pinia'


const router = useRouter()
const showDropdown = ref(false)
// const avatarUrl = '/src/assets/images/no_image_logo.png'
const memberStore = useAuthStore();
// 取 Pinia 狀態

const auth =useAuthStore();

//開始取得token資訊
// onMounted(() => {
//     token.value = localStorage.getItem("token");
// });

const { avatarUrl } = storeToRefs(memberStore);

// 點擊頭像時切換 dropdown 顯示狀態
function toggleDropdown() {
    showDropdown.value = !showDropdown.value
}

// 點選選單後關閉 dropdown 並跳轉到對應路由
function goTo(path) {
    showDropdown.value = false
    router.push(path)
}

// 登出（之後可改為清除登入狀態）
function doLogout() {
    auth.logout();              // 清掉 token / 狀態
    router.push({ name: 'Home' });  // 轉回首頁
}

// 頁面載入時載入會員資料
// onMounted(() => {
//     memberStore.fetchMember()
// })
</script>

<style>
.dropdown-item {
    padding: 6px 12px;
    cursor: pointer;
}

.dropdown-item:hover {
    background-color: #f8f9fa;
    border-radius: 4px;
}

/* 下拉選單固定寬度與位置 */
.dropdown-box {
    width: 200px;
    top: 48px;
    /* 在頭像下方 */
    right: 0;
    z-index: 999;
}

.navbar-brand {
    font-size: 1.3rem;
}
</style>