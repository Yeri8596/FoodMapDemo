<template>
    <div class="container my-5">
        <h2 class="fw-bold mb-4">我的收藏</h2>


        <!-- 排序按鈕區 -->
        <div class="d-flex align-items-center gap-3 mb-4 flex-wrap">
            <div class="d-flex gap-2">
                <el-button @click="toggleSort('name')" size="small" round plain>
                    名稱排序
                    <i
                        :class="sortBy === 'nameAsc' ? 'bi bi-caret-up-fill' : sortBy === 'nameDesc' ? 'bi bi-caret-down-fill' : ''"></i>
                </el-button>
                <el-button @click="toggleSort('rating')" size="small" round plain>
                    評分排序
                    <i
                        :class="sortBy === 'ratingAsc' ? 'bi bi-caret-up-fill' : sortBy === 'ratingDesc' ? 'bi bi-caret-down-fill' : ''"></i>
                </el-button>
            </div>
        </div>

        <!-- 有收藏資料 -->
        <div v-if="favoriteStores.length" class="row g-4">
            <div class="col-md-3 col-sm-6" v-for="store in sortedFavorites" :key="store.favoriteId || store.storeId">
                <div class="card store-card h-100 shadow-sm" @click="goStoreDetail(store.storeId)"
                    style="cursor:pointer">

                    <!-- 圖片與愛心 -->
                    <div class="position-relative">
                        <img :src="store.storeImage ? `data:image/jpeg;base64,${store.storeImage}` : noImage"
                            @error="handleImageError" class="card-img-top store-img" alt="store image" />

                        <!-- 愛心切換 -->
                        <i :class="[
                            'position-absolute', 'top-0', 'end-0', 'm-2', 'fs-4',
                            store.isFavorite ? 'bi bi-heart-fill text-danger' : 'bi bi-heart'
                        ]" role="button" title="切換收藏" @click.stop="toggleFavorite(store)">
                        </i>
                    </div>

                    <!-- 店家內容 -->
                    <div class="card-body small">
                        <!-- 店名 -->
                        <h6 class="card-title fw-bold">{{ store.storeName }}</h6>

                        <!-- 時間 + 評分 -->
                        <div class="info-row">
                            <i class="bi bi-clock text-primary icon"></i>
                            <span>{{ formatRelativeTime(store.createdAt) }}</span>

                            <i class="bi bi-star-fill text-warning icon"></i>
                            <span>{{ store.rating ? store.rating.toFixed(1) : '尚無評分' }}</span>
                        </div>

                        <!-- 地址 -->
                        <div class="info-row">
                            <i class="bi bi-geo-alt text-danger icon"></i>
                            <span>{{ store.storeAddress }}</span>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 沒有收藏資料 -->
        <div v-else class="text-muted">目前沒有收藏。</div>
    </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import api from '@/plugins/axios'
import noImage from '@/assets/images/no_image_logo.png'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-tw'
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

// 啟用相對時間插件 + 設定中文
dayjs.extend(relativeTime)
dayjs.locale('zh-tw')

// 狀態
const favoriteStores = ref([]);
const auth = useAuthStore();
const memberId = computed(() => auth.profile?.memberId);
const router = useRouter();

// 監聽 memberId 變化（登入後再載入）
watch(memberId, async (id) => {
    if (id) {
        await fetchFavorites();
    } else if (auth.token) {
        // 有 token 代表可能還在補 profile → 延遲觀察
        setTimeout(() => {
            if (!auth.profile) {
                ElMessage.warning('尚未登入，無法查看收藏');
            }
        }, 500); // 延遲 0.5 秒觀察是否補成功
    } else {
        ElMessage.warning('尚未登入，無法查看收藏');
    }
}, { immediate: true }); // 立即執行一次（搭配刷新）

function goStoreDetail(storeId) {
    router.push({ name: 'Menu', params: { id: storeId } })
}

// 排序條件
const sortBy = ref('nameAsc');

// 排序後的收藏清單
const sortedFavorites = computed(() => {
    return [...favoriteStores.value].sort((a, b) => {
        switch (sortBy.value) {
            case 'nameAsc':
                return a.storeName.localeCompare(b.storeName);
            case 'nameDesc':
                return b.storeName.localeCompare(a.storeName);
            case 'ratingDesc':
                return (b.rating || 0) - (a.rating || 0);
            case 'ratingAsc':
                return (a.rating || 0) - (b.rating || 0);
            default:
                return 0;
        }
    });
});

function toggleSort(type) {
    if (type === 'name') {
        sortBy.value = sortBy.value === 'nameAsc' ? 'nameDesc' : 'nameAsc';
    } else if (type === 'rating') {
        sortBy.value = sortBy.value === 'ratingAsc' ? 'ratingDesc' : 'ratingAsc';
    }
}

// 轉換成「x 天前」
function formatRelativeTime(time) {
    if (!time) return ''
    return dayjs(time).fromNow()
}

// 撈收藏清單
async function fetchFavorites() {
    try {
        const res = await api.get(`/api/favorites/members/${memberId.value}`)
        let result = []

        if (Array.isArray(res.data)) {
            result = res.data
        } else if (res.data && Array.isArray(res.data.data)) {
            result = res.data.data
        } else {
            result = []
        }

        // 加上 isFavorite 狀態
        favoriteStores.value = result.map(item => ({
            ...item,
            isFavorite: true // 預設後端傳回來的都已收藏
        }))
    } catch (err) {
        ElMessage.error('取得收藏失敗，請稍後再試')
    }
}

// 切換收藏
async function toggleFavorite(store) {
    try {
        const res = await api.post('/api/favorites/toggle', {
            memberId: memberId.value,
            storeId: store.storeId
        })
        store.isFavorite = res.data.favorited // 後端回傳 true/false，直接切換

        const msg = store.isFavorite ? '已加入收藏' : '已取消收藏'
        ElMessage.success(msg)
    } catch (err) {
        console.error('切換收藏失敗', err)
        ElMessage.error('操作失敗，請稍後再試')
    }
}

// 圖片失敗時替換為預設圖
function handleImageError(e) {
    e.target.src = noImage
}

</script>

<style scoped>
/* 整體頁面背景 */
.container.my-5 {
    background-color: #f8f9fa;
    padding: 30px;
    border-radius: 12px;
}

/* 標題美化 */
h2.fw-bold {
    display: flex;
    align-items: center;
    font-weight: 700;
    color: #5c3d2e;
    margin-bottom: 16px;
}

/* 工具列（排序） */
.d-flex.align-items-center.gap-3.mb-4.flex-wrap {
    margin-top: -4px;
}

/* 卡片 */
.store-card {
    border-radius: 12px;
    overflow: hidden;
    transition: transform 0.2s ease, box-shadow 0.2s ease;
    background: #fff;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.store-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

/* 圖片固定高度 */
.store-img {
    height: 160px;
    width: 100%;
    object-fit: cover;
}

/* 愛心 */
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

/* 文字內容 */
.card-body.small {
    font-size: 0.85rem;
    padding: 0.9rem 1rem;
    color: #555;
}

.card-title {
    font-size: 1rem;
    font-weight: 600;
    color: #333;
    margin-bottom: 0.6rem;
}

/* 每一行資料 */
.info-row {
    display: flex;
    align-items: center;
    gap: 0.35rem;
    margin-bottom: 0.3rem;
    flex-wrap: wrap;
    color: #666;
}

/* icon 樣式 */
.icon {
    font-size: 0.85rem;
    width: 1.2rem;
    text-align: center;
    display: inline-block;
}
</style>
