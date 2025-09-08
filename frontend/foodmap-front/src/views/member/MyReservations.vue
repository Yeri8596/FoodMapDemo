<template>
    <div class="container my-5">
        <h2 class="fw-bold mb-4">我的訂位</h2>

        <div class="d-flex align-items-center flex-wrap gap-3 mb-3">

            <!-- 左側：排序按鈕 -->
            <div class="d-flex gap-2">
                <el-button @click="toggleSort('time')" size="small" round plain>
                    訂位時間排序
                    <i
                        :class="sortBy === 'timeAsc' ? 'bi bi-caret-up-fill' : sortBy === 'timeDesc' ? 'bi bi-caret-down-fill' : ''"></i>
                </el-button>
                <el-button @click="toggleSort('name')" size="small" round plain>
                    店家名稱排序
                    <i
                        :class="sortBy === 'nameAsc' ? 'bi bi-caret-up-fill' : sortBy === 'nameDesc' ? 'bi bi-caret-down-fill' : ''"></i>
                </el-button>
            </div>

            <!-- 中間：行事曆按鈕（不指定顏色，默認灰白） -->
            <el-button @click="openCalendarDialog" size="small" round plain>
                <el-icon class="me-1">
                    <Calendar />
                </el-icon>
                查看行事曆
            </el-button>

            <!-- 右側：隱藏已取消 -->
            <div class="form-check form-switch mt-1">
                <input class="form-check-input" type="checkbox" id="hideCancelled" v-model="hideCancelled" />
                <label class="form-check-label" for="hideCancelled">隱藏已取消的訂位</label>
            </div>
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
                    <tr v-for="res in sortedActiveReservations" :key="res.reservationId">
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
                v-if="localReservations?.totalElements > localReservations?.size">
                <el-pagination background layout="prev, pager, next" :total="localReservations.totalElements"
                    :page-size="localReservations.size" :current-page="localReservations.number + 1"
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

        <!-- 第一層：行事曆彈窗 -->
        <el-dialog v-model="calendarDialogVisible" title="📅 訂位行事曆" width="80%" top="5vh" @opened="refreshCalendar">

            <div class="calendar-loading-wrapper" v-loading="calendarLoading">
                <FullCalendar v-show="calendarReady" ref="calendarRef" :options="calendarOptions"
                    class="custom-calendar" />
            </div>

            <template #footer>
                <el-button @click="calendarDialogVisible = false">關閉</el-button>
            </template>
        </el-dialog>

        <!-- 第二層：事件詳情彈窗 -->
        <el-dialog v-model="eventDialogVisible" title="訂位詳情" width="30%" top="15vh">
            <div v-if="selectedEvent">
                <p><strong>店家：</strong>{{ selectedEvent.storeName }}</p>
                <p><strong>時間：</strong>{{ formatDate(selectedEvent.reservationTime) }}</p>
                <p><strong>人數：</strong>{{ selectedEvent.reservationPeople }}</p>
                <p><strong>備註：</strong>{{ selectedEvent.reservationNote || '—' }}</p>
                <p><strong>狀態：</strong>{{ selectedEvent.reservationStatus }}</p>
            </div>

            <template #footer>
                <el-button @click="eventDialogVisible = false">關閉</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, computed, watch, nextTick } from "vue";
import { useAuthStore } from "@/stores/auth";
import { ElMessage, ElMessageBox } from "element-plus";
import dayjs from "dayjs";

// 行事曆
import FullCalendar from '@fullcalendar/vue3';
import dayGridPlugin from '@fullcalendar/daygrid';
import timeGridPlugin from '@fullcalendar/timegrid';
import interactionPlugin from '@fullcalendar/interaction';
import zhTwLocale from '@fullcalendar/core/locales/zh-tw' // 中文化
import { Calendar } from '@element-plus/icons-vue'

const auth = useAuthStore();

// 懶加載 store：包成一個工具函式
async function getReservationStore() {
    const { useReservationStore } = await import("@/stores/reservation");
    return useReservationStore();
}

