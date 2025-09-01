<!-- 看會員購物車內容 (無修改權限) -->
<script setup>
import Picktime from "@/components/cart/picktime.vue";
import { useAuthStore } from "@/stores/auth";
import { useCartStore } from "@/stores/cart";
import { useStoreStore } from "@/stores/store";
import { storeToRefs } from "pinia";
import Swal from "sweetalert2";
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";

const route = useRoute(); //負責讀取當前路由的資訊(網址)，查詢機
const router = useRouter(); //負責控制路由的行為，導航機


// const memberId = Number(route.params.memberId);
const { memberId } = storeToRefs(authStore);
// const memberId = 1;
const storeId = Number(route.params.storeId);

const cartStore = useCartStore();
const storeStore = useStoreStore();
const authStore = useAuthStore();

const { store } = storeToRefs(storeStore);

const radioPickup = ref('1');

const detail = computed(() => {
    // return cartStore.cart.storeCarts?.[0]; //加上?避免畫面未載入時無資料報錯
    return cartStore.carts?.storeCarts?.find(c => c.storeId === storeId); //加上?避免畫面未載入時無資料報錯
});

// 計算某商店的商品數量
const totalQty = computed(() => {

    if (detail.value?.items?.length) {
        return detail.value.items.reduce((sum, item) => sum + item.quantity, 0);
    }
    return 0;


});

onMounted(async () => {
    await cartStore.findCartByMember(memberId);
    // cartStore.cart.storeCarts = cartStore.carts.storeCarts.filter(c => c.storeId === storeId);
    await storeStore.findStore(storeId);

});

function checkTime() {
    if (cartStore.pickupDate === null || cartStore.pickupTime === '' || cartStore.pickupTime === null) {
        Swal.fire({
            title: "請輸入取貨日期及時間",
            icon: "warning"
        });
        return; //驗證失敗不跳轉

    }
    //驗證成功，手動進行頁面跳轉
    router.push({
        name: 'CartCheckout',
        params: { memberId: memberId, storeId: detail.value.storeId }
    });

}




</script>

<template>

    <div class="center-wrapper">
        <h2>
            <span class="mynaui--cart"></span>
            一般商品購物車
        </h2>

        <br>
        <div>
            <div>
                <el-steps style="max-width: 500px; align-items: flex-start" :active="1" align-center>
                    <el-step title="Step 1" description="確認明細" />
                    <el-step title="Step 2" description="確認結帳" />
                </el-steps>
            </div>
            <div class="div1">
                <h5>商店：{{ store?.name }}</h5>
                <span class="streamline-plump--phone-solid"></span>
                {{ store?.phone }}
            </div>
            <div class="div1">
                <h5>取餐方式</h5>

                <div class="mb-2 ml-4">
                    <el-radio-group v-model="radioPickup">
                        <el-radio value="1" size="large" default>自取</el-radio>
                    </el-radio-group>
                    <div>
                        <el-icon>
                            <MapLocation />
                        </el-icon>
                        取貨地址 <a
                            :href="`https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(store.address)}`"
                            target="_blank" class="map-button">{{ store?.address }}</a>

                    </div>
                </div>
                <br>
                <h5>預定取貨時間</h5>
                <Picktime />

            </div>
            <div class="div1">
                <h5>餐點內容</h5>
                <div v-if="totalQty > 0" class="div2" v-for="item in detail.items" :key="item.productId">
                    <p>{{ item.productName }}</p>
                    <p>$ {{ item.unitPrice }} 元 </p>
                    <div class="quantity-control">
                        <el-button @click="cartStore.minusCartItem(memberId, item.productId, detail.storeId, -1)">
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
                        <el-button @click="cartStore.deleteCartByProduct(memberId, item.productId, detail.storeId)">
                            <el-icon :size="20" color="#FF7575">
                                <Delete />
                            </el-icon></el-button>
                    </div>
                </div>
                <div v-else>
                    <h5>您的購物車是空的</h5>
                </div>

            </div>





            <div class="div1">
                <h5>結帳明細</h5>
                <hr>
                <div>
                    <p>商品 x {{ totalQty }} </p>
                </div>
                <hr>
                </hr>
                <h5 style="color: red;">總金額：$ {{ detail?.totalAmount ?? 0 }} 元</h5>
            </div>

            <div class="div1">
                <el-button type="info">繼續加購</el-button>

                <el-button type="danger" @click="checkTime">確認訂單</el-button>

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

.streamline-plump--phone-solid {
    display: inline-block;
    width: 15px;
    height: 15px;
    background-repeat: no-repeat;
    background-size: 100% 100%;
    background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 48 48'%3E%3Cpath fill='%23158ee3' d='M46.483 14.556C45.925 32.293 31.372 46.5 13.5 46.5c-6.833 0-12-5.335-12-12.069a4.5 4.5 0 0 1 2.829-4.178l6.165-2.466a5.5 5.5 0 0 1 5.932 1.217l3.076 3.077c.136.136.289.152.382.124a18.55 18.55 0 0 0 12.32-12.32c.029-.094.013-.247-.123-.383l-3.077-3.076a5.5 5.5 0 0 1-1.217-5.932l2.466-6.165A4.5 4.5 0 0 1 34.431 1.5c7.365 0 12.166 5.861 12.052 13.056'/%3E%3C/svg%3E");
}

.mynaui--cart {
    display: inline-block;
    width: 24px;
    height: 24px;
    background-repeat: no-repeat;
    background-size: 100% 100%;
    background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='none' stroke='%23676869' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='M16.5 21a1.5 1.5 0 1 0 0-3a1.5 1.5 0 0 0 0 3m-8 0a1.5 1.5 0 1 0 0-3a1.5 1.5 0 0 0 0 3M3.71 5.4h15.214c1.378 0 2.373 1.27 1.995 2.548l-1.654 5.6C19.01 14.408 18.196 15 17.27 15H8.112c-.927 0-1.742-.593-1.996-1.452zm0 0L3 3'/%3E%3C/svg%3E");
}
</style>