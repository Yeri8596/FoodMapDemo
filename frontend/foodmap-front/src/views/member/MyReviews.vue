<template>
    <div class="container my-5">
        <h2 class="fw-bold mb-4">我的評論</h2>

        <div class="d-flex align-items-center flex-wrap gap-3 mb-3">
            <!-- 左側：兩個排序按鈕 -->
            <div class="d-flex gap-2">
                <el-button @click="toggleSort('rating')" size="small" round plain>
                    評分排序
                    <i
                        :class="sortBy === 'ratingAsc' ? 'bi bi-caret-up-fill' : sortBy === 'ratingDesc' ? 'bi bi-caret-down-fill' : ''"></i>
                </el-button>
                <el-button @click="toggleSort('date')" size="small" round plain>
                    留言時間排序
                    <i
                        :class="sortBy === 'dateAsc' ? 'bi bi-caret-up-fill' : sortBy === 'dateDesc' ? 'bi bi-caret-down-fill' : ''"></i>
                </el-button>
            </div>

            <!-- 右側：隱藏開關 -->
            <div class="form-check form-switch mt-1">
                <input class="form-check-input" type="checkbox" id="hideDeleted" v-model="hideDeleted" />
                <label class="form-check-label" for="hideDeleted">隱藏已刪除的評論</label>
            </div>
        </div>

        <!-- 有評論資料 -->
        <div v-if="hasReviews" class="table-wrapper">
            <table class="table table-hover align-middle shadow-sm rounded overflow-hidden reviews-table">
                <thead class="table-dark">
                    <tr>
                        <th style="width: 20%;">留言時間</th>
                        <th style="width: 20%;">店家</th>
                        <th style="width: 15%;">評分</th>
                        <th style="width: 25%;">內容</th>
                        <th style="width: 20%;">操作</th>
                    </tr>
                </thead>

                <!-- 使用 transition-group 加上動畫 -->
                <transition-group tag="tbody" name="fade-slide">
                    <!-- 有效評論 -->
                    <tr v-for="r in sortedActiveReviews" :key="r.reviewId">
                        <td>{{ formatDate(r.createdAt) }}</td>
                        <td>{{ r.storeName }}</td>
                        <td>
                            <i v-for="n in r.rating" :key="n" class="bi bi-star-fill text-warning"></i>
                        </td>
                        <td class="text-truncate" style="max-width: 300px;" :title="r.content">
                            {{ r.content }}
                        </td>
                        <td>
                            <!-- 修改按鈕 -->
                            <el-button class="custom-edit-btn" size="small" round @click="openEdit(r)">
                                <i class="bi bi-pencil me-1"></i> 編輯
                            </el-button>

                            <!-- 刪除按鈕 -->
                            <el-button class="custom-delete-btn" size="small" round @click="deleteReview(r.reviewId)">
                                <i class="bi bi-x-circle me-1"></i> 刪除
                            </el-button>
                        </td>
                    </tr>

                    <!-- 已刪除評論 -->
                    <tr v-for="r in deletedReviews" :key="'deleted-' + r.reviewId" v-show="!hideDeleted"
                        class="table-secondary">
                        <td>{{ formatDate(r.createdAt) }}</td>
                        <td>{{ r.storeName }}</td>
                        <td>
                            <i v-for="n in r.rating" :key="n" class="bi bi-star-fill text-warning"></i>
                        </td>
                        <td class="text-truncate" style="max-width: 300px;" :title="r.content">
                            {{ r.content }}
                        </td>
                        <td>
                            <el-button type="info" size="small" plain round disabled>無操作</el-button>
                        </td>
                    </tr>
                </transition-group>
            </table>

            <!-- 分頁器 -->
            <div class="d-flex justify-content-center mt-3" v-if="reviewStore.totalElements > 10">
                <el-pagination background layout="prev, pager, next" :total="reviewStore.totalElements"
                    :page-size="reviewStore.pageSize" :current-page="reviewStore.pageNumber + 1"
                    @current-change="handlePageChange" />
            </div>
        </div>

        <!-- 沒有任何評論 -->
        <div v-else class="alert alert-info">目前沒有任何評論紀錄。</div>

        <!-- 編輯評論彈窗 -->
        <el-dialog v-model="isEditVisible" title="編輯評論" width="30%">
            <div class="edit-review-body">
                <label class="form-label">評論內容</label>
                <textarea v-model="editForm.content" class="form-control mb-3" rows="4"></textarea>

                <label class="form-label d-block">評分</label>
                <el-rate v-model="editForm.rating" :max="5" class="custom-rate"></el-rate>
            </div>

            <template #footer>
                <div class="d-flex justify-content-end gap-2">
                    <button class="btn btn-secondary" @click="isEditVisible = false">取消</button>
                    <button class="btn btn-primary" @click="saveEdit">儲存</button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useAuthStore } from '@/stores/auth';
import { useReviewStore } from '@/stores/review';
import { ElMessage, ElMessageBox } from 'element-plus';
import dayjs from 'dayjs';

const auth = useAuthStore();
const reviewStore = useReviewStore();

const hideDeleted = ref(false);
const isEditVisible = ref(false);
const editForm = ref({ reviewId: null, content: '', rating: 0 });

