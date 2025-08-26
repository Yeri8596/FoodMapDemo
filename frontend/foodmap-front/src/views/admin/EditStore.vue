<template>
    <div class="container my-4">
        <h3 class="mb-3">編輯店家資料</h3>
        <div v-if="isLoading" class="text-muted">資料載入中…</div>
        <form v-else-if="storeToEdit" @submit.prevent="submitForm" class="card shadow-sm p-4">
            <div class="row g-3">
                <div class="col-md-6">
                    <label for="editStoreName" class="form-label">店家名稱</label>
                    <input id="editStoreName" type="text" class="form-control" v-model.trim="storeToEdit.name" required />
                </div>

                <div class="col-md-6">
                    <label for="editStoreCategory" class="form-label">店家類別</label>
                    <select id="editStoreCategory" class="form-select" v-model="storeToEdit.storeCategoryId" required>
                        <option v-for="category in categories" :key="category.id" :value="category.id">
                        {{ category.name }}
                        </option>
                    </select>
                </div>

                <div class="col-12">
                    <label for="editStoreDesc" class="form-label">店家介紹</label>
                    <textarea id="editStoreDesc" class="form-control" rows="3" v-model.trim="storeToEdit.description"></textarea>
                </div>

                <div class="col-md-8">
                    <label for="editStoreAddress" class="form-label">地址</label>
                    <input id="editStoreAddress" type="text" class="form-control" v-model.trim="storeToEdit.address" required />
                </div>

                <div class="col-md-4">
                    <label for="editStorePhone" class="form-label">電話</label>
                    <input id="editStorePhone" type="tel" class="form-control" v-model.trim="storeToEdit.phone" required />
                </div>

                <div class="col-md-6">
                    <label for="editStoreDayOff" class="form-label">公休日</label>
                    <select id="editStoreDayOff" class="form-select" v-model="storeToEdit.dayOff">
                        <option value="全年無休">全年無休</option>
                        <option v-for="d in weekdays" :key="d.value" :value="d.label">{{ d.label }}</option>
                    </select>
                </div>

                <div class="col-md-6"></div>

                <div class="col-md-6">
                    <label for="editStoreOpeningTime" class="form-label">開店時間</label>
                    <select id="editStoreOpeningTime" class="form-select" v-model="storeToEdit.openingTime" required>
                        <option v-for="time in timeOptions" :key="'o-' + time" :value="time">{{ time }}</option>
                    </select>
                </div>

                <div class="col-md-6">
                    <label for="editStoreClosingTime" class="form-label">閉店時間</label>
                    <select id="editStoreClosingTime" class="form-select" v-model="storeToEdit.closingTime" required>
                        <option v-for="time in timeOptions" :key="'c-' + time" :value="time">{{ time }}</option>
                    </select>
                </div>

                <div class="col-12">
                    <label for="editStorePhoto" class="form-label">更新店家照片（選填）</label>
                    <input id="editStorePhoto" type="file" class="form-control" @change="onFileChange" accept="image/*" />
                    <div class="form-text">若不選擇新圖片，將保留原圖。</div>
                </div>

                <div class="col-12" v-if="previewUrl">
                    <label class="form-label">圖片預覽：</label>
                    <div>
                        <img
                        :src="previewUrl"
                        alt="預覽圖片"
                        style="max-width:220px; border:1px solid #ddd; border-radius:8px;"
                        />
                    </div>
                </div>

                <div class="col-12 d-flex justify-content-end gap-2 mt-2">
                    <button type="button" class="btn btn-outline-secondary" :disabled="isSubmitting" @click="resetForm">還原</button>
                    <button type="submit" class="btn btn-primary" :disabled="isSubmitting">
                        <span v-if="isSubmitting" class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
                        儲存變更
                    </button>
                </div>
            </div>
        </form>
        <div v-else class="text-muted">無法載入店家資料</div>
    </div>
</template>

<script>
import axios from '@/plugins/axios';
import Swal from 'sweetalert2';
// 若需樣式自行引入：import 'sweetalert2/dist/sweetalert2.min.css';

