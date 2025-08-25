import Swal from "sweetalert2";
import axiosapi from "@/plugins/axios";
import { defineStore } from "pinia";
import { ref } from "vue";



export const useStoreStore = defineStore('store', () => {


    const store = ref({});

    async function findStore(storeId) {

        Swal.fire({
            text: "Loading...",
            allowOutsideClick: false,
            showConfirmButton: false,
        });

        try {

            const response = await axiosapi.get(`/api/stores/${storeId}`);

            console.log("response.store", response.data);
            if (response.data) {
                store.value = response.data;
            } else {
                store.value = [];
            }
            Swal.close();


        } catch (error) {
            console.log("error", error);
            error.value = "無法取得商品資料"
            Swal.fire({
                text: "錯誤" + error.value,
                icon: "error"
            })
        }
    }

    async function checkIsFavorite() {

    }



    return {
        findStore, store, checkIsFavorite

    }
})