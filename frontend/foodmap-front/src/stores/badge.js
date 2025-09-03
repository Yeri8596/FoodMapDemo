import { defineStore } from 'pinia';

export const useBadgeStore = defineStore('badge', {
    state: () => ({
        pending: 0,         // 店家訂單數
        pendingStores: 0    // 商家註冊待審核數
    }),
    actions: {
        setPending(n) {
        this.pending = Math.max(0, Number(n) || 0);
        },
        setPendingStores(count) {
        this.pendingStores = count
        },
        decPending(step = 1) {
        this.setPending(this.pending - step);
        },
        decPendingStores(step = 1) {
        this.setPendingStores(this.pendingStores - step);
        }
    }
});


