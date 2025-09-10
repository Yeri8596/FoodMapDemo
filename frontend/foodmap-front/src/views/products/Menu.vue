<script setup>
import { useProductStore } from '@/stores/product';
import { useStoreStore } from '@/stores/store';
import { useRoute, useRouter } from 'vue-router';
import { computed, onMounted, ref, watch } from "vue";
import { useCartStore } from '@/stores/cart';
import { useFavoriteStore } from '@/stores/favorite';
import { storeToRefs } from 'pinia';
import ProductModal from './ProductModal.vue';
import { useAuthStore } from '@/stores/auth';
import ReviewSection from '@/components/stores/ReviewSection.vue';
import { useReservationStore } from '@/stores/reservation';
import dayjs from 'dayjs';
import { ElMessage } from "element-plus";
import axiosapi from '@/plugins/axios';

/* 引入 driver.js */
import { driver } from 'driver.js';
import "driver.js/dist/driver.css";

const route = useRoute();
const router = useRouter();
const storeId = computed(() => Number(route.params.id));

const productStore = useProductStore();
const storeStore = useStoreStore();
const cartStore = useCartStore();
const favoriteStore = useFavoriteStore();
const auth = useAuthStore();
const reservationStore = useReservationStore();

const isReviewVisible = ref(false);
const openReview = () => isReviewVisible.value = true;
const closeReview = () => isReviewVisible.value = false;

// 更多資訊彈窗控制
const isInfoVisible = ref(false);
const openInfo = () => isInfoVisible.value = true;
const closeInfo = () => isInfoVisible.value = false;

const { isFavorite } = storeToRefs(favoriteStore); // 使用 storeToRefs 來解構並保持響應性
const isFavorited = computed(() => isFavorite.value === true);

// 從登入資訊取得 memberId
const memberId = computed(() => auth.memberId);

//控制彈出視窗的狀態
const isModalVisible = ref(false);
const selectedProduct = ref(null);

//打開彈出視窗，傳入被點選的商品
const openModal = (product) => {
    selectedProduct.value = product;
    isModalVisible.value = true;
};
const closeModal = () => {
    selectedProduct.value = null;
    isModalVisible.value = false;
};

onMounted(async () => {
    if (auth.isAuthed) {
        startTour();
    }

});

const productDetail = computed(() => productStore.product);

// 用來接收後端回傳的有效評論統計資料
const reviewSummary = ref({
    averageRating: 0.0,
    activeReviewCount: 0
});

// 撈評論統計資料
const fetchReviewSummary = async (id) => {
    try {
        const { data } = await axiosapi.get(`/api/reviews/store/${id}/summary`);
        reviewSummary.value = data;
    } catch (error) {
        console.error("取得評論統計失敗", error);
    }
};

// 將資料載入邏輯集中在一個 watch 區塊，並加上 loading 狀態
const isLoading = ref(true);
watch(storeId, async (newId) => {
    if (newId && !isNaN(newId)) {
        isLoading.value = true;
        try {
            await Promise.all([
                // 載入店家與商品資訊
                storeStore.findStore(newId),
                productStore.findProduct(newId),
                fetchReviewSummary(newId)
            ]);
            // 如果已登入才載入會員相關資料，避免未登入的重複請求
            if (auth.memberId) {
                await Promise.all([
                    cartStore.findCartByMemberAndStore(auth.memberId, newId),
                    favoriteStore.findStoreIsFavorite(auth.memberId, newId)
                ]);
            }
        } catch (error) {
            console.error("資料載入失敗", error);
        } finally {
            isLoading.value = false;
        }
    }
}, { immediate: true });

const storeDetail = computed(() => {
    return storeStore.store;
})

