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
    <div class="center-wrapper">
        <h2><el-icon>
                <ShoppingCart />
            </el-icon>一般商品購物車
        </h2>

        <br>
        <div>
            <div>
                <el-steps style="max-width: 500px; align-items: flex-start" :active="2" align-center>
                    <el-step title="Step 1" description="確認明細" />
                    <el-step title="Step 2" description="確認結帳" />
                </el-steps>
            </div>
        </div>

        <div class="div1">
            <p>訂單共： {{ totalQty }}份</p>
            <p>應付金額 $ {{ detail?.totalAmount ?? 0 }}元</p>

        </div>
        <div class="div1">
            <div>
                <p>訂購人姓名：{{ cart.memberName }}</p>
                <p>訂購人電話：{{ cart.memberPhone }}</p>
            </div>
        </div>
        <div class="div1">
            <h5>訂單備註</h5>

            <el-input v-model="orderNotes" style="width: 300px" placeholder="可留下備用電話供店家聯繫" />
        </div>
        <div class="div1">
            <h5>付款方式</h5>
            <el-radio-group v-model="payment">
                <el-radio value="1">現金付款</el-radio>
                <el-radio value="2">信用卡</el-radio>
            </el-radio-group>
        </div>
        <div class="div1">
            <RouterLink :to="{ name: 'Cart' }">
                <el-button type="info">上一步</el-button>
            </RouterLink>
            <!-- <el-button type="danger" @click="createOrder">前往付款</el-button> -->
            <RouterLink :to="{ name: 'CartCheckoutOK' }">
                <el-button type="danger" @click="createOrder">前往付款</el-button>
            </RouterLink>
        </div>
    </div>
</template>
<style scoped>
.div1 {
    width: 500px;
    margin: 20px;
    padding: 30px;
    background-color: #f8f7f7;
    border: 1px solid #ccc;
    border-radius: 8px;
    box-shadow: 2px 2px 5px rgba(0, 0, 0, 0.1);
}

.center-wrapper {
    max-width: 600px;
    /* 設定一個最大寬度，避免內容過寬 */
    margin-left: auto;
    margin-right: auto;
}
</style>