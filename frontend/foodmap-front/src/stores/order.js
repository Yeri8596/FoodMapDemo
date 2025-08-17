import { defineStore } from "pinia";
import { ref } from "vue";
import axiosapi from "@/plugins/axios";
import Swal from "sweetalert2";

export const useOrderStore = defineStore('order', () => {

    //data
    const orders = ref([]);
    const error = ref(null);

    //computed

    // fn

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
    }



    //return
    return { orders, error, findAllOrders, findMemberOrders, findStoreOrders };
});