// 本地資料（取代 reservationStore.reservationsPage）
const localReservations = ref({
    content: [],
    number: 0,
    size: 10,
    totalElements: 0
})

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
            const store = await getReservationStore();
            const size = store.reservationsPage?.size || 10;
            await store.fetchReservationsByMember(memberId, 0, size);
            localReservations.value = store.reservationsPage;
        }
    },
    { immediate: true }
);

// 排序狀態
const sortBy = ref('timeDesc'); // 預設：訂位時間 新 → 舊

// 切換排序方向
function toggleSort(type) {
    if (type === 'time') {
        sortBy.value = sortBy.value === 'timeAsc' ? 'timeDesc' : 'timeAsc';
    } else if (type === 'name') {
        sortBy.value = sortBy.value === 'nameAsc' ? 'nameDesc' : 'nameAsc';
    }
}

// 排序後的有效訂位清單
const sortedActiveReservations = computed(() => {
    const base = [...activeReservations.value];
    return base.sort((a, b) => {
        if (sortBy.value === 'timeAsc') return new Date(a.reservationTime) - new Date(b.reservationTime);
        if (sortBy.value === 'timeDesc') return new Date(b.reservationTime) - new Date(a.reservationTime);
        if (sortBy.value === 'nameAsc') return a.storeName.localeCompare(b.storeName, 'zh-Hant');
        if (sortBy.value === 'nameDesc') return b.storeName.localeCompare(a.storeName, 'zh-Hant');
        return 0;
    });
});

// 格式化日期
function formatDate(dateStr) {
    return dayjs(dateStr).format("YYYY-MM-DD HH:mm");
}

const activeReservations = computed(() => {
    return Array.isArray(localReservations.value?.content)
        ? localReservations.value.content.filter(res => res.reservationStatus !== "取消訂位")
        : [];
});

const cancelledReservations = computed(() =>
    Array.isArray(localReservations.value?.content)
        ? localReservations.value.content.filter(res => res.reservationStatus === "取消訂位")
        : []
);

// 判斷是否有訂位
const hasReservations = computed(() => {
    const content = localReservations.value?.content;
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
        const store = await getReservationStore();
        await store.updateReservation(editForm.value);
        await store.fetchReservationsByMember(
            auth.profile?.memberId,
            localReservations.value.number,
            localReservations.value.size
        );
        localReservations.value = store.reservationsPage;
        isEditVisible.value = false;
        ElMessage.success("訂位已更新");
    } catch (err) {
        ElMessage.error("更新失敗");
    }
}

// 取消訂位（加上動畫延遲）
async function cancelWithAnimation(id) {
    try {
        await ElMessageBox.confirm(
            `
      <p style="font-size:15px; line-height:1.6; margin:0;">
        此操作將 <b style="color:#e53935;">取消</b> 這筆訂位，且 <b>無法恢復</b>。<br>
        請確認是否繼續？
      </p>
      `,
            '取消訂位',
            {
                confirmButtonText: '取消訂位',
                cancelButtonText: '返回',
                type: 'error', // 紅色 ❌ icon
                dangerouslyUseHTMLString: true,
                confirmButtonClass: 'el-button--danger',
            }
        )

        // 進入「正在取消...」狀態
        const idx = localReservations.value?.content.findIndex(r => r.reservationId === id);
        if (idx !== -1) {
            const updated = [...localReservations.value.content];
            updated[idx] = { ...updated[idx], reservationStatus: "正在取消..." };
            localReservations.value = { ...localReservations.value, content: updated };
        }

        setTimeout(async () => {
            try {
                const store = await getReservationStore();
                await store.cancelReservation(id);

                // 成功後 → 更新為「取消訂位」
                const idx = localReservations.value?.content.findIndex(r => r.reservationId === id);
                if (idx !== -1) {
                    const updated = [...localReservations.value.content];
                    updated[idx] = { ...updated[idx], reservationStatus: "取消訂位" };
                    localReservations.value = { ...localReservations.value, content: updated };
                }

                ElMessage.success("訂位已取消");
            } catch (err) {
                console.error("取消錯誤", err);
                ElMessage.error("取消失敗");
            }
        }, 500);

    } catch {
        ElMessage.info("已取消操作");
    }
}