const toggleFavorite = async () => {
    if (!auth.isAuthed) {
        router.push({ name: "MemberLogin", query: { redirect: route.fullPath } });
        return;
    }
    try {
        await favoriteStore.toggleFavorite(memberId.value, storeId.value);
        const msg = isFavorited.value ? '已加入收藏' : '已取消收藏';
        ElMessage.success(msg);
    } catch (err) {
        console.error("收藏失敗", err);
        ElMessage.error("操作失敗，請稍後再試");
    }
};

const getCartQuantity = (productId) => {
    if (!cartStore.cart || !cartStore.cart.storeCarts) return 0;
    const currentCart = cartStore.cart.storeCarts.find(item => item.storeId === storeId.value);
    if (currentCart && currentCart.items) {
        const cartItem = currentCart.items.find(item => item.productId === productId);
        return cartItem ? cartItem.quantity : 0;
    }
    return 0;
};

//將商品分類
const group = computed(() => {
    const categories = {};
    if (Array.isArray(productDetail.value)) {
        productDetail.value.forEach(item => {
            const categoryName = item.productCategoryName;
            if (!categories[categoryName]) categories[categoryName] = [];
            categories[categoryName].push(item);
        });
    }
    return categories;
});

// 載入店家照片
const storeImages = ref([]);
const imageModules = import.meta.glob('@/assets/images/stores/**');

const loadStoreImages = async (id) => {
    storeImages.value = []; //先清空圖片陣列
    const images = [];

    // 遍歷所有載入的模組，並篩選出符合當前 storeId 的圖片
    for (const path in imageModules) {
        // 檢查路徑是否包含當前 storeId 的資料夾，例如 `/stores/2/`
        if (path.includes(`/stores/${id}/`)) {
            // 載入圖片模組，並將圖片 URL 添加到陣列中
            const module = await imageModules[path]();
            images.push(module.default);
        }
    }
    storeImages.value = images;
}

watch(
    storeId, (newId) => {
        if (newId) {
            loadStoreImages(Number(newId));
        }
    }, { immediate: true }

)

// =======================================
function startTour() {
    if (!auth.isAuthed) return;
    if (localStorage.getItem("hasSeenTour") === "1") return;

    const tour = driver({
        showProgress: true,
        steps: [
            { element: ".store-name", popover: { title: "店家名稱", description: "這裡顯示店家名稱", side: "bottom" } },
            { element: ".favorite-button", popover: { title: "收藏功能", description: "按這裡可以收藏店家", side: "bottom" } },
            { element: ".store-rating", popover: { title: "店家評分", description: "顯示店家評分與評論數", side: "bottom" } }
        ],
    });
    tour.drive();
    localStorage.setItem("hasSeenTour", "1");
}

// ======================== 訂位流程控制 ========================
// 訂位彈窗控制
const isReservationVisible = ref(false);
const step = ref(0);
const stepError = ref(false);

// 表單資料
const form = ref({
    memberId: auth.memberId || null,
    storeId: null,
    reservationDate: null,
    reservationTime: "",
    reservationPeople: 1,
    reservationNote: "",
    reservationStatus: "待確認"
});

// 開啟訂位表單
function openReservation() {
    if (!auth.isAuthed) {
        ElMessage.warning("請先登入才能訂位！");
        router.push({ name: "MemberLogin", query: { redirect: route.fullPath } });
        return;
    }

    form.value.memberId = auth.memberId;
    form.value.storeId = storeDetail.id;
    isReservationVisible.value = true;
    step.value = 0;
    stepError.value = false;
}

// Reset 表單
function resetForm() {
    form.value = {
        memberId: auth.memberId || null,
        storeId: null,
        reservationDate: null,
        reservationTime: "",
        reservationPeople: 1,
        reservationNote: "",
        reservationStatus: "待確認"
    };
    step.value = 0;
    stepError.value = false;
}

