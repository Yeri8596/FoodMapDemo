<template>
    <div class="container my-5">
        <h2 class="fw-bold mb-4">我的訂位</h2>

        <!-- 隱藏已取消 開關 -->
        <div class="form-check form-switch mb-3">
            <input class="form-check-input" type="checkbox" id="hideCancelled" v-model="hideCancelled" />
            <label class="form-check-label" for="hideCancelled">隱藏已取消的訂位</label>
        </div>

        <!-- 有訂位資料 -->
        <div v-if="hasReservations" class="table-wrapper">
            <table class="table table-hover align-middle shadow-sm rounded overflow-hidden reservations-table">
                <thead class="table-dark">
                    <tr>
                        <th style="width: 20%;">訂位時間</th>
                        <th style="width: 20%;">店家</th>
                        <th style="width: 10%;">人數</th>
                        <th style="width: 20%;">備註</th>
                        <th style="width: 15%;">狀態</th>
                        <th style="width: 20%;">操作</th>
                    </tr>
                </thead>

                <!-- 使用 transition-group 加上動畫 -->
                <transition-group tag="tbody" name="fade-slide">
                    <!-- 有效訂位 -->
                    <tr v-for="res in activeReservations" :key="res.reservationId">
                        <td>{{ formatDate(res.reservationTime) }}</td>
                        <td>{{ res.storeName }}</td>
                        <td>{{ res.reservationPeople }}</td>
                        <td>{{ res.reservationNote || '-' }}</td>
                        <td>
                            <!-- 正在取消中 -->
                            <span v-if="res.reservationStatus === '正在取消...'" class="badge bg-secondary">
                                <span class="spinner-border spinner-border-sm me-1"></span>
                                正在取消...
                            </span>

                            <!-- 正常狀態 -->
                            <span v-else :class="{
                                'badge bg-warning text-dark': res.reservationStatus === '待確認',
                                'badge bg-success': res.reservationStatus === '已訂位'
                            }">
                                {{ res.reservationStatus }}
                            </span>
                        </td>
                        <td>
                            <!-- 只允許「待確認」狀態可編輯與取消 -->
                            <template v-if="res.reservationStatus === '待確認'">
                                <!-- 編輯按鈕 -->
                                <el-button class="custom-edit-btn" size="small" round @click="openEdit(res)">
                                    <i class="bi bi-pencil me-1"></i> 編輯
                                </el-button>

                                <!-- 取消按鈕 -->
                                <el-button class="custom-delete-btn" size="small" round
                                    @click="cancelWithAnimation(res.reservationId)">
                                    <i class="bi bi-x-circle me-1"></i> 取消
                                </el-button>
                            </template>

                            <!-- 其他狀態（例如「已訂位」、「正在取消...」）顯示無操作 -->
                            <template v-else>
                                <el-button type="info" size="small" plain round disabled>無操作</el-button>
                            </template>
                        </td>
                    </tr>

                    <!-- 已取消訂位 -->
                    <tr v-for="res in cancelledReservations" :key="res.reservationId" v-show="!hideCancelled"
                        class="table-secondary">
                        <td>{{ formatDate(res.reservationTime) }}</td>
                        <td>{{ res.storeName }}</td>
                        <td>{{ res.reservationPeople }}</td>
                        <td>{{ res.reservationNote || '-' }}</td>
                        <td><span class="badge bg-secondary">取消訂位</span></td>
                        <td>
                            <el-button type="info" size="small" plain round disabled>無操作</el-button>
                        </td>
                    </tr>
                </transition-group>
            </table>

            <!-- 分頁器 -->
            <div class="d-flex justify-content-center mt-3"
                v-if="reservationStore.reservationsPage?.totalElements > reservationStore.reservationsPage?.size">
                <el-pagination background layout="prev, pager, next"
                    :total="reservationStore.reservationsPage.totalElements"
                    :page-size="reservationStore.reservationsPage.size"
                    :current-page="reservationStore.reservationsPage.number + 1"
                    @current-change="handleReservationPageChange" />
            </div>
        </div>

        <!-- 沒有訂位 -->
        <div v-else class="alert alert-info">目前沒有任何訂位紀錄。</div>

        <!-- 編輯彈窗 -->
        <el-dialog v-model="isEditVisible" title="編輯訂位" width="30%">
            <div>
                <label class="form-label">訂位時間</label>
                <el-date-picker v-model="editForm.reservationTime" type="datetime" placeholder="選擇日期時間"
                    format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm:ss" class="w-100 mb-3" />

                <label class="form-label">人數</label>
                <input v-model="editForm.reservationPeople" type="number" min="1" class="form-control mb-3" />

                <label class="form-label">備註</label>
                <textarea v-model="editForm.reservationNote" class="form-control"></textarea>
            </div>
            <template #footer>
                <button class="btn btn-secondary" @click="isEditVisible = false">取消</button>
                <button class="btn btn-primary" @click="saveEdit">儲存</button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from "vue";
