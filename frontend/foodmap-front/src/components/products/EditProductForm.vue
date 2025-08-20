<template>
    <form v-if="productToEdit" @submit.prevent="submitForm">
        <div class="row g-3">
        <div class="col-12">
            <label class="form-label">所屬店家</label>
            <input type="text" class="form-control" :value="initialData.storesName" readonly disabled />
        </div>

        <div class="col-md-8">
            <label for="editProductName" class="form-label">菜單名稱</label>
            <input id="editProductName" type="text" class="form-control" v-model="productToEdit.name" required />
        </div>
        
        <div class="col-md-4">
            <label for="editProductCategory" class="form-label">菜單類別</label>
            <select id="editProductCategory" class="form-select" v-model="productToEdit.productCategoryId" required>
            <option v-for="category in categories" :key="category.id" :value="category.id">
                {{ category.name }}
            </option>
            </select>
        </div>
        
        <div class="col-md-6">
            <label for="editProductPrice" class="form-label">價格</label>
            <div class="input-group">
            <span class="input-group-text">$</span>
            <input
                id="editProductPrice"
                type="number"
                class="form-control"
                v-model.number="productToEdit.price"
                required
            />
            </div>
        </div>

        <div class="col-md-6 d-flex align-items-end">
            <div class="form-check form-switch">
            <input class="form-check-input" type="checkbox" role="switch" id="editProductAvailable" v-model="productToEdit.available">
            <label class="form-check-label" for="editProductAvailable">是否上架</label>
            </div>
        </div>
        
        <div class="col-12">
            <label for="editProductDesc" class="form-label">菜單描述</label>
            <textarea id="editProductDesc" class="form-control" rows="3" v-model="productToEdit.description"></textarea>
        </div>

        <div class="col-12">
            <label for="editProductPhoto" class="form-label">更新產品照片 (選填)</label>
            <input id="editProductPhoto" type="file" class="form-control" @change="onFileChange" accept="image/*" />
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
    name: 'EditProductForm',
    props: {
        categories: { type: Array, required: true },
        initialData: { type: Object, required: true }, // 接收要編輯的產品原始資料
    },
    emits: ['product-updated'],
    data() {
        return {
        // 建立一個 initialData 的本地副本 (copy)
        productToEdit: null, 
        photoFile: null,   // 存放使用者新選擇的圖片檔案
        previewUrl: null,  // 存放預覽圖片的 URL
        };
    },
    created() {
        this.initializeForm();
    },
    methods: {
        // 初始化表單的方法
        initializeForm() {
        // 建立一個原始資料的「淺拷貝 (shallow copy)」
        this.productToEdit = { ...this.initialData };

        // 根據原始資料中的 photoUrl，設定預覽圖片
        this.previewUrl = this.initialData.imageUrl || null;
        this.photoFile = null; // 清空上次選擇的檔案
        },
    onFileChange(event) {
        const file = event.target.files[0];
        if (file) {
            this.photoFile = file;
            this.previewUrl = URL.createObjectURL(file);
        } else {
            this.photoFile = null;
            this.previewUrl = this.initialData.imageUrl || null;
        }
        },
        submitForm() {
        const formData = new FormData();
        
        // 我們傳送 productToEdit 這個本地副本，它包含了所有（無論是否修改過的）欄位
        formData.append("product", new Blob([JSON.stringify(this.productToEdit)], { type: "application/json" }));

        // 如果使用者有選擇「新的」照片檔案，才加入 FormData
        if (this.photoFile) {
            formData.append("image", this.photoFile);
        }

        // 發出事件，將打包好的 FormData 傳回給父元件
        this.$emit("product-updated", formData);
        },
    },
    // 使用 watch 來監聽 prop 的變化，確保表單資料會更新
    watch: {
        initialData() {
        this.initializeForm();
        }
    }
};
</script>