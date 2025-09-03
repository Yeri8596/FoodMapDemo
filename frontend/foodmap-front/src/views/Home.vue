<script setup>
import { ref, onMounted, watch, computed } from "vue";
import axios from "@/plugins/axios";
import noImage from "@/assets/images/no_image_logo.png";
import { RouterLink, useRouter } from "vue-router";
import { useAuthStore } from "@/stores/auth";
import { Toast } from "bootstrap";  // 引入 bootstrap toast
import { useSearchStore } from '@/stores/searchStore';
import { storeToRefs } from 'pinia';


// 存放店家資料
const stores = ref([]);
const toastMsg = ref("");
const toastEl = ref(null);
let toastInstance = null;

// 從 Pinia auth 取得目前登入者 ID
const auth = useAuthStore();

const router = useRouter()


// 關鍵字查詢
const searchStore = useSearchStore();
const { searchResults } = storeToRefs(searchStore);


// 預設輪播圖片
const banners = [
    { id: 1, image: "https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=1200&h=400&fit=crop" },
    { id: 2, image: "https://images.unsplash.com/photo-1600891964599-f61ba0e24092?w=1200&h=400&fit=crop" },
    { id: 3, image: "https://images.unsplash.com/photo-1553621042-f6e147245754?w=1200&h=400&fit=crop" },
    { id: 4, image: "https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=1200&h=400&fit=crop" },
    { id: 5, image: "https://images.unsplash.com/photo-1525755662778-989d0524087e?w=1200&h=400&fit=crop" },
];

// 載入店家 + 收藏清單
onMounted(async () => {
    try {
        // 1. 取得所有店家清單
        const res = await axios.get("/api/stores");
        stores.value = res.data;

        // 2. 取得會員的收藏清單
        let favorites = [];
        if (auth.profile?.memberId) {
            const favRes = await axios.get(`/api/favorites/members/${auth.profile.memberId}`);
            favorites = favRes.data;
        }

        // 3. 把收藏狀態整合進每個店家物件
        stores.value = res.data.map(store => ({
            ...store,
            // ← ES6 展開運算子：把 store 物件的所有屬性展開
            // 例如 { id, storeName, address, openingTime, closingTime }

            isFavorite: favorites.some(fav => fav.storeId === store.id)
            // ↑ 新增一個欄位 isFavorite（布林值）
            // 如果收藏清單裡有跟這個店家相同的 storeId，就回傳 true
            // 否則就是 false
        }));
    } catch (err) {
        console.error("載入店家資料失敗", err);
    }
});



// 精選餐廳 (評分最高前 4 家)
const featuredStores = computed(() =>
    [...stores.value].sort((a, b) => (b.rating || 0) - (a.rating || 0)).slice(0, 4)
);

// 最新加入
const newStores = computed(() =>
    [...stores.value].sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt)).slice(0, 4)
);


const displayStores = computed(() =>
    searchResults.value.length > 0 ? searchResults.value : stores.value
);

// 收藏 / 取消收藏
const toggleFavorite = async (store) => {
    // 如果未登入，導向登入頁
    if (!auth.profile?.memberId) {
        router.push({ name: "MemberLogin" })
        return
    }

    try {
        const res = await axios.post("/api/favorites/toggle", {
            storeId: store.id,
            memberId: auth.profile?.memberId
        });

        // 操作完 → 重新撈收藏清單
        const favRes = await axios.get(`/api/favorites/members/${auth.profile.memberId} `);
        // 
        const favorites = favRes.data;

        stores.value = stores.value.map(s => ({
            ...s,
            isFavorite: favorites.some(fav => fav.storeId === s.id)
        }));

        // 顯示不同提示
        const action = res.data.favoriteId ? "已加入收藏" : "已取消收藏";
        showToast(action);
    } catch (err) {
        console.error("收藏功能失敗", err);
    }
};

// 顯示提示訊息
function showToast(msg) {
    toastMsg.value = msg;
    if (!toastInstance && toastEl.value) {
        toastInstance = new Toast(toastEl.value, { delay: 2000 });
    }
    toastInstance.show();
}

// 顯示時間格式
function formatTime(time) {
    if (!time) return "";          // 避免 null / undefined 出錯
    return time.substring(0, 5);   // 截取字串前 5 個字元 → HH:mm
}

// 監聽登入狀態 → 登出時清空收藏狀態
watch(() => auth.token, (newToken) => {
    if (!newToken) {
        stores.value = stores.value.map(store => ({
            ...store,
            isFavorite: false
        }));
    }
});
</script>

