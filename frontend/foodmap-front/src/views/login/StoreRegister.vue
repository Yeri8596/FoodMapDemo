<!-- src/views/login/StoreRegister.vue -->
<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import axiosapi from "@/plugins/axios";

const router = useRouter();

const email = ref("");
const password = ref("");
const showPassword = ref(false);
const store = ref("store");
const name = ref("");
const description = ref("");
const address = ref("");
const phone = ref("");
const errorMessage = ref("");
const submitting = ref(false);

function validateForm() {
  if (!email.value || !password.value || !name.value || !description.value || !address.value || !phone.value) {
    errorMessage.value = "請完整填寫所有欄位";
    return false;
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value)) {
    errorMessage.value = "Email 格式不正確";
    return false;
  }
  if (!/^(09\d{8}|0\d{1,2}-?\d{6,8})$/.test(phone.value)) {
    errorMessage.value = "電話號碼格式不正確（手機請填 09 開頭 10 碼；市話可含 '-'）";
    return false;
  }
  if (!/^(?=.*[a-z])(?=.*[A-Z]).{6,20}$/.test(password.value)) {
    errorMessage.value = "密碼需同時包含大小寫字母，且長度為 6 到 20 個字元";
    return false;
  }
  errorMessage.value = "";
  return true;
}

const handleRegister = async () => {
  if (!validateForm()) return;
  submitting.value = true;
  try {
    const resp = await axiosapi.post("/api/storeRegisterPost", {
      email: email.value,
      password: password.value,
      name: name.value,
      description: description.value,
      address: address.value,
      phone: phone.value,
      userType: store.value,
    });
    if (resp.data?.success) {
      alert(resp.data?.message || "註冊成功！請等待管理員審核。");
      router.push("/login/StoreLogin");
    } else {
      errorMessage.value = resp.data?.message || "註冊失敗，請稍後再試。";
    }
  } catch (e) {
    errorMessage.value = e?.response?.data?.message || "伺服器發生錯誤，請聯絡我們。";
  } finally {
    submitting.value = false;
  }
};
</script>

<template>
  <div class="page-wrapper">
    <div class="form-container">
      <h2>店家註冊</h2>

      <form @submit.prevent="handleRegister" class="register-form" novalidate>
        <div class="form-group">
          <label for="name">店家名稱：</label>
          <input id="name" type="text" v-model="name" placeholder="請輸入您的店家名稱" required />
        </div>

        <div class="form-group">
          <label for="email">電子郵件：</label>
          <input id="email" type="email" v-model="email" placeholder="請輸入您的 Email" required autocomplete="email" />
        </div>

        <div class="form-group">
          <label for="password">密碼：</label>
          <div class="inline-group">
            <input
              id="password"
              :type="showPassword ? 'text' : 'password'"
              v-model="password"
              placeholder="包含大小寫，長度 6–20"
              required
              autocomplete="new-password"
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
              <!-- 小眼睛圖示 -->
              <svg v-if="showPassword" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" class="eye-icon">
                <path d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 
                         11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 
                         17c-2.76 0-5-2.24-5-5s2.24-5 5-5 
                         5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 
                         0-3 1.34-3 3s1.34 3 3 3 
                         3-1.34 3-3-1.34-3-3-3z"/>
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
                         4.39 6 7.5 11 7.5 1.55 
                         0 3.03-.3 4.38-.84l.42.42L21.73 
                         22 20.46 23.27 3.27 6 
                         2 4.27zM7.53 9.8l1.55 
                         1.55c-.05.21-.08.43-.08.65 0 
                         1.66 1.34 3 3 3 .22 
                         0 .44-.03.65-.08l1.55 
                         1.55c-.67.33-1.41.53-2.2.53-2.76 
                         0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 
                         3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z"/>
              </svg>
            </button>
          </div>
          <small class="hint">需同時包含大小寫字母，長度 6–20 個字元</small>
        </div>

        <div class="form-group">
          <label for="phone">聯絡電話：</label>
          <input id="phone" type="tel" v-model="phone" placeholder="例如 0912345678 或 07-1234567" required inputmode="numeric" autocomplete="tel" />
        </div>

        <div class="form-group">
          <label for="address">店家地址：</label>
          <input id="address" type="text" v-model="address" placeholder="請輸入店家的完整地址" required />
        </div>

        <div class="form-group">
          <label for="description">店家介紹：</label>
          <textarea id="description" v-model="description" placeholder="簡要描述您店家的特色或服務" rows="4" required></textarea>
        </div>

        <button type="submit" class="btn" :disabled="submitting">
          {{ submitting ? "註冊中..." : "立即註冊" }}
        </button>
      </form>

      <div class="login-cta">
        <span>已經是合作夥伴了？</span>
        <RouterLink class="link-btn" to="/login/StoreLogin">前往登入</RouterLink>
      </div>

      <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
    </div>
  </div>
