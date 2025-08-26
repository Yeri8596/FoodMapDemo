<template>
    <form v-if="storeToEdit" @submit.prevent="submitForm">
        <div class="row g-3">
            <div class="col-md-6">
                <label for="editStoreName" class="form-label">店家名稱</label>
                <input id="editStoreName" type="text" class="form-control" v-model="storeToEdit.name" required />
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
                <textarea id="editStoreDesc" class="form-control" rows="2" v-model="storeToEdit.description"></textarea>
            </div>

            <div class="col-12">
                <label for="editStoreAddress" class="form-label">地址</label>
                <input id="editStoreAddress" type="text" class="form-control" v-model="storeToEdit.address" required />
            </div>

            <div class="col-md-6">
                <label for="editStorePhone" class="form-label">電話</label>
                <input id="editStorePhone" type="tel" class="form-control" v-model="storeToEdit.phone" required />
            </div>

            <!-- 公休日：單選下拉 -->
            <div class="col-md-6">
                <label for="editStoreDayOff" class="form-label">公休日（單選）</label>
                <select id="editStoreDayOff" class="form-select" v-model="storeToEdit.dayOff">
                <option v-for="d in dayOptions" :key="d.value" :value="d.label">{{ d.label }}</option>
                </select>
            </div>

            <div class="col-md-6">
                <label for="editStoreOpeningTime" class="form-label">開店時間</label>
                <select id="editStoreOpeningTime" class="form-select" v-model="storeToEdit.openingTime" required>
                <option v-for="time in timeOptions" :key="time" :value="time">{{ time }}</option>
                </select>
            </div>

            <div class="col-md-6">
                <label for="editStoreClosingTime" class="form-label">閉店時間</label>
                <select id="editStoreClosingTime" class="form-select" v-model="storeToEdit.closingTime" required>
                <option v-for="time in timeOptions" :key="time" :value="time">{{ time }}</option>
                </select>
            </div>

            <div class="col-12">
                <label for="editStorePhoto" class="form-label">更新店家照片 (選填)</label>
                <input id="editStorePhoto" type="file" class="form-control" @change="onFileChange" accept="image/*" />
            </div>

            <div class="col-12" v-if="previewUrl">
                <label class="form-label">圖片預覽：</label>
                <div>
                <img :src="previewUrl" alt="預覽圖片" style="max-width:200px; border:1px solid #ddd; border-radius:8px;" />
                </div>
            </div>
        </div>
    </form>
</template>

<script>
export default {
    name: 'EditStoreForm',
    props: {
        categories: { type: Array, required: true },
        initialData: { type: Object, required: true },
    },

emits: ['store-updated'],
    data() {
        return {
        storeToEdit: null,
        photoFile: null,
        previewUrl: null,
        timeOptions: [],
        dayOptions: [
            { label: '星期一', value: '1' },
            { label: '星期二', value: '2' },
            { label: '星期三', value: '3' },
            { label: '星期四', value: '4' },
            { label: '星期五', value: '5' },
            { label: '星期六', value: '6' },
            { label: '星期日', value: '7' },
            { label: '全年無休', value: '8' },
        ],
        };
    },

created() {
        this.initializeForm();
        this.generateTimeOptions();
    },

methods: {
     // 初始化表單
initializeForm() {
    const formattedData = { ...this.initialData };
    
    if (formattedData.openingTime && typeof formattedData.openingTime === 'string') {
        formattedData.openingTime = formattedData.openingTime.substring(0, 5);
    }
    if (formattedData.closingTime && typeof formattedData.closingTime === 'string') {
            formattedData.closingTime = formattedData.closingTime.substring(0, 5);
    }

    this.storeToEdit = formattedData;
    this.previewUrl = this.initialData.photoUrl || null;
    this.photoFile = null;
    
    },

generateTimeOptions() {
    const options = [];
    for (let h = 0; h < 24; h++) {
        const hour = String(h).padStart(2, '0');
        options.push(`${hour}:00`); // ← 修正：用反引號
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
        this.previewUrl = this.initialData.photoUrl || null;
        }
    },

submitForm() {
    const payload = { ...this.storeToEdit };

    const formData = new FormData();
    formData.append('store', new Blob([JSON.stringify(payload)], { type: 'application/json' }));
    if (this.photoFile) formData.append('photo', this.photoFile);
        this.$emit('store-updated', formData);
        },
    },

watch: {
    initialData() {
    this.initializeForm();
        },
    },
};
</script>
