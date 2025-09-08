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

                    <!-- 檢視模式 -->
                    <div v-if="!isEditing">

                        <!-- 頭像 (僅顯示，不可更換) -->
                        <div class="text-center mb-4">
                            <div class="rounded-circle d-inline-flex align-items-center justify-content-center overflow-hidden"
                                style="width: 80px; height: 80px; background-color: #f0f0f0;">
                                <img v-if="avatarUrl" :src="avatarUrl" class="w-100 h-100" style="object-fit: cover;" />
                            </div>
                        </div>

                        <!-- 文字資料 -->
                        <p><strong>姓名：</strong>{{ form.name }}</p>
                        <p><strong>手機號碼：</strong>{{ form.phone }}</p>
                        <p><strong>性別：</strong>{{ form.gender }}</p>
                        <p><strong>生日：</strong>{{ form.birthday }}</p>
                        <p><strong>地址：</strong>{{ form.address }}</p>

                        <div class="text-center mt-3">
                            <el-button class="edit-btn" @click="isEditing = true">
                                編輯資料
                            </el-button>
                        </div>
                    </div>

                    <!-- 編輯模式 -->
                    <div v-else>

                        <!-- 頭像（可更換） -->
                        <div class="text-center mb-4">
                            <div class="rounded-circle d-inline-flex align-items-center justify-content-center overflow-hidden"
                                style="width: 100px; height: 100px; background-color: #f0f0f0; position: relative;">
                                <img v-if="avatarUrl" :src="avatarUrl" class="w-100 h-100" style="object-fit: cover;" />
                                <!-- 上傳檔案輸入框 -->
                                <input type="file" accept="image/*" @change="handleUpload"
                                    style="position: absolute; inset: 0; opacity: 0; cursor: pointer; z-index: 2;" />
                            </div>
                            <small class="text-muted d-block mt-2">點擊圖片即可更換頭像</small>
                        </div>

                        <!-- 表單（兩欄排版） -->
                        <el-form label-position="top" class="edit-form">
                            <div class="row">
                                <div class="col-md-6">
                                    <el-form-item label="姓名">
                                        <el-input v-model="form.name"></el-input>
                                    </el-form-item>
                                </div>
                                <div class="col-md-6">
                                    <el-form-item label="手機號碼">
                                        <el-input v-model="form.phone"></el-input>
                                    </el-form-item>
                                </div>
                            </div>

                            <div class="row">
                                <div class="col-md-6">
                                    <el-form-item label="性別">
                                        <el-radio-group v-model="form.gender">
                                            <el-radio label="女">女</el-radio>
                                            <el-radio label="男">男</el-radio>
                                            <el-radio label="不提供">不提供</el-radio>
                                        </el-radio-group>
                                    </el-form-item>
                                </div>
                                <div class="col-md-6">
                                    <el-form-item label="生日">
                                        <el-date-picker v-model="form.birthday" type="date" placeholder="選擇日期"
                                            style="width: 100%" />
                                    </el-form-item>
                                </div>
                            </div>

                            <el-form-item label="地址">
                                <el-input v-model="form.address" placeholder="請輸入完整地址"></el-input>
                            </el-form-item>
                        </el-form>

                        <!-- 按鈕 -->
                        <div class="text-center mt-4">
                            <el-button class="save-btn" @click="submitForm">儲存</el-button>
                            <el-button class="cancel-btn" @click="cancelEdit">取消</el-button>
                        </div>
                    </div>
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
                            <button type="submit" class="password-btn">更新密碼</button>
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

const isEditing = ref(false)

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
    address: '',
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
        form.address = res.data.address || ''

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
    form.address = profile.address || ''

    if (profile.profilePicture) {
        avatarUrl.value = "data:image/jpeg;base64," + profile.profilePicture
        form.profilePicture = profile.profilePicture
    }
}

