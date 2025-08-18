<template>
    <div class="container my-5">
        <div class="d-flex align-items-center mb-4">
            <i class="bi bi-card-checklist me-3" style="font-size: 2.5rem; color: var(--bs-primary);"></i>
            <h1 class="h2 mb-0">店家管理</h1>
        </div>
        <div class="mt-5"></div>
    </div>
    
    <div class="mt-5">
        <div class="d-flex align-items-center mb-3">
            <i class="bi bi-table me-2" style="font-size: 1.5rem; color: var(--bs-secondary);"></i>
            <h3 class="h4 mb-0">現有店家列表</h3>
            <button style="margin: 50px;" class="btn btn-primary btn-lg" @click="openAddStoreModal">
                <i class="bi bi-plus-lg me-2"></i> 新增店家
            </button>
        </div>
            <Modal :show="isModalVisible" @close="closeAddStoreModal">
                <template #header>
                    <h5 class="modal-title">
                        <i class="bi bi-shop-window me-2"></i> 
                        新增店家資訊
                    </h5>
                </template>
                <template #body>
                    <AddStoreForm 
                        ref="addStoreForm"
                        :categories="categories" 
                        @store-added="handleStoreAdd" 
                    />
                </template>
                <template #footer>
                    <button type="button" class="btn btn-secondary" @click="closeAddStoreModal">取消</button>
                    <button type="button" class="btn btn-primary" @click="submitAddForm">確認新增</button>
                </template>
            </Modal>
    </div>
    <StoresCategory 
        :categories="categories"
        v-model="selectedCategory"/>
        <div class="table-responsive">
            <table class="table table-hover table-striped align-middle">
                    <thead class="table-light">
                        <tr>
                        <th scope="col">#</th>
                        <th scope="col">店家名稱</th>
                        <th scope="col">店家介紹</th>
                        <th scope="col">地址</th>
                        <th scope="col">電話</th>
                        <th scope="col">開店時間</th>
                        <th scope="col">閉店時間</th>
                        <th scope="col">公休日</th>
                        <th scope="col" class="text-center">操作</th>
                        </tr>
                    </thead>
                <tbody>
                    <tr v-if="isLoading">
                        <td colspan="12" class="text-center p-4">
                            <div class="spinner-border text-primary" role="status">
                            <span class="visually-hidden">Loading...</span>
                            </div>
                            <p class="mt-2 text-muted">正在載入店家...</p>
                        </td>
                    </tr>
                    <tr v-else-if="stores.length === 0">
                        <td colspan="12" class="text-center p-4 text-muted">
                            <i class="bi bi-cup-straw fs-4"></i>
                            <p class="mt-2 mb-0">目前沒有任何店家資訊</p>
                        </td>
                    </tr>
                    <tr v-for="(store, index) in stores" :key="store.id">
                        <th scope="row">{{ index + 1 }}</th>
                        <td>
                            <img v-if="store.photoUrl" :src="store.photoUrl" alt="店家照片" style="max-width:80px; border-radius:8px;" />
                            <span v-else class="text-muted"><img :src="NoImage" style="width:60px" alt="沒有圖片"></span>
                            <strong>{{ store.name }}</strong>
                        </td>
                        <td class="text-muted">{{ store.description }}</td>
                        <td class="text-muted">{{ store.address}}</td>
                        <td class="text-muted">{{ store.phone }}</td>
                        <td class="text-muted">{{ store.openingTime }}</td>
                        <td class="text-muted">{{ store.closingTime }}</td>
                        <td class="text-muted">{{ store.dayOff }}</td>
                        <td class="text-center">
                            <button class="btn btn-outline-primary btn-sm me-2">
                                <i class="bi bi-pencil-square"></i> 編輯
                            </button>
                            <button class="btn btn-outline-danger btn-sm">
                                <i class="bi bi-trash"></i> 刪除
                            </button>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>
</template>

<script>
import axios from '@/plugins/axios';
import StoresCategory from '@/components/stores/StoresCategory.vue'
import Modal from '@/components/Modal.vue';
import AddStoreForm from '@/components/stores/AddStoreForm.vue';
import NoImage from '@/assets/images/no_image_logo.png';

export default {
    components: {
    StoresCategory,
    AddStoreForm,
    Modal
    },
    data() {
        return {
        stores: [], 
        categories:[],
        selectedCategory: null,
        errorMessage: "",
        isLoading: false, // 新增一個載入狀態，提升使用者體驗
        isModalVisible: false, // [新增] 控制 Modal 顯示狀態的變數
        NoImage: NoImage,
        };
    },
    watch: {// 4. 監聽 selectedCategory 的變化
    // 當子元件更新了 selectedCategory 的值，這個 watch 就會被觸發
    selectedCategory(newCategory, oldCategory) {
        if (newCategory !== oldCategory) {// 避免初始載入時重複呼叫
        this.getStores();
        }
    }
},

methods: {
    async getStores() {
    this.isLoading = true; // 開始載入
    this.errorMessage = "";
        try {
            let apiUrl = "";
        if (this.selectedCategory) {
            apiUrl = `/api/store-categories/GET/store-categories/${this.selectedCategory}`;
        } else {
            apiUrl = "/api/stores";
        }
        const res = await axios.get(apiUrl);
        console.log(`從 API (${apiUrl}) 收到的店家資料:`, res.data);
        this.stores = res.data;
        }catch(error) {
            console.error("載入店家資訊失敗:", error);
            this.errorMessage = "載入店家資訊，請稍後再試。";
        }finally{
            this.isLoading = false; // 結束載入
        }
    },

async getCategories() {
    try {
        const res = await axios.get("/api/store-categories");
        this.categories = res.data;
        console.log('分類'+this.categories);
    } catch (error) {
        console.error("載入類別失敗:", error);
        this.errorMessage = "無法載入商品類別。";
            }
    },

openAddStoreModal() {
    this.isModalVisible = true;
    },

closeAddStoreModal() {
    this.isModalVisible = false;
        },

async handleStoreAdd(formData) {
    this.isLoading = true;
    this.errorMessage = "";
        try {
            const apiUrl = "/api/stores/POST/stores";
        await axios.post(apiUrl, formData,{
        headers: { "Content-Type": "multipart/form-data" },
        });
            this.closeAddStoreModal();// 新增成功後，關閉 Modal
            await this.getStores(); // 並且刷新店家列表
        } catch (error) {
            console.error("新增店家失敗:", error);
            this.errorMessage = "新增店家失敗，請檢查資料或稍後再試。";
                // 也可以在這裡 alert(error.message) 讓使用者知道錯誤
        } finally {
            this.isLoading = false;
        }
    },

submitAddForm() {// 透過 $refs 找到 AddStoreForm 這個子元件，並呼叫它內部的 submitForm 方法
    if (this.$refs.addStoreForm) {
            this.$refs.addStoreForm.submitForm();
            }
    },
},

mounted() {
this.getStores();
this.getCategories();
    },
};
</script>

<style>
/* 載入 Bootstrap 圖示 */
@import "https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css";
@import "https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css";

/* 可選：增加一些全局樣式調整 */
body {
    background-color: #f8f9fa;
}
</style>