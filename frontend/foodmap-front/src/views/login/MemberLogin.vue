<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const router = useRouter();
const auth = useAuthStore();

const account = ref('');
const password = ref('');
const userType = ref('member');     // 與既有流程一致
const showPassword = ref(false);    // ★ 新增：密碼顯示/隱藏狀態（沿用你的變數）
const loading = ref(false);
const err = ref('');

async function onSubmit() {
  err.value = '';
  if (!account.value || !password.value) {
    err.value = '請輸入帳號與密碼';
    return;
  }
  loading.value = true;
  try {
    await auth.memberLogin(account.value, password.value, userType.value);
    router.push('/'); // 成功導回首頁（依你路由調整）
  } catch (e) {
    err.value = e?.message || '登入失敗';
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <div class="login-wrap">
    <form class="card" @submit.prevent="onSubmit">
      <h2>一般用戶登入</h2>

      <label>帳號Email</label>
      <input v-model.trim="account" autocomplete="email" />

      <label>密碼</label>
      <!-- ★ 調整為一行排列：輸入框 + 小眼睛按鈕（按鈕在框框外） -->
      <div class="pwd">
        <input :type="showPassword ? 'text' : 'password'" v-model="password" autocomplete="current-password" />
        <button type="button" class="link eye-btn" @click="showPassword = !showPassword" :aria-pressed="showPassword"
          :aria-label="showPassword ? '隱藏密碼' : '顯示密碼'" title="顯示/隱藏密碼">
          {{ showPassword ? ' 隱藏' : ' 顯示' }}
        </button>
      </div>

      <div hidden>
        <input type="text" v-model="userType" />
      </div>

      <div class="row">
        <label class="checkbox">
          <input type="checkbox" :checked="auth.remember" @change="auth.setRemember($event.target.checked)" />
          記住我
        </label>
      </div>

      <button class="primary" :disabled="loading">
        {{ loading ? '登入中…' : '登入' }}
      </button>

      <!-- ★ 新增：註冊導引 -->
      <div class="register-cta">
        <span>還沒成為會員？</span>
        <RouterLink class="link-btn" to="/login/MemberRegister">前往註冊</RouterLink>
      </div>

      <p v-if="err" class="error">{{ err }}</p>
    </form>
  </div>
</template>

<style scoped>
.login-wrap {
  min-height: 100dvh;
  display: grid;
  place-items: center;
  background: #f6f7fb;
  padding: 24px
}

.card {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border: 1px solid #e8e8ef;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 6px 20px rgba(0, 0, 0, .06)
}

h2 {
  margin: 0 0 16px
}

label {
  display: block;
  font-size: 14px;
  color: #333;
  margin-top: 12px
}

input {
  width: 100%;
  margin-top: 6px;
  padding: 10px 12px;
  border: 1px solid #d9d9e3;
  border-radius: 10px;
  outline: none;
  background: #fff
}

input:focus {
  border-color: #5b8cff;
  box-shadow: 0 0 0 3px rgba(91, 140, 255, .15)
}

/* ★ 密碼列：輸入框與小眼睛按鈕並排，按鈕不覆蓋 input */
.pwd {
  display: flex;
  gap: 8px;
  align-items: center
}

.pwd input {
  flex: 1
}

/* 既有的極簡連結樣式，提供按鈕觸感 */
.link {
  background: transparent;
  border: none;
  cursor: pointer;
  color: #5b8cff;
  padding: 0 6px
}

.eye-btn {
  border: 1px solid #d9d9e3;
  border-radius: 10px;
  background: #fff;
  height: 40px;
  display: inline-flex;
  align-items: center
}

/* 記住我 */
.row {
  margin: 10px 0 4px;
  display: flex;
  justify-content: space-between;
  align-items: center
}

.checkbox {
  font-size: 14px;
  color: #555
}

/* 主要按鈕 */
.primary {
  width: 100%;
  padding: 12px;
  border-radius: 10px;
  border: none;
  background: #e65802;
  color: #fff;
  font-weight: 600;
  cursor: pointer;
  margin-top: 8px;
  transition: filter .2s ease
}

.primary:hover {
  filter: brightness(1.05)
}

.primary:disabled {
  opacity: .6;
  cursor: not-allowed
}

/* ★ 註冊導引排版 */
.register-cta {
  margin-top: 12px;
  text-align: center;
  font-size: 14px;
  color: #555
}

.link-btn {
  display: inline-block;
  margin-left: 6px;
  padding: 6px 10px;
  border: 1px solid #d9d9e3;
  border-radius: 10px;
  background: #fff;
  color: #333;
  text-decoration: none
}

.link-btn:hover {
  filter: brightness(1.05)
}

/* 錯誤訊息 */
.error {
  margin-top: 10px;
  color: #c1121f;
  text-align: center
}
</style>