<template>
    <div>
        <!-- Banner / Carousel -->
        <div id="carouselExample" class="carousel slide carousel-fade" data-bs-ride="carousel" data-bs-interval="3000"
            data-bs-wrap="true">

            <!-- 小圓點指示器 -->
            <div class="carousel-indicators">
                <button v-for="(banner, index) in banners" :key="banner.id" type="button"
                    data-bs-target="#carouselExample" :data-bs-slide-to="index" :class="{ active: index === 0 }"
                    :aria-current="index === 0 ? 'true' : undefined" :aria-label="`Slide ${index + 1}`">
                </button>
            </div>

            <!-- 輪播圖片 -->
            <div class="carousel-inner">
                <div v-for="(banner, index) in banners" :key="banner.id"
                    :class="['carousel-item', { active: index === 0 }]">
                    <img :src="banner.image" class="d-block w-100" alt="banner" />
                    <div class="carousel-caption d-none d-md-block">
                        <h5>{{ banner.title }}</h5>
                    </div>
                </div>
            </div>

            <!-- 左右切換箭頭 -->
            <button class="carousel-control-prev" type="button" data-bs-target="#carouselExample" data-bs-slide="prev">
                <span class="carousel-control-prev-icon"></span>
            </button>

            <button class="carousel-control-next" type="button" data-bs-target="#carouselExample" data-bs-slide="next">
                <span class="carousel-control-next-icon"></span>
            </button>
        </div>

        <!-- 精選餐廳區塊 -->
        <section class="py-5 bg-white">
            <div class="container">
                <h3 class="fw-bold mb-4 text-start">
                    <i class="bi text-warning me-2"></i> 精選餐廳
                </h3>
                <div class="row g-4">
                    <div class="col-md-3 col-sm-6" v-for="store in featuredStores" :key="store.id">
                        <div class="card store-card h-100 shadow-sm">
                            <div class="position-relative">
                                <RouterLink :to="{ name: 'Menu', params: { id: store.id } }">
                                    <img :src="store.photoUrl ? store.photoUrl : noImage" class="card-img-top store-img"
                                        alt="store image" />
                                </RouterLink>

                                <!-- 收藏按鈕 -->
                                <i :class="[
                                    'position-absolute', 'top-0', 'end-0', 'm-2', 'fs-5',
                                    store.isFavorite ? 'bi bi-heart-fill text-danger' : 'bi bi-heart'
                                ]" role="button" title="切換收藏" @click="toggleFavorite(store)">
                                </i>
                            </div>
                            <div class="card-body text-center">
                                <RouterLink :to="{ name: 'Menu', params: { id: store.id } }"
                                    class="text-decoration-none text-dark">
                                    <h5 class="card-title fw-bold mb-2">{{ store.name }}</h5>
                                    <div class="d-flex align-items-center justify-content-start info-text">
                                        <span class="me-3 d-flex align-items-center">
                                            <i class="bi bi-star-fill text-warning me-1"></i>
                                            {{ store.rating ? store.rating.toFixed(1) : '尚無評分' }}
                                        </span>
                                        <span>
                                            <i class="bi bi-clock text-primary me-1"></i>
                                            {{ formatTime(store.openingTime) }} - {{ formatTime(store.closingTime) }}
                                        </span>
                                    </div>
                                </RouterLink>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </section>

        <!-- 最新加入區塊 -->
        <section class="py-4 bg-white">
            <div class="container">
                <h3 class="fw-bold mb-4 text-start">
                    <i class="bi text-primary me-2"></i> 最新加入
                </h3>
                <div class="row g-4">
                    <div class="col-md-3 col-sm-6" v-for="store in newStores" :key="store.id">
                        <div class="card store-card h-100 shadow-sm">
                            <div class="position-relative">
                                <RouterLink :to="{ name: 'Menu', params: { id: store.id } }">
                                    <img :src="store.photoUrl ? store.photoUrl : noImage" class="card-img-top store-img"
                                        alt="store image" />
                                </RouterLink>

                                <!-- 收藏按鈕 -->
                                <i :class="[
                                    'position-absolute', 'top-0', 'end-0', 'm-2', 'fs-5',
                                    store.isFavorite ? 'bi bi-heart-fill text-danger' : 'bi bi-heart'
                                ]" role="button" title="切換收藏" @click="toggleFavorite(store)">
                                </i>
                            </div>
                            <div class="card-body text-center">
                                <RouterLink :to="{ name: 'Menu', params: { id: store.id } }"
                                    class="text-decoration-none text-dark">
                                    <h5 class="card-title fw-bold mb-2">{{ store.name }}</h5>
                                    <div class="d-flex align-items-center justify-content-start info-text">
                                        <span class="me-3 d-flex align-items-center">
                                            <i class="bi bi-star-fill text-warning me-1"></i>
                                            {{ store.rating ? store.rating.toFixed(1) : '尚無評分' }}
                                        </span>
                                        <span>
                                            <i class="bi bi-clock text-primary me-1"></i>
                                            {{ formatTime(store.openingTime) }} - {{ formatTime(store.closingTime) }}
                                        </span>
                                    </div>
                                </RouterLink>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </section>

        <!-- 所有餐廳 -->
        <div class="container my-4">
            <h3 class="fw-bold mb-4 text-start">所有餐廳</h3>
            <div class="row g-4">

                    <div
                    class="col-md-3 col-sm-6"
                    v-for="store in displayStores"
                    :key="store.id"
                    >                    
                    <div class="card store-card h-100 shadow-sm">
                        <div class="position-relative">

                            <RouterLink :to="{ name: 'Menu', params: { id: store.id } }">
                                <!-- 固定高度，讓圖片裁切一致 -->
                                <img :src="store.photoUrl ? store.photoUrl : noImage" class="card-img-top store-img"
                                    alt="store image" />
                            </RouterLink>

                            <!-- 收藏按鈕 -->
                            <i :class="[
                                'position-absolute', 'top-0', 'end-0', 'm-2', 'fs-5',
                                store.isFavorite ? 'bi bi-heart-fill text-danger' : 'bi bi-heart'
                            ]" role="button" title="切換收藏" @click="toggleFavorite(store)">
                            </i>
                        </div>

                        <div class="card-body text-center">
                            <RouterLink :to="{ name: 'Menu', params: { id: store.id } }"
                                class="text-decoration-none text-dark">
                                <!-- 店名 -->
                                <h5 class="card-title fw-bold mb-2">{{ store.name }}</h5>

                                <!-- 評分 + 營業時間 -->
                                <div class="d-flex align-items-center justify-content-start info-text">
                                    <!-- 評分 -->
                                    <span class="me-3 d-flex align-items-center">
                                        <i class="bi bi-star-fill text-warning me-1"></i>
                                        {{ store.rating ? store.rating.toFixed(1) : '尚無評分' }}
                                    </span>

                                    <!-- 營業時間 -->
                                    <span>
                                        <i class="bi bi-clock text-primary me-1"></i>
                                        {{ formatTime(store.openingTime) }} - {{ formatTime(store.closingTime) }}
                                    </span>
                                </div>
                            </RouterLink>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Toast 提示容器 -->
        <div class="toast-container position-fixed top-0 end-0 p-3" style="z-index: 1100">
            <div class="toast align-items-center text-bg-dark border-0" role="alert" aria-live="assertive"
                aria-atomic="true" ref="toastEl">
                <div class="d-flex">
                    <div class="toast-body">
                        {{ toastMsg }}
                    </div>
                    <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"
                        aria-label="Close"></button>
                </div>
            </div>
        </div>

    </div>
