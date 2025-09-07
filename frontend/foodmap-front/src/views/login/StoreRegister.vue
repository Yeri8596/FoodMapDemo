<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import axiosapi from "@/plugins/axios";
import VueRecaptcha from "vue3-recaptcha2";
import { onMounted } from 'vue';


const router = useRouter();

const email = ref("");
const password = ref("");
const showPassword = ref(false);     // 與前次相同：密碼顯示/隱藏
const store = ref("store");          // 固定 userType=store（參數名稱與後端一致 userType）
const name = ref("");                // 店名 (對應後端 name)
const description = ref("");         // 店家描述 (對應後端 description)
const address = ref("");             // 地址 (對應後端 address)
const phone = ref("");               // 連絡電話 (對應後端 phone)
const errorMessage = ref("");
const submitting = ref(false);


// 前端驗證：沿用會員版本規則並補上店家必填
function validateForm() {
  if (
    !email.value ||
    !password.value ||
    !name.value ||
    !description.value ||
    !address.value ||
    !phone.value
  ) {
    errorMessage.value = "請完整填寫所有欄位";
    return false;
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value)) {
    errorMessage.value = "Email 格式不正確";
    return false;
  }
  // 手機/電話：允許 09 開頭手機或市話（數字與 -），可依需求再放寬
  if (!/^(09\d{8}|0\d{1,2}-?\d{6,8})$/.test(phone.value)) {
    errorMessage.value = "電話號碼格式不正確（手機請填 09 開頭 10 碼；市話可含 '-'）";
    return false;
  }
  // 密碼規則沿用：同時包含大小寫，長度 6–20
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
    // 與後端參數鍵名完全一致：email, password, name, description, address, phone, userType
    const resp = await axiosapi.post("/api/storeRegisterPost", {
      email: email.value,
      password: password.value,
      name: name.value,
      description: description.value,
      address: address.value,
      phone: phone.value,
      userType: store.value,     // 固定 "store"
    });

    if (resp.data?.success) {
      alert(resp.data?.message || "註冊成功！請待管理員審核");
      // 與先前流程一致：註冊成功導向登入頁（可依你現有路由調整）
      router.push("/login/StoreLogin");
    } else {
      errorMessage.value = resp.data?.message || "註冊失敗";
    }
  } catch (e) {
    errorMessage.value = e?.response?.data?.message || "伺服器錯誤";
  } finally {
    submitting.value = false;
  }
};

// recaptcha

// onMounted(() => {
//   window.onRecaptchaChecked = function(token) {  //  掛到 window
//     setTimeout(() => {
//       try { window.grecaptcha.reset(); } catch {}
//     }, 2000);
//   };
// });

</script>

<template>
  <div class="register-container">
    <h2>店家註冊</h2>

    <form @submit.prevent="handleRegister" class="register-form" novalidate>
      <div class="form-group">
        <label for="name">店名：</label>
        <input
          id="name"
          type="text"
          v-model="name"
          placeholder="請輸入店家名稱"
          required
        />
      </div>

      <div class="form-group">
        <label for="email">Email：</label>
        <input
          id="email"
          type="email"
          v-model="email"
          placeholder="請輸入 Email"
          required
          autocomplete="email"
          pattern="[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$"
          title="請輸入有效的 Email 地址"
        />
      </div>

      <!-- 密碼欄位 + 小眼睛按鈕（與會員頁相同設計） -->
      <div class="form-group">
        <label for="password">密碼：</label>
        <div class="inline-group">
          <input
            id="password"
            :type="showPassword ? 'text' : 'password'"
            v-model="password"
            placeholder="需包含大小寫，長度 6–20"
            required
            autocomplete="new-password"
            pattern="(?=.*[a-z])(?=.*[A-Z]).{6,20}"
            title="密碼需同時包含大小寫字母，且長度為 6 到 20 個字元"
            class="flex-1"
          />
          <button
            type="button"
            class="eye-btn"
            @click="showPassword = !showPassword"
            :aria-pressed="showPassword"
            :aria-label="showPassword ? '隱藏密碼' : '顯示密碼'"
            title="顯示/隱藏密碼"
          >
            {{ showPassword ? ' 😌' : '👁️' }}
          </button>
        </div>
        <small class="hint">需同時包含大小寫字母，長度 6–20 個字元</small>
      </div>

      <div class="form-group">
        <label for="phone">電話：</label>
        <input
          id="phone"
          type="tel"
          v-model="phone"
          placeholder="例如 0912345678 或 02-12345678"
          required
          inputmode="numeric"
          title="手機請輸入 09 開頭 10 碼；市話可含連字號 -"
          autocomplete="tel"
        />
      </div>

      <div class="form-group">
        <label for="address">地址：</label>
        <input
          id="address"
          type="text"
          v-model="address"
          placeholder="請輸入店家地址"
          required
        />
      </div>

      <div class="form-group">
        <label for="description">店家介紹：</label>
        <textarea
          id="description"
          v-model="description"
          placeholder="請簡要描述店家特色"
          rows="4"
          required
        ></textarea>
      </div>

      <!--  只放 reCAPTCHA，不加任何方法 
      -->
        <div class="g-recaptcha" 
        data-sitekey="6LfDz7srAAAAABx_0qYXGCvxLZjKDNLunA2JzScA"
        data-callback="onRecaptchaChecked">
      </div>

      <!-- 隱藏 userType，固定 store -->
      <div hidden>
        <input id="userType" type="text" :value="store" />
      </div>

      <button type="submit" class="btn" :disabled="submitting">
        {{ submitting ? "送出中..." : "註冊" }}
      </button>
    </form>

    <!-- 已有商家？登入 -->
    <div class="login-cta">
      <span>已是商家？</span>
      <RouterLink class="link-btn" to="/login/StoreLogin">前往登入</RouterLink>
    </div>

    <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
  </div>
</template>

<style scoped>
.register-container {
  max-width: 520px;                /* 店家欄位較多，略放寬寬度 */
  margin: 50px auto;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 12px;
  background-color: #fafafa;
}

h2 {
  text-align: center;
  margin-bottom: 20px;
}

.register-form .form-group {
  margin-bottom: 15px;
}

.register-form label {
  display: block;
  margin-bottom: 6px;
}

.register-form input,
.register-form textarea {
  width: 100%;
  padding: 8px;
  border: 1px solid #bbb;
  border-radius: 8px;
  background: #fff;
}

.inline-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.inline-group .flex-1 {
  flex: 1 1 auto;
}

.eye-btn {
  padding: 8px 10px;
  border: 1px solid #bbb;
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
  line-height: 1;
}

.eye-btn:hover {
  filter: brightness(1.05);
}

.hint {
  display: block;
  margin-top: 6px;
  color: #666;
  font-size: 12px;
}

.btn {
  width: 100%;
  padding: 10px;
  background-color: #e65802;
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: filter .2s ease;
}

.btn:hover {
  filter: brightness(1.05);
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.login-cta {
  margin-top: 14px;
  text-align: center;
}

.link-btn {
  display: inline-block;
  margin-left: 6px;
  padding: 6px 10px;
  border: 1px solid #bbb;
  border-radius: 8px;
  background: #fff;
  color: #333;
  text-decoration: none;
}

.link-btn:hover {
  filter: brightness(1.05);
}

.error {
  margin-top: 12px;
  color: red;
  text-align: center;
}
</style>
