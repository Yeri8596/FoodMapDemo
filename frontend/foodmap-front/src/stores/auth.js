import { defineStore } from 'pinia';
import api from '@/plugins/axios';
import { decodeJwtPayload } from '@/util/JwtUtil';
import VueRecaptcha from 'vue3-recaptcha2';


function isExpired(token) {
    const p = decodeJwtPayload(token);
    if (!p?.exp) return false;              // 沒 exp 就不主動判斷過期
    const nowSec = Math.floor(Date.now() / 1000);
    return p.exp <= nowSec;
}


export const useAuthStore = defineStore('auth', {
    state: () => ({
        token: localStorage.getItem('token') || sessionStorage.getItem('token') || '',
        email: localStorage.getItem('email') || sessionStorage.getItem('email') || '',
        userId: localStorage.getItem('userId') || sessionStorage.getItem('userId') || '',
        userType: localStorage.getItem('userType') || sessionStorage.getItem('userType') || '',
        memberId: localStorage.getItem('memberId') || sessionStorage.getItem('memberId') || '',
        remember: localStorage.getItem('remember') === '1', // 記住我
        profile: null, // 新增：存完整會員資料
    }),
    getters: {
        isAuthed: (s) => !!s.token && !isExpired(s.token),
        jwtPayload: (s) => s.token ? decodeJwtPayload(s.token) : null,
        isAdmin: (s) => String(s.userType).toLowerCase() === 'admin', // 視你的實際字樣調整
        isMember: (s) => String(s.userType).toLowerCase() === 'member',
        isStore: (s) => String(s.userType).toLowerCase() === 'store',
    },
    actions: {
        setRemember(v) {
            this.remember = !!v;
            localStorage.setItem('remember', this.remember ? '1' : '');
            if (this.token) {
                this._persistToken(this.token);
                this._persistProfile({
                    email: this.email,
                    userId: this.userId,
                    userType: this.userType,
                    memberId: this.memberId,
                });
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
        _persistProfile({ email, userId, userType, memberId }) {
            // enabled: true,
            this.email = email || '';
            this.userId = userId || '';
            this.userType = userType || '';
            this.memberId = memberId || '';
            if (this.remember) {
                localStorage.setItem('email', this.email);
                localStorage.setItem('userId', this.userId);
                localStorage.setItem('userType', this.userType);
                localStorage.setItem('memberId', this.memberId);
                sessionStorage.removeItem('email');
                sessionStorage.removeItem('userId');
                sessionStorage.removeItem('userType');
                sessionStorage.removeItem('memberId');
            } else {
                sessionStorage.setItem('email', this.email);
                sessionStorage.setItem('userId', this.userId);
                sessionStorage.setItem('userType', this.userType);
                sessionStorage.setItem('memberId', this.memberId);
                localStorage.removeItem('email');
                localStorage.removeItem('userId');
                localStorage.removeItem('userType');
                localStorage.removeItem('memberId');
            }
        },

        //=====================store========================
        
        async storeLogin(identifier, password, userType) {
            const { data } = await api.post('/api/storeLoginPost', { email: identifier, password, userType });
            console.log(data);

            if (!data?.success || !data?.token) {
                throw new Error(data?.message || '登入失敗');
            }
            if (isExpired(data.token)) {
                throw new Error('收到的 Token 已過期');
            }
            // 儲存 token / userId / userType
            this._persistToken(data.token);
            this._persistProfile({ email: data.email || identifier, userId: data.userId, userType: data.userType });

            try {
                let res = null;

                // 根據 userType 判斷要打哪個 API
                // if (this.userType.toLowerCase() === 'member') {
                //     res = await api.get(`/api/members/profile`, {
                //         headers: { Authorization: `Bearer ${data.token}` }
                //     });
                //     this.profile = res.data;
                //     this.memberId = res.data.memberId; // 會員專用
                // } else if (
                    this.userType.toLowerCase() === 'store'
                // ) {
                    res = await api.get(`/api/stores/GET/admin/stores`, {
                        headers: { Authorization: `Bearer ${data.token}` }
                    });
                    this.profile = res.data;
                // }
                // 再更新 local/sessionStorage
                // this._persistProfile({
                //     email: this.email,
                //     userId: this.userId,
                //     userType: this.userType,
                //     memberId: this.memberId,
                // });
            } catch (err) {
                console.error("載入會員資料失敗", err);
                this.profile = null;
            }

            // 苔英新增：可以解析token回來的字串拿出userId存到pinia，後續就可使用
            // const subObject = JSON.parse(payload.sub);
            // const userId = subObject.userId;

            return data;
        },




        // =====================member======================


        async memberLogin(identifier, password, userType) {
            const { data } = await api.post('/api/memberLoginPost', { email: identifier, password, userType });
            console.log(data);

            if (!data?.success || !data?.token) {
                throw new Error(data?.message || '登入失敗');
            }
            if (isExpired(data.token)) {
                throw new Error('收到的 Token 已過期');
            }
            // 儲存 token / userId / userType
            this._persistToken(data.token);
            this._persistProfile({ email: data.email || identifier, userId: data.userId, userType: data.userType });

            try {
                // 修正：使用 template literal 的正確語法
                const res = await api.get(`/api/members/profile`, {
                    headers: { Authorization: `Bearer ${data.token}` }
                });
                this.profile = res.data;
                this.memberId = res.data.memberId;
                // 再更新 local/sessionStorage
                this._persistProfile({
                    email: this.email,
                    userId: this.userId,
                    userType: this.userType,
                    memberId: this.memberId,
                });
            } catch (err) {
                console.error("載入會員資料失敗", err);
                this.profile = null;
            }

            return data;
        },

        //===============================normal login ====================


        async login(identifier, password, userType) {
            const { data } = await api.post('/api/loginPost', { email: identifier, password, userType });
            console.log(data);

            if (!data?.success || !data?.token) {
                throw new Error(data?.message || '登入失敗');
            }
            if (isExpired(data.token)) {
                throw new Error('收到的 Token 已過期');
            }
            // 儲存 token / userId / userType
            this._persistToken(data.token);
            this._persistProfile({ email: data.email || identifier, userId: data.userId, userType: data.userType });

            try {
                let res = null;

                // 根據 userType 判斷要打哪個 API
                if (this.userType.toLowerCase() === 'member') {
                    res = await api.get(`/api/members/profile`, {
                        headers: { Authorization: `Bearer ${data.token}` }
                    });
                    this.profile = res.data;
                    this.memberId = res.data.memberId; // 會員專用
                } else if (this.userType.toLowerCase() === 'store') {
                    res = await api.get(`/api/stores/GET/admin/stores`, {
                        headers: { Authorization: `Bearer ${data.token}` }
                    });
                    this.profile = res.data;
                }
                // 再更新 local/sessionStorage
                this._persistProfile({
                    email: this.email,
                    userId: this.userId,
                    userType: this.userType,
                    memberId: this.memberId,
                });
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
                console.log('logout')
                return;
            }
            const payload = decodeJwtPayload(this.token);

            try {
                let res = null;

                // 根據 userType 判斷要打哪個 API
                if (this.userType.toLowerCase() === 'member') {
                    res = await api.get(`/api/members/profile`, {
                        headers: { Authorization: `Bearer ${this.token}` }
                    });
                    this.profile = res.data;
                    this.memberId = res.data.memberId;
                } else if (this.userType.toLowerCase() === 'store') {
                    res = await api.get(`/api/stores/GET/admin/stores`, {
                        headers: { Authorization: `Bearer ${this.token}` }
                    });
                    this.profile = res.data;
                }
                this._persistProfile({
                    email: this.email,
                    userId: this.userId,
                    userType: this.userType,
                    memberId: this.memberId,
                });
            } catch (err) {
                console.error("載入會員資料失敗", err);
                this.profile = null;
            }
        },

        async logout() {
            try {
                // 修正：使用 template literal 的正確語法
                await api.post('/api/logoutPost', null, {
                    headers: {
                        Authorization: `Bearer ${this.token}`
                    }
                });
            } catch (e) {
                console.error('登出失敗', e);
            }

            // 清空 state
            this.email = '';
            this.token = '';
            this.userId = '';
            this.userType = '';
            this.memberId = '';
            this.profile = null;

            // 逐一移除 localStorage / sessionStorage
            const keys = ['token', 'email', 'userId', 'userType', 'memberId', 'remember'];
            keys.forEach((k) => {
                localStorage.removeItem(k);
                sessionStorage.removeItem(k);
            });

            // 清掉 cookie（避免殘留）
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
