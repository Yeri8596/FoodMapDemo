<template>
    <div class="container my-5">
        <h2 class="fw-bold mb-4">美食地圖</h2>

        <!-- 校區選單 -->
        <div class="mb-3">
            <label for="campusSelect" class="form-label fw-bold">選擇校區：</label>
            <select id="campusSelect" class="form-select" v-model="selectedCampus" @change="fetchStoresByCampus">
                <option disabled value="">請選擇</option>
                <option v-for="c in campuses" :key="c" :value="c">{{ c }}</option>
            </select>
        </div>

        <!-- 地圖區塊 + Loading -->
        <div style="height: 600px; width: 100%;" v-loading="loading" element-loading-text="正在載入地圖資料…"
            element-loading-background="rgba(255, 255, 255, 0.7)">
            <l-map v-if="mapStore.mapCenter" :zoom="15" :center="mapStore.mapCenter" style="height: 100%; width: 100%;">
                <l-tile-layer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" @loading="onMapLoading"
                    @load="onMapLoaded" />

                <!-- 校區中心 3 公里範圍圈 -->
                <l-circle v-if="mapStore.mapCenter" :lat-lng="mapStore.mapCenter" :radius="3000" color="blue"
                    fill-color="blue" :fill-opacity="0.1" />

                <!-- 我的定位 -->
                <l-marker v-if="mapStore.userLocation" :lat-lng="mapStore.userLocation">
                    <l-popup>您在這裡</l-popup>
                </l-marker>

                <!-- 店家標記 (只顯示 3 公里內的) -->
                <l-marker
                    v-for="store in storeList.filter(s => s.latitude && s.longitude && isInRange(s, mapStore.mapCenter, 3000))"
                    :key="store.id" :lat-lng="[store.latitude, store.longitude]" :icon="createStoreIcon(store)">
                    <l-popup>
                        <strong>
                            <RouterLink :to="`/stores/menu/${store.id}`">{{ store.storeName }}</RouterLink>
                        </strong><br />
                        {{ store.storeAddress }}
                        <div v-if="mapStore.userLocation">
                            距離您約：<strong>{{ formatDistance(calcDistance(mapStore.userLocation, store)) }}</strong>
                        </div>
                    </l-popup>
                </l-marker>
            </l-map>
        </div>
    </div>
</template>

<script setup>
import { ref } from 'vue'
import { LMap, LTileLayer, LMarker, LPopup, LCircle } from '@vue-leaflet/vue-leaflet'
import axiosapi from '@/plugins/axios'
import { RouterLink } from 'vue-router'
import L from 'leaflet'
import { ElMessage } from 'element-plus'
import { useMapStore } from '@/stores/map'

const mapStore = useMapStore()

// 校區
const campuses = [
    "台灣大學", "清華大學", "陽明交通大學", "政治大學", "台灣師範大學", "台灣科技大學", "輔仁大學", "淡江大學",
    "中興大學", "中正大學", "逢甲大學", "東海大學", "靜宜大學",
    "成功大學", "中山大學", "高雄醫學大學",
    "東華大學", "台東大學"
];

// 校區中心點座標
const campusCenters = {
    "台灣大學": [25.0173, 121.5396],
    "清華大學": [24.7956, 120.9930],
    "陽明交通大學": [24.7856, 120.9971],
    "政治大學": [24.9864, 121.5757],
    "台灣師範大學": [25.0260, 121.5270],
    "台灣科技大學": [25.0130, 121.5410],
    "輔仁大學": [25.0353, 121.4326],
    "淡江大學": [25.1745, 121.4491],
    "中興大學": [24.1236, 120.6746],
    "中正大學": [23.5639, 120.4713],
    "逢甲大學": [24.1788, 120.6469],
    "東海大學": [24.1813, 120.6007],
    "靜宜大學": [24.2279, 120.5796],
    "成功大學": [22.9977, 120.2199],
    "中山大學": [22.6281, 120.2630],
    "高雄醫學大學": [22.6468, 120.3020],
    "東華大學": [23.8971, 121.5418],
    "台東大學": [22.7553, 121.1444]
}

const selectedCampus = ref('')
const storeList = ref([])
const loading = ref(false) // 控制 Loading

// 查詢校區店家
async function fetchStoresByCampus() {
    if (!selectedCampus.value) return
    loading.value = true
    try {
        const res = await axiosapi.get(`/api/stores/campus?campus=${selectedCampus.value}`)
        storeList.value = res.data

        if (storeList.value.length > 0) {
            // 有店家 → 以校區中心為主
            mapStore.mapCenter = campusCenters[selectedCampus.value] ||
                [storeList.value[0].latitude, storeList.value[0].longitude]
        } else {
            // 沒有店家 → 只用校區中心
            mapStore.mapCenter = campusCenters[selectedCampus.value] || null
            ElMessage.warning(`${selectedCampus.value} 目前沒有店家資料`)
        }
    } catch (err) {
        console.error('地圖載入失敗', err)
        ElMessage.error('地圖載入失敗，請稍後再試')
        loading.value = false
    }
}

// 監聽地圖載入
function onMapLoading() {
    loading.value = true
}
function onMapLoaded() {
    setTimeout(() => {
        loading.value = false
    }, 300) // 延遲一點點，避免閃爍
}

// 計算距離（公尺）
function calcDistance(userLoc, store) {
    const u = L.latLng(userLoc[0], userLoc[1])
    const s = L.latLng(store.latitude, store.longitude)
    return u.distanceTo(s) // 公尺
}

// 判斷是否在範圍內
function isInRange(store, center, radius = 3000) {
    if (!store.latitude || !store.longitude || !center) return false
    const s = L.latLng(store.latitude, store.longitude)
    const c = L.latLng(center[0], center[1])
    return c.distanceTo(s) <= radius
}

// 格式化距離
function formatDistance(meters) {
    if (meters < 1000) {
        return `${meters.toFixed(0)} 公尺`
    } else {
        return `${(meters / 1000).toFixed(1)} 公里`
    }
}

// 產生店家圖片圖示
import noImage from '@/assets/images/no_image_logo.png'
function createStoreIcon(store) {
    return L.icon({
        iconUrl: store.photoBase64 || noImage,
        iconSize: [50, 50],
        iconAnchor: [25, 50],
        popupAnchor: [0, -50],
        className: "store-marker"
    })
}
</script>

<style scoped>
/* 整體背景容器 */
.container.my-5 {
    background-color: #f8f9fa;
    padding: 30px;
    border-radius: 12px;
}

/* 標題 */
h2.fw-bold {
    font-weight: 700;
    color: #5c3d2e;
}

/* 校區選單區塊 */
.mb-3 {
    background: #fff;
    padding: 15px 20px;
    border-radius: 8px;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
    margin-bottom: 20px !important;
}

/* 地圖容器 */
.leaflet-container {
    border-radius: 12px;
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
    z-index: 0;
}

/* 店家 Marker 圖示 */
:deep(.leaflet-marker-icon.store-marker) {
    border-radius: 50%;
    border: 2px solid white;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.3);
    object-fit: cover;
}
</style>
