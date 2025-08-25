<template>
    <div class="container my-5">
        <div class="card shadow-lg p-4 form-card">
            <div class="progress-container mb-5">
                <div v-for="n in 3" :key="n" class="progress-step" :class="{ active: step >= n }">
                    <div class="circle">{{ n }}</div>
                    <div class="label">
                        {{ n === 1 ? '註冊帳號' : n === 2 ? '商家資料' : '完成申請' }}
                    </div>
                </div>
                <!-- 背景線 -->
                <div class="progress-line"></div>
                <!-- 動態填充線 -->
                <div class="progress-line-fill" :style="{ width: progressLineWidth }"></div>
            </div>
            <!-- Step 1 -->
            <form v-if="step === 1" @submit.prevent="goToNextStep">
                <h3 class="card-title mb-4 text-center">註冊店家帳號</h3>
                <div class="mb-3">
                    <label for="email" class="form-label">電子郵件 (登入帳號)</label>
                    <input type="email" id="email" v-model="registerForm.email" class="form-control form-input" required
                        autocomplete="username" />
                </div>
                <div class="mb-3">
                    <label for="password" class="form-label">密碼</label>
                    <input type="password" id="password" v-model="registerForm.password" class="form-control form-input"
                        required autocomplete="new-password" />
                </div>
                <div class="text-center mt-4">
                    <button type="submit" class="btn btn-warm btn-lg">下一步</button>
                </div>
            </form>
            <!-- Step 2 -->
            <form v-if="step === 2" @submit.prevent="submitForm">
                <h3 class="card-title mb-4 text-center">填寫店家詳細資料</h3>
                <div class="row g-3">
                    <div class="col-md-6">
                        <label for="storeName" class="form-label">店家名稱</label>
                        <input id="storeName" type="text" class="form-control form-input" v-model="newStore.name"
                            required />
                    </div>
                    <div class="col-md-6">
                        <StoresCategory :categories="categories" v-model="newStore.storeCategoryId" />
                    </div>
                    <div class="col-12">
                        <label for="storeDesc" class="form-label">店家介紹 (選填)</label>
                        <textarea id="storeDesc" class="form-control form-input" rows="3"
                            v-model="newStore.description"></textarea>
                    </div>
                    <div class="col-12">
                        <label for="storeAddress" class="form-label">地址</label>
                        <input id="storeAddress" type="text" class="form-control form-input" v-model="newStore.address"
                            required />
                    </div>
                    <div class="col-md-6">
                        <label for="storePhone" class="form-label">電話</label>
                        <input id="storePhone" type="tel" class="form-control form-input" v-model="newStore.phone"
                            required />
                    </div>
                    <div class="col-md-6">
                        <label for="storeDayOff" class="form-label">公休日 (選填)</label>
                        <select id="storeDayOff" class="form-select form-input" v-model="newStore.dayOff">
                            <option value="無公休">無公休</option>
                            <option v-for="day in weekDays" :key="day" :value="day">{{ day }}</option>
                        </select>
                    </div>
                    <div class="col-md-6">
                        <label for="storeOpeningTime" class="form-label">開店時間</label>
                        <select id="storeOpeningTime" class="form-select form-input" v-model="newStore.openingTime"
                            required>
                            <option v-for="time in timeOptions" :key="time" :value="time">{{ time }}</option>
                        </select>
                    </div>
                    <div class="col-md-6">
                        <label for="storeClosingTime" class="form-label">閉店時間</label>
                        <select id="storeClosingTime" class="form-select form-input" v-model="newStore.closingTime"
                            required>
                            <option v-for="time in timeOptions" :key="time" :value="time">{{ time }}</option>
                        </select>
                    </div>
                    <div class="col-12">
                        <label for="storePhoto" class="form-label">店家照片 (選填)</label>
                        <input id="storePhoto" type="file" class="form-control form-input" @change="onFileChange"
                            accept="image/*" />
                    </div>
                    <div class="col-12 text-center" v-if="previewUrl">
                        <label class="form-label d-block">預覽：</label>
                        <img :src="previewUrl" alt="預覽圖片" class="img-thumbnail preview-img" />
                    </div>
                    <div class="col-12 d-flex justify-content-between mt-4">
                        <button type="button" class="btn btn-warm btn-lg" @click="step = 1">上一步</button>
                        <button type="submit" class="btn btn-warm btn-lg">提交申請</button>
                    </div>
                </div>
            </form>
            <!-- Step 3 -->
            <div v-if="step === 3" class="text-center py-5">
                <i class="bi bi-check-circle-fill text-success" style="font-size: 5rem;"></i>
                <h3 class="card-title my-4">申請已成功送出！</h3>
                <p class="lead">感謝您的申請，我們將迅速完成審核，並透過電子郵件通知您結果。</p>
            </div>
        </div>
    </div>
</template>

<script>
import StoresCategory from "@/components/stores/StoresCategory.vue";
import axios from "@/plugins/axios";
import Swal from 'sweetalert2';

