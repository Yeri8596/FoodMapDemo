<template>
    <div class="container py-5">
        <div class="row">
            <!-- 左側欄 -->
            <div class="col-md-3">
                <div class="text-center mb-3">
                    <img :src="avatarUrl" class="rounded-circle" width="80" height="80" />
                    <div class="mt-2 fw-bold">{{ form.realName || '未命名' }}</div>
                    <!-- <div class="text-muted small">{{ form.phone || '尚未設定電話' }}</div> -->
                </div>

                <ul class="list-group">
                    <li class="list-group-item" :class="{ active: activeTab === 'profile' }"
                        @click="activeTab = 'profile'">
                        個人檔案</li>
                    <li class="list-group-item" :class="{ active: activeTab === 'account' }"
                        @click="activeTab = 'account'">
                        帳號管理</li>
                    <li class="list-group-item">付款方式</li>
                    <li class="list-group-item">常用地址</li>
                    <li class="list-group-item">我的載具</li>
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
                            <label class="form-label">真實姓名 <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" v-model="form.realName"
                                :class="{ 'is-invalid': errors.realName }" />
                            <div class="invalid-feedback" v-if="errors.realName">真實姓名為必填</div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">手機號碼 <span class="text-danger">*</span></label>
                            <input type="tel" class="form-control" v-model="form.phone" />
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
                            <input type="date" class="form-control" v-model="form.birthday" />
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
                        <div class="mb-3">
                            <label class="form-label">新密碼 <span class="text-danger">*</span></label>
                            <input type="password" class="form-control" v-model="passwordForm.newPassword" required />
                        </div>

                        <div class="mb-3">
                            <label class="form-label">確認新密碼 <span class="text-danger">*</span></label>
                            <input type="password" class="form-control" v-model="passwordForm.confirmPassword"
                                required />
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
import { ref, reactive, onMounted ,computed} from 'vue'
// import axios from 'axios'
import axiosapi from '@/plugins/axios';
import { useMemberStore } from '@/stores/member'
// import { useAuthStore } from '@/stores/auth';
import { useRouter, useRoute } from 'vue-router'

const avatarUrl = ref('/src/assets/images/no_image_logo.png');
// const memberId = 1;// 之後 JWT 換掉
const memberStore = useMemberStore();


//取得MemberId //還在調整中
// const auth = useAuthStore()

// const memberId = computed(() => {
//     const p = auth.jwtPayload
//     if (!p) return auth.userId || ''
//     if (p.userId != null) return String(p.userId)
//     if (typeof p.sub === 'string') {
//     try { return String(JSON.parse(p.sub).userId ?? '') } catch {}
//     }
//     return auth.userId || ''
// })




// tab 狀態
const activeTab = ref('profile')

// 個人檔案
const form = reactive({
    realName: '',
    phone: '',
    gender: '不提供',
    birthday: '',
    city: '台北市',
    area: '信義區',
    profilePicture: null
})

// 錯誤提示
const errors = reactive({
    realName: false,
    passwordNotMatch: false
})

// 修改密碼表單
const passwordForm = reactive({
    newPassword: '',
    confirmPassword: ''
})

onMounted(async () => {
    if (!memberId.value) {
    router.replace({
      name: 'Login',                         // 確保路由表有 name: 'Login'
      query: { redirect: route.fullPath }    // 登入後導回
    }) 
    }
    try {
        const res = await axiosapi.get(`http://localhost:8080/api/members/${memberId.value}`)
        const data = res.data
        form.realName = data.name
        form.phone = data.phone
        form.gender = data.gender || '不提供'
        form.birthday = data.birthday
        if (data.address && data.address.includes('市')) {
            const [city, area] = data.address.split('市')
            form.city = city + '市'
            form.area = area || '信義區'
        }

        // 如果後端有回傳大頭貼，就組成 Base64 圖片顯示
        if (data.profilePicture) {
            avatarUrl.value = "data:image/jpeg;base64," + data.profilePicture
            form.profilePicture = data.profilePicture
        }
    } catch (err) {
        console.error('載入會員資料失敗', err)
    }
})

// 更新個人資料
async function submitForm() {
    errors.realName = !form.realName
    if (errors.realName) return

    const request = {
        memberId: memberId,
        name: form.realName,
        phone: form.phone,
        gender: form.gender,
        birthday: form.birthday,
        address: form.city + form.area,
        profilePicture: form.profilePicture
    }

    try {
        await axios.put('http://localhost:8080/api/members/info', request)

        // 儲存成功後，再更新 Pinia → Navbar 才同步
        if (form.profilePicture) {
            memberStore.updateAvatar(form.profilePicture)
        }

        alert('會員資料更新成功！')
    } catch (err) {
        alert('更新失敗')
        console.error(err)
    }
}

// 更新密碼
async function updatePassword() {
    errors.passwordNotMatch = passwordForm.newPassword !== passwordForm.confirmPassword
    if (errors.passwordNotMatch) return

    const request = {
        memberId: memberId,
        password: passwordForm.newPassword
    }

    try {
        await axios.put('http://localhost:8080/api/members/password', request)
        alert('密碼更新成功！')
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
    } catch (err) {
        alert('密碼更新失敗')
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
</script>

<style></style>
