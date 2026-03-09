import { defineStore } from 'pinia';

export const useTokenStore = defineStore('token', {
    state: () => ({
        token: '',
        userInfo: null, // 插件会自动从本地恢复
    }),
    actions: {
        setToken(token) {
            this.token = token;
        },
        setUserInfo(user, roles) {
            // 插件会自动监测到数据变化并存入 localStorage
            this.userInfo = { ...user, roles: roles };
        },
        clearToken() {
            this.token = '';
            this.userInfo = null;
            // 插件会自动清空对应的 localStorage 
        }
    },
    getters: {
        isAuthenticated: (state) => !!state.token,
    },
    // 开启插件功能
    persist: true 
});