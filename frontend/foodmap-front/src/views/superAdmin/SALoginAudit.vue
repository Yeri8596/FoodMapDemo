<template>
  <div class="p-4">
    <h2>登入稽核紀錄</h2>

    <div class="filters" style="display:flex; gap:8px; flex-wrap:wrap; margin:12px 0;">
      <input v-model="qEmail" type="text" placeholder="email 關鍵字" />
      <select v-model="qStatus">
        <option :value="''">全部狀態</option>
        <option :value="200">200</option>
        <option :value="404">404</option>
        <option :value="500">500</option>
      </select>
      <button @click="reload(0)">查詢</button>
    </div>

    <div class="table-wrap" style="overflow:auto;">
      <table border="1" cellpadding="6" cellspacing="0" style="width:100%; min-width:900px;">
        <thead>
          <tr>
            <th>#</th>
            <th>時間</th>
            <th>Email</th>
            <th>IP</th>
            <th>狀態碼</th>
            <th>路徑</th>
            <th>User-Agent</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(row, idx) in rows" :key="row.id">
            <td>{{ page * size + idx + 1 }}</td>
            <td>{{ formatTime(row.attemptTime) }}</td>
            <td>{{ row.email ?? '—' }}</td>
            <td>{{ row.ip ?? '—' }}</td>
            <td :style="{color: colorByStatus(row.statusCode)}">{{ row.statusCode }}</td>
            <td>{{ row.path }}</td>
            <td style="max-width:480px; white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">
              {{ row.userAgent ?? '—' }}
            </td>
          </tr>
          <tr v-if="rows.length === 0">
            <td colspan="7" style="text-align:center;">無資料</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pager" style="margin-top:12px; display:flex; gap:8px; align-items:center;">
      <button :disabled="page<=0" @click="reload(page-1)">上一頁</button>
      <span>第 {{ page+1 }} / {{ totalPages }} 頁（共 {{ totalElements }} 筆）</span>
      <button :disabled="page+1>=totalPages" @click="reload(page+1)">下一頁</button>
      <select v-model.number="size" @change="reload(0)">
        <option :value="10">10</option>
        <option :value="20">20</option>
        <option :value="50">50</option>
      </select>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import api from '@/plugins/axios';

const rows = ref([]);
const page = ref(0);
const size = ref(20);
const totalPages = ref(0);
const totalElements = ref(0);

const qEmail = ref('');
const qStatus = ref(''); // 200/404/500 or ''

function formatTime(t) {
  try {
    const d = new Date(t);
    return d.toLocaleString();
  } catch {
    return t;
  }
}

function colorByStatus(s) {
  if (s === 200) return '#1890ff';
  if (s === 404) return '#fa8c16';
  if (s === 500) return '#f5222d';
  return '#333';
}

async function reload(toPage = 0) {
  try {
    page.value = toPage;
    const params = { page: page.value, size: size.value };
    if (qEmail.value && qEmail.value.trim().length > 0) {
      params.email = qEmail.value.trim();
    }
    if (String(qStatus.value).length > 0) {
      params.statusCode = qStatus.value;
    }

    // ★ 自動挑對路徑：避免 baseURL 已含 /api 時變成 /api/api/audits
    const base = (api.defaults && api.defaults.baseURL) ? String(api.defaults.baseURL) : '';
    const url  = /\/api\/?$/.test(base) ? '/audits' : '/api/audits';
    // 可開啟偵錯：console.debug('[audits] GET', { url, base, params });

    const res = await api.get(url, { params });

    // ★ 兼容回應包裝：支援直接 Page 或 { data: Page }
    const pageObj =
      (res?.data && res.data.content !== undefined) ? res.data :
      (res?.data && res.data.data && res.data.data.content !== undefined) ? res.data.data :
      res?.data;

    rows.value = Array.isArray(pageObj?.content) ? pageObj.content : [];
    totalPages.value = Number(pageObj?.totalPages ?? 0);
    totalElements.value = Number(pageObj?.totalElements ?? 0);
  } catch (err) {
    console.error('讀取 /api/audits 失敗:', err);
    alert(`讀取登入稽核失敗：${err?.response?.status || ''} ${err?.response?.statusText || err?.message || ''}`);
    rows.value = [];
    totalPages.value = 0;
    totalElements.value = 0;
  }
}

onMounted(() => {
  reload(0);
});
</script>

<style scoped>
h2 { margin: 0; }
input, select, button { padding: 6px 8px; }
button:disabled { opacity: 0.5; cursor: not-allowed; }
</style>
