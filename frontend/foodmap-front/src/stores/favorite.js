import axiosapi from "@/plugins/axios";
import { defineStore } from "pinia";
import { ref } from "vue";

export const useFavoriteStore = defineStore('favorite', () => {
    const isFavorite = ref(false);


    // 查單筆商店是否有加入收藏
    async function findStoreIsFavorite(memberId, storeId) {
        try {

            const response = await axiosapi.get(`/api/favorites/members/${memberId}/stores/${storeId}/exists`);
            // console.log("reponse.favorite", response.data.favorited);
            if (response.data) {
                isFavorite.value = response.data.favorited;
            };
        } catch (error) {
            console.log("error", error);
        }
    }

    // 新增收藏
    async function addFavorite(memberId, storeId) {
        try {
            const response = await axiosapi.post(`/api/favorites`, {
                memberId, storeId
            });
            // console.log("reponse.favorite", response.data);
            if (response.data) {
                isFavorite.value = true;
            };
        } catch (error) {
            console.log("error", error);
        }
    }

    // 取消收藏
    async function removeFavorite(memberId, storeId) {
        try {

            const response = await axiosapi.delete(`/api/favorites/members/${memberId}/stores/${storeId}`);
            console.log("reponse.favorite", response.data.favorited);
            if (response.data) {
                isFavorite.value = false;
            };
        } catch (error) {
            console.log("error", error);
        }
    }

    // 切換收藏狀態
    async function toggleFavorite(memberId, storeId) {
        try {
            const response = await axiosapi.post(`/api/favorites/toggle`, {
                memberId, storeId
            });
            // console.log("切換收藏結果:", response.data.favorited);
            if (response.data) {
                isFavorite.value = response.data.favorited;
            }
        } catch (error) {
            console.error("切換收藏失敗", error);
        }
    }

    return {
        isFavorite,
        findStoreIsFavorite, toggleFavorite
    }
})