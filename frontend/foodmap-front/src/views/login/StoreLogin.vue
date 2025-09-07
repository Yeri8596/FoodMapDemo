<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const router = useRouter();
const auth = useAuthStore();

const account = ref('');
const password = ref('');
const userType = ref('store')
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
        await auth.storeLogin(account.value, password.value, userType.value);
        router.push('/admin'); // 成功導回首頁（依你路由調整）
        // const response = await auth.login(account.value, password.value, userType.value);
        // console.log('檢查token回傳',response);
        // const { token, email, userId, userType: serverUserType } = response.data
        // localStorage.setItem('jwt_token', token)
        // localStorage.setItem('email', email)
        // localStorage.setItem('userId', userId)
        // localStorage.setItem('userType', serverUserType)

        // router.push('/'); // 成功導回首頁（依你路由調整）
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
            <h2>店家登入</h2>

            <label>帳號Email</label>
            <input v-model.trim="account" autocomplete="email" />

            <label>密碼</label>
            <div class="pwd">
                <input :type="showPassword ? 'text' : 'password'" v-model="password" autocomplete="current-password" />
                <button type="button" class="link" @click="showPassword = !showPassword">
                    {{ showPassword ? ' 😌' : '👁️' }}
                </button>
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
                <RouterLink class="link-btn" to="/login/StoreRegister">前往註冊</RouterLink>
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
    outline: none
}

input:focus {
    border-color: #e65802;
    box-shadow: 0 0 0 3px rgba(91, 140, 255, .15)
}

.pwd {
    display: flex;
    gap: 8px;
    align-items: center
}

.pwd input {
    flex: 1
}

.link {
    background: transparent;
    border: none;
    cursor: pointer;
    color: #5b8cff;
    padding: 0 6px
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

.primary {
    width: 100%;
    padding: 12px;
    border-radius: 10px;
    border: none;
    background: #e65802;
    color: #fff;
    font-weight: 600;
    cursor: pointer;
    margin-top: 8px
}

.primary:disabled {
    opacity: .6;
    cursor: not-allowed
}

.error {
    margin-top: 10px;
    color: #c1121f
}
</style>
