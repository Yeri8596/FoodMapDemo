<template>
    <form @submit.prevent="submitForm">
        <div class="row g-3">
            <div class="col-md-6">
                <label for="storeName" class="form-label">店家名稱</label>
                <input id="storeName" type="text" class="form-control" v-model="newStore.name" required />
            </div>
            <div class="col-md-6">
                <label for="storeCategory" class="form-label">店家類別</label>
                <select id="storeCategory" class="form-select" v-model="newStore.storeCategoryId" required>
                <option :value="null" disabled>請選擇類別...</option>
                <option v-for="category in categories" :key="category.id" :value="category.id">
                    {{ category.name }}
                </option>
                </select>
            </div>
            <div class="col-12">
                <label for="storeDesc" class="form-label">店家介紹</label>
                <textarea id="storeDesc" class="form-control" rows="2" v-model="newStore.description"></textarea>
            </div>
            <div class="col-12">
                    <label for="storeAddress" class="form-label">地址</label>
                    <input id="storeAddress" type="text" class="form-control" v-model="newStore.address" required />
            </div>
            <div class="col-md-6">
                <label for="storePhone" class="form-label">電話</label>
                <input id="storePhone" type="tel" class="form-control" v-model="newStore.phone" required />
            </div>
            <div class="col-md-6">
                <label for="storeDayOff" class="form-label">公休日</label>
                <input id="storeDayOff" type="text" class="form-control" v-model="newStore.dayOff" />
            </div>
            <div class="col-md-6">
                <label for="storeOpeningTime" class="form-label">開店時間</label>
                <select id="storeOpeningTime" class="form-select" v-model="newStore.openingTime" required>
                    <option v-for="time in timeOptions" :key="time" :value="time">
                        {{ time }}
                    </option>
                </select>
            </div>

            <div class="col-md-6">
                <label for="storeOpeningTime" class="form-label">閉店時間</label>
                <select id="storeOpeningTime" class="form-select" v-model="newStore.openingTime" required>
                    <option v-for="time in timeOptions" :key="time" :value="time">
                        {{ time }}
                    </option>
                </select>
            </div>

            <div class="col-12">
                <label for="storePhoto" class="form-label">店家照片</label>
                <input id="storePhoto" type="file" class="form-control" @change="onFileChange" accept="image/*" />
            </div>

            <div class="col-12" v-if="previewUrl">
                <label class="form-label">預覽：</label>
                <img :src="previewUrl" alt="預覽圖片" style="max-width:200px; border:1px solid #ddd; border-radius:8px;" />
            </div>

            </div>
    </form>
</template>

<script>
// 這個檔案的 script 部分完全不需要修改
export default {
    name: 'AddStoreForm',
    props: { categories: { type: Array, required: true, default: () => [] } },
    emits: ['store-added'],
    data() {
        return {
        newStore: {
            name: '',
            description: '',
            address: '',
            phone: '',
            openingTime: '10:00',
            closingTime: '20:00',
            dayOff: '',
            storeCategoryId: null,
        },
            photoFile: null, //存放選中的圖片
            previewUrl: null,//預覽圖片URL
            timeOptions: [],// 用來存放時間選項的陣列
    };
},


created() {// 呼叫方法來產生時間選項
    this.generateTimeOptions();
    },

methods: {
generateTimeOptions() {// [新增] 產生時間選項的方法
    const options = [];
    for (let h = 0; h < 24; h++) {// 迴圈產生 24 小時的選項
        const hour = String(h).padStart(2, '0');// 將小時格式化為兩位數，例如 9 -> "09"
            options.push(`${hour}:00`);// 新增整點和半點的選項
            options.push(`${hour}:30`);
        }
        this.timeOptions = options;
    },

onFileChange(event) {
    const file = event.target.files[0];
    if (file) {
        this.photoFile = file;
        this.previewUrl = URL.createObjectURL(file); // 建立暫時的圖片 URL
    } else {
        this.photoFile = null;
        this.previewUrl = null;
    }
},

submitForm() {
    if (!this.newStore.name || 
        !this.newStore.storeCategoryId ||
        !this.newStore.description ||
        !this.newStore.phone ||
        !this.newStore.address ||
        !this.newStore.openingTime ||
        !this.newStore.closingTime ||
        !this.newStore.dayOff
    ) {
        alert('請完整填寫以上資訊，每格不得為空！');
        return;
    }

    const formData = new FormData();
        formData.append("store", new Blob([JSON.stringify(this.newStore)], { type: "application/json" }));
        if (this.photoFile) {
            formData.append("photo", this.photoFile);
        }

        // 把 FormData emit 出去
        this.$emit("store-added", formData);
        },
    },
};
</script>