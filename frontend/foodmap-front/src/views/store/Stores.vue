<template>
    <div class="container-fluid my-5">
        <div class="mb-4 text-start">
            <h1 class="h2 d-flex align-items-center">
                <i class="bi bi-card-checklist me-2 text-primary" style="font-size: 1.8rem;"></i>
                店家管理
            </h1>
        </div>

        <div class="mb-4 text-start">
            <h3 class="h4 d-flex align-items-center">
                <i class="bi bi-table me-2 text-secondary" style="font-size: 1.2rem;"></i>
                現有店家列表
            </h3>
        </div>
    </div>

    <!-- 苔英寫的先留著，看起來是版面不同，討論後再看要用誰的(By錦鴻) -->
    <!-- <div class="container my-5">
        <div class="d-flex align-items-center mb-3">
            <div class="d-flex align-items-center">
                <i class="bi bi-card-checklist me-2" style="font-size: 2rem; color: var(--bs-primary);"></i>
                <h1 class="h2 mb-0">店家管理</h1>
            </div>
        </div>
    </div>
    
    <div class="mt-5">
        <div class="d-flex align-items-center mb-3">
            <i class="bi bi-table me-2" style="font-size: 1.25rem; color: var(--bs-secondary);"></i>
            <h3 class="h4 mb-0">現有店家列表</h3>
        </div> -->

    <div class="mt-5">
        <Modal :show="isEditModalVisible" @close="closeEditModal">
            <template #header>
                <h5>編輯店家資訊</h5>
            </template>
            <template #body>
                <EditStoreForm v-if="storeToEdit" ref="editStoreForm" :categories="categories"
                    :initial-data="storeToEdit" @store-updated="handleStoreUpdate" />
            </template>
            <template #footer>
                <button type="button" class="btn btn-secondary" @click="closeEditModal">取消</button>
                <button type="button" class="btn btn-primary" @click="submitEditForm">儲存更新</button>
            </template>
        </Modal>
    </div>

    <div class="row g-3 mb-4 align-items-end">
        <div class="col-md-4">
            <StoresCategory :categories="categories" v-model="selectedCategory" />
        </div>
        <div class="col-md-8">
            <form @submit.prevent="getStores" class="d-flex">
                <input type="text" class="form-control me-2" placeholder="輸入店家名稱、介紹等關鍵字..." v-model="searchKeyword">
                <button type="submit" class="btn btn-primary me-2">
                    <i class="bi bi-search"></i>
                </button>
                <button type="button" class="btn btn-outline-secondary" @click="clearSearch">
                    清除
                </button>
            </form>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-body p-0">
            <div class="table-responsive">
                <table
                    class="table table-hover table-striped align-middle table-striped table-bordered align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th scope="col" class="text-nowrap">ID</th>
                            <th scope="col">店家名稱</th>
                            <th scope="col">店家介紹</th>
                            <th scope="col">地址</th>
                            <th scope="col" class="text-nowrap">電話</th>
                            <th scope="col" class="text-nowrap">開店時間</th>
                            <th scope="col" class="text-nowrap">閉店時間</th>
                            <th scope="col" class="text-nowrap">公休日</th>
                            <th scope="col" class="text-center text-nowrap">操作</th>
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
                            <td class="store-name-cell">
                                <div class="store-info-cell">
                                    <div class="product-image-wrapper">
                                        <img :src="store.photoUrl || NoImage" :alt="store.photoUrl ? '店家圖片' : '沒有圖片'"
                                            :class="['product-image', { 'contain-fit': !store.photoUrl }]" />
                                    </div>
                                    <strong class="text-muted text-ellipsis">{{ store.name }}</strong>
                                </div>
                            </td>

                            <td class="text-muted text-ellipsis cell-max-desc" :title="store.description">{{
                                store.description }}</td>
                            <td class="text-muted text-ellipsis cell-max-addr" :title="store.address">{{ store.address
                                }}
                            </td>
                            <td class="text-muted text-ellipsis">{{ store.phone }}</td>
                            <td class="text-muted text-ellipsis">{{ store.openingTime }}</td>
                            <td class="text-muted text-ellipsis">{{ store.closingTime }}</td>
                            <td class="text-muted text-ellipsis">{{ store.dayOff }}</td>
                            <td class="text-muted text-ellipsis">
                                <div class="text-center">
                                    <div class="btn-group btn-group-sm flex-nowrap" role="group">
                                        <button class="btn btn-outline-primary btn-sm me-2"
                                            @click="openEditModal(store)">
                                            <i class="bi bi-pencil-square"></i> 編輯
                                        </button>

                                        <button class="btn btn-outline-danger btn-sm" @click="confirmDelete(store)">
                                            <i class="bi bi-trash"></i> 刪除
                                        </button>
                                    </div>
                                </div>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</template>

