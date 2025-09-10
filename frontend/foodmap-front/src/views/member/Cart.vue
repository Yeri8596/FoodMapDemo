<script setup>

import Picktime from "@/components/cart/picktime.vue";
import { useAuthStore } from "@/stores/auth";
import { useCartStore } from "@/stores/cart";
import { useStoreStore } from "@/stores/store";
import { storeToRefs } from "pinia";
import Swal from "sweetalert2";
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";

const route = useRoute();
const router = useRouter();

const authStore = useAuthStore();
const memberId = authStore.memberId;

const storeId = Number(route.params.storeId);

const cartStore = useCartStore();
const storeStore = useStoreStore();
const { store } = storeToRefs(storeStore);

const radioPickup = ref('1');

const detail = computed(() => {
    return cartStore.carts?.storeCarts?.find(c => c.storeId === storeId);
});

const totalQty = computed(() => {
    if (detail.value?.items?.length) {
        return detail.value.items.reduce((sum, item) => sum + item.quantity, 0);
    }
    return 0;
});

onMounted(async () => {
    await cartStore.findCartByMember(memberId);
    await storeStore.findStore(storeId);
});

// 新增的狀態，用於控制彈跳視窗的顯示
const isTimeModalVisible = ref(false);

function checkTime() {
    if (cartStore.pickupDate === null || cartStore.pickupTime === '' || cartStore.pickupTime === null) {
        Swal.fire({
            title: "請輸入取貨日期及時間",
            icon: "warning",
            confirmButtonColor: '#f49851',
            customClass: {
                popup: 'swal2-container--custom',
                confirmButton: 'swal2-confirm--custom'
            }
        });
        return;
    }
    router.push({
        name: 'CartCheckout',
        params: { memberId: memberId, storeId: detail.value.storeId }
    });
}

function openTimeModal() {
    isTimeModalVisible.value = true;
}

function closeTimeModal() {
    isTimeModalVisible.value = false;
}
</script>

<template>
    <div class="main-container">
        <div class="header-section">
            <h1 class="header-title">購物車</h1>
            <div class="steps-container">
                <el-steps class="custom-steps" :active="1" align-center>
                    <el-step title="Step 1" description="確認明細" />
                    <el-step title="Step 2" description="確認結帳" />
                </el-steps>
            </div>
        </div>
        <div class="content-wrapper">
            <!-- 商店資訊 -->
            <div class="info-card store-info-card">
                <h5 class="card-title">店家資訊</h5>
                <p class="card-text store-name-text">
                    <span class="bi bi-shop me-2"></span>
                    {{ store?.name }}
                </p>
                <p class="card-text phone-text">
                    <span class="bi bi-telephone-fill me-2"></span>
                    {{ store?.phone }}
                </p>
            </div>

            <!-- 取餐方式 -->
            <div class="info-card pickup-card">
                <h5 class="card-title">取餐方式</h5>
                <el-radio-group v-model="radioPickup" class="radio-group-custom">
                    <el-radio value="1" size="large" default>自取</el-radio>
                </el-radio-group>
                <p class="card-text address-text">
                    <span class="bi bi-geo-alt-fill me-2"></span>
                    取貨地址
                    <a :href="`https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(store.address)}`"
                        target="_blank" class="map-link">
                        {{ store?.address }}
                    </a>
                </p>
                <div class="time-picker-container">
                    <h5 class="card-title mt-4">預定取貨時間</h5>
                    <el-button @click="openTimeModal" class="time-picker-btn">
                        <span v-if="cartStore.pickupDate">
                            {{ cartStore.pickupDate }} {{ cartStore.pickupTime }}
                        </span>
                        <span v-else>
                            請選擇取貨時間
                        </span>
                    </el-button>
                </div>
            </div>

            <!-- 彈跳視窗 -->
            <el-dialog v-model="isTimeModalVisible" title="選擇取貨時間" width="30%" center>
                <Picktime @close-modal="closeTimeModal" />
            </el-dialog>

            <!-- 餐點內容 -->
            <div class="info-card meal-card">
                <h5 class="card-title">餐點內容</h5>
                <hr class="divider">
                <div v-if="totalQty > 0" class="meal-list">
                    <div v-for="item in detail.items" :key="item.productId" class="meal-item">
                        <div class="meal-info">
                            <span class="meal-name">{{ item.productName }}</span>
                            <span class="meal-price">$ {{ item.unitPrice }} 元</span>
                        </div>
                        <div class="quantity-control">
                            <el-button class="quantity-btn"
                                @click="cartStore.minusCartItem(memberId, item.productId, detail.storeId, -1)">
                                <el-icon>
                                    <Remove />
                                </el-icon>
                            </el-button>
                            <span class="quantity-display">{{ item.quantity }}</span>
                            <el-button class="quantity-btn add-btn"
                                @click="cartStore.addCartItem(memberId, item.productId, 1)">
                                <el-icon>
                                    <CirclePlus />
                                </el-icon>
                            </el-button>
                            <el-button class="delete-btn"
                                @click="cartStore.deleteCartByProduct(memberId, item.productId, detail.storeId)">
                                <el-icon :size="20">
                                    <Delete />
                                </el-icon>
                            </el-button>
                        </div>
                    </div>
                </div>
                <div v-else class="empty-cart-message">
                    <h5>您的購物車是空的</h5>
                </div>
            </div>

            <!-- 結帳明細 -->
            <div class="info-card checkout-card">
                <h5 class="card-title">結帳明細</h5>
                <hr class="divider">
                <div class="summary-row">
                    <p class="summary-text">商品 x {{ totalQty }}</p>
                    <p class="summary-price">$ {{ detail?.totalAmount ?? 0 }} 元</p>
                </div>
                <hr class="divider">
                <div class="total-row">
                    <h5 class="total-text">總金額：</h5>
                    <h5 class="total-price">$ {{ detail?.totalAmount ?? 0 }} 元</h5>
                </div>
            </div>

            <div class="button-section">
                <el-button type="info" class="action-btn"
                    @click="router.push({ name: 'Menu', params: { id: store.id } })">繼續加購</el-button>

                <el-button type="warning" class="action-btn checkout-btn" @click="checkTime">確認訂單</el-button>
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

