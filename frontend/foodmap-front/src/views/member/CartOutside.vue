<script setup>
import { useAuthStore } from "@/stores/auth";
import { useCartStore } from "@/stores/cart";
import { storeToRefs } from "pinia";
import { onMounted, ref } from "vue";

const authStore = useAuthStore();
// const { memberId } = storeToRefs(authStore);
const memberId = ref(1); //先寫死
const cartStore = useCartStore();
const { carts } = storeToRefs(cartStore);

onMounted(() => {
    if (memberId.value) {
        cartStore.findCartByMember(memberId.value);
    }
})
// const searchCart = () => {
// }


</script>

<template>
    <h2>購物車</h2>
    <hr>
    <br>
    <div class="card-container">
        <div v-for="store in carts.storeCarts" :key="store.storeId" :value="store.storeId">
            <div class="card">
                <div class="card-header text-center p-3">
                    <el-avatar :size="50" />
                </div>

                <div class="card-body text-center">
                    <h5 class="card-title">{{ store.storeName }}</h5>
                    <p class="card-text">
                        總金額：$ {{ store.totalAmount }} 元
                    </p>
                    <p class="card-text">
                        共 {{ store.cartQty }} 項商品
                    </p>
                    <div class="button-group">
                        <RouterLink class="btn btn-outline-warning"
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
    </div>
    <br>
</template>
<style scoped>
.card-container {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 1.5rem;
    /* 增加卡片間距 */
    flex-wrap: wrap;
}

.card {
    width: 250px;
    /* 設置卡片寬度，讓它看起來更像範例圖 */
    border: 1px solid #e0e0e0;
    border-radius: 8px;
    box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
    /* 增加陰影效果 */
    overflow: hidden;
    padding: 0;
    /* 確保沒有多餘的內邊距 */
}

.card-header {
    background-color: #f8f9fa;
    /* 淺灰色背景 */
}

.card-body {
    padding: 1.25rem;
}

.card-title {
    font-weight: bold;
    margin-bottom: 0.5rem;
}

.card-text {
    margin-bottom: 0.5rem;
    color: #6c757d;
}

.button-group {
    display: flex;
    justify-content: center;
    gap: 10px;
    /* 按鈕間的間距 */
    margin-top: 1rem;
}

/* 確保按鈕有適當的樣式 */
.btn {
    padding: 0.5rem 1rem;
    border-radius: 5px;
}
</style>