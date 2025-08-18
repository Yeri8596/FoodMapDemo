<script setup>
import { useCartStore } from "@/stores/cart";
import { storeToRefs } from "pinia";
import { onMounted, ref } from "vue";


const memberId = ref('');
const cartStore = useCartStore();
const { carts } = storeToRefs(cartStore);

const searchCart = () => {
    if (memberId.value) {
        cartStore.findCartByMember(memberId.value);
    }

}
</script>

<template>
    <h2>購物車</h2>
    請輸入會員ID： <input type="number" v-model="memberId">
    <button @click="searchCart">查詢</button>
    <hr>
    <br>
    <div class="card-container">
        <div v-for="store in carts.storeCarts" :key="store.storeId" :value="store.storeId">
            <div class="card" style="width: 18rem;">

                <img src="" alt="">商店照片
                <div class="card-body">
                    <h3 class="card text-center">{{ store.storeName }}</h3>
                    <p class="text-center">總金額：$ {{ store.totalAmount }} 元</p>
                    <p class="text-center">共 {{ cartStore.totalAmount }} 項商品</p>
                    <div class="button-container">
                        <RouterLink class="btn btn-primary"
                            :to="{ name: 'Cart', params: { cartId: store.items.cartId } }">查看購物車</RouterLink>
                        <button class="btn btn-secondary">刪除</button>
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
    /* 讓子元素在水平方向上置中 */
    align-items: center;
    /* 讓子元素在垂直方向上置中（如果需要） */
    gap: 1rem;
    /* 可選：在卡片之間增加間距 */
    flex-wrap: wrap;
    /* 可選：當空間不足時，允許卡片換行 */
}
</style>