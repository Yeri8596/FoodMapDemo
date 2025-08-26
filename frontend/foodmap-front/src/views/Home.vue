<script setup>
import { ref, onMounted } from "vue";
import axios from "@/plugins/axios";
import noImage from "@/assets/images/no_image_logo.png";
import { RouterLink } from "vue-router";

// 存放店家資料
const stores = ref([]);

// 模擬登入會員 ID（登入功能完成後要改成 JWT）
const memberId = 1;

// 預設輪播圖片
const banners = [
    { id: 1, image: "https://picsum.photos/1200/400?random=1", title: "最新活動" },
    { id: 2, image: "https://picsum.photos/1200/400?random=2", title: "買一送一" },
    { id: 3, image: "https://picsum.photos/1200/400?random=3", title: "限時優惠" },
];

// 載入店家 + 收藏清單
onMounted(async () => {
    try {
        // 1. 取得所有店家清單
        const res = await axios.get("/api/stores");
        stores.value = res.data;

        // 2. 取得會員的收藏清單
        // 這裡先用假會員 ID，登入完成後要改成 JWT
        const favRes = await axios.get(`/api/favorites/members/${memberId}`);
        const favorites = favRes.data;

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

// 收藏 / 取消收藏
const toggleFavorite = async (store) => {
    try {
        const res = await axios.post("/api/favorites/toggle", {
            storeId: store.id,
            memberId: memberId //先用假 ID，登入完成後換 JWT
        });

        // 後端會回傳 favorited = true/false
        store.isFavorite = res.data.favorited;
    } catch (err) {
        console.error("收藏功能失敗", err);
    }
};

// 顯示時間格式
function formatTime(time) {
    if (!time) return "";          // 避免 null / undefined 出錯
    return time.substring(0, 5);   // 截取字串前 5 個字元 → HH:mm
}

</script>

<template>
    <div>
        <!-- Banner / Carousel -->
        <div id="carouselExample" class="carousel slide" data-bs-ride="carousel">
            <div class="carousel-inner">
                <div v-for="(banner, index) in banners" :key="banner.id"
                    :class="['carousel-item', { active: index === 0 }]">
                    <img :src="banner.image" class="d-block w-100" alt="banner" />
                    <div class="carousel-caption d-none d-md-block">
                        <h5>{{ banner.title }}</h5>
                    </div>
                </div>
            </div>

            <button class="carousel-control-prev" type="button" data-bs-target="#carouselExample" data-bs-slide="prev">
                <span class="carousel-control-prev-icon"></span>
            </button>

            <button class="carousel-control-next" type="button" data-bs-target="#carouselExample" data-bs-slide="next">
                <span class="carousel-control-next-icon"></span>
            </button>
        </div>

        <!-- 店家展示 -->
        <div class="container my-5">
            <h3 class="fw-bold mb-4 text-start">所有餐廳</h3>
            <div class="row g-4">

                <div class="col-md-3 col-sm-6" v-for="store in stores" :key="store.id">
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
                            <!-- 地址之後放在店家詳細資訊 -->
                            <!-- <p class="card-text text-muted small">
                                <i class="bi bi-geo-alt text-danger"></i>
                                地址：{{ store.address }}
                            </p> -->
                        </div>

                    </div>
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
</style>
