<template>
  <div class="container my-5">
    <div class="d-flex align-items-center mb-3">
      <i class="bi bi-card-checklist me-2" style="font-size: 1.6rem; color: var(--bs-primary)"></i>
      <h1 class="h3 mb-0">店家審核</h1>
    </div>

    <div class="card shadow-sm">
      <div class="card-body p-0">
        <div class="table-responsive">
          <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
              <tr>
                <th style="width: 240px" class="text-center">店家名稱</th>
                <th style="width: 240px" class="text-center">操作</th>
              </tr>
            </thead>

            <tbody>
              <!-- 載入中 -->
              <tr v-if="isLoading">
                <td colspan="3" class="text-center p-4">
                  <div class="spinner-border text-primary" role="status">
                    <span class="visually-hidden">Loading...</span>
                  </div>
                  <p class="mt-2 text-muted">正在載入待審核清單…</p>
                </td>
              </tr>

              <!-- 空清單 -->
              <tr v-else-if="stores.length === 0">
                <td colspan="3" class="text-center p-4 text-muted">
                  <i class="bi bi-inbox fs-4"></i>
                  <p class="mt-2 mb-0">目前沒有待審核的店家</p>
                </td>
              </tr>

              <!-- 清單 -->
              <tr v-else v-for="(s, idx) in stores" :key="s.id">
                <td class="text-center">{{ s.name }}</td>
                <td class="text-center">
                  <div class="btn-group btn-group-sm">
                    <button
                        class="btn-approve"
                        :disabled="actingId === s.id"
                        @click="approve(s)"
                        :title="`通過「${s.name}」`"
                        >
                        <span v-if="actingId !== s.id">
                            <i class="bi bi-check2-circle me-1"></i> 通過
                        </span>
                        <span v-else class="d-inline-flex align-items-center">
                            <span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
                            處理中…
                        </span>
                        </button>

                        <!-- 駁回 -->
                        <button
                        class="btn-reject"
                        :disabled="actingId === s.id"
                        @click="reject(s)"
                        :title="`駁回「${s.name}」`"
                        >
                        <span v-if="actingId !== s.id">
                            <i class="bi bi-x-circle me-1"></i> 駁回
                        </span>
                        <span v-else class="d-inline-flex align-items-center">
                            <span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
                            處理中…
                        </span>
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>

          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from '@/plugins/axios'
import Swal from 'sweetalert2'

// ✅ 把這裡換成你實際的後端 API
const API = {
  // 取得待審核店家清單（只要回傳 id、name 就夠用）
  LIST_PENDING: '/api/super-admin/GET/stores/pending',
  APPROVE: (id) => `/api/super-admin/PUT/stores/${id}/approve`,
  REJECT:  (id) => `/api/super-admin/PUT/stores/${id}/reject`,
}

export default {
  name: 'StoreApproval',
  data() {
    return {
      isLoading: true,
      stores: [],
      actingId: null, // 正在操作的 store id（避免重複點擊）
    }
  },
  methods: {
    async fetchPending() {
      this.isLoading = true
      try {
        const { data } = await axios.get(API.LIST_PENDING)
        console.log('pending list:', data)
        // 後端可以回傳陣列或 {data: [...] }，這裡兩種都支援
        this.stores = Array.isArray(data) ? data : (data.data || [])
      } catch (e) {
        console.error('讀取待審核清單失敗', e)
        Swal.fire('錯誤', '無法載入待審核清單，請稍後再試。', 'error')
      } finally {
        this.isLoading = false
      }
    },

    async approve(store) {
      const ok = await Swal.fire({
        title: `確定通過「${store.name}」？`,
        text: '通過後會寄出通知信，並且營業狀態將預設為關閉。',
        icon: 'question',
        showCancelButton: true,
        confirmButtonText: '通過',
        cancelButtonText: '取消'
      })
      if (!ok.isConfirmed) return

      this.actingId = store.id
      try {
        await axios.put(API.APPROVE(store.id))
        Swal.fire({ icon: 'success', title: '已通過審核', timer: 1200, showConfirmButton: false })
        await this.fetchPending()
      } catch (e) {
        console.error('審核通過失敗', e)
        Swal.fire('錯誤', e?.response?.data || '操作失敗，請稍後再試。', 'error')
      } finally {
        this.actingId = null
      }
    },

    async reject(store) {
      const ok = await Swal.fire({
        title: `要駁回「${store.name}」嗎？`,
        input: 'text',
        inputPlaceholder: '可輸入駁回原因（選填）',
        icon: 'warning',
        showCancelButton: true,
        confirmButtonText: '駁回',
        cancelButtonText: '取消'
      })
      if (!ok.isConfirmed) return

      this.actingId = store.id
      try {
        // 如果你的後端需要理由，可改成 body 傳：{ reason: ok.value }
        await axios.put(API.REJECT(store.id), { reason: ok.value ?? '' })
        Swal.fire({ icon: 'success', title: '已駁回', timer: 1200, showConfirmButton: false })
        await this.fetchPending()
      } catch (e) {
        console.error('駁回失敗', e)
        Swal.fire('錯誤', e?.response?.data || '操作失敗，請稍後再試。', 'error')
      } finally {
        this.actingId = null
      }
    }
  },
  mounted() {
    this.fetchPending()
  }
}
</script>

<style scoped>
.table td, .table th { vertical-align: middle; }
.text-truncate { max-width: 520px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.btn-approve {
  appearance: none;
  border: 0;
  cursor: pointer;
  user-select: none;
  padding: 10px 18px;
  border-radius: 9999px;
  font-weight: 600;
  font-size: 0.95rem;
  line-height: 1;
  color: #fff;
  background: linear-gradient(135deg, #22c55e, #16a34a);
  box-shadow: 0 6px 18px rgba(34, 197, 94, 0.25);
  transition: transform .12s ease, box-shadow .2s ease, opacity .2s ease;
  display: inline-flex;
  align-items: center;
}

.btn-approve:hover { transform: translateY(-1px); box-shadow: 0 10px 22px rgba(34, 197, 94, 0.32); }
.btn-approve:active { transform: translateY(0); box-shadow: 0 6px 16px rgba(34, 197, 94, 0.25); }
.btn-approve:disabled { opacity: .65; cursor: not-allowed; transform: none; }

/* 膠囊風格的危險按鈕（駁回） */
.btn-reject {
  appearance: none;
  border: 0;
  cursor: pointer;
  user-select: none;
  padding: 10px 18px;
  border-radius: 9999px;
  font-weight: 600;
  font-size: 0.95rem;
  line-height: 1;
  color: #fff;
  background: linear-gradient(135deg, #ef4444, #dc2626);
  box-shadow: 0 6px 18px rgba(239, 68, 68, 0.25);
  transition: transform .12s ease, box-shadow .2s ease, opacity .2s ease;
  display: inline-flex;
  align-items: center;
  margin-left: 10px;
}

.btn-reject:hover { transform: translateY(-1px); box-shadow: 0 10px 22px rgba(239, 68, 68, 0.32); }
.btn-reject:active { transform: translateY(0); box-shadow: 0 6px 16px rgba(239, 68, 68, 0.25); }
.btn-reject:disabled { opacity: .65; cursor: not-allowed; transform: none; }

/* 微調：表格中的按鈕群組行為更精緻 */
.btn-group-sm.d-inline-flex.gap-2 > * { flex: 0 0 auto; }

/* 讓圖示與文字對齊更漂亮 */
.btn-approve i, .btn-reject i { position: relative; top: -0.5px; }

/* 讓表格列 hover 更有層次（可選） */
.table-hover tbody tr:hover { background-color: #f7fbff; }
</style>
