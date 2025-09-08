
import { createApp } from 'vue'
import App from './App.vue'
import router from './router/router'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'

// =========== leaflet 地圖 ===========
import 'leaflet/dist/leaflet.css';

// 引入 Leaflet 主物件
import L from 'leaflet';

// 解除預設 icon 路徑方法
delete L.Icon.Default.prototype._getIconUrl;

// 重新指定正確的圖片資源（使用 Vite 的方式加載）
L.Icon.Default.mergeOptions({
    iconRetinaUrl: new URL('leaflet/dist/images/marker-icon-2x.png', import.meta.url).href,
    iconUrl: new URL('leaflet/dist/images/marker-icon.png', import.meta.url).href,
    shadowUrl: new URL('leaflet/dist/images/marker-shadow.png', import.meta.url).href,
});
// ===================================

const pinia = createPinia();

pinia.use(piniaPluginPersistedstate);

const app = createApp(App)
//
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

app.use(router)
    .use(pinia)
    .use(ElementPlus)
    .mount('#app')

const auth = useAuthStore();
auth.initFromStorage();
