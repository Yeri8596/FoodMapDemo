<template>
    <form @submit.prevent="submitForm">
        <div class="row g-3">
        <div class="col-md-7">
            <label for="productName" class="form-label">菜單名稱</label>
            <input id="productName" type="text" class="form-control" v-model="newProduct.name" required />
        </div>

        <div class="col-md-5">
            <label for="productPrice" class="form-label">價格</label>
            <div class="input-group">
            <span class="input-group-text">$</span>
            <input id="productPrice" type="number" class="form-control" v-model.number="newProduct.price" required />
            </div>
        </div>

        <div class="col-md-12">
            <label for="productCategory" class="form-label">商品分類</label>
            <select id="productCategory" class="form-select" v-model="newProduct.productCategoryId" required>
            <option :value="null" disabled>請選擇分類...</option>
            <option v-for="category in categories" :key="category.id" :value="category.id">
                {{ category.name }}
            </option>
            </select>
        </div>

        <div class="col-12">
            <label for="productDesc" class="form-label">商品描述 (選填)</label>
            <textarea id="productDesc" class="form-control" rows="3" v-model="newProduct.description"></textarea>
        </div>

        <div class="col-12">
            <label for="productImage" class="form-label">商品圖片 (選填)</label>
            <input id="productImage" type="file" class="form-control" @change="onFileChange" accept="image/*" />
        </div>

        <div class="col-12" v-if="previewUrl">
            <label class="form-label">預覽：</label>
            <div>
            <img :src="previewUrl" alt="預覽圖片" style="max-width:200px; border:1px solid #ddd; border-radius:8px;" />
            </div>
        </div>

        </div>
    </form>
</template>

<script>
export default {
    name: 'AddProductForm',
    props: {
        // 從父元件接收「商品分類」列表
        categories: {
        type: Array,
        required: true,
        default: () => [],
        }
    },
    emits: ['product-added'],
    data() {
        return {
        // 表單自己的內部狀態
        newProduct: {
            name: '',
            description: '',
            price: null,
            productCategoryId: null,
            available: true, // 預設為上架
        },
        imageFile: null,   // 存放選中的圖片檔案
        previewUrl: null,  // 預覽圖片的 URL
        };
    },
    methods: {
        onFileChange(event) {
        const file = event.target.files[0];
        if (file) {
            this.imageFile = file;
            this.previewUrl = URL.createObjectURL(file);
        } else {
            this.imageFile = null;
            this.previewUrl = null;
        }
        },
        submitForm() {
        if (!this.newProduct.name || !this.newProduct.price || !this.newProduct.productCategoryId) {
            alert('請填寫名稱、價格和分類！');
            return;
        }
        
        // 使用 FormData 來打包資料，因為包含圖片
        const formData = new FormData();
        formData.append("product", new Blob([JSON.stringify(this.newProduct)], { type: "application/json" }));
        if (this.imageFile) {
            formData.append("image", this.imageFile);
        }

        // 發出事件，將打包好的 FormData 傳遞出去
        this.$emit('product-added', formData);
        },
    },
};
</script>