<script lang="ts" setup>
import { useCartStore } from '@/stores/cart'
import Swal from 'sweetalert2'
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'

const date = ref('')
const time = ref('')

const shortcuts = [
    {
        text: 'Today',
        value: new Date(),
    },

]
// 禁用日期
const disabledDate = (time: Date) => {
    const today = new Date();
    today.setHours(0, 0, 0, 0);

    const endDay = new Date();
    endDay.setDate(today.getDate() + 2);
    endDay.setHours(23, 59, 59, 999);

    return time.getTime() < today.getTime() || time.getTime() > endDay.getTime();
}

// 禁用時間
const timeStart = computed(() => {
    const today = new Date().toISOString().slice(0, 10);

    //確認是否選擇今天的時間
    if (date.value === today) {
        const now = new Date();
        let currentHour = now.getHours();
        let currentMinute = now.getMinutes();

        // 取最近的時間
        const roundMinute = Math.ceil(currentMinute / 15) * 15;
        if (roundMinute === 60) {
            currentHour += 1;
            currentMinute = 0;
        } else {
            currentMinute = roundMinute;
        }
        // 格式化時間'HH:mm'
        const dynamicStart = `${String(currentHour).padStart(2, '0')}:${String(currentMinute).padStart(2, '0')}`;

        // 確保動態開始時間不早於設定的08:30
        return dynamicStart > '08:30' ? dynamicStart : '08:30';
    }
    // 如果不是選擇今天的時間，從預設時間開始
    return '08:30';
});

const router = useRouter();
const cartStore = useCartStore();
const emit = defineEmits(['close-modal']);

const savePickup = () => {
    if (date.value && time.value) {
        cartStore.setPickInfo(date.value, time.value);
        emit('close-modal');
        Swal.fire({
            text: "儲存成功",
            icon: 'success'
        })
    }
}

// 新增一個取消的方法，直接發出關閉事件
const cancelPickup = () => {
    emit('close-modal');
}

</script>


<template>


    <div class="demo-date-picker">
        <div class="block">
            <span class="demonstration">取貨日期</span>
            <el-date-picker v-model="date" value-format="YYYY-MM-DD" style="width: 240px" type="date" placeholder="選擇日期"
                :disabled-date="disabledDate" />
        </div>
        <div class="block">
            <span class="demonstration">取貨時間</span>
            <el-time-select v-model="time" style="width: 240px" :start="timeStart" step="00:15" end="22:30"
                placeholder="選擇時間" />
        </div>
    </div>
    <div class="button-container">
        <el-button @click="cancelPickup">取消</el-button>
        <el-button class="save-button" type="primary" @click="savePickup">儲存</el-button>

    </div>


</template>



<style scoped>
/* 針對儲存按鈕設定樣式 */
.save-button {
    /* 設定按鈕的背景色 */
    --el-button-bg-color: #d1a768;
    /* 設定按鈕的邊框顏色 */
    --el-button-border-color: #d1a768;
    /* 設定按鈕的文字顏色 */
    --el-button-text-color: #ffffff;
    /* 設定按鈕 hover 時的背景色 */
    --el-button-hover-bg-color: #b8925c;
    /* 設定按鈕 hover 時的邊框顏色 */
    --el-button-hover-border-color: #b8925c;
    /* 設定按鈕 active 時的背景色 */
    --el-button-active-bg-color: #a08151;
}

.demo-date-picker {
    display: flex;
    width: 100%;
    padding: 0;
    flex-wrap: wrap;
}

.demo-date-picker .block {
    padding: 30px 0;
    text-align: center;

    flex: 1;
}

.demo-date-picker .block:last-child {
    border-right: none;
}

.demo-date-picker .demonstration {
    display: block;
    color: #b8925c;
    font-size: 14px;
    margin-bottom: 20px;
}

.button-container {
    display: flex;
    /* 啟用 Flexbox 佈局 */
    justify-content: center;
    /* 將 Flex 項目（按鈕）水平置中 */
    margin-top: 20px;
    /* 增加一些上邊距，讓它和上面內容分開 */
}
</style>