// Stepper 控制
function nextStep() {
    stepError.value = false;
    if (step.value === 0 && (!form.value.reservationDate || !form.value.reservationTime)) {
        stepError.value = true;
        return;
    }
    if (step.value === 1 && (!form.value.reservationPeople || form.value.reservationPeople < 1)) {
        stepError.value = true;
        return;
    }
    if (step.value < 2) step.value++;
}
function prevStep() {
    if (step.value > 0) step.value--;
}

// 禁用今天以前的日期
function disabledPastDate(date) {
    return date < dayjs().startOf("day").toDate();
}

// 提交訂位
async function submitReservation() {
    try {
        if (!form.value.reservationDate || !form.value.reservationTime) {
            return ElMessage.error("請選擇完整的日期與時段！");
        }

        // 拼接日期 + 時段（補上秒數）
        const selectedDateTime = dayjs(
            `${dayjs(form.value.reservationDate).format("YYYY-MM-DD")} ${form.value.reservationTime}:00`
        );

        // 營業時間範圍
        const opening = dayjs(`${dayjs(form.value.reservationDate).format("YYYY-MM-DD")} ${storeDetail.value.openingTime}`);
        const closing = dayjs(`${dayjs(form.value.reservationDate).format("YYYY-MM-DD")} ${storeDetail.value.closingTime}`);

        // 檢查是否為未來時段
        if (selectedDateTime.isBefore(dayjs())) {
            return ElMessage.error("請選擇未來的訂位時段！");
        }

        // 檢查是否在營業時間內
        if (selectedDateTime.isBefore(opening) || selectedDateTime.isAfter(closing)) {
            return ElMessage.error(`請選擇店家營業時間內的時段：${storeDetail.value.openingTime} - ${storeDetail.value.closingTime}`);
        }

        const payload = {
            ...form.value,
            storeId: storeDetail.value.id,
            reservationTime: selectedDateTime.format("YYYY-MM-DD HH:mm:ss")
        };

        const res = await reservationStore.createReservation(payload);
        if (res.success) {
            ElMessage.success("訂位成功！");
            if (auth.profile?.memberId) {
                await reservationStore.fetchReservationsByMember(auth.profile.memberId);
            }
            isReservationVisible.value = false;
            resetForm();   // 關閉後清空表單
        } else {
            ElMessage.error("訂位失敗：" + res.message);
        }
    } catch (err) {
        console.error("訂位錯誤", err);
        ElMessage.error("發生錯誤，請稍後再試");
    }
}

// 產生可用時段 (依店家營業時間，每 30 分鐘)
// 自動過濾掉過去的時段
const availableTimes = computed(() => {
    if (!form.value.reservationDate || !storeDetail.value?.openingTime || !storeDetail.value?.closingTime) return [];
    const times = [];
    let current = dayjs(`${dayjs(form.value.reservationDate).format("YYYY-MM-DD")} ${storeDetail.value.openingTime}`);
    const end = dayjs(`${dayjs(form.value.reservationDate).format("YYYY-MM-DD")} ${storeDetail.value.closingTime}`);

    while (current.isBefore(end)) {
        if (!(dayjs(form.value.reservationDate).isSame(dayjs(), "day") && current.isBefore(dayjs()))) {
            times.push(current.format("HH:mm"));
        }
        current = current.add(30, "minute");
    }
    return times;
});
// ======================== 訂位流程控制 End ========================

</script>