const sortBy = ref('dateDesc'); // 預設「時間 新 → 舊」

// 排序後的評論清單（只處理 activeReviews）
const sortedActiveReviews = computed(() => {
    return [...activeReviews.value].sort((a, b) => {
        if (sortBy.value === 'ratingAsc') return a.rating - b.rating;
        if (sortBy.value === 'ratingDesc') return b.rating - a.rating;
        if (sortBy.value === 'dateAsc') return new Date(a.createdAt) - new Date(b.createdAt);
        if (sortBy.value === 'dateDesc') return new Date(b.createdAt) - new Date(a.createdAt);
        return 0;
    });
});

// 切換排序方向
function toggleSort(type) {
    if (type === 'rating') {
        sortBy.value = sortBy.value === 'ratingAsc' ? 'ratingDesc' : 'ratingAsc';
    } else if (type === 'date') {
        sortBy.value = sortBy.value === 'dateAsc' ? 'dateDesc' : 'dateAsc';
    }
}

onMounted(async () => {
    const memberId = auth.profile?.memberId || auth.memberId;
    if (memberId) {
        await reviewStore.fetchReviewsByMember(memberId, 0, reviewStore.pageSize);
    }
});

const activeReviews = computed(() =>
    reviewStore.reviews.filter(r => !r.deleted)
);

const deletedReviews = computed(() =>
    reviewStore.reviews.filter(r => r.deleted === true)
);

const hasReviews = computed(() => reviewStore.reviews.length > 0);

function formatDate(str) {
    return dayjs(str).format('YYYY-MM-DD HH:mm');
}

function openEdit(r) {
    editForm.value = { ...r };
    isEditVisible.value = true;
}

async function saveEdit() {
    try {
        await reviewStore.updateReview(editForm.value.reviewId, {
            content: editForm.value.content,
            rating: editForm.value.rating,
        });
        await reviewStore.fetchReviewsByMember(auth.profile?.memberId || auth.memberId, reviewStore.pageNumber, reviewStore.pageSize);
        isEditVisible.value = false;
        ElMessage.success('評論已更新');
    } catch (err) {
        ElMessage.error('更新失敗');
    }
}

async function deleteReview(id) {
    try {
        await ElMessageBox.confirm(
            `
      <p style="font-size:15px; line-height:1.6; margin:0;">
        此操作將 <b style="color:#e53935;">永久刪除</b> 該評論，且 <b>無法恢復</b>。<br>
        請確認是否繼續？
      </p>
      `,
            '刪除評論',
            {
                confirmButtonText: '刪除',
                cancelButtonText: '取消',
                type: 'error', // 內建 ❌ icon
                dangerouslyUseHTMLString: true,
                confirmButtonClass: 'el-button--danger',
            }
        )

        await reviewStore.deleteReview(id);
        await reviewStore.fetchReviewsByMember(
            auth.profile?.memberId || auth.memberId,
            reviewStore.pageNumber,
            reviewStore.pageSize
        );

        ElMessage.success('評論已刪除');
    } catch {
        ElMessage.info('已取消刪除');
    }
}

async function handlePageChange(newPage) {
    const memberId = auth.profile?.memberId || auth.memberId;
    await reviewStore.fetchReviewsByMember(memberId, newPage - 1, reviewStore.pageSize);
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
    /* 跟排序工具列距離縮短 */
}

/* 工具列（排序 + 隱藏開關） */
.d-flex.align-items-center.flex-wrap.gap-3.mb-3 {
    margin-top: -4px;
    /* 更緊貼標題 */
}

/* 表格外框 */
.table-wrapper {
    max-height: 500px;
    overflow-y: auto;
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
}

/* 固定欄位排版 */
.reviews-table {
    table-layout: fixed;
    width: 100%;
    border-collapse: separate;
    border-spacing: 0;
}

.reviews-table th,
.reviews-table td {
    vertical-align: middle;
    padding: 12px;
    font-size: 0.95rem;
    text-align: center;
}

/* 標題列固定 */
.reviews-table thead th {
    position: sticky;
    top: 0;
    background-color: #212529;
    color: white;
    z-index: 2;
}

/* 已刪除淡化 */
.table-secondary {
    opacity: 0.7;
}

/* 進出場動畫 */
.fade-slide-enter-active,
.fade-slide-leave-active {
    transition: all 0.5s ease;
}

.fade-slide-enter-from,
.fade-slide-leave-to {
    opacity: 0;
    transform: translateY(-10px);
}

/* 編輯按鈕 */
.custom-edit-btn {
    background-color: #2894FF;
    color: white;
    border: none;
}

/* 刪除按鈕 */
.custom-delete-btn {
    background-color: #FF2D2D;
    color: white;
    border: none;
}

/* 編輯評論彈窗內容區 */
.edit-review-body {
    padding: 8px 4px;
}

/* 自訂星星靠左 + 間距調整 */
.custom-rate {
    margin-top: 4px;
    font-size: 1.3rem;
}

/* 彈窗內按鈕統一間距 */
.el-dialog__footer {
    padding-top: 8px;
    border-top: 1px solid #eee;
}

/* 彈窗標題美化 */
.el-dialog__title {
    font-weight: bold;
    font-size: 1.2rem;
}
</style>
