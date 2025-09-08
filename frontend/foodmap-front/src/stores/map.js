import { defineStore } from 'pinia'
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

export const useMapStore = defineStore('map', () => {
    const userLocation = ref(null)
    // 預設給台灣中心點（南投經緯度）
    const mapCenter = ref([23.6978, 120.9605])

    // 取得瀏覽器定位，回傳 Promise，讓外面可以 await
    function locateMe() {
        return new Promise((resolve, reject) => {
            if (!navigator.geolocation) {
                ElMessage.warning('您的瀏覽器不支援定位')
                return reject(new Error('Geolocation not supported'))
            }

            navigator.geolocation.getCurrentPosition(
                (pos) => {
                    const { latitude, longitude } = pos.coords
                    userLocation.value = [latitude, longitude]
                    mapCenter.value = [latitude, longitude]
                    ElMessage.success('已取得您的定位')
                    resolve(userLocation.value) // 回傳座標
                },
                (err) => {
                    console.error('定位失敗', err)
                    ElMessage.error('定位失敗，請稍後再試')
                    reject(err)
                }
            )
        })
    }

    // 計算使用者與店家的距離（公里）
    function getDistance(lat2, lon2) {
        if (!userLocation.value) return null
        const [lat1, lon1] = userLocation.value
        const R = 6371 // 地球半徑 (km)
        const dLat = (lat2 - lat1) * Math.PI / 180
        const dLon = (lon2 - lon1) * Math.PI / 180
        const a =
            Math.sin(dLat / 2) ** 2 +
            Math.cos(lat1 * Math.PI / 180) *
            Math.cos(lat2 * Math.PI / 180) *
            Math.sin(dLon / 2) ** 2
        const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return (R * c).toFixed(1) // 保留 1 位小數
    }

    return {
        userLocation,
        mapCenter,
        locateMe,
        getDistance
    }
})
