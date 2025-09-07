import { defineStore } from "pinia";
import axiosapi from "@/plugins/axios";
import { ref } from "vue";
import dayjs from "dayjs";

export const useReservationStore = defineStore("reservation", () => {
    // 整包 reservation 分頁資料
    const reservationsPage = ref({
        content: [],         // 訂位列表
        number: 0,           // 當前頁碼（從 0 開始）
        size: 10,            // 每頁筆數
        totalElements: 0     // 總筆數
    });

    const reservation = ref(null);  // 單筆訂位

    // 新增訂位
    async function createReservation(payload) {
        // 格式化 reservationTime
        if (payload.reservationTime) {
            payload.reservationTime = dayjs(payload.reservationTime).format("YYYY-MM-DD HH:mm:ss");
        }

        const { data } = await axiosapi.post("/api/reservations", payload);

        if (data.success) {
            // 如果有帶 memberId → 更新會員清單
            if (payload.memberId) {
                await fetchReservationsByMember(payload.memberId);
            }

            // 如果有帶 storeId → 更新店家清單
            if (payload.storeId) {
                await fetchReservationsByStore(payload.storeId);
            }
        }
        return data;
    }

    // 查詢單筆訂位
    async function fetchReservation(id) {
        const { data } = await axiosapi.get(`/api/reservations/${id}`);
        reservation.value = data;
    }

    // 查詢會員的訂位（支援分頁）
    async function fetchReservationsByMember(memberId, page = 0, size = 10) {
        const { data } = await axiosapi.get(`/api/reservations/member/${memberId}?page=${page}&size=${size}`);
        reservationsPage.value = data.data;
    }

    // 查詢某店家的所有訂位（不分頁）
    async function fetchReservationsByStore(storeId) {
        const { data } = await axiosapi.get(`/api/reservations/store/${storeId}`);
        reservationsPage.value.content = data;
    }

    // 更新訂位
    async function updateReservation(payload) {
        const id = payload.reservationId;
        if (payload.reservationTime) {
            payload.reservationTime = dayjs(payload.reservationTime).format("YYYY-MM-DD HH:mm:ss");
        }
        const { data } = await axiosapi.put(`/api/reservations/${id}`, payload);
        return data;
    }

    // 取消訂位（會員端使用 → 將狀態改為 "取消訂位"）
    async function cancelReservation(id) {
        const { data } = await axiosapi.put(`/api/reservations/${id}`, {
            reservationStatus: "取消訂位"
        });
        return data;
    }

    return {
        reservation,
        reservationsPage,
        createReservation,
        fetchReservation,
        fetchReservationsByMember,
        fetchReservationsByStore,
        updateReservation,
        cancelReservation
    };
});