// 更新個人資料
async function submitForm() {
    errors.name = !form.name
    if (errors.name) return

    // 檢查是否有變更
    const hasChanged =
        form.name !== auth.profile?.name ||
        form.phone !== auth.profile?.phone ||
        form.gender !== auth.profile?.gender ||
        form.birthday !== auth.profile?.birthday ||
        form.address !== auth.profile?.address ||
        form.profilePicture !== auth.profile?.profilePicture

    if (!hasChanged) {
        ElMessage.warning('請至少修改一項資料再送出')
        return
    }

    const request = {
        memberId: auth.profile?.memberId,
        name: form.name,
        phone: form.phone,
        gender: form.gender,
        birthday: form.birthday,
        address: form.address,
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

function cancelEdit() {
    // 還原表單為原始資料
    if (auth.profile) {
        initForm(auth.profile)
    }
    isEditing.value = false
}

</script>

<style scoped>
/* 背景加漸層 */
.container.py-5 {
    background: linear-gradient(135deg, #fdfcfb, #e2d1c3);
    border-radius: 16px;
    padding: 40px;
}

/* 左側側邊欄 */
.list-group {
    border-radius: 12px;
    overflow: hidden;
    background: #fff;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.list-group-item {
    cursor: pointer;
    border: none;
    padding: 14px 18px;
    font-size: 0.95rem;
    transition: all 0.25s ease;
}

.list-group-item:not(.active):hover {
    background-color: #f9f9f9;
    transform: translateX(4px);
}

.list-group-item.active,
.list-group-item.router-active {
    background: linear-gradient(90deg, #0d6efd, #0a58ca);
    color: #fff;
    font-weight: 600;
    box-shadow: inset 4px 0 0 #084298;
}

/* 右側卡片 */
.card {
    border: none;
    border-radius: 16px;
    background: #fff;
    box-shadow: 0 6px 18px rgba(0, 0, 0, 0.1);
    padding: 24px;
    transition: all 0.3s ease;
}

.card:hover {
    transform: translateY(-3px);
    box-shadow: 0 8px 22px rgba(0, 0, 0, 0.15);
}

/* 標題 */
.card h5 {
    font-weight: 700;
    color: #5c3d2e;
    padding-bottom: 8px;
    margin-bottom: 20px;
    border-bottom: 2px solid #eee;
}

/* 檢視模式排版 */
.card p {
    margin: 8px 0;
    font-size: 0.95rem;
    color: #333;
    padding: 6px 12px;
    border-radius: 6px;
    background: #fafafa;
    border: 1px solid #f0f0f0;
}

/* 表單欄位 */
.form-label {
    font-weight: 600;
    color: #444;
    margin-bottom: 6px;
}

.form-control,
.form-select {
    border-radius: 8px;
    padding: 10px 12px;
    font-size: 0.9rem;
}

.form-control:focus,
.form-select:focus {
    border-color: #0d6efd;
    box-shadow: 0 0 0 0.15rem rgba(13, 110, 253, 0.25);
}

/* 頭像樣式 */
.text-center .rounded-circle {
    border: 3px solid #ddd;
    transition: all 0.25s ease;
}

.text-center .rounded-circle:hover {
    border-color: #0d6efd;
    transform: scale(1.05);
}

.edit-form .row {
    margin-bottom: 15px;
}

.edit-form .el-form-item {
    margin-bottom: 0;
}

/* 編輯按鈕美化 */
.edit-btn {
    background: linear-gradient(90deg, #8b5e3c, #5c3d2e) !important;
    border: none !important;
    color: #fff !important;
    font-weight: 600;
    border-radius: 20px !important;
    padding: 6px 20px !important;
    transition: all 0.3s ease;
    display: inline-flex;
    align-items: center;
    gap: 6px;
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.edit-btn:hover {
    background: linear-gradient(90deg, #6f4530, #3e2723) !important;
    transform: translateY(-2px);
    box-shadow: 0 6px 12px rgba(0, 0, 0, 0.2);
}

/* 儲存按鈕 - 綠色漸層 */
.save-btn {
    background: linear-gradient(90deg, #8b5e3c, #5c3d2e) !important;
    border: none !important;
    color: #fff !important;
    font-weight: 600;
    border-radius: 20px !important;
    padding: 6px 20px !important;
    transition: all 0.3s ease;
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.save-btn:hover {
    background: linear-gradient(90deg, #6f4530, #3e2723) !important;
    transform: translateY(-2px);
    box-shadow: 0 6px 12px rgba(0, 0, 0, 0.2);
}

/* 取消按鈕 - 灰色 */
.cancel-btn {
    background: #ede9e4 !important;
    border: none !important;
    color: #5c3d2e !important;
    font-weight: 600;
    border-radius: 20px !important;
    padding: 6px 20px !important;
    transition: all 0.3s ease;
}

.cancel-btn:hover {
    background: #d6cfc9 !important;
    transform: translateY(-2px);
}

/* 更新密碼按鈕 - 紫色漸層 */
.password-btn {
    background: linear-gradient(90deg, #5c3d2e, #3e2723) !important;
    border: none !important;
    color: #fff !important;
    font-weight: 600;
    border-radius: 20px !important;
    padding: 8px 24px !important;
    transition: all 0.3s ease;
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.password-btn:hover {
    background: linear-gradient(90deg, #3e2723, #2a1b15) !important;
    transform: translateY(-2px);
    box-shadow: 0 6px 12px rgba(0, 0, 0, 0.25);
}
</style>
