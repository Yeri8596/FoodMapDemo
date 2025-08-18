import axiosapi from "@/plugins/axios";
import { defineStore } from "pinia";
import { computed, ref } from "vue";

export const useCartStore = defineStore('cart', () => {
    //data
    const cart = ref({});
    const carts = ref({});
    //computed
    const totalAmount = computed(() => {
        if (!carts.value.storeCarts) {
            return 0;
        }
        let count = 0;
        carts.value.storeCarts.forEach(storeCarts => {
            //確保 storeCart.items 存在且為陣列
            if (storeCarts.items) {
                count += storeCarts.items.length;
            }
        });
        return count;
    })

    // fn

    async function findCartByMember(memberId) {
        try {
            const response = await axiosapi.get(`/api/cart/members/${memberId}`)
            console.log("response.data", response.data);
            if (response.data && response.data.storeCarts && response.data.storeCarts.length > 0) {
                carts.value = response.data;
            } else {
                carts.value = { storeCarts: [] };
            }
        } catch (error) {
            console.log("error", error);
        }
    }

    async function findCartByCart(cartId) {
        try {
            const response = await axiosapi.get(`/api/cart/${cartId}`)
            console.log("response.data", response.data);
            if (response.data && response.data.storeCarts && response.data.storeCarts.length > 0) {
                cart.value = response.data;
            } else {
                cart.value = { storeCarts: [] };
            }
        } catch (error) {
            console.log("error", error);
        }
    }

    // return
    return {
        cart, carts, totalAmount,
        findCartByMember
    }
})