// 分頁切換
async function handleReservationPageChange(newPage) {
    const memberId = auth.profile?.memberId;
    const store = await getReservationStore();
    await store.fetchReservationsByMember(
        memberId,
        newPage - 1,
        localReservations.value.size
    );
    localReservations.value = { ...store.reservationsPage };
}

// -------------------- 行事曆 --------------------
// 行事曆彈窗狀態
const calendarDialogVisible = ref(false);  // 第一層
const eventDialogVisible = ref(false);    // 第二層
const selectedEvent = ref(null);
const calendarRef = ref(null);
const calendarReady = ref(false)
const calendarLoading = ref(false)

// 打開行事曆
function openCalendarDialog() {
    calendarDialogVisible.value = true;
    calendarReady.value = false;
    calendarLoading.value = true;
}

// 確保行事曆正確刷新
function refreshCalendar() {
    nextTick(() => {
        setTimeout(() => {
            // 1. 觸發全局 resize，讓 FullCalendar 自己調整
            window.dispatchEvent(new Event("resize"))

            // 2. 如果還有 API，保險再調用 updateSize()
            const calendarApi = calendarRef.value?.getApi?.()
            calendarApi?.updateSize()
            calendarReady.value = true
            calendarLoading.value = false
        }, 200) // 延遲稍微拉長到 200ms，保證動畫結束
    })
}

// 當 activeReservations 改變時，自動 refresh
watch(activeReservations, () => {
    if (calendarDialogVisible.value) {
        refreshCalendar();
    }
});

// 點擊事件 → 開啟第二層彈窗
function handleEventClick(info) {
    selectedEvent.value = info.event.extendedProps
    eventDialogVisible.value = true
}

// 行事曆事件資料
const calendarEvents = computed(() =>
    activeReservations.value.map((res) => ({
        id: String(res.reservationId),
        title: `${res.storeName} (${res.reservationPeople}人)`,
        start: res.reservationTime,
        backgroundColor:
            res.reservationStatus === "已訂位"
                ? "var(--el-color-success)"   // 綠色
                : res.reservationStatus === "待確認"
                    ? "var(--el-color-warning)"   // 橘色
                    : "var(--el-color-info)",     // 藍灰色
        borderColor: "#fff",
        textColor: "#fff",
        extendedProps: { ...res }
    }))
)

// 行事曆設定
const calendarOptions = computed(() => ({
    plugins: [dayGridPlugin, timeGridPlugin, interactionPlugin],
    initialView: "dayGridMonth",
    locale: zhTwLocale,
    height: "auto",
    expandRows: true,
    events: calendarEvents.value,
    headerToolbar: {
        left: "prev,next today",
        center: "title",
        right: "dayGridMonth,timeGridWeek"
    },
    eventDisplay: "block",
    eventClick: handleEventClick
}))
// -------------------- 行事曆 --------------------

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
}

.table-wrapper {
    max-height: 500px;
    overflow-y: auto;
    border-radius: 8px;
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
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

/* 行事曆卡片 */
.calendar-card {
    border-radius: 12px;
    border: 1px solid #ebeef5;
}

/* FullCalendar 主題調整 */
.custom-calendar {
    min-height: 500px;
    font-size: 0.9rem;
    --fc-today-bg-color: var(--el-color-primary-light-9);
}

.custom-calendar .fc-toolbar-title {
    font-size: 1.25rem;
    font-weight: bold;
    color: var(--el-text-color-primary);
}

.custom-calendar .fc-button {
    border-radius: 6px !important;
    padding: 4px 10px !important;
    font-size: 0.85rem;
    background-color: var(--el-color-primary) !important;
    border: none !important;
}

.custom-calendar .fc-button:hover {
    background-color: var(--el-color-primary-dark-2) !important;
}

/* 事件方塊 */
.custom-calendar .fc-event {
    border-radius: 6px;
    padding: 2px 6px;
    font-size: 0.8rem;
    transition: all 0.2s ease;
}

.custom-calendar .fc-event:hover {
    transform: scale(1.05);
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
}

/* loading 區域至少要有高度，避免對話框縮掉 */
.calendar-loading-wrapper {
    min-height: 500px;
}

.d-flex.align-items-center.flex-wrap.gap-3.mb-3 {
    margin-top: -4px;
}
</style>
