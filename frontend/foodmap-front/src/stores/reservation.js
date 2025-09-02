import { defineStore } from "pinia";
import axiosapi from "@/plugins/axios";
import { ref } from "vue";
import dayjs from "dayjs";

export const useReservationStore = defineStore("reservation", () => {
    const reservations = ref([]);   // 訂位清單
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

    // 查詢某會員的所有訂位
    async function fetchReservationsByMember(memberId) {
        const { data } = await axiosapi.get(`/api/reservations/member/${memberId}`);
        reservations.value = data;
    }

    // 查詢某店家的所有訂位
    async function fetchReservationsByStore(storeId) {
        const { data } = await axiosapi.get(`/api/reservations/store/${storeId}`);
        reservations.value = data;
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


    // 取消訂位（軟刪除）
    async function cancelReservation(id) {
        const { data } = await axiosapi.put(`/api/reservations/${id}/cancel`);
        return data;
    }


    return {
        reservations,
        reservation,
        createReservation,
        fetchReservation,
        fetchReservationsByMember,
        fetchReservationsByStore,
        updateReservation,
        cancelReservation
    };
});