export default {
    name: "StoreOnboarding",
    components: { StoresCategory },
    emits: ["store-added"],
    data() {
        return {
            step: 1,
            registerForm: { email: "", password: "", userType: "STORE" }, //直接固定userType
            selectedCategory: null,
            newStore: {
                name: "",
                description: "",
                address: "",
                phone: "",
                openingTime: "10:00",
                closingTime: "20:00",
                dayOff: "無公休",
                storeCategoryId: null,
                userId: null,
            },
            photoFile: null,
            previewUrl: null,
            timeOptions: [],
            weekDays: ["星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日", "國定假日"],
        };
    },

    computed: {
        progressLineWidth() {
            switch (this.step) {
                case 1: return "0%";
                case 2: return "50%";
                case 3: return "100%";
                default: return "0%";
            }
        }
    },

    created() {
        this.generateTimeOptions();
        this.getCategories();
    },

    methods: {

        async getCategories() {
            try {
                const res = await axios.get("/api/store-categories");
                this.categories = res.data;
            } catch (error) {
                console.error("載入店家類別失敗:", error);
                alert("無法載入店家類別資料，請稍後再試。");
            }
        },

        async goToNextStep() {
            if (!this.registerForm.email || !this.registerForm.password) {
                Swal.fire('提示', '請輸入完整的註冊資料！', 'warning');
                return;
            }
            this.isLoading = true;
            try {

                const apiUrl = "/user/registerPost";
                const response = await axios.post(apiUrl, this.registerForm);
                // 還不知道怎麼取得ID，先這樣
                const newUserId = response.data.userId;
                if (!newUserId) {
                    throw new Error("註冊成功，但未收到使用者 ID！");
                }

                // 將獲取到的 ID，存到 data 中的 newStore 物件裡
                this.newStore.userId = newUserId;
                console.log('註冊成功，獲取到使用者 ID:', this.newStore.userId)
            } catch (error) {
                console.error("註冊失敗:", error);
                Swal.fire({
                    icon: 'error',
                    title: '註冊失敗',
                    text: error.response?.data?.message || '此信箱已被註冊，或請稍後再試。',
                });
            } finally {
                this.isLoading = false;
            }
        },

        generateTimeOptions() {
            const options = [];
            for (let h = 0; h < 24; h++) {
                const hour = String(h).padStart(2, "0");
                options.push(`${hour}:00`);
                options.push(`${hour}:30`);
            }
            this.timeOptions = options;
        },

        onFileChange(event) {
            const file = event.target.files[0];
            if (file) {
                this.photoFile = file;
                this.previewUrl = URL.createObjectURL(file);
            } else {
                this.photoFile = null;
                this.previewUrl = null;
            }
        },

        async submitForm() {
            if (!this.newStore.name || !this.newStore.storeCategoryId || !this.newStore.address || !this.newStore.phone) {
                Swal.fire('提示', '請填寫所有必填欄位！', 'warning');
                return;
            }
            if (!this.newStore.userId) {
                Swal.fire('提示', '尚未取得使用者 ID，請先完成第一步註冊！', 'warning');
                this.step = 1;
                return;
            }

            this.isLoading = true;
            const formData = new FormData();
            formData.append("store", new Blob([JSON.stringify(this.newStore)], { type: "application/json" }));
            if (this.photoFile) formData.append("photo", this.photoFile);
            try {
                const apiUrl = "/api/stores/POST/stores";
                await axios.post(apiUrl, formData, {
                    headers: { 'Content-Type': 'multipart/form-data' },
                });
                this.step = 3;
                this.$emit("store-added");
            } catch (error) {
                console.error("店家資料提交失敗:", error);
                Swal.fire({
                    icon: 'error',
                    title: '提交失敗',
                    text: error.response?.data?.message || '請稍後再試。',
                });
            } finally {
                this.isLoading = false;
            }
        },
    },
};
</script>

<style scoped>
.form-card {
    border-radius: 15px;
    background: linear-gradient(135deg, #fff3e0, #ffe0b2);
    color: #5a3e1b;
}

.card-title {
    font-weight: bold;
    color: #d35400;
}

.form-input {
    border-radius: 10px;
    border: 1px solid #ffb74d;
    transition: all 0.3s;
}

.form-input:focus {
    border-color: #ff9800;
    box-shadow: 0 0 8px rgba(255, 152, 0, 0.3);
}

.btn-warm {
    background-color: #ff9800;
    border: none;
    color: #fff;
    border-radius: 12px;
    padding: 10px 30px;
    transition: all 0.3s;
}

.btn-warm:hover {
    background-color: #fb8c00;
}

.preview-img {
    max-width: 250px;
    border-radius: 12px;
    border: 2px solid #ffb74d;
}

/* ✅ 美化進度條 */
.progress-container {
    position: relative;
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin: 40px 0;
    padding: 0 10px;
}

.progress-step {
    position: relative;
    text-align: center;
    flex: 1;
}

.circle {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    background: #ffe0b2;
    color: #a05a2c;
    font-weight: bold;
    line-height: 40px;
    margin: 0 auto 8px;
    z-index: 2;
    position: relative;
    transition: all 0.3s ease;
}

.progress-step.active .circle {
    background: #ff9800;
    color: #fff;
    box-shadow: 0 0 10px rgba(255, 152, 0, 0.5);
}

.label {
    font-size: 14px;
    font-weight: bold;
    color: #a05a2c;
}

.progress-line {
    position: absolute;
    top: 20px;
    /* 對齊圓點中心 */
    left: 10%;
    width: 80%;
    height: 4px;
    background: #ffe0b2;
    z-index: 1;
    border-radius: 2px;
}

.progress-line-fill {
    position: absolute;
    top: 20px;
    left: 10%;
    height: 4px;
    background: #ff9800;
    z-index: 1;
    border-radius: 2px;
    transition: width 0.4s ease;
}
</style>
