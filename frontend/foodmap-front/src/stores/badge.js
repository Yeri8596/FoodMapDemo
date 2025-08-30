import { defineStore } from 'pinia';

export const useBadgeStore = defineStore('badge', {
    state: () => ({
        pending: 0,   // 待處理訂單數
    }),
    actions: {
        setPending(n) {
        this.pending = Math.max(0, Number(n) || 0);
        },
        decPending(step = 1) {
        this.setPending(this.pending - step);
        }
    }
});
