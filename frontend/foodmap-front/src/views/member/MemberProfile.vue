<template>
    <div class="container py-5">
        <div class="row">
            <!-- 左側欄 -->
            <div class="col-md-3">
                <div class="text-center mb-3">
                    <img :src="auth.profile?.profilePicture
                        ? 'data:image/jpeg;base64,' + auth.profile.profilePicture
                        : '/src/assets/images/no_image_logo.png'" class="rounded-circle" width="80" height="80" />

                    <!-- 名稱 -->
                    <div class="mt-2 fw-bold">
                        {{ auth.profile?.name || '未命名' }}
                    </div>

                    <!-- 手機 -->
                    <!-- <div class="text-muted small">
                        {{ auth.profile?.phone || '尚未設定電話' }}
                    </div> -->
                </div>

                <ul class="list-group">
                    <li class="list-group-item" :class="{ active: activeTab === 'profile' }"
                        @click="activeTab = 'profile'">
                        個人檔案</li>
                    <li class="list-group-item" :class="{ active: activeTab === 'account' }"
                        @click="activeTab = 'account'">
                        密碼管理</li>
                    <li class="list-group-item" :class="{ 'router-active': $route.name === 'MemberFavorites' }"
                        @click="navigateWithDelay('MemberFavorites')">
                        我的收藏
                    </li>
                    <li class="list-group-item" :class="{ 'router-active': $route.name === 'MyReservations' }"
                        @click="navigateWithDelay('MyReservations')">
                        我的訂位
                    </li>
                    <li class="list-group-item" :class="{ 'router-active': $route.name === 'MyReviews' }"
                        @click="navigateWithDelay('MyReviews')">
                        我的評論
                    </li>
                </ul>
            </div>

            <!-- 右側表單 -->
            <div class="col-md-9">

                <!-- 個人檔案 -->
                <div v-if="activeTab === 'profile'" class="card p-4">
                    <h5 class="fw-bold mb-3 text-center">個人檔案</h5>

                    <!-- 頭像上傳 -->
                    <div class="text-center mb-4">
                        <label for="upload" style="cursor: pointer;">
                            <div class="rounded-circle d-inline-flex align-items-center justify-content-center overflow-hidden"
                                style="width: 80px; height: 80px; background-color: #f0f0f0;">

                                <img v-if="avatarUrl" :src="avatarUrl" class="w-100 h-100" style="object-fit: cover;" />
                                <span v-else class="text-muted fs-3">+</span>
                            </div>
                        </label>
                        <input type="file" id="upload" class="d-none" @change="handleUpload" />
                    </div>

                    <!-- 個人檔案表單 -->
                    <form @submit.prevent="submitForm">
                        <div class="mb-3">
                            <label class="form-label">姓名 <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" v-model="form.name"
                                :placeholder="auth.profile?.name || '尚未填寫'" />
                        </div>

                        <div class="mb-3">
                            <label class="form-label">手機號碼 <span class="text-danger">*</span></label>
                            <input type="tel" class="form-control" v-model="form.phone"
                                :placeholder="auth.profile?.phone || '尚未設定'" />
                        </div>

                        <div class="mb-3">
                            <label class="form-label">性別</label><br />
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" value="女" v-model="form.gender" />
                                <label class="form-check-label">女</label>
                            </div>

                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" value="男" v-model="form.gender" />
                                <label class="form-check-label">男</label>
                            </div>

                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" value="不提供" v-model="form.gender" />
                                <label class="form-check-label">不提供</label>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">生日 <span class="text-danger">*</span></label>
                            <input type="date" class="form-control" v-model="form.birthday"
                                :placeholder="auth.profile?.birthday || ''" />
                        </div>

                        <div class="mb-3 row">
                            <div class="col">
                                <label class="form-label">縣市</label>
                                <select class="form-select" v-model="form.city">
                                    <option>台北市</option>
                                    <option>新北市</option>
                                    <option>台中市</option>
                                    <option>高雄市</option>
                                </select>
                            </div>

                            <div class="col">
                                <label class="form-label">區域</label>
                                <select class="form-select" v-model="form.area">
                                    <option>信義區</option>
                                    <option>中正區</option>
                                    <option>大安區</option>
                                    <option>內湖區</option>
                                </select>
                            </div>
                        </div>

                        <div class="text-center mt-4">
                            <button type="submit" class="btn btn-dark px-4">儲存變更</button>
                        </div>
                    </form>
                </div>

                <!-- 帳號管理（修改密碼） -->
                <div v-else-if="activeTab === 'account'" class="card p-4">
                    <h5 class="fw-bold mb-3 text-center">修改密碼</h5>
                    <form @submit.prevent="updatePassword">
                        <!-- 隱藏帳號欄位：給瀏覽器辨識用 -->
                        <input type="text" name="username" :value="auth.profile?.email || ''" autocomplete="username"
                            hidden />

                        <div class="mb-3">
                            <label class="form-label">舊密碼 <span class="text-danger">*</span></label>
                            <input type="password" class="form-control" v-model="passwordForm.oldPassword" required
                                autocomplete="current-password" />
                        </div>

                        <div class="mb-3">
                            <label class="form-label">新密碼 <span class="text-danger">*</span></label>
                            <input type="password" class="form-control" v-model="passwordForm.newPassword" required
                                autocomplete="new-password" />
                        </div>

                        <div class="mb-3">
                            <label class="form-label">確認新密碼 <span class="text-danger">*</span></label>
                            <input type="password" class="form-control" v-model="passwordForm.confirmPassword" required
                                autocomplete="new-password" />
                            <div v-if="errors.passwordNotMatch" class="text-danger small">兩次輸入的密碼不一致</div>
                        </div>

                        <div class="text-center mt-4">
                            <button type="submit" class="btn btn-dark px-4">更新密碼</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import axiosapi from '@/plugins/axios';
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth';
import { ElMessage } from 'element-plus'