<template>
    <div class="block text-center">

        <el-carousel v-if="storeImages.length > 0" height="500px" motion-blur>
            <el-carousel-item v-for="(image, index) in storeImages" :key="index">
                <img :src="image" class="img-fluid" alt="店家Banner" />
            </el-carousel-item>
        </el-carousel>
        <div v-else class="img-placeholder">
            <img src="https://marketplace.canva.com/EAFxrPcRELM/2/0/1600w/canva-black-orange-vibrant-and-dynamic-business-retractable-exhibition-banner-rwuAXUylWyY.jpg"
                class="img-fluid" alt="..."></img>
        </div>
    </div>

    <div class="spacer"></div>

    <!-- 測試按鈕（正式上線可以刪掉） -->
    <!-- <div class="text-center my-3">
        <button class="btn btn-warning btn-sm" @click="resetTour">重置導覽（測試用）</button>
    </div> -->

    <!-- 店家資訊 -->
    <div class="store-info-container">

        <!-- 左：LOGO -->
        <div class="store-logo">
            <img :src="`http://localhost:8080/api/stores/${storeDetail.id}/photo`" alt="店家圖片" class="store-img" />
        </div>

        <!-- 右：店名 + 評論  -->
        <div class="store-info">

            <!-- 店名 + 收藏 -->
            <div class="store-header">
                <h2 class="store-name"> {{ storeDetail.name }}</h2>
                <button class="favorite-button" @click="toggleFavorite">
                    <i class="bi" :class="isFavorited ? 'bi-heart-fill text-danger' : 'bi-heart'"></i>
                </button>
            </div>

            <!-- 評分 + 查看評論 + 更多資訊 -->
            <div class="store-rating">
                <i class="bi bi-star-fill text-warning"></i>
                <span class="rating-text">{{ reviewSummary.averageRating }} /5</span>
                <span class="rating-count">({{ reviewSummary.activeReviewCount }} 則評論)</span>

                <!-- 評論按鈕 -->
                <button class="btn btn-outline-primary btn-sm ms-2" @click="openReview">
                    查看評論
                </button>

                <!-- 更多資訊 -->
                <button class="btn btn-light btn-sm ms-2" @click="openInfo">
                    更多資訊
                </button>

                <!-- 訂位按鈕 -->
                <button class="btn btn-success btn-sm ms-2" @click="openReservation">
                    我要訂位
                </button>
            </div>

            <!-- 評論彈窗 -->
            <el-dialog v-model="isReviewVisible" width="40%" top="10vh" class="review-dialog--small" center>
                <template #header>
                    <h4 class="fw-bold">店家評論</h4>
                </template>

                <!-- 將 storeId、memberId 傳給評論元件 -->
                <ReviewSection :store-id="storeId" :member-id="auth.profile?.memberId || 0" />

                <template #footer>
                    <el-button type="primary" @click="closeReview">關閉</el-button>
                </template>
            </el-dialog>

            <!-- 更多資訊彈窗 -->
            <el-dialog v-model="isInfoVisible" width="30%" top="15vh" class="info-dialog--small" center>
                <template #header>
                    <h4 class="fw-bold">店家資訊</h4>
                </template>
                <!-- 營業時間 -->
                <div class="store-meta">
                    <i class="bi bi-clock me-1 text-secondary"></i>
                    <span>{{ storeDetail.openingTime }} - {{ storeDetail.closingTime }}</span>
                </div>

                <!-- 地址 -->
                <div class="store-meta">
                    <i class="bi bi-geo-alt me-1 text-secondary"></i>
                    <a :href="`https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(storeDetail.address)}`"
                        target="_blank">{{ storeDetail.address }}</a>
                </div>

                <!-- 電話 -->
                <div class="store-meta">
                    <i class="bi bi-telephone me-1 text-secondary"></i>
                    <span>{{ storeDetail.phone }}</span>
                </div>
                <template #footer>
                    <el-button type="primary" @click="closeInfo">關閉</el-button>
                </template>
            </el-dialog>

            <!-- 訂位彈窗 -->
            <el-dialog v-model="isReservationVisible" width="600px" top="10vh" center>
                <template #header>
                    <h4 class="fw-bold">新增訂位</h4>
                </template>

                <el-steps :active="step" finish-status="success" align-center>
                    <el-step title="選擇日期與時間" />
                    <el-step title="填寫人數" />
                    <el-step title="備註確認" />
                </el-steps>

                <!-- Step 1: 日期 + 時段 -->
                <div v-if="step === 0" class="step-content mt-3">
                    <label class="form-label">選擇日期</label>
                    <el-date-picker v-model="form.reservationDate" type="date" placeholder="選擇日期"
                        :disabled-date="disabledPastDate" class="w-100 mb-3" />

                    <label class="form-label">選擇時段</label>
                    <el-select v-model="form.reservationTime" placeholder="請選擇時段" class="w-100">
                        <el-option v-for="time in availableTimes" :key="time" :label="time" :value="time" />
                    </el-select>
                    <p v-if="stepError && (!form.reservationDate || !form.reservationTime)" class="text-danger mt-2">
                        請選擇完整的日期與時段！
                    </p>
                </div>

                <!-- Step 2: 人數 -->
                <div v-if="step === 1" class="step-content mt-3">
                    <label class="form-label">人數</label>
                    <el-input-number v-model="form.reservationPeople" :min="1" :max="10" />
                    <p class="text-muted mt-2">每次訂位最多 10 位</p>
                    <p v-if="stepError && (!form.reservationPeople || form.reservationPeople < 1)"
                        class="text-danger mt-2">
                        請輸入正確的人數！
                    </p>
                </div>

                <!-- Step 3: 備註 + 確認 -->
                <div v-if="step === 2" class="step-content mt-3">
                    <label class="form-label">備註</label>
                    <el-input v-model="form.reservationNote" type="textarea" placeholder="備註（可選填）" :rows="3" />

                    <div class="mt-3 p-3 border rounded bg-light">
                        <h6 class="fw-bold">確認訂位資訊</h6>
                        <p>
                            日期時間：
                            {{ form.reservationDate
                                ? dayjs(form.reservationDate).format("YYYY-MM-DD")
                                : "-" }}
                            {{ form.reservationTime || "-" }}
                        </p>
                        <p>人數：{{ form.reservationPeople }} 位</p>
                        <p>備註：{{ form.reservationNote || "-" }}</p>
                    </div>
                </div>

                <template #footer>
                    <el-button v-if="step > 0" @click="prevStep">上一步</el-button>
                    <el-button v-if="step < 2" type="primary" @click="nextStep">下一步</el-button>
                    <el-button v-if="step === 2" type="success" @click="submitReservation">送出訂位</el-button>
                </template>
            </el-dialog>

        </div>
    </div>

    <div class="spacer"></div>

    <div>
        <h3>商品資訊</h3>

        <div class="category-grid">
            <div v-for="(products, category) in group" :key="category" class="category-card">
                <div class="category-title">
                    <h4> {{ category }}</h4>
                </div>

                <div class="product-list">
                    <div v-for="item in products" :key="item.id" class="product-item" @click="openModal(item)">
                        <img v-if="item.imageUrl" class="product-image" :src="item.imageUrl" loading="lazy" />
                        <img v-else="" class="product-image"
                            src="https://shadow.elemecdn.com/app/element/hamburger.9cf7b091-55e9-11e9-a976-7f4d0b07eef6.png" />
                        <div class="product-info-details">
                            <div class="product-name-and-quantity">
                                <span class="product-name">{{ item.name }}</span>
                                <span v-if="getCartQuantity(item.id) > 0" class="mingcute--square-fill">
                                    <div class="text-white">{{ getCartQuantity(item.id) }}</div>
                                </span>
                            </div>
                            <div class="product-price">
                                <span>$ {{ item.price }}</span>
                            </div>
                        </div>

                    </div>
                </div>
            </div>

            <ProductModal v-if="memberId" :visible="isModalVisible" :product="selectedProduct" :member-id="memberId"
                @close="closeModal" />
        </div>
    </div>
