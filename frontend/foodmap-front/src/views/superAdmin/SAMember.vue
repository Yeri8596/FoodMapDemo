<template>
  <div class="page">
    <!-- 上方淺橘背景 -->
    <div class="page-head">
      <h1>會員管理</h1>
      <h2>現有會員列表</h2>
    </div>

    <!-- 表格 -->
    <div class="card">
      <div class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>ID</th>
              <th>姓名</th>
              <th>Email</th>
              <th>電話</th>
              <th>性別</th>
              <th>生日</th>
              <th>地址</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="r in rows" :key="r.memberId">
              <td>{{ r.memberId }}</td>
              <td>{{ r.name }}</td>
              <td>{{ r.email }}</td>
              <td>{{ r.phone }}</td>
              <td>{{ r.gender }}</td>
              <td>{{ r.birthday }}</td>
              <td class="ellipsis" :title="r.address">{{ r.address }}</td>
            </tr>
            <tr v-if="!loading && rows.length === 0">
              <td colspan="7" class="empty">沒有資料</td>
            </tr>
            <tr v-if="loading">
              <td colspan="7" class="empty">讀取中…</td>
            </tr>
            <tr v-if="error">
              <td colspan="7" class="empty" style="color:#b00020;">{{ error }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分頁控制 -->
      <div class="table-foot">
        <span>每頁 20 筆</span>
        <div class="pager">
          <button class="btn" :disabled="page===1 || loading" @click="prevPage">上一頁</button>
          <span class="page-info">第 {{ page }} 頁</span>
          <button class="btn" :disabled="rows.length < 20 || loading" @click="nextPage">下一頁</button>
        </div>
      </div>
    </div>

    <!-- 下方淺橘背景 -->
    <div class="page-foot"></div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import axiosapi from "@/plugins/axios"; 
import { useAuthStore } from "@/stores/auth";

const auth = useAuthStore();

const page = ref(1);       // 前端顯示用：第 1 頁開始（人看的頁碼）
const rows = ref([]);
const loading = ref(false);
const error = ref("");

async function load() {
  loading.value = true;
  error.value = "";
  try {
    // ★ 路徑改成後端實際提供的
    // ★ page 轉成 0-based
    const { data } = await axiosapi.get("/api/super-admin/GET/MemberView", {
      params: { page: page.value - 1, size: 20 },
      headers: {
        Authorization: `Bearer ${auth.token}`
      }
    });
    rows.value = Array.isArray(data?.content) ? data.content : [];
  } catch (e) {
    error.value = e.message || "讀取失敗";
    rows.value = [];
  } finally {
    loading.value = false;
  }
}

function prevPage() {
  if (page.value > 1) {
    page.value--;
    load();
  }
}
function nextPage() {
  if (rows.value.length === 20) {
    page.value++;
    load();
  }
}

onMounted(load);
</script>

<style scoped>
:root { --c-border:#e5e7eb; --c-muted:#6b7280; --c-primary:#1f6feb; --c-panel:#fff; --c-head:#f8fafc; --c-orange:#fff5e6; }

.page { padding:0; font-family: system-ui,"Noto Sans TC",Arial; color:#222; }
.page-head, .page-foot { background: var(--c-orange); padding: 16px 20px; }
.page-head h1{ margin:0; font-size:26px; font-weight:700; }
.page-head h2{ margin:6px 0 0; font-size:18px; font-weight:600; color:var(--c-muted); }

.card{ margin:14px 16px; border:1px solid var(--c-border); border-radius:8px; background:var(--c-panel); overflow:hidden; }
.table-wrap{ overflow:auto; }
.table{ width:100%; border-collapse: collapse; min-width:800px; }
.table th, .table td{ padding:12px 10px; border-bottom:1px solid var(--c-border); text-align:left; }
.table thead th{ background:var(--c-head); font-weight:600; }
.ellipsis{ white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }

.table-foot{ display:flex; align-items:center; justify-content:space-between; padding:10px 12px; background:var(--c-orange); }
.pager{ display:flex; align-items:center; gap:10px; }
.page-info{ font-size:14px; color:var(--c-muted); }
.btn{ padding:8px 12px; border:1px solid var(--c-border); border-radius:6px; background:#fff; cursor:pointer; }
.btn.primary{ background: var(--c-primary); color:#fff; border-color: var(--c-primary); }
.btn:disabled{ opacity:.6; cursor:not-allowed; }
.empty{ text-align:center; color:var(--c-muted); }
</style>
