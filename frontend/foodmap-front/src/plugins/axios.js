import router from "@/router/router";
import axios from "axios";

const axiosapi = axios.create({
    baseURL: import.meta.env.VITE_API_URL, // http://localhost:8080
    withCredentials: true,
    headers: { Accept: "application/json" }
});

// 每次請求帶上 token（支援記住我 or 只本次）
axiosapi.interceptors.request.use((cfg) => {
    const t = localStorage.getItem('token') || sessionStorage.getItem('token');
    if (t) {
        cfg.headers.Authorization = `Bearer ${t}`;
    }
    return cfg;
});

// 401 統一處理
axiosapi.interceptors.response.use(
    (resp) => resp,
    (err) => {
        if (err?.response?.status === 401) {
            localStorage.removeItem('token');
            sessionStorage.removeItem('token');
            // 你也可以在這裡用 
            //window.location = '/login'
        }
        return Promise.reject(err);
    }
);

//403 
axiosapi.interceptors.response.use(
    res => res,
    err => {
        const status = err?.response?.status
        if (status === 403) {
            const from = router.currentRoute.value.fullPath || '/'
            router.push({ name: 'Error403', query: { to: '/' } }) // 或把 to 設為 from
        }
        return Promise.reject(err)
    }
)

export default axiosapi;