</template>

<style scoped>
/* Banner */
.carousel img {
    max-height: 400px;
    object-fit: cover;
}

/* 店家卡片 */
.store-card {
    border-radius: 12px;
    overflow: hidden;
    transition: transform 0.2s ease, box-shadow 0.2s ease;
}

/* 卡片 hover 效果 */
.store-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

/* 統一圖片高度 */
.store-img {
    height: 180px;
    width: 100%;
    object-fit: cover;
}

.card-body {
    padding: 0.75rem 1rem;
}

/* 店名 */
.card-title {
    font-size: 1rem;
    font-weight: 600;
    color: #333;
    margin-bottom: 0.4rem;
    text-align: center;
}

/* 評分與時間（小字） */
.info-text {
    font-size: 0.75rem;
    /* 比店名小 */
    color: #777;
    display: flex;
    align-items: center;
    gap: 4px;
}

.info-text i {
    font-size: 0.8rem;
}

/* 收藏按鈕 */
.bi-heart,
.bi-heart-fill {
    font-size: 1.4rem;
    cursor: pointer;
    transition: transform 0.2s ease;
}

.bi-heart:hover,
.bi-heart-fill:hover {
    transform: scale(1.2);
}

/* 小圓點樣式 */
.carousel-indicators [data-bs-target] {
    background-color: #fff;
    width: 10px;
    height: 10px;
    border-radius: 50%;
}

.carousel-indicators .active {
    background-color: gray;
    width: 12px;
    height: 12px;
}
</style>
