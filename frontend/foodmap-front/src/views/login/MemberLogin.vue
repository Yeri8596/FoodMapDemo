<!-- src/views/login/MemberLogin.vue -->
<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const router = useRouter();
const auth = useAuthStore();

const account = ref('');
const password = ref('');
const userType = ref('member');     // 與既有流程一致
const showPassword = ref(false);    // 密碼顯示/隱藏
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
  <div class="page-wrapper">
    <div class="form-container">
      <h2>一般用戶登入</h2>

      <form @submit.prevent="onSubmit" class="login-form" novalidate>
        <div class="form-group">
          <label for="account">帳號 Email</label>
          <input id="account" v-model.trim="account" type="email" autocomplete="email" required />
        </div>

        <div class="form-group">
          <label for="password">密碼</label>
          <div class="inline-group">
            <input
              id="password"
              :type="showPassword ? 'text' : 'password'"
              v-model="password"
              autocomplete="current-password"
              required
              class="flex-1"
            />
            <button
              type="button"
              class="eye-btn"
              @click="showPassword = !showPassword"
              :aria-pressed="showPassword"
              :aria-label="showPassword ? '隱藏密碼' : '顯示密碼'"
              title="切換密碼可見度"
            >
              <!-- 與註冊頁一致的 SVG 圖示 -->
              <svg v-if="showPassword" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" class="eye-icon">
                <path d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 
                         11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 
                         17c-2.76 0-5-2.24-5-5s2.24-5 
                         5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 
                         0-3 1.34-3 3s1.34 3 3 
                         3 3-1.34 3-3-1.34-3-3-3z"/>
              </svg>
              <svg v-else xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" class="eye-icon">
                <path d="M12 7c2.76 0 5 2.24 5 5 0 
                         .65-.13 1.26-.36 1.83l2.92 
                         2.92c1.51-1.26 2.7-2.89 
                         3.43-4.75-1.73-4.39-6-7.5-11-7.5-1.4 
                         0-2.74.25-3.98.7l2.16 
                         2.16C10.74 7.13 11.35 7 12 
                         7zM2 4.27l2.28 2.28.46.46C3.08 
                         8.3 1.78 9.93 1 12c1.73 
                         4.39 6 7.5 11 7.5 1.55 0 
                         3.03-.3 4.38-.84l.42.42L21.73 
                         22 20.46 23.27 3.27 6 2 
                         4.27zM7.53 9.8l1.55 
                         1.55c-.05.21-.08.43-.08.65 0 
                         1.66 1.34 3 3 3 .22 0 
                         .44-.03.65-.08l1.55 
                         1.55c-.67.33-1.41.53-2.2.53-2.76 
                         0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 
                         3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z"/>
              </svg>
            </button>
          </div>
        </div>

        <!-- 保留 userType 流程 -->
        <div hidden>
          <input type="text" v-model="userType" />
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

        <div class="register-cta">
          <span>還沒成為會員？</span>
          <RouterLink class="link-btn" to="/login/MemberRegister">前往註冊</RouterLink>
        </div>

        <p v-if="err" class="error">{{ err }}</p>
      </form>
    </div>
  </div>
</template>

<style scoped>
/* 背景乾淨 */
.page-wrapper {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: 20px;
}

/* 容器米黃色 */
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
  text-align: center;
  margin-bottom: 20px;
  color: #e67e22;
  font-weight: 600;
  font-size: 22px;
}

/* 表單 */
.login-form .form-group { margin-bottom: 16px; }
.login-form label { display: block; margin-bottom: 6px; color: #8c5a2b; font-weight: 500; }

.login-form input {
  width: 100%;
  padding: 12px 15px;
  border: 1px solid #d2b48c;
  border-radius: 10px;
  background: #fff;
  color: #5c4033;
  transition: border-color 0.3s, box-shadow 0.3s;
}
.login-form input:focus {
  outline: none;
  border-color: #e67e22;
  box-shadow: 0 0 0 3px rgba(230, 126, 34, 0.2);
}

/* 密碼 + 小眼睛 */
.inline-group {
  position: relative;
  display: flex;
  align-items: center;
}
.inline-group input { width: 100%; padding-right: 50px; }
.eye-btn {
  position: absolute; right: 8px; top: 50%; transform: translateY(-50%);
  border: none; background: transparent; cursor: pointer;
  padding: 4px; border-radius: 50%;
}
.eye-btn:hover { background: rgba(210, 180, 140, 0.2); }
.eye-icon { width: 22px; height: 22px; fill: #a0522d; }
.eye-btn:hover .eye-icon { fill: #8c5a2b; }

/* 記住我：與 StoreLogin 一致 */
.remember-me label {
  display: inline-flex;  /* 勾勾 + 文字同一行 */
  align-items: center;
  gap: 6px;
  margin: 0;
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
  font-size: 15px;
  font-weight: bold;
  border-radius: 10px;
  cursor: pointer;
  border: none;
  transition: background-color 0.3s, transform 0.2s;
}
.primary { background:#e67e22; color:#fff; }
.primary:hover { background:#d35400; transform: translateY(-2px); }
.primary:disabled { background:#f39c12; opacity:.7; cursor:not-allowed; transform:none; }

/* 註冊 CTA */
.register-cta { margin-top: 14px; text-align: center; color: #8c5a2b; }
.link-btn {
  display: inline-block;
  margin-left: 6px;
  padding: 6px 10px;
  border: 1px solid #e67e22;
  border-radius: 8px;
  background: transparent;
  color: #e67e22;
  text-decoration: none;
  font-weight: 500;
  transition: background-color 0.3s, color 0.3s;
}
.link-btn:hover { background:#e67e22; color:#fff; }

/* 錯誤訊息 */
.error {
  margin-top: 12px;
  color: #c0392b;
  text-align: center;
  padding: 8px;
  border-radius: 8px;
}
</style>