import { useAuthStore } from "@/stores/auth";
import { useReservationStore } from "@/stores/reservation";
import { ElMessage } from "element-plus";
import dayjs from "dayjs";

const auth = useAuthStore();
const reservationStore = useReservationStore();

// 狀態控制
const hideCancelled = ref(false);
const isEditVisible = ref(false);
const editForm = ref({
    reservationId: null,
    reservationTime: "",
    reservationPeople: 1,
    reservationNote: ""
});

// 監聽會員 ID，初始化與切換都重新載入
watch(
    () => auth.profile?.memberId,
    async (memberId) => {
        if (memberId) {
            const size = reservationStore.reservationsPage?.size || 10;
            await reservationStore.fetchReservationsByMember(memberId, 0, size);
        }
    },
    { immediate: true }
);

// 格式化日期
function formatDate(dateStr) {
    return dayjs(dateStr).format("YYYY-MM-DD HH:mm");
}

const activeReservations = computed(() =>
    Array.isArray(reservationStore.reservationsPage?.content)
        ? reservationStore.reservationsPage.content.filter(res => res.reservationStatus !== "取消訂位")
        : []
);

const cancelledReservations = computed(() =>
    Array.isArray(reservationStore.reservationsPage?.content)
        ? reservationStore.reservationsPage.content.filter(res => res.reservationStatus === "取消訂位")
        : []
);

// 判斷是否有訂位
const hasReservations = computed(() => {
    const content = reservationStore.reservationsPage?.content;
    return Array.isArray(content) && content.length > 0;
});

// 打開編輯
function openEdit(res) {
    editForm.value = { ...res };
    isEditVisible.value = true;
}

// 儲存編輯
async function saveEdit() {
    try {
        await reservationStore.updateReservation(editForm.value);
        await reservationStore.fetchReservationsByMember(
            auth.profile?.memberId,
            reservationStore.reservationsPage.number,
            reservationStore.reservationsPage.size
        );
        isEditVisible.value = false;
        ElMessage.success("訂位已更新");
    } catch (err) {
        ElMessage.error("更新失敗");
    }
}
// 取消訂位（加上動畫延遲）
async function cancelWithAnimation(id) {
    if (confirm("確定要取消這筆訂位嗎？")) {
        const content = reservationStore.reservationsPage?.content ?? [];
        const idx = content.findIndex(r => r.reservationId === id);
        if (idx !== -1) {
            reservationStore.reservationsPage.content[idx].reservationStatus = "正在取消...";
        }

        setTimeout(async () => {
            try {
                await reservationStore.cancelReservation(id);
                await reservationStore.fetchReservationsByMember(
                    auth.profile?.memberId,
                    reservationStore.reservationsPage.number,
                    reservationStore.reservationsPage.size
                );
                ElMessage.success("訂位已取消");
            } catch (err) {
                ElMessage.error("取消失敗");
            }
        }, 500);
    }
}

// 分頁切換
async function handleReservationPageChange(newPage) {
    const memberId = auth.profile?.memberId;
    await reservationStore.fetchReservationsByMember(
        memberId,
        newPage - 1,
        reservationStore.reservationsPage.size
    );
}
</script>

<style scoped>
.table-wrapper {
    max-height: 500px;
    /* 表格滾動區域高度 */
    overflow-y: auto;
    border-radius: 8px;
}

/* 固定欄位排版 */
.reservations-table {
    table-layout: fixed;
    width: 100%;
    border-collapse: separate;
    border-spacing: 0;
}

.reservations-table th,
.reservations-table td {
    vertical-align: middle;
    padding: 12px;
    font-size: 0.95rem;
    text-align: center;
    /* 全部欄置中 */
}

/* 標題列固定 */
.reservations-table thead th {
    position: sticky;
    top: 0;
    background-color: #212529;
    /* 與 table-dark 一致 */
    color: white;
    z-index: 2;
}

/* 已取消淡化 */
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

/* 取消按鈕 */
.custom-delete-btn {
    background-color: #FF2D2D;
    color: white;
    border: none;
}
</style>
