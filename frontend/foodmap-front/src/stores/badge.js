// /src/stores/badge.js
import { defineStore } from 'pinia'

export const useBadgeStore = defineStore('badge', {
  state: () => ({
    pending: 0,
    pendingStores: 0,
  }),
  actions: {
    setPending(n) {
      this.pending = Math.max(0, Number(n) || 0)
    },
    setPendingStores(count) {
      this.pendingStores = Math.max(0, Number(count) || 0)
    },
    decPending(step = 1) {
      this.setPending(this.pending - step)
    },
    decPendingStores(step = 1) {
      this.setPendingStores(this.pendingStores - step)
    },
  },
})
