<script setup>
import { useAuthStore } from '@/stores/auth';
import { useCartStore } from '@/stores/cart';
import { storeToRefs } from 'pinia';
import { computed, onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';

const cartStore = useCartStore();

const route = useRoute();

const authStore = useAuthStore();
const memberId = authStore.memberId;
const storeId = Number(route.params.storeId);

// 訂單備註
const { cart, orderNotes } = storeToRefs(cartStore); // 使用 storeToRefs() 來保持 Pinia 狀態的響應性

const inputName = computed(() => {
    return cart.value?.memberName || '';
}) // 取貨人姓名

const payment = ref('1'); //付款方式

const detail = computed(() => {
    return cartStore.cart.storeCarts?.[0]; //加上?避免畫面未載入時無資料報錯
});

// 計算某商店的商品數量
const totalQty = computed(() => {
    if (!detail.value) {
        return 0;
    }
    let count = 0;
    // 從detail物件取得items陣列
    detail.value.items.forEach(
        obj => {
            count += obj.quantity;
        });
    return count;
});

onMounted(async () => {
    await cartStore.findCartByMemberAndStore(memberId, storeId);

})

// 建立訂單(未完成)
const createOrder = cartStore.createOrder;

// 按下訂單後建立訂單+導向綠界


</script>
<template>
    <div class="main-container">
        <div class="header-section">
            <h1 class="header-title">購物車</h1>
            <div class="steps-container">
                <el-steps class="custom-steps" :active="2" align-center>
                    <el-step title="Step 1" description="確認明細" />
                    <el-step title="Step 2" description="確認結帳" />
                </el-steps>
            </div>
        </div>

        <div class="content-wrapper">
            <div class="info-card checkout-card">
                <h5 class="card-title">結帳明細</h5>
                <div class="summary-row">
                    <p class="summary-text">訂單共：</p>
                    <p class="summary-price">{{ totalQty }} 份</p>
                </div>
                <div class="total-row">
                    <h5 class="total-text">應付金額：</h5>
                    <h5 class="total-price">$ {{ detail?.totalAmount ?? 0 }} 元</h5>
                </div>
            </div>

            <div class="info-card user-info-card">
                <h5 class="card-title">訂購人資訊</h5>
                <p class="summary-text">姓名：{{ cart.memberName }}</p>
                <p class="summary-text">電話：{{ cart.memberPhone }}</p>
            </div>

            <div class="info-card notes-card">
                <h5 class="card-title">訂單備註</h5>
                <el-input v-model="orderNotes" type="textarea" :rows="3" placeholder="可留下備用電話供店家聯繫"
                    class="notes-input" />
            </div>

            <div class="info-card payment-card">
                <h5 class="card-title">付款方式</h5>
                <el-radio-group v-model="payment" class="custom-radio-group">
                    <el-radio value="1" size="large">現金付款</el-radio>
                    <el-radio value="2" size="large">信用卡</el-radio>
                </el-radio-group>
            </div>

            <div class="button-section">
                <RouterLink :to="{ name: 'Cart', params: { memberId: memberId, storeId: storeId } }">
                    <el-button type="info" class="action-btn">上一步</el-button>
                </RouterLink>
                <RouterLink :to="{ name: 'CartCheckoutOK' }">
                    <el-button type="warning" class="action-btn checkout-btn" @click="createOrder">前往付款</el-button>
                </RouterLink>
            </div>
        </div>
    </div>
</template>
<style scoped>
/* 顏色變數 */
:root {
    --primary-black: #0f0f0f;
    --secondary-gray: #9f9f9f;
    --accent-orange: #f49851;
    --background-cream: #fef3ea;
}

/* 引入 Google Fonts - Inter */
/* @import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap');

* {
    font-family: 'Inter', sans-serif;
} */

/* 全域樣式 */
body {
    background-color: var(--background-cream);
    color: var(--primary-black);
}

.custom-steps {
    /* 修改「正在進行中」的樣式（預設為藍色） */
    --el-color-primary: #d1a768;
    /* 將主色直接設為你想要的顏色 */

    /* 若只想針對步驟條做調整，可以覆寫以下變數 */
    --el-steps-process-icon-color: #d1a768;
    /* 步驟數字的顏色 */
    --el-steps-text-color: #d1a768;
    /* 步驟標題的顏色 */
    --el-steps-description-color: #d1a768;
    /* 步驟說明的顏色 */
    --el-steps-process-line-bg: #d1a768;
    /* 正在進行中線條的顏色 */

    /* 修改「未完成」的樣式（預設為灰色） */
    --el-steps-unactive-color: #a9a9a9;
    /* 步驟圓圈的邊框和線條顏色 */
    --el-steps-unactive-text-color: #a9a9a9;
    /* 步驟文字顏色 */
}

.custom-radio-group {
    /* 這會改變選中狀態下的圓點和文字顏色 */
    --el-color-primary: #d1a768;

    /* 你也可以更精確地調整樣式 */
    --el-radio-checked-bg-color: #d1a768;
    /* 選中時的背景色 */
    --el-radio-checked-input-border-color: #d1a768;
    /* 選中時的邊框色 */
    --el-radio-checked-icon-color: #ffffff;
    /* 選中時圓點的顏色 */
}

.main-container {
    max-width: 700px;
    margin: 40px auto;
    padding: 20px;
    background-color: #fff;
    border-radius: 20px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05);
}

.header-section {
    text-align: center;
    margin-bottom: 30px;
}

.header-title {
    font-size: 2rem;
    font-weight: 700;
    color: var(--primary-black);
    margin-bottom: 10px;
}

.steps-container {
    max-width: 500px;
    margin: 0 auto;
}

.content-wrapper {
    display: grid;
    gap: 20px;
}

.info-card {
    background-color: #fff;
    padding: 25px;
    border-radius: 15px;
    border: 1px solid #eee;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.03);
}

.card-title {
    font-size: 1.25rem;
    font-weight: 600;
    color: var(--primary-black);
    margin-bottom: 15px;
    border-bottom: 2px solid var(--accent-orange);
    padding-bottom: 8px;
}

.divider {
    border: none;
    border-top: 1px dashed #e0e0e0;
    margin: 15px 0;
}

.summary-row,
.total-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;
}

.summary-text,
.summary-price {
    font-size: 1rem;
    color: #444;
}

.total-text,
.total-price {
    font-size: 1.25rem;
    font-weight: 700;
    color: var(--accent-orange);
}

.form-label {
    font-weight: 500;
    color: var(--primary-black);
}

.button-section {
    display: flex;
    justify-content: space-between;
    margin-top: 20px;
}

.action-btn {
    flex: 1;
    margin: 0 5px;
    border-radius: 10px;
    font-weight: bold;
    height: 50px;
}

.checkout-btn {
    background-color: var(--accent-orange);
    border-color: var(--accent-orange);
    color: #e68a44;
}

.checkout-btn:hover {
    background-color: #e68a44;
    border-color: #e68a44;
}

.notes-input {
    width: 100%;
}
</style>