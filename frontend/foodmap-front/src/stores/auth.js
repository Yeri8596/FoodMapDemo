import { defineStore } from 'pinia';
import api from '@/plugins/axios';

export const useAuthStore = defineStore('auth', {
    state: () => ({
        token: localStorage.getItem('token') || sessionStorage.getItem('token') || '',
        userEmail: localStorage.getItem('userEmail') || '',
        userType: localStorage.getItem('userType') || '',
        remember: false, // 記住我
    }),
    getters: {
        isAuthed: (s) => !!s.token,
    },
    actions: {
        setRemember(v) { this.remember = !!v; },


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
        _persistProfile({ email, userType }) {
            this.userEmail = email || '';
            this.userType = userType || '';
            localStorage.setItem('userEmail', this.userEmail);
            if (this.userType) localStorage.setItem('userType', this.userType);
        },

        async login(identifier, password) {
            const payload = { email: identifier, password };
            const { data } = await api.post('/user/loginpost', payload);

            if (!data?.success) {
                throw new Error(data?.message || '登入失敗');
            }
            this._persistToken(data.token);
            this._persistProfile({ email: data.user || identifier, userType: data.userType });
            return data;
        },

        logout() {
            this.token = '';
            this.userEmail = '';
            this.userType = '';
            localStorage.removeItem('token');
            localStorage.removeItem('userEmail');
            localStorage.removeItem('userType');
            sessionStorage.removeItem('token');
        },
    },
});
