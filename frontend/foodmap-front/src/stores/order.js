import { defineStore } from "pinia";
import { ref } from "vue";
import axiosapi from "@/plugins/axios";
import Swal from "sweetalert2";
import { dayjs } from "element-plus";


export const useOrderStore = defineStore('order', () => {

    //data
    const orders = ref({});
    const order = ref({});
    const details = ref([]);
    const loading = ref(false);
    const error = ref(null);
    const adminNotes = ref('');
    const selectStatus = ref('');
    const searchDate = ref(null);

    //處理頁數
    const totalOrders = ref(0);
    function setTotalOrders(count) {
        totalOrders.value = count;
    }

    //處理狀態的英文轉中文
    const getChineseStatus = (status) => {
        const statusMap = {
            'Pending': '待確認',
            'StoreConfirmed': '店家已接單',
            'Paid': '已付款',
            'Completed': '已完成',
            'Cancelled': '已取消',
        };
        return statusMap[status] || status;
    }

    //computed

    // fn

    // 找所有訂單
    async function findAllOrders(page, size) {

        Swal.fire({
            text: "Loading...",
            allowOutsideClick: false,
            showConfirmButton: false,
        });

        try {

            const response = await axiosapi.get('/api/orders/admin/all-order', {
                params: {
                    page: page - 1,
                    size: size
                }
            });

            console.log("response.data", response.data);
            if (response.data && response.data.content && response.data.content.length > 0) {
                orders.value = response.data.content;
                totalOrders.value = response.data.totalElements;
            } else {
                orders.value = [];
                totalOrders.value = 0;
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
    async function findMemberOrders(memberId, page, size) {

        Swal.fire({
            text: "Loading...",
            allowOutsideClick: false,
            showConfirmButton: false,
        });

        try {

            const response = await axiosapi.get(`/api/orders/members/${memberId}`, {
                params: {
                    page: page - 1,
                    size: size

                }
            });

            console.log("response.data", response.data);
            if (response.data) {
                orders.value = response.data.content;
                totalOrders.value = response.data.totalElements;
            } else {
                orders.value = [];
                totalOrders.value = 0;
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

    // 根據訂單狀態找訂單
    async function findOrderByStatus(status) {
        try {
            Swal.fire({
                text: "Loading...",
                allowOutsideClick: false,
                showConfirmButton: false,
            });

            const response = await axiosapi.get(`/api/orders/status/${status}`);
            console.log("response.data", response.data);
            if (response.data) {
                orders.value = response.data;
            } else {
                orders.value = [];
            }
            Swal.close();
        } catch (error) {
            console.log("error", error);
        }
    }

    // 模糊查詢(orderId、storeNameLike)
    async function findOrderByOrderIdOrStoreName(searchText) {
        try {
            Swal.fire({
                text: "Loading...",
                allowOutsideClick: false,
                showConfirmButton: false,
            });

            let params = {};
            if (!isNaN(parseInt(searchText)) && isFinite(searchText)) {
                //如果是數字，只傳給orderId
                params = {
                    orderId: parseInt(searchText)
                };
            } else {
                //如果是字串
                params = {
                    storeNameLike: searchText,
                    productNameLike: searchText
                };
            }


            const response = await axiosapi.get(`/api/orders/search`, { params });
            console.log("response", response.data);
            if (response.data) {
                orders.value = response.data;
            } else {
                orders.value = [];
            }
            Swal.close();
        } catch (error) {
            console.log("查詢失敗", error);
            orders.value = [];
            Swal.close();
        }
    }

    // 模糊查詢2(多條件查詢)
    async function findOrderCombined({ searchText, searchDate, selectStatus, page, size }) {
        try {
            Swal.fire({
                text: "Loading...",
                allowOutsideClick: false,
                showConfirmButton: false,
            });

            console.log("searchText", searchText);
            console.log("selectStatus", selectStatus);
            console.log("searchDate", searchDate);
            //1. 處理搜尋文字(searchText)
            let requestBody = {};

            if (!isNaN(parseInt(searchText)) && isFinite(searchText)) {
                //如果是數字，只傳給orderId
                requestBody.orderId = parseInt(searchText);

            } else {
                //如果是字串
                requestBody.storeNameLike = searchText,
                    requestBody.productNameLike = searchText

            }
            //2. 處理日期範圍
            if (searchDate && searchDate.length === 2) {
                requestBody.startDate = dayjs(searchDate[0]).format("YYYY-MM-DD HH:mm:ss");
                requestBody.endDate = dayjs(searchDate[1]).format("YYYY-MM-DD HH:mm:ss");
                console.log("startDate", requestBody.startDate);
            }

            // 3.處理訂單狀態
            if (selectStatus === 'All') {
                requestBody.status = null;
            } else if (selectStatus) {
                requestBody.status = selectStatus;
            }

            // 4.處理頁數
            requestBody.page = page - 1;
            requestBody.size = size;

            const url = `/api/orders/search/combined`;
            const response = await axiosapi.post(url, requestBody);
            console.log("response", response.data);
            if (response.data) {
                orders.value = response.data.content;
                totalOrders.value = response.data.totalElements;
            } else {
                orders.value = [];
                totalOrders.value = 0;
            }
            Swal.close();
        } catch (error) {
            console.log("查詢失敗", error);
            orders.value = [];
            Swal.close();
        }
    }

    // 根據特定訂單時間找訂單
    async function findOrderByDate(startDate, endDate) {
        try {
            const response = await axiosapi.get('/api/orders/search/date', {
                params: {
                    startDate: startDate,
                    endDate: endDate
                }
            })
            orders.value = response.data
        } catch (error) {
            console.log("error", error);
        }
    }

    // 更新後台訂單狀況
    async function updateOrderStatus(orderId, newStatus, adminNotes) {
        try {
            const request = {
                status: newStatus,
                adminNotes: adminNotes,
            };

            const response = await axiosapi.put(`/api/orders/${orderId}/status`, request, {
                headers: {
                    'Content-Type': 'application/json'
                }
            });

            if (order.value && order.value.orderId === orderId) {
                order.value.status = newStatus;
                order.value.adminNotes = adminNotes;
            }


            await Swal.fire({
                text: "資料更新成功",
                icon: "success"
            });

            console.log(`訂單 ${orderId} 狀態已更新為 ${newStatus}`);
        } catch (error) {
            console.log("error", error);
        }

    }






    //return
    return {
        orders, order, loading,
        error, details, adminNotes,
        searchDate, selectStatus, totalOrders, getChineseStatus,
        findAllOrders,
        findOrderByOrderId,
        findMemberOrders,
        findStoreOrders,
        updateOrderStatus,
        findOrderByStatus,
        findOrderByOrderIdOrStoreName,
        findOrderByDate,
        findOrderCombined, setTotalOrders,

        // setAdminNotes

    }
});

