import { defineStore } from 'pinia';
import api from '@/plugins/axios';

function decodeJwtPayload(token) {
    try {
        const base64Url = token.split('.')[1];
        const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
        const json = decodeURIComponent(atob(base64).split('').map(c =>
            '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
        ).join(''));
        return JSON.parse(json);
    } catch {
        return null;
    }
}

function isExpired(token) {
    const p = decodeJwtPayload(token);
    if (!p?.exp) return false;               // 沒 exp 就不主動判斷過期
    const nowSec = Math.floor(Date.now() / 1000);
    return p.exp <= nowSec;
}

export const useAuthStore = defineStore('auth', {
    state: () => {
        const token = localStorage.getItem('token') || sessionStorage.getItem('token') || '';

        // 修改：如果沒有 token，就清掉殘留的 userId / userType
        if (!token) {
            localStorage.removeItem('userId');
            localStorage.removeItem('userType');
            sessionStorage.removeItem('userId');
            sessionStorage.removeItem('userType');
        }
        return {
            token,
            // 修改：只有有 token 時才讀 userId/userType，否則給空字串
            userId: token ? (localStorage.getItem('userId') || sessionStorage.getItem('userId') || '') : '',
            userType: token ? (localStorage.getItem('userType') || sessionStorage.getItem('userType') || '') : '',
            remember: localStorage.getItem('remember') === '1',
            profile: null, // 存完整會員資料
        };
    },
    getters: {
        isAuthed: (s) => !!s.token,
        jwtPayload: (s) => s.token ? decodeJwtPayload(s.token) : null,
        isAdmin: (s) => String(s.userType).toLowerCase() === 'admin', // 視你的實際字樣調整
        isMember: (s) => String(s.userType).toLowerCase() === 'member',
        isStore: (s) => String(s.userType).toLowerCase() === 'store',

        // 若 state 沒同步過，也可臨時從 token 解析（保險）
        // memberId: (s) => s.userId || extractClaims(s.token).userId,

        // 安全取 memberId：優先 state.userId，否則從 token.sub 解析 (測試加上來 By錦鴻)
        memberId: (s) => s.profile?.memberId || null,

        // 改名為 resolvedUserType，避免和 state.userType 撞名 (測試加上來 By錦鴻)
        resolvedUserType: (s) => {
            const payload = decodeJwtPayload(s.token);
            return s.userType || payload?.userType || '';
        },
    },
    actions: {
        setRemember(v) {
            this.remember = !!v;
            this.remember = !!v;
            localStorage.setItem('remember', this.remember ? '1' : '');
            if (this.token) {
                // 依「記住我」把 token 放正確的存放區
                if (this.remember) { localStorage.setItem('token', this.token); sessionStorage.removeItem('token'); }
                else { sessionStorage.setItem('token', this.token); localStorage.removeItem('token'); }
            }
        },

        _persistToken(token) {
            this.token = token || '';
            // 記住我 → 存 localStorage；否則存 sessionStorage
            if (this.remember) {
                localStorage.setItem('token', this.token);
                sessionStorage.removeItem('token');
            } else {
                sessionStorage.setItem('token', this.token);
                localStorage.removeItem('token');
            }
        },

        _persistProfile({ userId, userType }) {
            this.userId = userId || '';
            this.userType = userType || '';
            if (this.remember) {
                localStorage.setItem('userId', this.userId);
                localStorage.setItem('userType', this.userType);
                sessionStorage.removeItem('userId');
                sessionStorage.removeItem('userType');
            } else {
                sessionStorage.setItem('userId', this.userId);
                sessionStorage.setItem('userType', this.userType);
                localStorage.removeItem('userId');
                localStorage.removeItem('userType');
            }
        },

        async login(identifier, password, userType) {
            const { data } = await api.post('/api/loginPost', { email: identifier, password, userType });

            if (!data?.success || !data?.token) {
                throw new Error(data?.message || '登入失敗');
            }
            if (isExpired(data.token)) {
                throw new Error('收到的 Token 已過期');
            }
            // 儲存 token / userId / userType
            this._persistToken(data.token);
            // this._persistProfile({ userId: data.userId || identifier, userType: data.userType });
            this._persistProfile({ userId: data.userId, userType: data.userType });


            try {
                const res = await api.get(`/api/members/profile`, {
                    headers: { Authorization: `Bearer ${this.token}` }
                });
                this.profile = res.data;
            } catch (err) {
                console.error("載入會員資料失敗", err);
                this.profile = null;
            }

            // 苔英新增：可以解析token回來的字串拿出userId存到pinia，後續就可使用
            // const subObject = JSON.parse(payload.sub);
            // const userId = subObject.userId;

            return data;
        },

        async initFromStorage() {
            // App 啟動時呼叫一次：同步舊 token 的 claims；若過期就清掉
            if (!this.token) return;

            if (isExpired(this.token)) {
                await this.logout();
                return;
            }
            // this._persistProfile(this.token);
            // decode JWT payload 取出 userId, userType
            const payload = decodeJwtPayload(this.token);
            this._persistProfile({
                userId: payload?.userId,
                userType: payload?.userType
            });

            // 新增：重整後自動去後端撈會員資料(By 錦鴻)
            try {
                const res = await api.get(`/api/members/profile`, {
                    headers: { Authorization: `Bearer ${this.token}` }
                });
                this.profile = res.data;
            } catch (err) {
                console.error("重整後載入會員資料失敗", err);
                this.profile = null;
            }
        },

        async logout() {
            try {
                await api.post('/api/logoutPost', null, { withCredentials: true });
            } catch (e) {

            }

            this.token = '';
            this.userId = '';
            this.userType = '';
            this.profile = null;

            localStorage.removeItem('token');
            localStorage.removeItem('userType');
            localStorage.removeItem('userId');
            sessionStorage.removeItem('token');

            ['token', 'access_token', 'refresh_token'].forEach((name) => {
                document.cookie = `${name}=; Max-Age=0; path=/`;
                const host = location.hostname.split('.');
                if (host.length >= 2) {
                    const root = `.${host.slice(-2).join('.')}`;
                    document.cookie = `${name}=; Max-Age=0; path=/; domain=${root}`;
                }
            });

        },
    },
});