</template>

<style scoped>
.spacer {
    width: 20px;
    height: 20px;
}

.img-fluid {
    max-width: 100%;
    height: 500px;
}

.map--food {
    display: inline-block;
    width: 100px;
    height: 100px;
    background-repeat: no-repeat;
    background-size: 100% 100%;
    background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 50 50'%3E%3Cpath fill='%231880de' d='M48.894 15.154L44.959 46H31.668l-3.919-31h16.226l3.207-11.077L49 4.471l-3.077 10.66zM25.87 33s.497-4-6.395-4H8.499c-6.882 0-6.395 4-6.395 4zM2.104 42s-.487 4 6.395 4h10.977c6.892 0 6.395-4 6.395-4zm22.735-2c1.128 0 2.039-1.114 2.039-2.499c0-1.393-.911-2.501-2.039-2.501H3.04C1.917 35 1 36.108 1 37.501C1 38.886 1.917 40 3.04 40z'/%3E%3C/svg%3E");
}

.text-white {
    color: #fff;
    font-weight: bold;
    display: flex;
    justify-content: center;
    align-items: center;
    height: 100%;
    font-size: 12px;
}

.mingcute--square-fill {
    display: inline-block;
    width: 20px;
    height: 20px;
    background-color: rgb(0, 132, 255);
    border-radius: 50%;
    margin-left: 10px;
}

