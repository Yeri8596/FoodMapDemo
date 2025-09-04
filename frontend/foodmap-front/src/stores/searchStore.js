// src/stores/search.js
import { defineStore } from 'pinia';
import api from '@/plugins/axios';

export const useSearchStore = defineStore('searchStore', {
    state: () => ({
        keyword: '',
        searchResults: []
    }),
    actions: {
        async searchStores() {
        try {
            const params = this.keyword.trim() ? `?keyword=${encodeURIComponent(this.keyword.trim())}` : '';
            const res = await api.get(`/api/stores${params}`);
            this.searchResults = res.data;
        } catch (err) {
            console.error('搜尋失敗', err);
            this.searchResults = [];
        }
        }
    }
})