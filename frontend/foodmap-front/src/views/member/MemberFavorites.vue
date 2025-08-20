<template>
    <div class="container my-5">
        <h2 class="fw-bold mb-4">我的收藏</h2>

        <div v-if="favoriteStores.length" class="row g-4">
            <div class="col-md-4" v-for="store in favoriteStores" :key="store.favoriteId">
                <div class="card shadow-sm">
                    <!-- 圖片與愛心 -->
                    <div class="position-relative">
                        <img :src="store.storeImage ? `data:image/jpeg;base64,${store.storeImage}` : noImage"
                            @error="handleImageError" class="card-img-top" alt="store image" />
                        <i class="bi bi-heart-fill position-absolute top-0 end-0 m-2 text-danger fs-4"></i>
                    </div>

                    <!-- 內容 -->
                    <div class="card-body">
                        <h5 class="card-title fw-bold">{{ store.storeName }}</h5>
                        <p class="card-text text-muted mb-1">
                            <i class="bi bi-clock"></i> 收藏時間：{{ store.createdAt }}
                        </p>
                    </div>
                </div>
            </div>
        </div>

        <div v-else class="text-muted">目前沒有收藏。</div>

        <div v-if="errorMsg" class="alert alert-danger mt-4" role="alert">
            {{ errorMsg }}
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/plugins/axios'            // baseURL: http://localhost:8080（不含 /api）
import noImage from '@/assets/images/no_image_logo.png'

const favoriteStores = ref([])
const errorMsg = ref('')

onMounted(async () => {
    const memberId = 1 // TODO: 之後從登入資訊取得
    try {
        const res = await api.get(`/api/favorites/members/${memberId}`)
        favoriteStores.value = Array.isArray(res.data) ? res.data : (res.data?.data ?? [])
    } catch (err) {
        errorMsg.value = '取得收藏失敗，請稍後再試'
    }
})

function handleImageError(e) {
    e.target.src = noImage
}
</script>

<style scoped></style>
