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

        <div class="col-md-6">
            <label for="editStoreDayOff" class="form-label">公休日</label>
            <input id="editStoreDayOff" type="text" class="form-control" v-model="storeToEdit.dayOff" />
        </div>

        <div class="col-md-6">
            <label for="editStoreOpeningTime" class="form-label">開店時間</label>
            <select id="editStoreOpeningTime" class="form-select" v-model="storeToEdit.openingTime" required>
            <option v-for="time in timeOptions" :key="time" :value="time">
                {{ time }}
            </option>
            </select>
        </div>

        <div class="col-md-6">
            <label for="editStoreClosingTime" class="form-label">閉店時間</label>
            <select id="editStoreClosingTime" class="form-select" v-model="storeToEdit.closingTime" required>
            <option v-for="time in timeOptions" :key="time" :value="time">
                {{ time }}
            </option>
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
        // 接收所有可選的類別，用於下拉選單
        categories: { type: Array, required: true },
        // 接收從父元件傳來的、要編輯的店家「原始資料」
        initialData: { type: Object, required: true },
    },
    emits: ['store-updated'],
    data() {
        return {
        // 關鍵：建立一個 initialData 的本地副本 (copy)
        // 之後的所有修改都只會在這個副本上進行，不會影響到父元件的原始資料
        storeToEdit: null, 
        photoFile: null,   // 存放使用者新選擇的圖片檔案
        previewUrl: null,  // 存放預覽圖片的 URL
        timeOptions: [],
        };
    },
    created() {
        // 當元件一建立，就呼叫方法來初始化表單
        this.initializeForm();
        this.generateTimeOptions();
    },
    methods: {
        // 初始化表單
        initializeForm() {
        const formattedData = { ...this.initialData };

            // 檢查 openingTime 是否存在，如果存在就格式化它
            if (formattedData.openingTime && typeof formattedData.openingTime === 'string') {
                // "10:00:00" -> "10:00"
                formattedData.openingTime = formattedData.openingTime.substring(0, 5);
            }

            // 檢查 closingTime 是否存在，如果存在就格式化它
            if (formattedData.closingTime && typeof formattedData.closingTime === 'string') {
                formattedData.closingTime = formattedData.closingTime.substring(0, 5);
            }

            // 將格式化後的資料賦值給表單
            this.storeToEdit = formattedData;
            // 設定預覽圖片
            this.previewUrl = this.initialData.photoUrl || null;
            this.photoFile = null;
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

        onFileChange(event) {
        const file = event.target.files[0];
        if (file) {
            this.photoFile = file;
            this.previewUrl = URL.createObjectURL(file);
        } else {
            // 如果使用者取消選擇，可以選擇還原成原始圖片或清空
            this.photoFile = null;
            this.previewUrl = this.initialData.photoUrl || null;
        }
    },

        submitForm() {
        // 準備要發送出去的資料
        const formData = new FormData();
        
        // 將文字資料轉換為 JSON Blob 並加入 FormData
        // 我們傳送 storeToEdit 這個本地副本，它包含了所有（無論是否修改過的）欄位
        formData.append("store", new Blob([JSON.stringify(this.storeToEdit)], { type: "application/json" }));

        // 如果使用者有選擇「新的」照片檔案，才加入 FormData
        if (this.photoFile) {
            formData.append("photo", this.photoFile);
        }

        // 發出事件，將打包好的 FormData 傳回給父元件
        this.$emit("store-updated", formData);
        },
    },
    // [重要] 使用 watch 來監聽 prop 的變化
    // 這確保了當使用者先點擊「編輯A店家」，關閉後，再點擊「編輯B店家」時，
    // 表單的內容會正確地從 A 更新為 B。
    watch: {
        initialData() {
        this.initializeForm();
        }
    }
};
</script>