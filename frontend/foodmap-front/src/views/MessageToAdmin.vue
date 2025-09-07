<template>
  <div class="contact-container">
    <h2>連繫我</h2>

    <form @submit.prevent="submitLocal" class="contact-form" novalidate>
      <div class="form-group">
        <label for="name">如何稱呼您<span class="req">*</span></label>
        <input id="name" v-model.trim="form.name" type="text" required />
        <p class="error" v-if="err.name">{{ err.name }}</p>
      </div>

      <div class="form-group">
        <label for="email">您的Email<span class="req">*</span></label>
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
        <button type="submit" class="primary">送出</button>
        <button type="reset" class="ghost" @click="resetForm">清除</button>
      </div>

      <p class="ok" v-if="ok"> 已送出，我們將盡速回復您</p>
    </form>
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
      // 可選：本地暫存，便於重新整理後仍可查看
      try { localStorage.setItem('contact:last', JSON.stringify({ ...this.form, savedAt: new Date().toISOString() })); } catch {}
      setTimeout(() => (this.ok = false), 5000);
      this.resetForm();
    },
    openMailto() {
      if (!this.validate()) return;
      const to = encodeURIComponent(this.form.email); // 示範：可改為你的收件信箱
      const subject = encodeURIComponent("網站聯繫表單訊息");
      const body = encodeURIComponent(
`姓名: ${this.form.name}
Email: ${this.form.email}
內容:
${this.form.message}`
      );
      window.location.href = `mailto:${to}?subject=${subject}&body=${body}`;
    },
    resetForm() {
      this.form = { name: "", email: "", message: "" };
    },
  },
};

</script>

<style scoped>
.contact-container { max-width: 520px; margin: auto; background: #fff; padding: 16px; border-radius: 12px; box-shadow: 0 10px 30px rgba(0,0,0,.08); }
.form-group { margin-bottom: 12px; display: flex; flex-direction: column; }
.req { color:#d93025; margin-left: 4px; }
input, textarea { border:1px solid #dcdfe6; border-radius:8px; padding:10px 12px; font-size:14px; outline:none; }
input:focus, textarea:focus { border:#409eff 1px solid; box-shadow:0 0 0 3px rgba(64,158,255,.15); }
.hint{font-size:12px;color:#666;margin-top:6px;display:flex;justify-content:flex-end}
.error{color:#d93025;font-size:12px;margin-top:6px}
.btns{display:flex;gap:10px;flex-wrap:wrap;margin-top:10px}
button{border:0;border-radius:10px;padding:10px 14px;font-weight:600;cursor:pointer}
.primary{background:#409eff;color:#fff}
.ghost{background:#eef2ff;color:#374151}
.ok{color:#067d3f;margin-top:8px}
</style>
