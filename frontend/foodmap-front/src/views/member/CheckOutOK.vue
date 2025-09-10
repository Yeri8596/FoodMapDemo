<script setup>
import { useCartStore } from '@/stores/cart';
import { storeToRefs } from 'pinia';
import { ref } from 'vue';

const cartStore = useCartStore();

// 取得訂單號碼去付款
const { orderId } = storeToRefs(cartStore);

// function gotoCheckOut() {
//     cartStore.ecpayCheckout(orderId.value);
// }
const gotoCheckOut = () => {
    // 檢查 orderId 是否存在
    if (orderId.value) {
        cartStore.ecpayCheckout(orderId.value);
    } else {
        // 如果 orderId 不存在，可能需要顯示錯誤訊息或導回上一頁
        console.error("錯誤：orderId 未定義。請確保訂單已成功建立。");
        // 可以選擇性地導航回結帳頁面
        router.push({ name: 'CartCheckout' });
    }
};


</script>
<template>
    <div class="center-wrapper">
        <div class="order-success-container">
            <div class="tick-container">
                <div class="tick-circle">
                    <div class="tick-draw"></div>
                </div>
            </div>
            <br>
            <div class="text-container">
                <h5 class="ok-text">成立訂單</h5>
            </div>
            <br>
            <br>
            <div>
                <!-- <h5 class="text-container"> 訂單編號：{{ cartStore.orderId }}</h5> -->
                <p class="success-message">
                    感謝你選擇 食時相伴！<br />
                    我們致力為您提供友善、直覺的訂餐介面 🧡<br />
                    您的訂單已確認，請點選付款頁面繼續...<br />

                </p>
                <router-link :to="{ name: 'MyOrders' }" class="view-order-btn">查看訂單</router-link>

                <button class="view-order-btn" @click="gotoCheckOut">去付款</button>
            </div>
        </div>
    </div>
</template>
<style scoped>
.view-order-btn {
    display: inline-block;
    padding: 12px 28px;
    font-size: 1rem;
    font-weight: 600;
    color: #fff;
    background-image: linear-gradient(45deg, #FFA726, #FFCA28);
    /* 金黃橘色漸變 */
    border: none;
    border-radius: 50px;
    text-decoration: none;
    transition: transform 0.2s ease-in-out, box-shadow 0.2s ease-in-out;
    box-shadow: 0 4px 10px rgba(255, 167, 38, 0.3);
}

.view-order-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 15px rgba(255, 167, 38, 0.4);
}

.view-order-btn:active {
    transform: translateY(0);
    box-shadow: 0 2px 5px rgba(255, 167, 38, 0.2);
}

.success-message {
    font-size: 1rem;
    line-height: 1.6;
    color: #666;
}

.success-message .green-heart {
    color: #FFA726;
    font-size: 1.1rem;
}

.ok-text {
    color: #4CAF50;
}

/* 頁面容器 */
.order-success-container {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    text-align: center;
    padding: 40px 20px;
    background-color: #f7f9fc;
    /* 輕柔的背景色 */
    border-radius: 12px;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
    max-width: 500px;
    margin: 50px auto;
}

.text-container {
    display: flex;
    align-items: center;
    /* 水平置中 */
    justify-content: center;
    text-align: center;
    /* 文字置中 */
    opacity: 0;
    /* 初始隱藏 */
    animation: draw-tick 0.5s 1s forwards;
}

.div1 {
    width: 500px;
    height: 500px;
    margin: 20px;
    margin-top: 20px;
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

.tick-container {
    width: 100px;
    height: 100px;
    position: relative;
    margin-left: auto;
    margin-right: auto;
    margin-top: 50px;
}

.tick-circle {
    width: 100%;
    height: 100%;
    border-radius: 50%;
    border: 4px solid #4CAF50;
    /* 綠色 */
    box-sizing: border-box;
    animation: circle-anim 1s forwards;
    position: relative;
}

.tick-draw {
    width: 20px;
    height: 40px;
    border: solid #4CAF50;
    border-width: 0 4px 4px 0;
    transform: rotate(45deg);
    position: absolute;
    top: 25px;
    left: 35px;
    opacity: 0;
    /* 初始隱藏 */
    animation: draw-tick 0.5s 1s forwards;
    /* 延遲一秒執行打勾動畫 */
}

@keyframes circle-anim {
    0% {
        stroke-dasharray: 0 628;
        /* 圓形周長 */
        stroke-dashoffset: 628;
    }

    100% {
        stroke-dasharray: 628 628;
        stroke-dashoffset: 0;
    }
}

@keyframes draw-tick {
    0% {
        opacity: 0;
        stroke-dasharray: 60 60;
        stroke-dashoffset: 60;
    }

    100% {
        opacity: 1;
        stroke-dasharray: 60 60;
        stroke-dashoffset: 0;
    }
}
</style>