export default {
    name: 'EditStorePage',
    data() {
        return {
        GET_STORE_URL: '/api/stores/GET/admin/stores',
        GET_CATEGORIES_URL: '/api/store-categories',
        PUT_STORE_URL: '/api/stores/PUT/store',

        isLoading: true,
        isSubmitting: false,

        storeToEdit: null,
        originalData: null,
        categories: [],

        photoFile: null,
        previewUrl: null,

        timeOptions: [],
        weekdays: [
            { label: '星期一', value: '1' },
            { label: '星期二', value: '2' },
            { label: '星期三', value: '3' },
            { label: '星期四', value: '4' },
            { label: '星期五', value: '5' },
            { label: '星期六', value: '6' },
            { label: '星期日', value: '7' },
        ],
        };
    },
    async created() {
        try {
        this.generateTimeOptions();
        await Promise.all([this.fetchStore(), this.fetchCategories()]);
        } catch (err) {
        Swal.fire({
            icon: 'error',
            title: '載入資料失敗',
            text: err?.response?.data?.message || err?.message || '請稍後再試',
        });
        } finally {
        this.isLoading = false;
        }
    },
    methods: {
        async fetchStore() {
        const { data } = await axios.get(this.GET_STORE_URL);
        if (!data || typeof data !== 'object') throw new Error('店家資料格式不正確');

        const formatted = { ...data };

        // 後端 HH:mm:ss -> 前端 HH:mm
        const toHHmm = (t) => (typeof t === 'string' && t.length >= 5 ? t.substring(0, 5) : t);
        formatted.openingTime = toHHmm(formatted.openingTime);
        formatted.closingTime = toHHmm(formatted.closingTime);

        const rawUrl = typeof data.photoUrl === 'string' ? data.photoUrl.trim() : '';
        this.previewUrl = rawUrl.length > 0 ? rawUrl : null;

        this.storeToEdit = formatted;
        this.originalData = JSON.parse(JSON.stringify(formatted));
        this.photoFile = null;
        },

        async fetchCategories() {
        const { data } = await axios.get(this.GET_CATEGORIES_URL);
        this.categories = Array.isArray(data) ? data : [];
        },

        resetForm() {
        if (!this.originalData) return;
        this.storeToEdit = JSON.parse(JSON.stringify(this.originalData));
        const rawUrl = typeof this.originalData.photoUrl === 'string' ? this.originalData.photoUrl.trim() : '';
        this.previewUrl = rawUrl.length > 0 ? rawUrl : this.previewUrl;
        this.photoFile = null;
        Swal.fire({
            icon: 'info',
            title: '已還原',
            timer: 900,
            showConfirmButton: false,
        });
        },

        generateTimeOptions() {
        const options = [];
        for (let h = 0; h < 24; h++) {
            const hour = String(h).padStart(2, '0');
            options.push(`${hour}:00`);
            options.push(`${hour}:30`);
        }
        this.timeOptions = options;
        },

        onFileChange(e) {
        const file = e.target.files[0];
        if (!file) {
            this.photoFile = null;
            return;
        }
        const maxSize = 5 * 1024 * 1024;
        if (file.size > maxSize) {
            this.photoFile = null;
            e.target.value = '';
            Swal.fire({
            icon: 'warning',
            title: '圖片過大',
            text: '圖片大小不得超過 5MB',
            });
            return;
        }
        this.photoFile = file;
        this.previewUrl = URL.createObjectURL(file);
        },

        // 全量送出
        async submitForm() {
        try {
            this.isSubmitting = true;

            // 基礎檢查
            if (this.storeToEdit.openingTime && this.storeToEdit.closingTime) {
            const toNum = (t) => Number(t.replace(':', ''));
            if (toNum(this.storeToEdit.closingTime) <= toNum(this.storeToEdit.openingTime)) {
                Swal.fire({
                icon: 'error',
                title: '無法儲存',
                text: '閉店時間不可早於或等於開店時間',
                });
                return;
            }
            }

            const normalizeTime = (t) => (t && t.length === 5 ? `${t}:00` : t);

            // 以 originalData 當底，覆蓋畫面上的值（確保欄位完整）
            const fullPayload = {
            ...this.originalData,
            ...this.storeToEdit,
            openingTime: normalizeTime(this.storeToEdit.openingTime),
            closingTime: normalizeTime(this.storeToEdit.closingTime),
            id: this.storeToEdit.id ?? this.originalData.id,
            storeCategoryId: this.storeToEdit.storeCategoryId ?? this.originalData.storeCategoryId,
            dayOff: this.storeToEdit.dayOff ?? this.originalData.dayOff ?? '無',
            };

            const formData = new FormData();
            formData.append('store', new Blob([JSON.stringify(fullPayload)], { type: 'application/json' }));
            if (this.photoFile) formData.append('photo', this.photoFile);

            const { data } = await axios.put(this.PUT_STORE_URL, formData, {
            headers: { 'Content-Type': 'multipart/form-data' },
            });

            // 成功提示
            Swal.fire({
            icon: 'success',
            title: '已成功更新店家資料！',
            timer: 1200,
            showConfirmButton: false,
            });

            // —— 修正：把回傳時間再裁成 HH:mm，避免 select 顯示空白 ——
            if (data && typeof data === 'object') {
            const toHHmm = (t) => (typeof t === 'string' && t.length >= 5 ? t.substring(0, 5) : t);
            const merged = { ...this.storeToEdit, ...data };
            merged.openingTime = toHHmm(merged.openingTime);
            merged.closingTime = toHHmm(merged.closingTime);
            this.storeToEdit = merged;
            this.originalData = JSON.parse(JSON.stringify(merged));

            const newUrl = typeof data.photoUrl === 'string' ? data.photoUrl.trim() : '';
            if (newUrl.length > 0) this.previewUrl = newUrl;
            }

            this.$emit('store-updated', data || this.storeToEdit);
        } catch (err) {
            Swal.fire({
            icon: 'error',
            title: '更新失敗',
            text: err?.response?.data?.message || err?.message || '請稍後再試',
            });
        } finally {
            this.isSubmitting = false;
        }
        },
    },
    };
</script>

<style scoped>
.gap-3 { gap: .75rem; }
</style>
