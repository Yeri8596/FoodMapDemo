<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const router = useRouter();
const auth = useAuthStore();

const account = ref('');
const password = ref('');
const userType = ref('admin');
const showPassword = ref(false);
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
    await auth.login(account.value, password.value, userType.value);
    router.push('/super-admin'); // 成功導回首頁（依需求調整）
  } catch (e) {
    err.value = e?.message || '登入失敗';
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <div class="page-wrapper">
    <div class="form-container">
      <form class="login-form" @submit.prevent="onSubmit">
        <h2>管理登入</h2>

        <label>帳號 Email</label>
        <input v-model.trim="account" autocomplete="email" />

        <label>密碼</label>
        <div class="pwd">
          <input
            :type="showPassword ? 'text' : 'password'"
            v-model="password"
            autocomplete="current-password"
          />
          <button type="button" class="link" @click="showPassword = !showPassword">
            {{ showPassword ? '隱藏' : '顯示' }}
          </button>
        </div>

        <!-- 記住我 -->
        <div class="form-group remember-me">
          <label class="checkbox">
            <input
              type="checkbox"
              :checked="auth.remember"
              @change="auth.setRemember($event.target.checked)"
            />
            <span>記住我</span>
          </label>
        </div>

        <button class="btn primary" :disabled="loading">
          {{ loading ? '登入中…' : '登入' }}
        </button>

        <p v-if="err" class="error">{{ err }}</p>
      </form>
    </div>
  </div>
</template>

<style scoped>
/* 背景區 */
.page-wrapper {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: 20px;
}

/* 卡片容器 */
.form-container {
  max-width: 420px;
  width: 100%;
  background: #fffaf0;
  border: 1px solid #f5deb3;
  border-radius: 16px;
  padding: 30px 40px;
  box-shadow: 0 6px 20px rgba(184, 134, 11, 0.15);
}

/* 標題 */
h2 {
  margin: 0 0 20px;
  text-align: center;
  color: #e67e22;
  font-weight: 600;
  font-size: 22px;
}

/* label + input */
label {
  display: block;
  font-size: 14px;
  color: #8c5a2b;
  margin-top: 12px;
}
input {
  width: 100%;
  margin-top: 6px;
  padding: 10px 12px;
  border: 1px solid #d2b48c;
  border-radius: 10px;
  outline: none;
  background: #fff;
  color: #5c4033;
}
input:focus {
  border-color: #e67e22;
  box-shadow: 0 0 0 3px rgba(230, 126, 34, 0.2);
}

/* 密碼欄位 */
.pwd {
  display: flex;
  gap: 8px;
  align-items: center;
}
.pwd input {
  flex: 1;
}
.link {
  background: transparent;
  border: none;
  cursor: pointer;
  color: #e67e22;
  padding: 0 6px;
}

/* 記住我 */
.remember-me label {
  display: inline-flex;   /* 勾勾 + 文字同排 */
  align-items: center;
  gap: 6px;
  margin: 10px 0 4px;
  font-size: 14px;
  color: #555;
}
.remember-me input[type="checkbox"] {
  width: 16px;
  height: 16px;
}

/* 按鈕 */
.btn {
  width: 100%;
  padding: 12px;
  border-radius: 10px;
  border: none;
  font-weight: 600;
  font-size: 15px;
  cursor: pointer;
  margin-top: 8px;
}
.primary {
  background: #e67e22;
  color: #fff;
}
.primary:hover {
  background: #d35400;
  transform: translateY(-2px);
}
.primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 錯誤訊息 */
.error {
  margin-top: 10px;
  color: #c1121f;
  text-align: center;
}
</style>