.radio-group-custom {

    --el-color-primary: #d1a768;
}

/* 全域樣式 */
body {
    background-color: var(--background-cream);
    color: var(--primary-black);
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

.card-text {
    font-size: 1rem;
    color: #444;
    margin-bottom: 8px;
}

.map-link {
    color: var(--accent-orange);
    text-decoration: none;
    font-weight: 500;
}

.map-link:hover {
    text-decoration: underline;
}

.time-picker-container {
    margin-top: 10px;
}

.time-picker-btn {
    width: 100%;
    height: 40px;
    font-size: 1rem;
    background-color: #f8f8f8;
    color: #444;
    border: 1px solid #ddd;
    border-radius: 8px;
    transition: background-color 0.2s ease;
}

.time-picker-btn:hover {
    background-color: #f0f0f0;
}

/* 餐點內容 */
.meal-list {
    display: flex;
    flex-direction: column;
    gap: 15px;
}

.meal-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px;
    background-color: #f8f8f8;
    border-radius: 10px;
}

.meal-info {
    display: flex;
    flex-direction: column;
}

.meal-name {
    font-weight: 500;
    font-size: 1rem;
    color: var(--primary-black);
}

.meal-price {
    font-weight: 600;
    color: var(--accent-orange);
}

.quantity-control {
    display: flex;
    align-items: center;
    gap: 10px;
}

.quantity-btn {
    width: 30px;
    height: 30px;
    padding: 0;
    border: 1px solid #ddd;
    border-radius: 8px;
    background-color: #fff;
    transition: all 0.2s ease;
}

.quantity-btn:hover {
    background-color: #f0f0f0;
}

.quantity-btn .el-icon {
    font-size: 1rem;
    color: var(--primary-black);
}

.add-btn .el-icon {
    color: #f49851;
}

.quantity-display {
    font-weight: 600;
    color: var(--primary-black);
    font-size: 1rem;
    min-width: 20px;
    text-align: center;
}

.delete-btn {
    border: none;
    background-color: transparent;
    transition: color 0.2s ease;
}

.delete-btn:hover .el-icon {
    color: red !important;
}

.delete-btn .el-icon {
    color: var(--secondary-gray);
    transition: color 0.2s ease;
}

.empty-cart-message {
    text-align: center;
    color: var(--secondary-gray);
    padding: 20px;
}

/* 結帳明細 */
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

/* 按鈕 */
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
    background-color: #f49851;
    /* This is #f49851 */
    border-color: var(--accent-orange);
    color: #fff;
    /* This sets the text color to white */
}

.checkout-btn:hover {
    background-color: #e68a44;
    border-color: #e68a44;
}

/* 響應式佈局 */
@media (min-width: 768px) {
    .content-wrapper {
        grid-template-columns: 1fr 1fr;
        grid-template-areas:
            "store pickup"
            "meals meals"
            "checkout checkout"
            "buttons buttons";
    }

    .store-info-card {
        grid-area: store;
    }

    .pickup-card {
        grid-area: pickup;
    }

    .meal-card {
        grid-area: meals;
    }

    .checkout-card {
        grid-area: checkout;
    }

    .button-section {
        grid-area: buttons;
        justify-content: center;
        gap: 20px;
    }
}
</style>

<style scoped>
/* El-Dialog 客製化 */
.swal2-container--custom .swal2-popup {
    border-radius: 15px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.swal2-confirm--custom {
    background-color: var(--accent-orange) !important;
    border: none !important;
}

.swal2-confirm--custom:hover {
    background-color: #e68a44 !important;
}
</style>