</template>

<style scoped>
/* 外層背景保持純白 */
.page-wrapper {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
}

/* 表單容器 */
.form-container {
  max-width: 520px;
  width: 100%;
  margin: 20px;
  padding: 30px 40px;
  border-radius: 20px;
  background-color: #fffaf0;
  box-shadow: 0 8px 24px rgba(184, 134, 11, 0.15);
  border: 1px solid #f5deb3;
}

/* 標題 */
h2 {
  text-align: center;
  margin-bottom: 25px;
  color: #e67e22;
  font-weight: 600;
  font-size: 26px;
}

/* 表單 */
.register-form .form-group {
  margin-bottom: 18px;
}
.register-form label {
  display: block;
  margin-bottom: 8px;
  color: #8c5a2b;
  font-weight: 500;
}
.register-form input,
.register-form textarea {
  width: 100%;
  padding: 12px 15px;
  border: 1px solid #d2b48c;
  border-radius: 10px;
  background: #ffffff;
  color: #5c4033;
  transition: border-color 0.3s, box-shadow 0.3s;
}
.register-form input:focus,
.register-form textarea:focus {
  outline: none;
  border-color: #e67e22;
  box-shadow: 0 0 0 3px rgba(230, 126, 34, 0.2);
}

/* 密碼小眼睛 */
.inline-group {
  position: relative;
  display: flex;
  align-items: center;
}
.eye-btn {
  position: absolute;
  right: 1px;
  top: 1px;
  bottom: 1px;
  width: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  cursor: pointer;
  border-radius: 0 10px 10px 0;
  transition: background-color 0.2s;
}
.eye-btn:hover {
  background-color: rgba(210, 180, 140, 0.2);
}
.eye-icon {
  width: 22px;
  height: 22px;
  fill: #a0522d;
}
.eye-btn:hover .eye-icon {
  fill: #8c5a2b;
}
.hint {
  display: block;
  margin-top: 6px;
  color: #a0522d;
  font-size: 13px;
}

/* 按鈕 */
.btn {
  width: 100%;
  padding: 12px;
  font-size: 16px;
  font-weight: bold;
  background-color: #e67e22;
  color: #fff;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  transition: background-color 0.3s ease, transform 0.2s ease;
}
.btn:hover {
  background-color: #d35400;
  transform: translateY(-2px);
}
.btn:disabled {
  background-color: #f39c12;
  opacity: 0.7;
  cursor: not-allowed;
  transform: none;
}

/* CTA */
.login-cta {
  margin-top: 20px;
  text-align: center;
  color: #8c5a2b;
}
.link-btn {
  display: inline-block;
  margin-left: 8px;
  padding: 6px 12px;
  border: 1px solid #e67e22;
  border-radius: 8px;
  background: transparent;
  color: #e67e22;
  text-decoration: none;
  font-weight: 500;
  transition: background-color 0.3s, color 0.3s;
}
.link-btn:hover {
  background-color: #e67e22;
  color: #fff;
}

/* 錯誤訊息 */
.error {
  margin-top: 15px;
  color: #c0392b;
  text-align: center;
  padding: 10px;
  border-radius: 8px;
}
</style>
