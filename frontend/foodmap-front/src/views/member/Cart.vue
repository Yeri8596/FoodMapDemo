<script setup>
import route from "@/router/router";
import { useCartStore } from "@/stores/cart";
import { storeToRefs } from "pinia";
import { computed, onMounted, ref } from "vue";


const cartId = Number(route.params.cartId);
const cartStore = useCartStore();
const { cart } = storeToRefs(cartStore);

const detail = computed(() => {
    return cartStore.cart;
})

onMounted(async () => {
    await cartStore.findCartByCart(cartId);
});



</script>

<template>
    <h2>購物車細節</h2>

    <hr>
    <br>
    <div>
        <div>
            <h3>商店名稱：{{ store.storeName }}</h3>
            <p>總金額：{{ store.totalAmount }}</p>
        </div>

        <!-- <div v-for="store in cart.storeCarts" :key="store.storeId">
            <h3>商店名稱：{{ store.storeName }}</h3>
            <p>總金額：{{ store.totalAmount }}</p>
            <br>
            <table class="table table-hover">
                <thead>
                    <tr>

                        <th>商品照片</th>
                        <th>商品名稱</th>
                        <th>商品數量</th>
                        <th>商品單價</th>
                        <th>商品小計</th>
                    </tr>
                </thead>
                <tbody>
                    <tr v-for="obj in store.items" :key="obj.productId">

                        <td>{{ obj.productImg }}</td>
                        <td>{{ obj.productName }}</td>
                        <td>{{ obj.quantity }}</td>
                        <td>{{ obj.unitPrice }}</td>
                        <td>{{ obj.subTotal }}</td>
                    </tr>
                </tbody>
            </table> -->
        <button class="btn btn-primary">結帳</button>
        <br>
    </div>

    <br>
</template>
<style scoped></style>