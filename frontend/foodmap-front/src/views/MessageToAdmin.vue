<template>
  <div class="page-wrapper">
    <div class="form-container">
      <h2>聯絡我們</h2>

      <form @submit.prevent="submitLocal" class="contact-form" novalidate>
        <div class="form-group">
          <label for="name">您的稱呼<span class="req">*</span></label>
          <input id="name" v-model.trim="form.name" type="text" required />
          <p class="error" v-if="err.name">{{ err.name }}</p>
        </div>

        <div class="form-group">
          <label for="email">您的 Email<span class="req">*</span></label>
          <input id="email" v-model.trim="form.email" type="email" required />
          <p class="error" v-if="err.email">{{ err.email }}</p>
        </div>

        <div class="form-group">
          <label for="message">內容（限 200 字）<span class="req">*</span></label>
          <textarea id="message" v-model.trim="form.message" :maxlength="200" rows="5" required />
          <small class="hint">{{ form.message.length }}/200</small>
          <p class="error" v-if="err.message">{{ err.message }}</p>
        </div>

        <div class="btns">
          <button type="submit" class="btn primary">送出</button>
          <button type="reset" class="btn ghost" @click="resetForm">清除</button>
        </div>

        <p class="ok" v-if="ok">已送出，我們將盡速回復您</p>
      </form>
    </div>
  </div>
</template>

<script>
export default {
  name: "ContactFormPure",
  data() {
    return {
      form: { name: "", email: "", message: "" },
      err: { name: "", email: "", message: "" },
      ok: false,
    };
  },
  methods: {
    isValidEmail(v) {
      return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v);
    },
    validate() {
      this.err = { name: "", email: "", message: "" };
      let ok = true;
      if (!this.form.name) { this.err.name = "請輸入姓名"; ok = false; }
      if (!this.form.email) { this.err.email = "請輸入 Email"; ok = false; }
      else if (!this.isValidEmail(this.form.email)) { this.err.email = "Email 格式不正確"; ok = false; }
      if (!this.form.message) { this.err.message = "請輸入內容"; ok = false; }
      else if (this.form.message.length > 200) { this.err.message = "內容不可超過 200 字"; ok = false; }
      return ok;
    },
    submitLocal() {
      if (!this.validate()) return;
      this.ok = true;
      try { localStorage.setItem('contact:last', JSON.stringify({ ...this.form, savedAt: new Date().toISOString() })); } catch {}
      setTimeout(() => (this.ok = false), 5000);
      this.resetForm();
    },
    resetForm() {
      this.form = { name: "", email: "", message: "" };
    },
  },
};
</script>

<style scoped>
/* 字體統一 */
* {
  font-family: 'Noto Sans TC', 'Microsoft JhengHei', sans-serif;
  font-size: 15px;
  line-height: 1.5;
}

/* 外層背景 */
.page-wrapper {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: 20px;
}

/* 容器 */
.form-container {
  max-width: 520px;
  width: 100%;
  background: #fffaf0;
  padding: 30px 40px;
  border-radius: 16px;
  border: 1px solid #f5deb3;
  box-shadow: 0 6px 20px rgba(184, 134, 11, 0.15);
}

h2 {
  text-align: center;
  margin-bottom: 20px;
  color: #e67e22;
  font-weight: 600;
  font-size: 22px;
}

/* 表單 */
.form-group { margin-bottom: 16px; display: flex; flex-direction: column; }
label { font-weight: 500; color: #8c5a2b; margin-bottom: 6px; }
.req { color:#d93025; margin-left: 4px; }

input, textarea {
  border: 1px solid #d2b48c;
  border-radius: 10px;
  padding: 10px 12px;
  background: #fff;
  color: #5c4033;
  transition: border-color 0.3s, box-shadow 0.3s;
}
input:focus, textarea:focus {
  outline: none;
  border-color: #e67e22;
  box-shadow: 0 0 0 3px rgba(230, 126, 34, 0.2);
}

/* 輔助文字 */
.hint { font-size: 12px; color: #666; margin-top: 6px; text-align: right; }
.error { color: #c0392b; font-size: 13px; margin-top: 6px; }

/* 按鈕 */
.btns { display: flex; gap: 10px; flex-wrap: wrap; margin-top: 14px; }
.btn {
  flex: 1;
  padding: 12px;
  font-size: 15px;
  font-weight: bold;
  border-radius: 10px;
  cursor: pointer;
  border: none;
  transition: background-color 0.3s, transform 0.2s;
}
.primary { background:#e67e22; color:#fff; }
.primary:hover { background:#d35400; transform: translateY(-2px); }
.ghost { background:#fff; border:1px solid #e67e22; color:#e67e22; }
.ghost:hover { background:#e67e22; color:#fff; }

/* 成功訊息 */
.ok { color:#067d3f; margin-top:12px; text-align:center; font-weight:500; }
</style>
