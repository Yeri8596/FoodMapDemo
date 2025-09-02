<template>
    <div class="container my-5">
        <h2 class="fw-bold mb-4">我的訂位</h2>

        <!-- 有訂位資料 -->
        <div v-if="reservationStore.reservations.length" class="table-responsive">
            <table class="table table-bordered align-middle">
                <thead class="table-light">
                    <tr>
                        <th>訂位時間</th>
                        <th>店家</th>
                        <th>人數</th>
                        <th>備註</th>
                        <th>狀態</th>
                        <th>操作</th>
                    </tr>
                </thead>
                <tbody>
                    <tr v-for="res in reservationStore.reservations" :key="res.reservationId"
                        :class="{ 'table-secondary': res.reservationStatus === '取消訂位' }">
                        <td>{{ formatDate(res.reservationTime) }}</td>
                        <td>{{ res.storeName }}</td>
                        <td>{{ res.reservationPeople }}</td>
                        <td>{{ res.reservationNote || '-' }}</td>
                        <td>
                            <span :class="{
                                'badge bg-warning text-dark': res.reservationStatus === '待確認',
                                'badge bg-success': res.reservationStatus === '已訂位',
                                'badge bg-secondary': res.reservationStatus === '取消訂位'
                            }">
                                {{ res.reservationStatus }}
                            </span>
                        </td>
                        <td>
                            <!-- 操作按鈕 -->
                            <button class="btn btn-sm btn-outline-primary me-2"
                                :disabled="res.reservationStatus === '取消訂位'" @click="editReservation(res)">
                                編輯
                            </button>
                            <button class="btn btn-sm btn-outline-danger" :disabled="res.reservationStatus === '取消訂位'"
                                @click="cancelReservation(res.reservationId)">
                                取消
                            </button>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>

        <!-- 沒有訂位 -->
        <div v-else class="alert alert-info">目前沒有任何訂位紀錄。</div>
    </div>
</template>

<script setup>
import { onMounted } from "vue";
import { useAuthStore } from "@/stores/auth";
import { useReservationStore } from "@/stores/reservation";
import dayjs from "dayjs";

const auth = useAuthStore();
const reservationStore = useReservationStore();

onMounted(async () => {
    if (auth.profile?.memberId) {
        await reservationStore.fetchReservationsByMember(auth.profile.memberId);
    }
});

// 格式化日期
function formatDate(dateStr) {
    return dayjs(dateStr).format("YYYY-MM-DD HH:mm");
}

// 編輯訂位（這邊先留空，之後要做彈窗或跳轉）
function editReservation(reservation) {
    alert(`準備編輯訂位 ID: ${reservation.reservationId}`);
}

// 取消訂位（軟刪除）
async function cancelReservation(id) {
    if (confirm("確定要取消這筆訂位嗎？")) {
        await reservationStore.cancelReservation(id);
        await reservationStore.fetchReservationsByMember(auth.profile.memberId);
    }
}
</script>

<style scoped>
.table-secondary {
    opacity: 0.6;
}
</style>
