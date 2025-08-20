import { defineStore } from "pinia";
import { ref } from "vue";
import axiosapi from "@/plugins/axios";
import Swal from "sweetalert2";


export const useOrderStore = defineStore('order', () => {

    //data
    const orders = ref({});
    const order = ref({});
    const details = ref([]);
    const loading = ref(false);
    const error = ref(null);


    //computed

    // fn

    // 找所有訂單
    async function findAllOrders() {

        Swal.fire({
            text: "Loading...",
            allowOutsideClick: false,
            showConfirmButton: false,
        });

        try {

            const response = await axiosapi.get('/api/orders/admin/all-order');

            console.log("response.data", response.data);
            if (response.data && response.data.length > 0) {
                orders.value = response.data;
            } else {
                orders.value = [];
            }
            Swal.close();


        } catch (error) {
            console.log("error", error);
            error.value = "無法取得訂單資料"
            Swal.fire({
                text: "錯誤" + error.value,
                icon: "error"
            })
        }
    }

    // 找會員訂單
    async function findMemberOrders(memberId) {

        Swal.fire({
            text: "Loading...",
            allowOutsideClick: false,
            showConfirmButton: false,
        });

        try {

            const response = await axiosapi.get(`/api/orders/members/${memberId}`);

            console.log("response.data", response.data);
            if (response.data && response.data.length > 0) {
                orders.value = response.data;
            } else {
                orders.value = [];
            }
            Swal.close();


        } catch (error) {
            console.log("error", error);
            error.value = "無法取得訂單資料"
            Swal.fire({
                text: "錯誤" + error.value,
                icon: "error"
            })
        }
    }

    // 找商家訂單
    async function findStoreOrders(storeId) {

        Swal.fire({
            text: "Loading...",
            allowOutsideClick: false,
            showConfirmButton: false,
        });

        try {

            const response = await axiosapi.get(`/api/orders/stores/${storeId}`);

            console.log("response.data", response.data);
            if (response.data && response.data.length > 0) {
                orders.value = response.data;
            } else {
                orders.value = [];
            }
            Swal.close();


        } catch (error) {
            console.log("error", error);
            error.value = "無法取得訂單資料"
            Swal.fire({
                text: "錯誤" + error.value,
                icon: "error"
            })
        }
    };

    // 根據orderId找訂單
    async function findOrderByOrderId(orderId) {

        loading.value = true;

        Swal.fire({
            text: "Loading...",
            allowOutsideClick: false,
            showConfirmButton: false,
        });

        try {

            const response = await axiosapi.get(`/api/orders/${orderId}`);

            console.log("response.data", response.data);
            if (response.data) {
                order.value = response.data;

            } else {
                order.value = [];
            }
            Swal.close();
            console.log("order", order.value);


        } catch (error) {
            console.log("error", error);
            error.value = "無法取得訂單資料"
            Swal.fire({
                text: "錯誤" + error.value,
                icon: "error"
            })
        } finally {
            // 不論成功或失敗，最後都將 loading 設為 false
            loading.value = false;
        }
    };


    // 更新後台訂單狀況
    async function updateOrderStatus(orderId, newStatus) {
        try {
            const response = await axiosapi.put(`/api/orders/${orderId}/status`, newStatus, {
                headers: {
                    'Content-Type': 'application/json'
                }
            });

            const orderToUpdate = this.orders.find(order => order.orderId === orderId)
            if (orderToUpdate) {
                orderToUpdate.status = newStatus;
                await Swal.fire({
                    text: "資料更新成功",
                    icon: "success"
                });
            }

            console.log(`訂單 ${orderId} 狀態已更新為 ${newStatus}`);
        } catch (error) {
            console.log("error", error);
        }
    }

    // 新增訂單
    async function createOrder(order) {

    }



    //return
    return {
        orders, order, loading,
        error, details,
        findAllOrders,
        findOrderByOrderId,
        findMemberOrders,
        findStoreOrders,
        updateOrderStatus
        // findDetailByOrderId
    }
});

