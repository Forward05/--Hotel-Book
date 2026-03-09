import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useTokenStore } from '@/stores/token.js'
const baseURL = '/api'
const instance = axios.create({ baseURL });
import router from '@/router'

//请求拦截器
instance.interceptors.request.use(
    config => {
        const tokenStore = useTokenStore();
        if (tokenStore.token) {
            config.headers.Authorization ="Bearer "+tokenStore.token;
        }
        return config;
    },
    err => {
        return Promise.reject(err)
    }
)

// 响应拦截器
instance.interceptors.response.use(
    result => {
        // 确保 data 存在且为对象
        if(result && result.data) {
            if (result.data.code === 200 || result.data.code == null) {
                return result.data;
            }
            ElMessage.error(result.data.msg ? result.data.msg : '服务异常');
            return Promise.reject(result.data);
        } else {
            // 处理意外情况
            ElMessage.error('未知的服务响应格式');
            return Promise.reject({ message: 'Unexpected response format' });
        }
    },
    err => {
        if(err.response) {
            if (err.response.status === 401) {
                ElMessage.error('请先登录');
                router.push('/login');
            } else {
                ElMessage.error(err.response.data ? (err.response.data.msg || '请求失败') : '请求失败');
            }
        } else {
            // 当 err.response 不存在时，可能是网络错误或其他原因
            ElMessage.error('无法连接到服务器');
        }
        return Promise.reject(err);
    }
);

export default instance;