<script setup>
import { useCartStore } from '@/stores/cart';
import { ref } from 'vue';

const cartStore = useCartStore();



</script>
<template>
    <div class="center-wrapper">
        <div class="div1">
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
                <h5 class="text-container"> 訂單編號：{{ cartStore.orderId }}</h5>
            </div>
        </div>
    </div>
</template>
<style scoped>
.ok-text {
    color: #4CAF50;
}

.text-container {
    display: flex;
    justify-content: center;
    /* 水平置中 */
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