.mdi--heart {
    display: inline-block;
    width: 20px;
    height: 20px;
    background-repeat: no-repeat;
    background-size: 100% 100%;
    background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23918e8e' d='m12 21.35l-1.45-1.32C5.4 15.36 2 12.27 2 8.5C2 5.41 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.08C13.09 3.81 14.76 3 16.5 3C19.58 3 22 5.41 22 8.5c0 3.77-3.4 6.86-8.55 11.53z'/%3E%3C/svg%3E");
}

.favorited {
    background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23FF69B4' d='m12 21.35l-1.45-1.32C5.4 15.36 2 12.27 2 8.5C2 5.41 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.08C13.09 3.81 14.76 3 16.5 3C19.58 3 22 5.41 22 8.5c0 3.77-3.4 6.86-8.55 11.53z'/%3E%3C/svg%3E");
    /* 粉紅色愛心 */
}

.category-container {
    border: 1px solid #d3dce6;
    border-radius: 8px;
    padding: 15px;
    margin-bottom: 20px;
}

.streamline-plump--phone-solid {
    display: inline-block;
    width: 20px;
    height: 20px;
    background-repeat: no-repeat;
    background-size: 100% 100%;
    background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 48 48'%3E%3Cpath fill='%23918e8e' d='M46.483 14.556C45.925 32.293 31.372 46.5 13.5 46.5c-6.833 0-12-5.335-12-12.069a4.5 4.5 0 0 1 2.829-4.178l6.165-2.466a5.5 5.5 0 0 1 5.932 1.217l3.076 3.077c.136.136.289.152.382.124a18.55 18.55 0 0 0 12.32-12.32c.029-.094.013-.247-.123-.383l-3.077-3.076a5.5 5.5 0 0 1-1.217-5.932l2.466-6.165A4.5 4.5 0 0 1 34.431 1.5c7.365 0 12.166 5.861 12.052 13.056'/%3E%3C/svg%3E");
}

.bxs--map {
    display: inline-block;
    width: 20px;
    height: 20px;
    background-repeat: no-repeat;
    background-size: 100% 100%;
    background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23918e8e' d='M12 2C7.589 2 4 5.589 4 9.995C3.971 16.44 11.696 21.784 12 22c0 0 8.029-5.56 8-12c0-4.411-3.589-8-8-8m0 12c-2.21 0-4-1.79-4-4s1.79-4 4-4s4 1.79 4 4s-1.79 4-4 4'/%3E%3C/svg%3E");
}

.tdesign--time-filled {
    display: inline-block;
    width: 20px;
    height: 20px;
    background-repeat: no-repeat;
    background-size: 100% 100%;
    background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='%23918e8e' d='M12 23C5.925 23 1 18.075 1 12S5.925 1 12 1s11 4.925 11 11s-4.925 11-11 11m1-17.5h-2v6.914l4 4L16.414 15L13 11.586z'/%3E%3C/svg%3E");
}

