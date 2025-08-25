<script setup>
import { ref, onMounted } from "vue";
import axios from "axios";
import noImage from "@/assets/images/no_image_logo.png";
import { RouterLink } from "vue-router";

// 存放店家資料
const stores = ref([]);

// 預設輪播圖片
const banners = [
    { id: 1, image: "https://picsum.photos/1200/400?random=1", title: "最新活動" },
    { id: 2, image: "https://picsum.photos/1200/400?random=2", title: "買一送一" },
    { id: 3, image: "https://picsum.photos/1200/400?random=3", title: "限時優惠" }
];

// 載入店家資料
onMounted(async () => {
    try {
        const res = await axios.get("http://localhost:8080/api/stores");
        stores.value = res.data;
    } catch (err) {
        console.error("載入店家資料失敗", err);
    }
});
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
                        <RouterLink :to="{ name: 'Menu', params: { id: store.id } }">
                            <img :src="store.storeImage ? `data:image/jpeg;base64,${store.storeImage}` : noImage"
                                class="card-img-top" alt="store image" />
                            <div class="card-body">
                                <h5 class="card-title">{{ store.storeName }}</h5>
                                <p class="card-text">營業時間：{{ store.openingTime }} - {{ store.closingTime }}</p>
                                <p class="card-text text-muted">地址：{{ store.address }}</p>
                            </div>
                        </RouterLink>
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
