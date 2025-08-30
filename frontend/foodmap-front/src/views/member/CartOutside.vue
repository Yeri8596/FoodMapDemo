<script setup>
import { useAuthStore } from "@/stores/auth";
import { useCartStore } from "@/stores/cart";
import { storeToRefs } from "pinia";
import { onMounted, ref } from "vue";

const authStore = useAuthStore();
// const { memberId } = storeToRefs(authStore);
const memberId = ref(1); // 先寫死
const cartStore = useCartStore();
const { carts } = storeToRefs(cartStore);

onMounted(() => {
    if (memberId.value) {
        cartStore.findCartByMember(memberId.value);
    }
});

// 隨機圖片 URL (模擬商品圖片)

</script>

<template>
    <div class="cart-page-container">
        <h2 class="page-title">購物車</h2>
        <div class="store-cards-wrapper">
            <div class="store-cart-card" v-for="(store, index) in carts.storeCarts" :key="store.storeId">
                <div class="card-image-section">
                    <img alt="商店圖片" class="store-image" />
                </div>
                <div class="card-content-section">
                    <h5 class="store-name">{{ store.storeName }}</h5>
                    <p class="cart-summary-text">
                        總金額：<span class="highlight-orange">${{ store.totalAmount }}</span> 元
                    </p>
                    <p class="cart-summary-text">
                        共 <span class="highlight-dark">{{ store.cartQty }}</span> 項商品
                    </p>
                    <div class="button-group">
                        <RouterLink class="btn btn-primary"
                            :to="{ name: 'Cart', params: { memberId: memberId, storeId: store.storeId } }">
                            查看購物車
                        </RouterLink>
                        <button class="btn btn-outline-secondary"
                            @click="cartStore.deleteCartByStore(memberId, store.storeId)">
                            刪除
                        </button>
                    </div>
                </div>
            </div>
        </div>
        <br>
    </div>
</template>

<style scoped>
/* 使用第二章風格的色板 */
:root {
    --color-dark: #0f0f0f;
    --color-gray: #9f9f9f;
    --color-orange: #f49851;
    --color-light-bg: #fef3ea;
    /* 接近米白色 */
    --color-card-bg: #ffffff;
}

/* 頁面容器 */
.cart-page-container {
    background-color: var(--color-light-bg);
    min-height: 100vh;
    padding: 3rem 1.5rem;
    font-family: 'Inter', sans-serif;
    /* 統一字體 */
}

/* 頁面標題 */
.page-title {
    color: var(--color-dark);
    text-align: center;
    font-size: 2.5rem;
    font-weight: bold;
    margin-bottom: 2.5rem;
}

/* 商店購物車卡片外層容器 */
.store-cards-wrapper {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
    /* 自動適應，最小寬度 280px */
    gap: 2rem;
    justify-content: center;
    /* 水平居中 */
    max-width: 1000px;
    /* 限制最大寬度 */
    margin: 0 auto;
    /* 居中 */
}

/* 商店購物車卡片 */
.store-cart-card {
    background-color: var(--color-card-bg);
    border-radius: 24px;
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.08);
    overflow: hidden;
    display: flex;
    flex-direction: column;
    /* 垂直排列圖片和內容 */
    transition: transform 0.3s ease, box-shadow 0.3s ease;
    text-align: center;
    /* 內容居中 */
}

.store-cart-card:hover {
    transform: translateY(-8px);
    box-shadow: 0 16px 32px rgba(0, 0, 0, 0.12);
}

/* 卡片圖片區 */
.card-image-section {
    width: 100%;
    height: 180px;
    /* 固定圖片高度 */
    background-color: #e0e0e0;
    /* 預設淺灰色背景 */
    display: flex;
    justify-content: center;
    align-items: center;
    overflow: hidden;
}

.store-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
    /* 圖片覆蓋整個區域 */
    border-radius: 16px 16px 0 0;
    /* 頂部圓角 */
}

/* 卡片內容區 */
.card-content-section {
    padding: 1.5rem;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    flex-grow: 1;
    /* 讓內容區塊可以佔據剩餘空間 */
}

.store-name {
    font-size: 1.4rem;
    font-weight: bold;
    color: var(--color-dark);
    margin-bottom: 0.75rem;
}

.cart-summary-text {
    font-size: 1rem;
    color: var(--color-gray);
    margin-bottom: 0.5rem;
    line-height: 1.5;
}

.highlight-orange {
    color: var(--color-orange);
    font-weight: bold;
}

.highlight-dark {
    color: var(--color-dark);
    font-weight: bold;
}

/* 按鈕組 */
.button-group {
    display: flex;
    flex-direction: column;
    /* 按鈕垂直排列 */
    gap: 0.75rem;
    margin-top: 1.5rem;
}

.btn {
    padding: 0.8rem 1.5rem;
    border-radius: 12px;
    /* 圓角按鈕 */
    font-size: 1rem;
    font-weight: 600;
    transition: all 0.3s ease;
}

/* 主要按鈕 (查看購物車) */
.btn-primary {
    /* 預設漸層色 */
    background-image: linear-gradient(135deg, #f49851, #e08b41);
    color: white;
    border: none;
    box-shadow: 0 4px 8px rgba(244, 152, 81, 0.4);
}

.btn-primary:hover {
    /* 滑鼠懸停時的漸層和效果 */
    background-image: linear-gradient(-135deg, #f9a96e, #f49851);
    transform: translateY(-2px);
    box-shadow: 0 6px 12px rgba(244, 152, 81, 0.6);
}

/* 次要按鈕 (刪除) */
.btn-secondary {
    background-color: #f0f0f0;
    /* 淺灰色 */
    color: var(--color-gray);
    border: 1px solid #e0e0e0;
}

.btn-secondary:hover {
    background-color: #e0e0e0;
    color: var(--color-dark);
    transform: translateY(-2px);
    border-color: #c0c0c0;
}

/* 針對小螢幕設備調整 */
@media (max-width: 600px) {
    .page-title {
        font-size: 2rem;
    }

    .store-cards-wrapper {
        grid-template-columns: 1fr;
        /* 單列顯示 */
    }

    .store-cart-card {
        flex-direction: column;
    }

    .card-image-section {
        height: 200px;
    }

    .card-content-section {
        padding: 1rem;
    }

    .store-name {
        font-size: 1.2rem;
    }

    .btn {
        padding: 0.7rem 1.2rem;
    }
}
</style>