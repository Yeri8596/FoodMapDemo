<script setup>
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
  background-color: #42b983;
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
</style>