// router
const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

// 頭像預設
const avatarUrl = ref('/src/assets/images/no_image_logo.png');

// tab 狀態
const activeTab = ref('profile');

// 個人檔案
const form = reactive({
    name: '',
    phone: '',
    gender: '不提供',
    birthday: '',
    city: '台北市',
    area: '信義區',
    profilePicture: null
})

// 錯誤提示
const errors = reactive({
    name: false,
    passwordNotMatch: false
})

// 修改密碼表單
const passwordForm = reactive({
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
})

// 撈會員資料
async function fetchProfile() {
    try {
        const res = await axiosapi.get('/api/members/profile')
        auth.profile = res.data

        form.name = res.data.name || ''
        form.phone = res.data.phone || ''
        form.gender = res.data.gender || '不提供'
        form.birthday = res.data.birthday || ''
        if (res.data.address && res.data.address.includes('市')) {
            const [city, area] = res.data.address.split('市')
            form.city = city + '市'
            form.area = area || '信義區'
        }
        if (res.data.profilePicture) {
            avatarUrl.value = "data:image/jpeg;base64," + res.data.profilePicture
            form.profilePicture = res.data.profilePicture
        }
    } catch (err) {
        console.error("載入會員資料失敗", err)
    }
}

// 初始化表單（直接從 auth.profile 填入）
onMounted(() => {
    if (!auth.isAuthed) {
        router.replace({ name: 'Login', query: { redirect: route.fullPath } })
        return
    }

    // 若已有 profile → 填表單
    if (auth.profile) {
        initForm(auth.profile)
    } else if (auth.token) {
        // 有 token 沒 profile → 撈資料
        fetchProfile()
    } else {
        // 沒 token，watch 等 token 載入再撈
        watch(() => auth.token, (token) => {
            if (token) fetchProfile()
        })
    }
})

// 拆出填表單邏輯，避免重複
function initForm(profile) {
    form.name = profile.name || ''
    form.phone = profile.phone || ''
    form.gender = profile.gender || '不提供'
    form.birthday = profile.birthday || ''
    if (profile.address && profile.address.includes('市')) {
        const [city, area] = profile.address.split('市')
        form.city = city + '市'
        form.area = area || '信義區'
    }
    if (profile.profilePicture) {
        avatarUrl.value = "data:image/jpeg;base64," + profile.profilePicture
        form.profilePicture = profile.profilePicture
    }
}

// 更新個人資料
async function submitForm() {
    errors.name = !form.name
    if (errors.name) return

    const request = {
        memberId: auth.profile?.memberId,
        name: form.name,
        phone: form.phone,
        gender: form.gender,
        birthday: form.birthday,
        address: form.city + form.area,
        profilePicture: form.profilePicture
    }

    try {
        await axiosapi.put('/api/members/info', request)
        ElMessage.success('會員資料更新成功！')
        fetchProfile() // 更新完再拉一次最新資料
        // 重新拉一次會員資料 → 確保 Navbar / Profile 同步
    } catch (err) {
        ElMessage.error('更新失敗，請稍後再試')
        console.error(err)
    }
}

// 更新密碼
async function updatePassword() {
    errors.passwordNotMatch = passwordForm.newPassword !== passwordForm.confirmPassword
    if (errors.passwordNotMatch) return

    if (!passwordForm.oldPassword) {
        ElMessage.warning('請輸入舊密碼')
        return
    }

    const request = {
        memberId: auth.profile?.memberId,
        oldPassword: passwordForm.oldPassword,
        password: passwordForm.newPassword
    }
    try {
        await axiosapi.put('/api/members/password', request)
        ElMessage.success('密碼更新成功！')
        passwordForm.oldPassword = ''
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
    } catch (err) {
        ElMessage.error('密碼更新失敗')
        console.error(err)
    }
}

// 上傳大頭貼
function handleUpload(event) {
    const file = event.target.files[0]
    if (file) {
        const reader = new FileReader()
        reader.onload = () => {
            const base64Data = reader.result.split(",")[1]
            form.profilePicture = base64Data
            avatarUrl.value = reader.result // 預覽用
            // memberStore.updateAvatar(base64Data)
        }
        reader.readAsDataURL(file) // 讀檔案 → Base64
    }
}

const isLoading = ref(false);

function navigateWithDelay(routeName) {
    isLoading.value = true;
    setTimeout(() => {
        router.push({ name: routeName });
        isLoading.value = false;
    }, 500); // 可調整延遲時間
}
</script>

<style>
.list-group {
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 0 0 transparent;
}

.list-group-item {
    cursor: pointer;
    transition: all 0.2s ease;
    border: none;
    border-bottom: 1px solid #eee;
}

.list-group-item:last-child {
    border-bottom: none;
}

.list-group-item:hover {
    background-color: #f5f5f5;
    transform: translateX(3px);
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
}

.list-group-item.active,
.list-group-item.router-active {
    background-color: #0d6efd !important;
    color: white;
    font-weight: 600;
    box-shadow: inset 2px 0 0 #084298;
}
</style>
