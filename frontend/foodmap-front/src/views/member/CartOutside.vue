<script setup>
import { useCartStore } from "@/stores/cart";
import { storeToRefs } from "pinia";
import { onMounted, ref } from "vue";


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
    <!-- 請輸入會員ID： <input type="number" v-model="memberId">
    <button @click="searchCart">查詢</button> -->
    <hr>
    <br>
    <div class="card-container">
        <div v-for="store in carts.storeCarts" :key="store.storeId" :value="store.storeId">
            <div class="card" style="width: 18rem;">

                <el-row class="demo-avatar demo-basic">
                    <el-col :span="20">

                        <div class="demo-basic--circle">
                            <div class="block">
                                <el-avatar :size="50" />
                            </div>
                            <!-- <div v-for="size in sizeList" :key="size" class="block">
                                <el-avatar :size="size" :src="circleUrl" />
                            </div> -->
                        </div>
                    </el-col>
                </el-row>
                <div class="card-body">
                    <h3 class="card text-center">{{ store.storeName }}</h3>
                    <p class="text-center">總金額：$ {{ store.totalAmount }} 元</p>
                    <p class="text-center">共 {{ store.cartQty }}項商品</p>
                    <div class="button-container">
                        <RouterLink class="btn btn-primary"
                            :to="{ name: 'Cart', params: { memberId: memberId, storeId: store.storeId } }">查看購物車
                        </RouterLink>
                        <button class="btn btn-secondary"
                            @click="cartStore.deleteCartByStore(memberId, store.storeId)">刪除</button>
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

.demo-basic {
    text-align: center;
}

.demo-basic .demo-basic--circle {
    display: flex;
    justify-content: space-between;
    align-items: center;
}
</style>