.fluent-color--star-32 {
    display: inline-block;
    width: 20px;
    height: 20px;
    background-repeat: no-repeat;
    background-size: 100% 100%;
    background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'%3E%3Cg fill='none'%3E%3Cpath fill='url(%23SVGzvcjbbhY)' d='M14.655 3.84c.549-1.12 2.144-1.12 2.693 0l3.199 6.52l7.17 1.05c1.228.179 1.72 1.686.834 2.555l-5.195 5.096l1.224 7.183c.21 1.227-1.08 2.16-2.18 1.578l-6.399-3.385l-6.399 3.385c-1.1.582-2.389-.351-2.18-1.578l1.225-7.183l-5.196-5.096c-.885-.87-.394-2.376.834-2.556l7.17-1.048z'/%3E%3Cdefs%3E%3ClinearGradient id='SVGzvcjbbhY' x1='28.999' x2='2.157' y1='28.557' y2='3.34' gradientUnits='userSpaceOnUse'%3E%3Cstop stop-color='%23ff6f47'/%3E%3Cstop offset='1' stop-color='%23ffcd0f'/%3E%3C/linearGradient%3E%3C/defs%3E%3C/g%3E%3C/svg%3E");
}

.demonstration {
    color: var(--el-text-color-secondary);
}

.el-carousel__item h3 {
    display: flex;
    color: #475669;
    opacity: 0.75;
    line-height: 300px;
    margin: 0;
}

.el-carousel__item:nth-child(2n) {
    background-color: #99a9bf;
}

.el-carousel__item:nth-child(2n + 1) {
    background-color: #d3dce6;
}

/* 頁面整體容器 */
.store-page-container {
    max-width: 900px;
    margin: 0 auto;
    padding: 20px;
    background-color: #f9f9f9;
}

/* 商店資訊區塊 - 這是第一張圖的樣式 */
.store-info-container {
    display: flex;
    align-items: flex-start;
    gap: 20px;
    padding: 10px 0;
}

.store-logo {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 100px;
    height: 100px;
}

/* 左邊 LOGO */
.store-logo img {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    object-fit: cover;
}

/* 右邊資訊 */
.store-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.store-main-info {
    flex-grow: 1;
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.store-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
}

.store-name {
    font-size: 1.4rem;
    font-weight: bold;
    margin: 0;
}

.favorite-button {
    background: none;
    border: none;
    font-size: 1.3rem;
    cursor: pointer;
}

.store-rating {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 0.95rem;
    color: #555;
}

.rating-text {
    font-weight: bold;
    color: #333;
}

.rating-count {
    font-size: 0.9rem;
    color: #777;
}

.store-meta {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 0.9rem;
    color: #666;
}

.store-meta a {
    color: #007bff;
    text-decoration: none;
}

.store-meta a:hover {
    text-decoration: underline;
}

.info-dialog--small {
    border-radius: 12px;
}

.info-dialog--small .el-dialog__body {
    padding: 15px 20px;
    font-size: 0.95rem;
    color: #444;
}

.store-meta {
    display: flex;
    align-items: center;
    gap: 6px;
    margin-bottom: 8px;
}

/* 促銷活動區塊 */
.promotion-section {
    background-color: #fff8e1;
    border: 1px solid #ffecb3;
    padding: 10px 15px;
    margin-top: 20px;
    border-radius: 8px;
    position: relative;
}

.badge {
    background-color: #ff5722;
    color: white;
    padding: 2px 8px;
    border-radius: 4px;
    font-size: 12px;
    position: absolute;
    top: -10px;
    left: 10px;
}

.promotion-date {
    font-size: 12px;
    color: #999;
    margin-top: 5px;
}

/* 菜單主體區塊 */
.menu-container {
    display: flex;
    flex-wrap: wrap;
    gap: 20px;
    margin-top: 20px;
}

