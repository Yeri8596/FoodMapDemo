<template>
    <div class="container my-5">
        <h2 class="fw-bold mb-4">訂位管理</h2>

        <!-- 表格 -->
        <div v-if="reservations.length" class="table-wrapper">
            <table class="table table-hover align-middle shadow-sm rounded overflow-hidden">
                <thead class="table-dark">
                    <tr>
                        <th style="width: 20%">訂位時間</th>
                        <th style="width: 18%">會員</th>
                        <th style="width: 10%">人數</th>
                        <th style="width: 25%">備註</th>
                        <th style="width: 12%">狀態</th>
                        <th style="width: 15%">操作</th>
                    </tr>
                </thead>
                <tbody>
                    <tr v-for="r in reservations" :key="r.reservationId">
                        <td>{{ formatDateTime(r.reservationTime) }}</td>
                        <td>{{ r.memberName }}</td>
                        <td>{{ r.reservationPeople }}</td>
                        <td>{{ r.reservationNote || '-' }}</td>
                        <td>
                            <span :class="statusClass(r.reservationStatus)">
                                {{ r.reservationStatus }}
                            </span>
                        </td>
                        <td>
                            <div v-if="r.reservationStatus === '待確認'">
                                <!-- 確認按鈕 -->
                                <el-button class="custom-confirm-btn me-1" size="small" round
                                    @click="confirmReservation(r.reservationId)">
                                    <i class="bi bi-check-circle me-1"></i> 確認
                                </el-button>

                                <!-- 取消按鈕 -->
                                <el-button class="custom-delete-btn" size="small" round
                                    @click="cancelReservation(r.reservationId)">
                                    <i class="bi bi-x-circle me-1"></i> 取消
                                </el-button>
                            </div>
                            <div v-else>
                                <button class="btn btn-sm btn-secondary" disabled>無操作</button>
                            </div>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>

        <!-- 無資料 -->
        <div v-else class="text-center py-5 text-muted">
            尚無訂位紀錄
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axiosapi from '@/plugins/axios';
import dayjs from 'dayjs';
import { ElMessage } from 'element-plus';

const reservations = ref([]);
const storeId = ref(null);
const isLoading = ref(false);

// 從後端取得 storeId
async function fetchStoreId() {
    try {
        const { data } = await axiosapi.get('/api/stores/GET/admin/stores');
        storeId.value = data?.data?.id ?? data?.id ?? null;
        if (!storeId.value) throw new Error('storeId is null');
    } catch (e) {
        console.error('找不到店家資料！', e);
        ElMessage.error('找不到店家資料');
    }
}

// 撈訂位資料
async function fetchReservations() {
    if (!storeId.value) return;
    try {
        isLoading.value = true;
        const { data } = await axiosapi.get(`/api/reservations/store/${storeId.value}`);
        reservations.value = data.data || [];
    } catch (err) {
        console.error('取得訂位失敗', err);
        ElMessage.error('取得訂位失敗');
    } finally {
        isLoading.value = false;
    }
}

function formatDateTime(dt) {
    return dayjs(dt).format('YYYY-MM-DD HH:mm');
}

function statusClass(status) {
    switch (status) {
        case '待確認':
            return 'badge bg-warning text-dark';
        case '已訂位':
            return 'badge bg-success';
        case '取消訂位':
            return 'badge bg-secondary';
        default:
            return 'badge bg-light text-dark';
    }
}

async function confirmReservation(reservationId) {
    try {
        await axiosapi.put(`/api/reservations/${reservationId}/confirm`);
        ElMessage.success('已確認訂位');
        fetchReservations();
    } catch (err) {
        console.error('確認失敗', err);
        ElMessage.error('操作失敗，請稍後再試');
    }
}

async function cancelReservation(reservationId) {
    try {
        await axiosapi.put(`/api/reservations/${reservationId}/cancel`);
        ElMessage.success('已取消訂位');
        fetchReservations();
    } catch (err) {
        console.error('取消失敗', err);
        ElMessage.error('操作失敗，請稍後再試');
    }
}

onMounted(async () => {
    await fetchStoreId();
    if (storeId.value) {
        await fetchReservations();
    }
});
</script>

<style scoped>
.table-wrapper {
    background: white;
    border-radius: 10px;
    overflow: hidden;
    box-shadow: 0 0 10px rgba(0, 0, 0, 0.05);
}

.table th,
.table td {
    vertical-align: middle;
    text-align: center;
    font-size: 0.95rem;
}

.badge {
    font-size: 0.85rem;
    padding: 0.5em 0.75em;
    border-radius: 0.75rem;
}

/* 編輯按鈕 */
.custom-confirm-btn {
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
