<template>
    <div class="review-section">

        <!-- 標題 + 平均分數 -->
        <div class="d-flex align-items-center mb-4">
            <h3 class="fw-bold mb-0">評論區</h3>
            <div v-if="reviews.length" class="ms-3 d-flex align-items-center text-warning">
                <i v-for="n in 5" :key="n" :class="['bi', n <= avgRating ? 'bi-star-fill' : 'bi-star', 'me-1']">
                </i>
                <span class="text-dark fw-bold ms-1">{{ avgRating.toFixed(1) }}</span>
                <span class="text-muted ms-2">({{ reviews.length }} 則評論)</span>
            </div>
        </div>

        <!-- 新增評論表單 -->
        <div class="card p-3 mb-4 shadow-sm">
            <div class="d-flex align-items-center mb-2">
                <span class="me-2">給星星：</span>
                <div>
                    <i v-for="n in 5" :key="n" :class="[
                        'bi',
                        n <= newReview.rating ? 'bi-star-fill text-warning' : 'bi-star text-muted',
                        'fs-4',
                        'me-1',
                    ]" role="button" @click="newReview.rating = n"></i>
                </div>
            </div>

            <textarea v-model="newReview.content" class="form-control" rows="3" placeholder="寫下你的評論..."></textarea>

            <div class="text-end mt-2">
                <button @click="submitReview" class="btn btn-primary">送出評論</button>
            </div>
        </div>

        <!-- 顯示評論清單 -->
        <div v-if="reviews.length">
            <div v-for="review in reviews" :key="review.reviewId" class="card mb-3 shadow-sm">
                <div class="card-body">

                    <!-- 上半部：名字 + 星星 -->
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <strong>{{ review.userName }}</strong>
                        <div>
                            <i v-for="n in 5" :key="n" :class="[
                                'bi',
                                n <= review.rating ? 'bi-star-fill text-warning' : 'bi-star text-muted',
                                'me-1'
                            ]"></i>
                        </div>
                    </div>

                    <!-- 評論內容 -->
                    <p class="mb-1">{{ review.content }}</p>

                    <!-- 日期 -->
                    <small class="text-muted">{{ review.createdAt }}</small>
                </div>
            </div>
        </div>

        <!-- 沒有評論 -->
        <div v-else class="text-muted">還沒有評論，快來留下第一則評論吧！</div>
    </div>

</template>

<script setup lang='ts'>
import axiosapi from '@/plugins/axios';
import { ref, onMounted, computed } from 'vue';

const props = defineProps({
    storeId: {
        type: Number,
        required: true
    },
    memberId: {
        type: Number,
        required: true
    }
});

const storeId = props.storeId;
const memberId = props.memberId;

//用來存評論資料
const reviews = ref([]);

//錯誤訊息
const errorMsg = ref("");

//新增評論用的表單
const newReview = ref({
    rating: 5,
    content: ""
});

//撈評論
async function fetchReviews() {
    try {
        const res = await axiosapi.get(`/api/reviews/store/${storeId}`);
        reviews.value = res.data.content;
    } catch (err) {
        errorMsg.value = "載論失敗";
        console.error(err);
    }
}

//送出評論
async function submitReview() {
    try {
        await axiosapi.post("/api/reviews", {
            storeId,
            memberId,
            rating: newReview.value.rating,
            content: newReview.value.content
        });

        //送出後清空表單
        newReview.value.content = "";
        newReview.value.rating = 5;

        //重新撈評論
        fetchReviews();
    } catch (err) {
        console.error("送出評論失敗", err);
        errorMsg.value = "送出評論失敗";
    }
}

// 平均分數 (小數點一位)
const avgRating = computed(() => {
    if (!reviews.value.length) return 0;
    const total = reviews.value.reduce((sum, r) => sum + r.rating, 0);
    return total / reviews.value.length;
});

//元件載入時打API
onMounted(async () => {
    fetchReviews();
});

</script>

<style scoped>
.review-section {
    max-width: 700px;
    margin: 0 auto;
    /* 置中 */
}

.review-section h3 {
    border-left: 5px solid #0d6efd;
    padding-left: 10px;
}

.card {
    border-radius: 12px;
}

.card-body {
    padding: 1rem 1.25rem;
}

.card-body strong {
    font-size: 1.1rem;
}

.card-body p {
    font-size: 0.95rem;
    line-height: 1.4;
}

.bi-star,
.bi-star-fill {
    cursor: pointer;
    transition: transform 0.2s ease;
}

.bi-star:hover,
.bi-star-fill:hover {
    transform: scale(1.2);
}
</style>