<script>
import axios from '@/plugins/axios';
import StoresCategory from '@/components/stores/StoresCategory.vue'
import Modal from '@/components/Modal.vue';
import NoImage from '@/assets/images/no_image_logo.png';
import EditStoreForm from '@/components/stores/EditStoreForm.vue';
import 'sweetalert2/dist/sweetalert2.min.css';
import Swal from 'sweetalert2';

export default {
    components: {
        StoresCategory,
        Modal,
        EditStoreForm,
    },
    data() {
        return {
            stores: [],
            categories: [],
            selectedCategory: null,
            errorMessage: "",
            isLoading: false, // 新增一個載入狀態，提升使用者體驗
            isEditModalVisible: false,// 控制 EditModal 顯示狀態的變數
            storeToEdit: null, // 存放當前正在編輯的店家資料
            NoImage: NoImage,//NoImage當元件使用
            searchKeyword: '',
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
        // 取得店家
        async getStores() {
            this.isLoading = true; // 開始載入
            this.errorMessage = "";
            try {
                let apiUrl = "/api/stores";//  基本的 API 路徑
                const params = [];//  建立一個陣列來存放所有的查詢參數

                if (this.selectedCategory) { //檢查是否有選擇類別，如果有，就加入參數陣列
                    params.push(`categoryId=${this.selectedCategory}`);
                }

                if (this.searchKeyword && this.searchKeyword.trim() !== '') { // 檢查是否有輸入關鍵字，如果有，就加入參數陣列
                    params.push(`keyword=${encodeURIComponent(this.searchKeyword.trim())}`);// encodeURIComponent 可以確保特殊字元 (如空格) 被正確編碼
                }

                if (params.length > 0) { //如果有任何查詢參數，就將它們用 '&' 組合起來並附加到 URL 後面
                    apiUrl += `?${params.join('&')}`;
                }

                console.log(`正在請求 API: ${apiUrl}`);// 發送最終組合好的請求
                const res = await axios.get(apiUrl);
                this.stores = res.data;
            } catch (error) {
                console.error("載入店家資訊失敗:", error);
                this.errorMessage = "載入店家資訊，請稍後再試。";
            } finally {
                this.isLoading = false; // 結束載入
            }
        },

        // 取得分類
        async getCategories() {
            try {
                const res = await axios.get("/api/store-categories");
                this.categories = res.data;
                console.log('分類' + this.categories);
            } catch (error) {
                console.error("載入類別失敗:", error);
                this.errorMessage = "無法載入商品類別。";
            }
        },

        // 打開編輯 Modal
        openEditModal(store) {
            this.storeToEdit = store;
            this.isEditModalVisible = true;
        },

        // 格式化時間
        formatHHmm(t) {
            if (!t) return '-';
            // 後端多半回 HH:mm:ss，畫面只要前 5 碼
            if (typeof t === 'string') return t.slice(0, 5);
            const s = String(t);
            return s.length >= 5 ? s.slice(0, 5) : s;
        },

        // 關閉編輯 Modal（搬出來）
        closeEditModal() {
            this.isEditModalVisible = false;
            this.storeToEdit = null;
        },

        // 更新店家資料（保留一份）
        async handleStoreUpdate(formData) {
            console.log('準備更新的店家資料:', formData);
            this.isLoading = true;
            this.errorMessage = "";

            try {
                const storeId = this.storeToEdit.id;
                if (!storeId) {
                    this.errorMessage = "缺少店家 ID，無法更新。";
                    this.isLoading = false;
                    return;
                }

                const apiUrl = `/api/stores/PUT/super/store/${storeId}`;
                const updatedStoreName = this.storeToEdit.name;

                // axios 會自動處理 FormData 的 Content-Type，您不需要手動設定
                await axios.put(apiUrl, formData);
                this.closeEditModal();
                await this.getStores();

                Swal.fire({
                    icon: 'success',
                    title: '更新成功！',
                    text: `店家「${updatedStoreName}」的資料已成功更新。`,
                    timer: 1500,
                    showConfirmButton: false,
                });

            } catch (error) {
                console.error("更新店家失敗:", error);
                this.errorMessage = "更新店家失敗，請稍後再試。";
                Swal.fire({
                    icon: 'error',
                    title: '更新失敗',
                    text: error.response?.data?.message || '請檢查您的輸入或稍後再試。',
                });
            } finally {
                this.isLoading = false;
            }
        },

        // 刪除店家
        async confirmDelete(store) {
            if (!store) return;

            // [修改] 刪除前的確認視窗
            Swal.fire({
                title: `您確定要刪除「${store.name}」？`,
                text: "這個操作無法復原！",
                icon: 'warning',
                showCancelButton: true,
                confirmButtonColor: '#d33',
                cancelButtonColor: '#3085d6',
                confirmButtonText: '刪除',
                cancelButtonText: '取消'
            }).then(async (result) => {
                // 只有在使用者點擊「確認刪除」按鈕時，才執行刪除邏輯
                if (result.isConfirmed) {
                    this.isLoading = true;
                    this.errorMessage = "";

                    try {
                        const storeId = store.id;
                        const storeName = store.name;
                        const apiUrl = `/api/stores/DELETE/stores/${storeId}`; // TODO: 確認路徑
                        await axios.delete(apiUrl);

                        // 刪除成功後，關閉 Modal 並刷新列表
                        await this.getStores();

                        // [修改] 刪除成功後的提示
                        Swal.fire(
                            '已刪除！',
                            `店家「${storeName}」已被刪除。`,
                            'success'
                        )
                    } catch (error) {
                        console.error("刪除店家失敗:", error);
                        Swal.fire(
                            '刪除失敗！',
                            error.response?.data?.message || '請稍後再試。',
                            'error'
                        );
                    } finally {
                        this.isLoading = false;
                    }
                }
            })
        },

        // 提交表單
        submitEditForm() {
            if (this.$refs.editStoreForm) {
                this.$refs.editStoreForm.submitForm();
            }
        },

    },


    mounted() {
        this.getStores();
        this.getCategories();
    },
};
</script>

<style scoped>
/* 載入 Bootstrap 圖示 */
@import "https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css";
@import "https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css";

/* 可選：增加一些全局樣式調整 */
body {
    background-color: #f9fafc;
    color: #333;
}

/* 卡片 */
.card {
    border-radius: 8px;
    border: 1px solid #eee;
    box-shadow: 0 2px 8px rgba(0, 0, 0, .04);
}

/* 表格 */
.table-hover tbody tr:hover {
    background-color: #fef6e9;
    transition: background-color .2s ease-in-out;
}

.table td,
.table th {
    vertical-align: middle;
    padding: 1rem;
}

.table tbody tr td.text-muted {
    font-size: .95rem;
    color: #666;
}

.table-fixed {
    table-layout: fixed;
    width: 100%;
}

.text-ellipsis {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.cell-max-desc {
    max-width: clamp(12rem, 26vw, 36rem);
}

.cell-max-addr {
    max-width: clamp(12rem, 28vw, 40rem);
}

.cell-max-name {
    display: inline-block;
    /* 依視窗彈性：最小 12rem，隨視窗 20vw，最大 28rem */
    max-width: clamp(12rem, 20vw, 28rem);
}

.store-name-cell .name-text {
    display: inline-block;
    max-width: 220px;
    /* 可依實際調整 */
}

@media (max-width: 992px) {
    .text-ellipsis {
        white-space: normal;
        overflow: visible;
        text-overflow: clip;
    }

    .cell-max-name,
    .cell-max-desc,
    .cell-max-addr {
        max-width: none;
        /* 放開寬度，讓內容自然換行 */
    }
}

/* Spinner */
.spinner-border {
    width: 2rem;
    height: 2rem;
}

.text-muted p {
    margin: .5rem 0 0;
    font-size: .95rem;
}

/* 搜尋區 */
form input.form-control {
    height: 42px;
    font-size: .95rem;
    border-radius: 6px;
}

form .btn {
    height: 42px;
    font-size: .9rem;
    padding: 0 14px;
    display: flex;
    align-items: center;
    white-space: nowrap;
    border-radius: 6px;
}

.btn-group.flex-nowrap {
    display: inline-flex;
    gap: 6px;
}

form .btn+.btn {
    margin-left: 8px;
}

.input-group .btn {
    font-size: .9rem;
    padding: 0 14px;
    display: flex;
    align-items: center;
    gap: 6px;
    white-space: nowrap;
}

.input-group .btn i {
    margin-right: 4px;
}

/* ✅ 與 Product.vue 一致的圖片樣式 */
.store-info-cell {
    display: flex;
    align-items: center;
    gap: 12px;
    min-height: 80px;
    min-width: 250px;
    max-width: 300px;
}


.product-image-wrapper {
    width: 80px;
    height: 80px;
    border-radius: 10px;
    overflow: hidden;
    border: 1px solid #e5e5e5;
    background-color: #fff;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
    transition: transform .3s ease;
    flex-shrink: 0;
}

.product-image-wrapper:hover {
    transform: scale(1.05);
}

.product-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.contain-fit {
    object-fit: contain !important;
    background-color: #fff;
}

/* 名稱 */
.store-info-cell strong {
    font-size: 1rem;
    font-weight: 600;
    color: #2b2b2b;
    text-shadow: 0 1px 1px rgba(0, 0, 0, .04);
}
</style>