.menu-category {
    background-color: white;
    border-radius: 8px;
    padding: 15px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
    flex: 1 1 300px;
    /* 讓每個分類區塊可以彈性排列 */
}

/* category-title 新樣式 */
.category-title {
    font-size: 20px;
    font-weight: bold;
    color: #333;
    /* 新增：底部紅色線條 */
    border-bottom: 2px solid #ff5722;
    padding-bottom: 10px;
    /* 新增：增加與商品列表的間距 */
    margin-bottom: 15px;
}

.product-list {
    display: flex;
    flex-direction: column;
    gap: 15px;
}

/* 商品項目新樣式 */
.product-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding-bottom: 10px;
    /* 新增：底部灰色線條 */
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
    min-height: 80px;
    /* 新增: 固定最小高度 */
    width: 100%;
    /* 新增: 確保寬度一致 */
}

.product-item:last-child {
    border-bottom: none;
}

.product-info-details {
    display: flex;
    flex-direction: column;
    flex-grow: 1;
    width: calc(100% - 70px);
    /* 新增: 根據圖片寬度計算剩餘寬度 */
}

.product-name-and-quantity {
    display: flex;
    align-items: center;
    justify-content: space-between;
}

.product-image {
    width: 60px;
    height: 60px;
    object-fit: cover;
    border-radius: 8px;
    flex-shrink: 0;
}

.product-name {
    font-size: 16px;
    font-weight: bold;
    flex-grow: 1;
    /* 新增: 讓名稱佔據剩餘空間 */
    word-break: break-all;
    /* 新增: 斷行處理長文字 */
}

.product-price {
    font-size: 16px;
    color: #e60026;
    font-weight: bold;
    text-align: right;
    margin-top: auto;
    flex-shrink: 0;
    /* 新增: 防止價格被擠壓 */
}

/* 新增的 CSS 樣式 */
.category-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 20px;
}

.category-card {
    border: 1px solid #e0e0e0;
    border-radius: 8px;
    padding: 15px;
    background-color: #fff;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.category-card .category-title h4 {
    margin: 0;
    font-size: 18px;
    font-weight: bold;
    color: #333;
}

/* 查看評論 */
.rating-text {
    font-weight: bold;
    color: #333;
    margin-right: 10px;
}

.rating-count {
    font-size: 0.85rem;
    color: #777;
}

.review-button {
    background-color: #f3f3f3;
    border: none;
    padding: 4px 10px;
    border-radius: 10px;
    cursor: pointer;
    font-weight: bold;
    color: #333;
}

.review-button:hover {
    background-color: #e0e0e0;
}

.review-dialog--small {
    border-radius: 16px;
    /* 圓角 */
    overflow: hidden;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
    /* 更明顯的浮起感 */
}

.review-dialog--small .el-dialog__header {
    padding: 12px 20px;
    border-bottom: 1px solid #eee;
}

.review-dialog--small .el-dialog__body {
    padding: 15px 20px;
    max-height: 55vh;
    /* 高度縮小 */
    overflow-y: auto;
    /* 超出才捲動 */
}

.review-dialog--small .el-dialog__footer {
    border-top: 1px solid #eee;
    padding: 10px 20px;
}

/* 訂位彈窗 */
.step-content {
    margin-top: 20px;
}

.step-content label {
    font-weight: 600;
    margin-bottom: 8px;
    display: block;
}

.text-danger {
    color: #dc3545;
    font-size: 0.9rem;
}

.el-carousel__item {
    background-color: white !important;
}

.el-carousel__item img {
    width: 100%;
    height: 100%;
    /* object-fit: contain; 可以讓圖片等比例縮放，完整顯示在容器內。*/
    /* 如果圖片長寬比不符，兩側或上下會顯示 el-carousel__item 的白色背景。 */
    object-fit: contain;
}
</style>
