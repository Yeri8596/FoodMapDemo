
import { createApp } from 'vue'
import App from './App.vue'
import router from './router/router'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'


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
