<script setup>

import Picktime from "@/components/cart/picktime.vue";
import { useCartStore } from "@/stores/cart";
import { storeToRefs } from "pinia";
import { computed, onMounted, ref } from "vue";
import { useRoute } from "vue-router";

const route = useRoute();
const memberId = Number(route.params.memberId);
const storeId = Number(route.params.storeId);
const cartStore = useCartStore();

const radioPickup = ref('1');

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


</script>

<template>

    <div class="center-wrapper">

        <h2><el-icon>
                <ShoppingCart />
            </el-icon>一般商品購物車
        </h2>


        <br>
        <div v-if="detail">
            <div>
                <el-steps style="max-width: 500px; align-items: flex-start" :active="1" align-center>
                    <el-step title="Step 1" description="確認明細" />
                    <el-step title="Step 2" description="確認結帳" />
                </el-steps>
            </div>
            <div class="div1">
                <h5>商店：{{ detail.storeName }}</h5>
                <el-icon>
                    <Phone />
                </el-icon>
                {{ detail.phone }}
            </div>
            <div class="div1">
                <h5>取貨方式</h5>

                <div class="mb-2 ml-4">
                    <el-radio-group v-model="radioPickup">
                        <el-radio value="1" size="large" default>自取</el-radio>
                    </el-radio-group>
                    <div>
                        <el-icon>
                            <MapLocation />
                        </el-icon>
                        取貨地址 <a
                            :href="`https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(detail.storeAddress)}`"
                            target="_blank" class="map-button">{{ detail.storeAddress }}</a>

                    </div>
                </div>
                <br>
                <h5>預定取貨時間</h5>
                <Picktime />

            </div>
            <div class="div1" v-if="detail.items">
                <h5>購物內容</h5>
                <div class="div2" v-for="item in detail.items" :key="item.productId">
                    <p>{{ item.productName }}</p>
                    <p>$ {{ item.unitPrice }} 元 </p>
                    <div class="quantity-control">
                        <el-button @click="cartStore.minusCartItem(memberId, item.productId, -1)">
                            <el-icon>
                                <Remove />
                            </el-icon>
                        </el-button>
                        <p>{{ item.quantity }}</p>
                        <el-button @click="cartStore.addCartItem(memberId, item.productId, 1)">
                            <el-icon color="#2894FF">
                                <CirclePlus />
                            </el-icon>
                        </el-button>
                        <el-button @click="cartStore.deleteCart(memberId, item.productId, storeId)">
                            <el-icon :size="20" color="#FF7575">
                                <Delete />
                            </el-icon></el-button>
                    </div>
                </div>


            </div>

            <div class="div1">
                <h5>結帳明細</h5>
                <br>
                <p>商品 x {{ totalQty }} </p>
                <p>總金額：$ {{ detail.totalAmount }} 元</p>
            </div>

            <div class="div1">
                <el-button type="info">繼續加購</el-button>
                <RouterLink :to="{ name: 'CartCheckout', params: { memberId: memberId, storeId: detail.storeId } }">
                    <el-button type="danger" @click="">確認訂單</el-button>
                </RouterLink>
            </div>
        </div>

        <br>
    </div>
</template>
<style scoped>
.center-wrapper {
    max-width: 600px;
    /* 設定一個最大寬度，避免內容過寬 */
    margin-left: auto;
    margin-right: auto;
}

.quantity-control {
    display: flex;
    /* 啟用 Flexbox 佈局 */
    align-items: top;
    /* 讓子元素在垂直方向上居中對齊 */
    gap: 10px;
    /* 在子元素之間增加間距，讓排版更美觀 */
}

.div1 {
    width: 500px;
    margin: 20px;
    padding: 30px;
    background-color: #f8f7f7;
    border: 1px solid #ccc;
    border-radius: 8px;
    box-shadow: 2px 2px 5px rgba(0, 0, 0, 0.1);
}

.div2 {
    width: 300px;
    margin: 20px;
    padding: 20px;
    background-color: #f8f7f7;
    border: 1px solid #ccc;
    border-radius: 5px;
    box-shadow: 2px 2px 5px rgba(0, 0, 0, 0.1);
}

.map-button {

    display: inline-block;
    padding: 12px 24px;
    background-color: white;
    color: gray;
    text-decoration: none;
    border-radius: 5px;
    font-size: 16px;
    font-weight: bold;
    box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
    transition: background-color 0.3s, transform 0.2s;
}
</style>