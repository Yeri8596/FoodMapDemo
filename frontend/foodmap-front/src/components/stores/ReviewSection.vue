<template>
    <div class="review-section">

        <!-- 標題 + 平均分數 -->
        <div class="d-flex align-items-center mb-4">
            <h3 class="fw-bold mb-0">評論區</h3>
            <div v-if="Array.isArray(reviews) && reviews.length && !isNaN(averageRating)"
                class="ms-3 d-flex align-items-center text-warning">
                <i v-for="n in 5" :key="n"
                    :class="['bi', n <= Math.round(Number(averageRating)) ? 'bi-star-fill' : 'bi-star', 'me-1']"></i>
                <span class="text-dark fw-bold ms-1">
                    {{ averageRating.toFixed(1) }}
                </span>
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
        <div v-if="reviews && reviews.length > 0">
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

                    <!-- 店家回覆 -->
                    <div v-if="review.reply"
                        class="mt-2 p-2 bg-light border-start border-3 border-primary rounded small text-primary">
                        <b>店家回覆：</b> {{ review.reply }}
                    </div>

                    <!-- 按讚數 -->
                    <div class="mt-2 d-flex align-items-center">
                        <i class="bi bi-hand-thumbs-up me-1" role="button"></i>
                        <span>{{ review.likesCount }}</span>
                    </div>
                </div>
            </div>
        </div>

        <!-- 沒有評論 -->
        <div v-else class="text-muted">還沒有評論，快來留下第一則評論吧！</div>

        <!-- 分頁器 -->
        <nav v-if="totalPages > 1" class="mt-3">
            <ul class="pagination">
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

<script setup lang='ts'>
import axiosapi from '@/plugins/axios';
import { ref, onMounted } from 'vue';

const props = defineProps({
    storeId: {
        type: Number,
        required: true
    },
    memberId: {
        type: Number,
        required: true
    },
    hashId: {
        type: String,
        required: false
    }
});

const storeId = props.storeId;
const memberId = props.memberId;
const hashId = props.hashId;

//用來存評論資料
const reviews = ref([]);

//錯誤訊息
const errorMsg = ref("");

//新增評論用的表單
const newReview = ref({
    rating: 5,
    content: ""
});

//新增：平均分數、評論總數、分頁、排序
const averageRating = ref(0);
const totalReviews = ref(0);
const sort = ref("hot");
const page = ref(0);
const totalPages = ref(0);

// 排序選項
const sortOptions = [
    { value: "hot", label: "熱門" },
    { value: "new", label: "最新" },
    { value: "high", label: "評分最高" },
    { value: "low", label: "評分最低" }
];

//撈評論
async function fetchReviews() {
    try {
        const res = await axiosapi.get(`/api/reviews/store/${storeId}`, {
            // 加入分頁排序
            params: { page: page.value, size: 5, sort: sort.value }
        });
        reviews.value = res.data.data.content;
        totalPages.value = res.data.data.totalPages;
        totalReviews.value = res.data.data.totalElements;

        // 抓平均分數
        const avgRes = await axiosapi.get(`/api/reviews/store/${storeId}/average-rating`);
        averageRating.value = avgRes.data.data;
    } catch (err) {
        errorMsg.value = "載入失敗";
        console.error(err);
    }
}

//送出評論
async function submitReview() {
    try {
        await axiosapi.post("/api/reviews", {
            storeId,
            memberId,
            hashId,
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

// 切換分頁
function changePage(p: number) {
    page.value = p;
    fetchReviews();
}

//元件載入時打API
onMounted(async () => {
    fetchReviews();
});

// 點擊切換
function changeSort(value: string) {
    sort.value = value;
    fetchReviews();
}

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

.sort-buttons .btn {
    min-width: 100px;
    font-weight: bold;
}

.sort-buttons .btn-primary {
    background-color: #0d6efd;
    border-color: #0d6efd;
}

.sort-buttons .btn-outline-secondary {
    color: #666;
}
</style>
