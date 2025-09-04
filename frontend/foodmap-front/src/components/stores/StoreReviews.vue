<template>
    <div class="review-section">

        <!-- 標題 + 平均分數 -->
        <div class="d-flex align-items-center mb-4">
            <h3 class="fw-bold mb-0">顧客評論管理</h3>
            <div v-if="reviews.length" class="ms-3 d-flex align-items-center text-warning">
                <i v-for="n in 5" :key="n"
                    :class="['bi', n <= Math.round(averageRating) ? 'bi-star-fill' : 'bi-star', 'me-1']"></i>
                <span class="text-dark fw-bold ms-1">{{ averageRating.toFixed(1) }}</span>
                <span class="text-muted ms-2">({{ totalReviews }} 則評論)</span>
            </div>
        </div>

        <!-- 排序選單 -->
        <div class="mb-3 d-flex gap-2">
            <button v-for="option in sortOptions" :key="option.value" class="btn"
                :class="sort === option.value ? 'btn-primary' : 'btn-outline-secondary'"
                @click="changeSort(option.value)">
                {{ option.label }}
            </button>
        </div>

        <!-- 顯示評論清單 -->
        <div v-if="reviews.length">
            <div v-for="review in reviews" :key="review.reviewId" class="card mb-3 shadow rounded-3">
                <div class="card-body">

                    <!-- 頭部：用戶資訊 -->
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <div class="d-flex align-items-center gap-2">
                            <i class="bi bi-person-circle fs-3 text-secondary"></i>
                            <div>
                                <strong class="d-block">{{ review.userName }}</strong>
                                <small class="text-muted">{{ review.createdAt }}</small>
                            </div>
                        </div>
                        <div class="d-flex align-items-center">
                            <i v-for="n in 5" :key="n"
                                :class="['bi', n <= review.rating ? 'bi-star-fill text-warning' : 'bi-star text-muted']"></i>
                            <span class="ms-2 fw-bold text-dark">{{ review.rating }} ★</span>
                        </div>
                    </div>

                    <!-- 評論內容 -->
                    <p class="mb-3 lh-base">{{ review.content }}</p>

                    <!-- 回覆區塊 -->
                    <div class="border-top pt-2">
                        <template v-if="review.reply">
                            <div class="p-2 bg-light border rounded text-primary small">
                                <b>店家回覆：</b> {{ review.reply }}
                            </div>
                        </template>
                        <template v-else>
                            <div class="input-group">
                                <input v-model="review.replyTemp" class="form-control form-control-sm"
                                    placeholder="輸入回覆內容..." />
                                <button class="btn btn-sm btn-primary"
                                    @click="submitReply(review.reviewId, review.replyTemp)">
                                    <i class="bi bi-send"></i> 送出
                                </button>
                            </div>
                        </template>
                    </div>

                </div>
            </div>
        </div>

        <!-- 沒有評論 -->
        <div v-else class="text-muted">目前尚無評論</div>

        <!-- 分頁器 -->
        <nav v-if="totalPages > 1" class="mt-3">
            <ul class="pagination pagination-sm justify-content-center">
                <li class="page-item" :class="{ disabled: page === 0 }">
                    <button class="page-link" @click="changePage(page - 1)">上一頁</button>
                </li>
                <li class="page-item" v-for="p in totalPages" :key="p" :class="{ active: p - 1 === page }">
                    <button class="page-link" @click="changePage(p - 1)">{{ p }}</button>
                </li>
                <li class="page-item" :class="{ disabled: page === totalPages - 1 }">
                    <button class="page-link" @click="changePage(page + 1)">下一頁</button>
                </li>
            </ul>
        </nav>

    </div>
</template>

<script setup>
import axiosapi from '@/plugins/axios'
import { ElMessage } from 'element-plus';
import { useAuthStore } from "@/stores/auth";
import { ref, onMounted } from 'vue'

// pinia auth store（抓登入者 storeId）
const authStore = useAuthStore();
const storeId = authStore.userId;

// 評論資料
const reviews = ref([])
const errorMsg = ref("")

// 平均分數、評論總數、分頁、排序
const averageRating = ref(0)
const totalReviews = ref(0)
const sort = ref("new")
const page = ref(0)
const totalPages = ref(0)

// 排序選項
const sortOptions = [
    { value: "new", label: "最新" },
    { value: "high", label: "評分最高" },
    { value: "low", label: "評分最低" }
]

// 撈評論（後端自動判斷當前店家，不用傳 storeId）
async function fetchReviews() {
    try {
        const res = await axiosapi.get(`/api/reviews/store`, {
            params: {
                page: page.value,
                size: 5,
                sort: sort.value,
                storeId: storeId
            }
        })

        const result = res.data?.data || {};
        const list = result.content || [];

        reviews.value = list.map(r => ({
            ...r,
            replyTemp: ""
        }));

        totalPages.value = result.totalPages || 0;
        totalReviews.value = result.totalElements || 0;

        // 平均分數也加 storeId
        const avgRes = await axiosapi.get(`/api/reviews/store/average-rating`);
        averageRating.value = avgRes.data?.data || 0;

    } catch (err) {
        errorMsg.value = "載入評論失敗"
        console.error(err)
    }
}

// 店家回覆
async function submitReply(reviewId, reply) {
    try {
        await axiosapi.put(`/api/reviews/${reviewId}/reply`, { reply });

        // 顯示成功提示
        ElMessage({
            message: '回覆成功！',
            type: 'success',
            duration: 1500,
        });

        fetchReviews(); // 重新載入評論清單
    } catch (err) {
        console.error("回覆評論失敗", err);
        errorMsg.value = "回覆失敗";

        // 顯示錯誤提示
        ElMessage.error('回覆失敗，請稍後再試');
    }
}

// 分頁
function changePage(p) {
    page.value = p
    fetchReviews()
}

// 切換排序
function changeSort(value) {
    sort.value = value
    fetchReviews()
}

onMounted(() => {
    fetchReviews()
})
</script>


<style></style>