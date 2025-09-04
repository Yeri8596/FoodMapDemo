import { defineStore } from 'pinia';
import axiosapi from '@/plugins/axios';

export const useReviewStore = defineStore('review', {
    state: () => ({
        reviews: [],
        pageNumber: 0,
        pageSize: 10,
        totalElements: 0,
        totalPages: 0,
    }),
    actions: {
        async fetchReviewsByMember(memberId, page = 0, size = 10) {
            try {
                const res = await axiosapi.get(`/api/reviews/member/${memberId}?page=${page}&size=${size}`);
                const pageData = res.data?.data;
                if (pageData) {
                    this.reviews = pageData.content || [];
                    this.pageNumber = pageData.pageNumber;
                    this.pageSize = pageData.pageSize;
                    this.totalElements = pageData.totalElements;
                    this.totalPages = pageData.totalPages;
                } else {
                    this.reviews = [];
                }
            } catch (err) {
                console.error('取得評論失敗', err);
                this.reviews = [];
                throw err;
            }
        },

        async updateReview(reviewId, payload) {
            try {
                await axiosapi.put(`/api/reviews/${reviewId}`, payload);
            } catch (err) {
                console.error('更新評論失敗', err);
                throw err;
            }
        },

        async deleteReview(reviewId) {
            try {
                await axiosapi.delete(`/api/reviews/${reviewId}`);
            } catch (err) {
                console.error('刪除評論失敗', err);
                throw err;
            }
        },
    },
});
