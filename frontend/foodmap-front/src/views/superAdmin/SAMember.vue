<!-- 管理會員密碼外資料 -->

<template>
  <div class="page">
    <!-- 頁面抬頭 -->
    <div class="page-head">
      <h1>會員管理</h1>
      <h2>現有會員列表</h2>
    </div>

    <!-- 篩選列 -->
    <div class="filter-bar">
      <div class="filter-item">
        <label class="label">性別：</label>
        <div class="select-wrap">
          <select v-model="gender" class="select">
            <option value="">所有性別</option>
            <option value="女">女</option>
            <option value="男">男</option>
          </select>
        </div>
      </div>

      <div class="filter-item grow">
        <input
          v-model.trim="keyword"
          class="search-input"
          type="text"
          placeholder="輸入姓名、Email、地址等關鍵字…"
          @keyup.enter="applyFilter"
        />
      </div>

      <button class="btn primary" @click="applyFilter">查詢</button>
      <button class="btn" @click="resetFilter">清除</button>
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
            <tr v-for="r in pagedRows" :key="r.memberId">
              <td>{{ r.memberId }}</td>
              <td>{{ r.name }}</td>
              <td class="muted">{{ r.email }}</td>
              <td>{{ r.phone }}</td>
              <td>{{ r.gender }}</td>
              <td>{{ r.birthday }}</td>
              <td class="ellipsis" :title="r.address">{{ r.address }}</td>
            </tr>
            <tr v-if="pagedRows.length === 0">
              <td colspan="7" class="empty">沒有符合條件的資料</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分頁控制 -->
      <div class="table-foot">
        <span>共 <b>{{ filtered.length }}</b> 筆（每頁 {{ pageSize }} 筆）</span>
        <div class="pager">
          <button class="btn" :disabled="page===1" @click="prevPage">上一頁</button>
          <span class="page-info">第 {{ page }} / {{ totalPages }} 頁</span>
          <button class="btn" :disabled="page===totalPages" @click="nextPage">下一頁</button>
        </div>
      </div>
    </div>

    <!-- 頁面底部 -->
    <div class="page-foot"></div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from "vue";
onMounted(() => console.log("[SAMember] mounted 分頁版"));

const rows = ref([
  { memberId: 1, name: "Alice", email: "alice@email.com", phone: "0912345678", gender: "女", birthday: "2000-01-02", address: "台北市大安區" },
  { memberId: 2, name: "Bob",   email: "bob@email.com",   phone: "0922333444", gender: "男", birthday: "1995-05-10", address: "台中市西屯區" },
  { memberId: 3, name: "Carol", email: "carol@email.com", phone: "0933111222", gender: "女", birthday: "1998-07-07", address: "新北市板橋區" },
  { memberId: 4, name: "David", email: "david@email.com", phone: "0955666777", gender: "男", birthday: "1988-11-23", address: "高雄市苓雅區" },
  { memberId: 5, name: "Eve",   email: "eve@email.com",   phone: "0944555666", gender: "女", birthday: "2002-03-15", address: "桃園市中壢區" },
  { memberId: 6, name: "Frank", email: "frank@email.com", phone: "0966888999", gender: "男", birthday: "1992-09-09", address: "台南市東區" },
  { memberId: 7, name: "Grace", email: "grace@email.com", phone: "0977555333", gender: "女", birthday: "1999-12-31", address: "新竹市東區" },
  { memberId: 8, name: "Henry", email: "henry@email.com", phone: "0988777666", gender: "男", birthday: "1990-06-20", address: "嘉義市西區" },
]);

const gender = ref("");
const keyword = ref("");

// 分頁狀態
const page = ref(1);
const pageSize = 5;

const filtered = computed(() => {
  const kw = keyword.value.toLowerCase();
  return rows.value.filter(r => {
    const okGender = !gender.value || r.gender === gender.value;
    const okKw = !kw ||
      r.name.toLowerCase().includes(kw) ||
      r.email.toLowerCase().includes(kw) ||
      r.address.toLowerCase().includes(kw);
    return okGender && okKw;
  });
});

const totalPages = computed(() => Math.max(1, Math.ceil(filtered.value.length / pageSize)));

const pagedRows = computed(() => {
  const start = (page.value - 1) * pageSize;
  return filtered.value.slice(start, start + pageSize);
});

function applyFilter() {
  page.value = 1;
}
function resetFilter() {
  gender.value = "";
  keyword.value = "";
  page.value = 1;
}
function prevPage() {
  if (page.value > 1) page.value--;
}
function nextPage() {
  if (page.value < totalPages.value) page.value++;
}
</script>

<style scoped>
:root { --c-border:#e5e7eb; --c-muted:#6b7280; --c-primary:#1f6feb; --c-panel:#fff; --c-head:#f8fafc; --c-orange:#fff5e6; }

.page { padding: 0; font-family: system-ui,"Noto Sans TC",Arial; color:#222; }

/* 頁面上下背景 */
.page-head, .page-foot { background: var(--c-orange); padding: 16px 20px; }
.page-head h1{ margin:0; font-size:26px; font-weight:700; }
.page-head h2{ margin:6px 0 0; font-size:18px; font-weight:600; color:var(--c-muted); }

/* 篩選列 */
.filter-bar{ display:flex; align-items:center; gap:12px; padding:14px 16px; background:var(--c-panel); border-bottom:1px solid var(--c-border); }
.filter-item{ display:flex; align-items:center; gap:8px; }
.filter-item.grow{ flex:1; }
.label{ color:var(--c-muted); font-size:14px; }
.select{ padding:8px 10px; border:1.5px solid #f0a44b; border-radius:6px; }
.search-input{ width:100%; padding:8px 10px; border:1px solid var(--c-border); border-radius:6px; }
.btn{ padding:8px 12px; border:1px solid var(--c-border); border-radius:6px; background:#fff; cursor:pointer; }
.btn.primary{ background: var(--c-primary); color:#fff; border-color: var(--c-primary); }
.btn:disabled{ opacity:.6; cursor:not-allowed; }

/* 表格 */
.card{ margin:14px 16px; border:1px solid var(--c-border); border-radius:8px; background:var(--c-panel); overflow:hidden; }
.table-wrap{ overflow:auto; }
.table{ width:100%; border-collapse: collapse; min-width:800px; }
.table th, .table td{ padding:12px 10px; border-bottom:1px solid var(--c-border); text-align:left; }
.table th{ background:var(--c-head); font-weight:600; }
.muted{ color: var(--c-muted); }
.ellipsis{ white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }

/* 表尾+分頁 */
.table-foot{ display:flex; align-items:center; justify-content:space-between; padding:10px 12px; background:var(--c-orange); }
.pager{ display:flex; align-items:center; gap:10px; }
.page-info{ font-size:14px; color:var(--c-muted); }
</style>
