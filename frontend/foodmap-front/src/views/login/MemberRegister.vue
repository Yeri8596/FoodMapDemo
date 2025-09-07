<!-- src/views/login/MemberRegister.vue -->
<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import axiosapi from "@/plugins/axios";
import vueRecaptcha from 'vue3-recaptcha2';
import { onMounted } from 'vue';


const router = useRouter();

const email = ref("");
const password = ref("");
const showPassword = ref(false);    // ★ 密碼顯示/隱藏狀態
const member = ref("member");       // 固定 userType=member（與前次相同）
const name = ref("");               // 姓名
const phone = ref("");              // 手機
const birthday = ref("");           // 生日 (YYYY-MM-DD)
const errorMessage = ref("");
const submitting = ref(false);

// 今日(YYYY-MM-DD)，生日上限
const today = new Date();
const yyyy = today.getFullYear();
const mm = String(today.getMonth() + 1).padStart(2, "0");
const dd = String(today.getDate()).padStart(2, "0");
const maxDate = `${yyyy}-${mm}-${dd}`;

// 前端驗證（與前次相同，僅備註補充）
// - Email：基本格式
// - Phone：台灣 09 開頭 + 8 碼
// - Password：同時包含大小寫，長度 6–20
function validateForm() {
  if (!email.value || !password.value || !phone.value || !birthday.value || !name.value) {
    errorMessage.value = "請完整填寫所有欄位";
    return false;
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value)) {
    errorMessage.value = "Email 格式不正確";
    return false;
  }
  if (!/^09\d{8}$/.test(phone.value)) {
    errorMessage.value = "手機號碼格式不正確（需為 09 開頭，共 10 位數）";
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
    const resp = await axiosapi.post("/api/memberRegisterPost", {
      email: email.value,
      password: password.value,
      userType: member.value, // 與前次輸入一致
      name: name.value,
      phone: phone.value,
      birthday: birthday.value, // YYYY-MM-DD
    });

    if (resp.data?.success) {
      alert("註冊成功！請登入");
      router.push("/login/MemberLogin"); // 既有路徑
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
    <h2>會員註冊</h2>

    <form @submit.prevent="handleRegister" class="register-form" novalidate>
      <div class="form-group">
        <label for="name">姓名：</label>
        <input id="name" type="text" v-model="name" placeholder="請輸入姓名" required />
      </div>

      <div class="form-group">
        <label for="email">Email：</label>
        <input id="email" type="email" v-model="email" placeholder="請輸入 Email" required autocomplete="email"
          pattern="[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$" title="請輸入有效的 Email 地址" />
      </div>

      <!-- 密碼欄位 + 小眼睛按鈕（按鈕在「輸入框外側」，排成一列） -->
      <div class="form-group">
        <label for="password">密碼：</label>
        <div class="inline-group">
          <input id="password" :type="showPassword ? 'text' : 'password'" v-model="password"
            placeholder="需包含大小寫，長度 6–20" required autocomplete="new-password" pattern="(?=.*[a-z])(?=.*[A-Z]).{6,20}"
            title="密碼需同時包含大小寫字母，且長度為 6 到 20 個字元" class="flex-1" />
          <button type="button" class="eye-btn" @click="showPassword = !showPassword" :aria-pressed="showPassword"
            :aria-label="showPassword ? '隱藏密碼' : '顯示密碼'" title="顯示/隱藏密碼">
            <!-- 用文字圖示，避免引入額外 icon 套件 -->
            {{ showPassword ? ' 😌' : '👁️' }}
          </button>
        </div>
        <small class="hint">需同時包含大小寫字母，長度 6–20 個字元</small>
      </div>

      <div class="form-group">
        <label for="phone">手機：</label>
        <input id="phone" type="tel" v-model="phone" placeholder="例如 0912345678" required inputmode="numeric"
          pattern="09\\d{8}" title="需為 09 開頭，共 10 位數字" autocomplete="tel" />
      </div>

      <div class="form-group">
        <label for="birthday">生日：</label>
        <input id="birthday" type="date" v-model="birthday" :max="maxDate" required />
      </div>

      <!-- 隱藏 userType，固定 member -->
      <div hidden>
        <input id="userType" type="text" :value="member" />
      </div>

      <!--  只放 reCAPTCHA，不加任何方法 -->
      <div>
        <div class="g-recaptcha" 
        data-sitekey="6LfDz7srAAAAABx_0qYXGCvxLZjKDNLunA2JzScA"
        data-callback="onRecaptchaChecked"></div>
      </div>

      <button type="submit" class="btn" :disabled="submitting">
        {{ submitting ? "送出中..." : "註冊"}}
      </button>
    </form>

    <!-- 已有會員？登入 -->
    <div class="login-cta">
      <span>已有會員？</span>
      <RouterLink class="link-btn" to="/login/MemberLogin">前往登入</RouterLink>
    </div>

    <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
  </div>
</template>

<style scoped>
.register-container {
  max-width: 420px;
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

.register-form input {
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
  /* 與輸入框「分離」，按鈕在框外 */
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



<!-- <script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import axiosapi from "@/plugins/axios";

const router = useRouter();

const email = ref("");
const password = ref("");
const member =ref("member");
const errorMessage = ref("");

const handleRegister = async () => {
  try {
    const response = await axiosapi.post("/api/registerPost", {
        email: email.value,
        password: password.value,
        userType:member.value
    });

    if (response.data.success) {
      alert("註冊成功！請登入");
      router.push("/login/MemberLogin"); // 註冊成功後導向登入頁
    } else {
      errorMessage.value = response.data.message || "註冊失敗";
    }
  } catch (error) {
    errorMessage.value = error.response?.data?.message || "伺服器錯誤";
  }
};
</script>

<template>
  <div class="register-container">
    <h2>會員註冊</h2>

    <form @submit.prevent="handleRegister" class="register-form">
      <div class="form-group">
        <label for="email">Email：</label>
        <input
          id="email"
          type="email"
          v-model="email"
          placeholder="請輸入Email"
          required
        />
      </div>

      <div class="form-group">
        <label for="password">密碼：</label>
        <input
          id="password"
          type="password"
          v-model="password"
          placeholder="請輸入密碼"
          required
        />
      </div>

    <div hidden>
        <input id="userType" type="text" placeholder=" member">
    </div>

      <button type="submit" class="btn">註冊</button>
    </form>

    <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
  </div>
</template>



<style scoped>
.register-container {
  max-width: 400px;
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

.register-form input {
  width: 100%;
  padding: 8px;
  border: 1px solid #bbb;
  border-radius: 8px;
}

.btn {
  width: 100%;
  padding: 10px;
  background-color: #e65802;
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
}

.btn:hover {
  background-color: #36966d;
}

.error {
  margin-top: 10px;
  color: red;
  text-align: center;
}
</style> -->
