import Swal from "sweetalert2";
import axiosapi from "@/plugins/axios";
import { defineStore } from "pinia";
import { ref } from "vue";



export const useProductStore = defineStore('product', () => {


    const product = ref([]);

    async function findProduct(storeId) {

        Swal.fire({
            text: "Loading...",
            allowOutsideClick: false,
            showConfirmButton: false,
        });

        try {

            const response = await axiosapi.get(`/api/products/findByStore?storeId=${storeId}`);

            console.log("response.product", response.data);
            if (response.data && response.data.length > 0) {
                product.value = response.data;
            } else {
                product.value = [];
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



    return {
        findProduct, product

    }
})