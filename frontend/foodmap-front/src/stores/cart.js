import Order from "@/class/order";
import axiosapi from "@/plugins/axios";
import axios from "axios";
import { defineStore } from "pinia";
import Swal from "sweetalert2";
import { computed, ref } from "vue";
import { ElMessage } from "element-plus";

export const useCartStore = defineStore('cart', () => {
    //data
    const cart = ref({});
    const carts = ref({});

    const pickupDate = ref('');
    const pickupTime = ref('');
    const orderNotes = ref('');
    const orderId = ref('');
    const countCart = ref(0);

    //computed

    // 計算某會員有幾台購物車
    const memberCartCount = computed(() => {
        return carts.value?.storeCarts?.length || 0;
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
            countCart.value = carts.value.storeCarts.length; // 將查詢後的資料存入，會員有幾台購物車
        } catch (error) {
            console.log("error", error);
        }
    }

    async function findCartByMemberAndStore(memberId, storeId) {
        try {

            const response = await axiosapi.get(`/api/cart/member/find`, {
                params: {
                    memberId: memberId,
                    storeId: storeId
                }
            })

            if (response.data && response.data.storeCarts) {
                console.log("response.cart", response.data);
                // cart.value = response.data;
                cart.value = response.data;
            } else {
                cart.value = { storeCarts: [] };
            }
        } catch (error) {
            console.log("error", error);
        }
    }

    // return 購物車特定商品的數量
    async function findQtyByMemberAndProduct(memberId, productId) {
        try {

            const response = await axiosapi.get(`/api/cart/find/quantity`, {
                params: {
                    memberId: memberId,
                    productId: productId
                }
            });

            if (response.data) {
                // console.log("response.qty", response.data);
                // cart.value = response.data;
                return response.data;
            } else {
                cart.value = { storeCarts: [] };
            }
        } catch (error) {
            //沒有查到購物車有該品項
            if (error.response && error.response.status === 404) {
                return null;
            } else {
                console.log("error", error);
                return null;
            }

        }
    }

    async function addCartItem(memberId, productId, quantity) {
        try {
            await axiosapi.post("/api/cart/add", {
                memberId: memberId,
                productId: productId,
                quantity: quantity
            })
            // console.log("購物車商品數量加入成功");
            ElMessage.success("商品數量更新成功");
            // 操作成功後，重新查詢並更新 carts

            // cart.value = response.data;
            await findCartByMember(memberId);

        } catch (error) {
            Swal.fire({
                title: "錯誤",
                text: "無法將商品加入購物車：" + error.message,
                icon: "error"
            });
            console.log("error", error);
        }
    }

    async function minusCartItem(memberId, productId, storeId, quantity) {
        try {
            await axiosapi.put("/api/cart/minus", {
                memberId: memberId,
                productId: productId,
                storeId: storeId,
                quantity: quantity
            })
            ElMessage.success("商品數量減少成功");
            // console.log("購物車商品數量減少成功");
            await findCartByMember(memberId);
            // cart.value = response.data;

        } catch (error) {
            console.log("error", error);
        }
    }

    async function addOrUpdateCartItem(memberId, productId, quantity) {

        try {

            const existingQty = await findQtyByMemberAndProduct(memberId, productId);

            let response;

            if (typeof existingQty === 'number') {
                response = await axiosapi.put("/api/cart/update", {
                    memberId: memberId,
                    productId: productId,
                    quantity: quantity
                })
                // console.log("購物車商品數量更新成功", response.data);
                ElMessage.success("商品數量更新成功");
            } else {
                response = await axiosapi.post("/api/cart/add", {
                    memberId: memberId,
                    productId: productId,
                    quantity: quantity
                })
                // console.log("購物車商品數量加入成功", response.data);
                ElMessage.success("成功加入購物車");
            }

            cart.value = response.data;
            await findCartByMember(memberId);

        } catch (error) {
            console.log("error", error);
        }
    }

    // 刪除購物車內某個商品
    async function deleteCartByProduct(memberId, productId, storeId) {
        try {
            await axiosapi.delete("/api/cart/delete", {
                data: {
                    memberId: memberId,
                    productId: productId,
                    storeId: storeId,
                }

            })
            ElMessage.success("購物車商品刪除成功");
            // console.log("購物車單一商品刪除成功");
            await findCartByMember(memberId);

            // cart.value = response.data;
        } catch (error) {
            console.log("error", error);
        }
    }

    // 刪除整個商店的購物車
    async function deleteCartByStore(memberId, storeId) {
        try {
            await axiosapi.delete("/api/cart/delete/store", {
                data: {
                    memberId: memberId,
                    storeId: storeId,
                }

            })
            ElMessage.success("購物車刪除成功");
            // console.log("整台購物車商品刪除成功");
            await findCartByMember(memberId);

            // await findCartByMember(memberId);
            // cart.value = response.data;

        } catch (error) {
            console.log("error", error);
        }
    }


    function setPickInfo(date, time) {
        pickupDate.value = date;
        pickupTime.value = time;

    };

    function setNotes(notes) {
        orderNotes.value = notes;
    }

    async function createOrder() {
        try {
            const detail = cart.value?.storeCarts?.[0];
            if (!detail) {
                throw new Error('購物車資料不完整');
            }

            const rawData = {
                memberId: cart.value.memberId,
                storeId: detail.storeId,
                pickupDate: pickupDate.value,
                pickupTime: pickupTime.value,
                orderNotes: orderNotes.value,
                orderDetails: detail.items
            };
            const request = new Order(rawData);
            const response = await axiosapi.post('/api/orders/create', request);
            // console.log("訂單建立成功", response.data);
            await findCartByMember(cart.value.memberId);
            orderId.value = response.data;

        } catch (error) {
            console.error('建立訂單失敗:', error);
            throw error;
        }
    }


    async function ecpayCheckout(orderId) {
        try {
            const ecpayForm = await axiosapi.post(`/api/payment/ecpayCheckout/${orderId}`);

            // console.log("取得綠界表單HTML", ecpayForm.data);
            const div = document.createElement('div');

            div.innerHTML = ecpayForm.data;
            const form = div.querySelector('form');

            document.body.appendChild(div);

            // 新開頁面去綠界結帳
            if (form) {
                form.target = '_blank';
                document.body.appendChild(form);
                form.submit();
                document.body.removeChild(form);
                // console.log('綠界付款表單已在新分頁提交');
                // 你可以選擇導向一個「等待付款結果」或「我的訂單」頁面
                // router.push('/cart/payment-pending'); 
            } else {
                console.error('未在綠界回應中找到表單元素')
            }

        } catch (error) {
            console.error('綠界表單取得失敗:', error);
            throw error;
        }

    }


    // return
    return {
        cart, carts, memberCartCount,
        pickupDate, pickupTime,
        orderId, orderNotes, countCart,

        findCartByMember, findCartByMemberAndStore,
        addCartItem, minusCartItem, deleteCartByStore, deleteCartByProduct,
        setPickInfo, setNotes, createOrder,
        addOrUpdateCartItem,
        findQtyByMemberAndProduct,
        ecpayCheckout
    }
})