<script setup>
import { ref, onMounted } from "vue";
import axios from "@/plugins/axios";
// import axios from "axios";
import noImage from "@/assets/images/no_image_logo.png";

// 存放店家資料
const stores = ref([]);

// 預設輪播圖片
const banners = [
    { id: 1, image: "https://picsum.photos/1200/400?random=1", title: "最新活動" },
    { id: 2, image: "https://picsum.photos/1200/400?random=2", title: "買一送一" },
    { id: 3, image: "https://picsum.photos/1200/400?random=3", title: "限時優惠" }
];

// 模擬登入會員 ID（登入功能完成後要改成 JWT）
const memberId = 1;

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
            <h3 class="fw-bold mb-3">店家列表</h3>
            <div class="row g-4">
                <div class="col-md-3" v-for="store in stores" :key="store.id">
                    <div class="card shadow-sm h-100">
                        <div class="position-relative">
                            <img :src="store.storeImage ? `data:image/jpeg;base64,${store.storeImage}` : noImage"
                                class="card-img-top" alt="store image" />

                            <!-- 收藏按鈕 -->
                            <i :class="[
                                'position-absolute', 'top-0', 'end-0', 'm-2', 'fs-4',
                                store.isFavorite ? 'bi bi-heart-fill text-danger' : 'bi bi-heart'
                            ]" role="button" title="切換收藏" @click="toggleFavorite(store)">
                            </i>
                        </div>

                        <div class="card-body">
                            <h5 class="card-title">{{ store.storeName }}</h5>
                            <p class="card-text">營業時間：{{ store.openingTime }} - {{ store.closingTime }}</p>
                            <p class="card-text text-muted">地址：{{ store.address }}</p>
                        </div>

                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
.carousel img {
    max-height: 400px;
    object-fit: cover;
}
</style>
