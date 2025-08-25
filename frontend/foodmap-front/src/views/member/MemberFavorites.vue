<template>
    <div class="container my-5">
        <h2 class="fw-bold mb-4">我的收藏</h2>

        <!-- 有收藏資料 -->
        <div v-if="favoriteStores.length" class="row g-4">
            <div class="col-md-4" v-for="store in favoriteStores" :key="store.favoriteId || store.storeId">
                <div class="card shadow-sm">

                    <!-- 圖片與愛心 -->
                    <div class="position-relative">
                        <img :src="store.storeImage ? `data:image/jpeg;base64,${store.storeImage}` : noImage"
                            @error="handleImageError" class="card-img-top" alt="store image" />

                        <!-- 愛心切換 -->
                        <i :class="[
                            'position-absolute', 'top-0', 'end-0', 'm-2', 'fs-4',
                            store.isFavorite ? 'bi bi-heart-fill text-danger' : 'bi bi-heart'
                        ]" role="button" title="切換收藏" @click="toggleFavorite(store)">
                        </i>
                    </div>

                    <!-- 店家內容 -->
                    <div class="card-body">
                        <h5 class="card-title fw-bold">{{ store.storeName }}</h5>
                        <p class="card-text text-muted mb-1">
                            <i class="bi bi-clock"></i> 收藏時間：{{ store.createdAt }}
                        </p>
                    </div>
                </div>
            </div>
        </div>

        <!-- 沒有收藏資料 -->
        <div v-else class="text-muted">目前沒有收藏。</div>

        <!-- 錯誤訊息顯示 -->
        <div v-if="errorMsg" class="alert alert-danger mt-4" role="alert">
            {{ errorMsg }}
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/plugins/axios'
import noImage from '@/assets/images/no_image_logo.png'

const favoriteStores = ref([]);
const errorMsg = ref('');
const memberId = 1; // TODO: 後面換成 JWT 解析出來的 userId

// 撈收藏清單
async function fetchFavorites() {
    try {
        const res = await api.get(`/api/favorites/members/${memberId}`)
        let result = []

        if (Array.isArray(res.data)) {
            result = res.data
        } else if (res.data && Array.isArray(res.data.data)) {
            result = res.data.data
        } else {
            result = []
        }

        // 加上 isActive 狀態
        favoriteStores.value = result.map(item => ({
            ...item,
            isFavorite: true // 預設後端傳回來的都已收藏
        }))
    } catch (err) {
        errorMsg.value = '取得收藏失敗，請稍後再試'
    }
}

// 切換收藏
async function toggleFavorite(store) {
    try {
        const res = await api.post('/api/favorites/toggle', {
            memberId: memberId,
            storeId: store.storeId
        })
        store.isFavorite = res.data.favorited // 後端回傳 true/false，直接切換
    } catch (err) {
        console.error('切換收藏失敗', err)
    }
}

// 圖片失敗時替換為預設圖
function handleImageError(e) {
    e.target.src = noImage
}

onMounted(() => {
    fetchFavorites()
})
</script>

<style scoped></style>
