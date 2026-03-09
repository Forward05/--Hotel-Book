<template>
    <div class="outer-center">
        <div class="signup-container" :class="{ swapped: isSwapped }">
            <!-- 左侧欢迎区 -->
            <div class="left-section section-slide">
                <div class="content">
                    <h1 class="title" v-if="!isSwapped">Hello,My Friend!</h1>
                    <h1 class="title" v-else>Welcome !</h1>

                    <p class="subtitle" v-if="!isSwapped">
                        To keep connected with us, please login with your personal info.
                    </p>

                    <p class="subtitle" v-else>
                        To keep connected with us, please sign up with your personal info.
                    </p>

                    <el-button type="default" class="sign-in-btn" @click="toggleSwap">
                        Sign In
                    </el-button>
                </div>
            </div>

            <!-- 右侧登录区 -->
            <div class="right-section section-slide">
                <div class="form-container">
                    <h2 class="form-title" v-if="isSwapped">Create Account</h2>
                    <h2 class="form-title" v-else>Use Your Account</h2>
                    <!-- 社交登录 -->
                    <div class="social-login" v-if="isSwapped">
                        <el-button class="social-btn">
                            <img src="F:\Spring\Cafeteria_Page\cafeteria_page\src\images\facebook.png" alt="">
                        </el-button>
                        <el-button class="social-btn">
                            <img src="F:\Spring\Cafeteria_Page\cafeteria_page\src\images\linkedin.png" alt="">
                        </el-button>
                        <el-button class="social-btn">
                            <img src="F:\Spring\Cafeteria_Page\cafeteria_page\src\images\wechat.png" alt="">
                        </el-button>
                    </div>

                    <p class="divider">or use email for registration</p>

                    <!-- 登录表单 -->
                    <el-form :model="loginForm" :rules="rules" ref="loginFormRef" label-position="top"
                        @submit.prevent="handleLogin" v-if="!isSwapped">
                        <el-form-item label="Name" prop="username">
                            <el-input v-model="loginForm.username" placeholder="Enter your full name" clearable />
                        </el-form-item>

                        <el-form-item label="Password" prop="password">
                            <el-input v-model="loginForm.password" type="password" placeholder="Create a password"
                                show-password />
                        </el-form-item>

                        <!-- 验证码部分 -->
                        <el-form-item prop="captchaCode">
                            <div class="captcha-container">
                                <!-- 验证码输入框 -->
                                <el-input v-model="loginForm.captchaCode" type="text" placeholder="验证码"
                                    prefix-icon="PictureRounded" clearable autocomplete="off" size="large" maxlength="4"
                                    class="captcha-input" />

                                <!-- 验证码图片 -->
                                <div class="captcha-image-wrapper" @click="refreshCaptcha">
                                    <el-image :src="captchaImage" alt="验证码" fit="cover"
                                        :class="{ 'loading': !captchaImage }">
                                        <template #placeholder>
                                            <div class="image-loading">加载中...</div>
                                        </template>
                                    </el-image>
                                    <div class="captcha-refresh-overlay">
                                        <span>刷新</span>
                                    </div>
                                </div>
                            </div>
                        </el-form-item>

                        <el-form-item>
                            <div class="remember-group">
                                <el-checkbox v-model="rememberMe" class="remember-checkbox">
                                    记住我
                                </el-checkbox>
                                <a href="#" class="forgot-link">忘记密码？</a>
                            </div>
                        </el-form-item>


                        <el-form-item>
                            <el-button class="submit-btn" type="primary" native-type="submit" :loading="loading"
                                v-if="!isSwapped">
                                {{ loading ? '登录中...' : 'Login In' }}
                            </el-button>

                            <el-button class="submit-btn" type="primary" native-type="submit" :loading="loading" v-else>
                                {{ loading ? '注册中...' : 'Sign Up' }}
                            </el-button>
                        </el-form-item>
                    </el-form>

                    <!-- 注册表单 -->
                    <el-form :model="registerForm" :rules="rules" ref="registerFormRef" label-position="top"
                        @submit.prevent="handleRegister" v-else>
                        <el-form-item label="Name" prop="username">
                            <el-input v-model="registerForm.username" placeholder="Enter your full name" clearable />
                        </el-form-item>

                        <el-form-item label="Password" prop="password">
                            <el-input v-model="registerForm.password" type="password" placeholder="Create a password"
                                show-password />
                        </el-form-item>

                        <el-form-item label="rePassword" prop="rePassword" auto-link>
                            <el-input v-model="registerForm.rePassword" type="password"
                                placeholder="Input your password again" show-password />
                        </el-form-item>

                        <!-- 验证码 -->
                        <el-form-item prop="captchaCode">
                            <div class="captcha-container">
                                <!-- 验证码输入框 -->
                                <el-input v-model="registerForm.captchaCode" type="text" placeholder="验证码"
                                    prefix-icon="PictureRounded" clearable autocomplete="off" size="large" maxlength="4"
                                    class="captcha-input" />

                                <!-- 验证码图片 -->
                                <div class="captcha-image-wrapper" @click="refreshCaptcha">
                                    <el-image :src="captchaImage" alt="验证码" fit="cover"
                                        :class="{ 'loading': !captchaImage }">
                                        <template #placeholder>
                                            <div class="image-loading">加载中...</div>
                                        </template>
                                    </el-image>
                                    <div class="captcha-refresh-overlay">
                                        <span>刷新</span>
                                    </div>
                                </div>
                            </div>
                        </el-form-item>



                        <el-form-item>
                            <el-button class="submit-btn" type="primary" native-type="submit" :loading="loading"
                                v-if="!isSwapped">
                                {{ loading ? '登录中...' : 'Login In' }}
                            </el-button>

                            <el-button class="submit-btn" type="primary" native-type="submit" :loading="loading" v-else>
                                {{ loading ? '注册中...' : 'Sign Up' }}
                            </el-button>
                        </el-form-item>
                    </el-form>

                    <p class="login-link">
                        Already have an account?
                        <a @click="toggleSwap">Sign In</a>
                    </p>
                </div>
            </div>
        </div>
    </div>
</template>
<script setup>
import { onMounted, ref, toRaw } from 'vue'
import { ElMessage } from 'element-plus'
import { getCaptchaService } from '@/api/captcha.js'
import { userLoginService, userRegisterService } from '@/api/user.js'
import { useTokenStore } from '@/stores/token.js'

import router from '@/router'
const loading = ref(false)
const loginFormRef = ref(null)
const registerFormRef = ref(null)
const isSwapped = ref(false)
const tokenStore = useTokenStore()

const captchaImage = ref('');
const error = ref('');
const rememberMe = ref('false')
// 表单数据
const loginForm = ref({
    username: '',
    password: '',
    captchaId: '',
    captchaCode: ''

})

const registerForm = ref({
    username: '',
    password: '',
    rePassword: '',
    captchaId: '',
    captchaCode: ''

})


const checkRePassword = (rule, value, callback) => {
    if (value === '') {
        callback(new Error('请输入密码'))
    } else if (value != registerForm.value.password) {
        callback(new Error('密码不一致'))
    } else {
        callback()
    }
}

const rules = {
    username: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
    password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, message: '密码至少6位', trigger: 'blur' }
    ],
    rePassword: [{ validator: checkRePassword, trigger: 'blur' }],
    captchaCode: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { min: 4, max: 4, message: '验证码长度为4个字符', trigger: 'blur' }
    ]
}



const refreshCaptcha = () => {
    captchaImage.value = '';
    loadCaptcha();
};


const loadCaptcha = async () => {
    try {
        const res = await getCaptchaService();

        if (res.code === 200) {
            loginForm.value.captchaId = res.data.captchaId;
            registerForm.value.captchaId = res.data.captchaId;
            captchaImage.value = res.data.captchaImage;
            loginForm.value.captchaCode = '';
            error.value = '';
        }
    } catch (err) {
        ElMessage.error('验证码加载失败，请刷新页面');
        error.value = '验证码加载失败，请刷新页面';
        captchaImage.value = '';
        console.error('❌ 加载失败:', err);
    }
};

const toggleSwap = () => {
    isSwapped.value = !isSwapped.value;
    if (loginFormRef.value) loginFormRef.value.resetFields();
    if (registerFormRef.value) registerFormRef.value.resetFields();
    refreshCaptcha();
};

const initLoginForm = () => {
    loginForm.value.username = '';
    loginForm.value.password = '';
    loginForm.value.captchaId = '';
    loginForm.value.captchaCode = '';
}

const initRegisterForm = () => {
    registerForm.value.username = '';
    registerForm.value.password = '';
    registerForm.value.rePassword = '';
    registerForm.value.captchaId = '';
    registerForm.value.captchaCode = '';
}

const handleLogin = async () => {
    const valid = await loginFormRef.value.validate().catch(() => false)
    if (!valid) return
    loading.value = true
    try {
        console.log(loginForm.value);

        const res = await userLoginService({
            username: loginForm.value.username,
            password: loginForm.value.password,
            captchaKey: loginForm.value.captchaId,
            captcha: loginForm.value.captchaCode
        })

        if (res.code === 200) {
            if (res.data.token && res.data.token.split('.').length === 3) {
                // 存储token
                tokenStore.setToken(res.data.token)
                tokenStore.setUserInfo(res.data.user, res.data.RoleKeys)

                const roles = res.data.RoleKeys || []

                const isAdmin = roles.includes('ADMIN') || roles.includes('HOTEL_MANAGER')

                router.push('/home')

                if (rememberMe.value) {
                    localStorage.setItem('rememberMe', 'true');
                    localStorage.setItem('savedUser', JSON.stringify(tokenStore.userInfo));
                } else {
                    localStorage.removeItem('rememberMe');
                    localStorage.removeItem('savedUser');
                }

                ElMessage.success('登录成功！');
                console.log("登录结果:", res.data);

                router.push('/home');
            } else {
                console.error('无效的JWT令牌:', res.data.token);
                error.value = '登录失败：无效的令牌格式';
                ElMessage.error('登录失败：无效的令牌格式');
                refreshCaptcha();
            }
        } else {
            error.value = res.msg || '登录失败';
            if (res.code === 400) {
                ElMessage.error(res.msg || '登录失败');
                refreshCaptcha();
            }
        }
    } catch (error) {
        console.error("登录请求失败:", error);
        loadCaptcha()
        initLoginForm()
    } finally {
        loading.value = false
    }

}

const handleRegister = async () => {
    const valid = await registerFormRef.value.validate().catch(() => false)
    if (!valid) return
    loading.value = true
    try {
        const result = await userRegisterService({
            username: registerForm.value.username,
            password: registerForm.value.password,
            rePassword: registerForm.value.rePassword,
            captchaKey: registerForm.value.captchaId,
            captcha: registerForm.value.captchaCode
        })
        console.log(result.message);
        ElMessage.success(result.message || '注册成功')
        isSwapped.value = false; 
        refreshCaptcha();
        router.push('/login')
    } catch (error) {
        console.error("登录请求失败:", error);
        loadCaptcha()
        initRegisterForm()
    } finally {
        loading.value = false
    }

}


onMounted(() => {
    const savedUser = JSON.parse(localStorage.getItem('savedUser'));
    if (savedUser) {
        console.log("内存用户：",savedUser);
        loginForm.value.username = savedUser.userName;
        rememberMe.value = true;
        router.push('/home')
    } else {
        loadCaptcha();
    }

    //   loadCaptcha();


})
</script>

<style scoped>
.outer-center {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 100vh;
    background: #f0f2f5;
    padding: 20px;
}

.signup-container {
    width: 70%;
    height: 80vh;
    position: relative;
    overflow: hidden;
    border-radius: 16px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
    transition: all 0.7s ease;
}

/* 左侧：欢迎区 */
.left-section {
    width: 100%;
    height: 100%;
    background:
        linear-gradient(rgba(0, 0, 0, 0.5), rgba(0, 0, 0, 0.5)),
        url('https://youimg1.c-ctrip.com/target/0100s120004geaie0FEE8_D_10000_1200.jpg?proc=autoorient') center/cover no-repeat;
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    position: relative;
    overflow: hidden;
}

.content {
    text-align: center;
    z-index: 1;
    max-width: 400px;
    padding: 2rem;
    border-radius: 10px;
}

.title {
    font-size: 2.5rem;
    font-weight: 700;
    margin-bottom: 1rem;
    letter-spacing: 1px;
}

.subtitle {
    font-size: 1.1rem;
    color: rgba(255, 255, 255, 0.8);
    margin-bottom: 2rem;
    line-height: 1.6;
}

.sign-in-btn {
    background: rgba(255, 255, 255, 0.2);
    color: #fff;
    border: 1px solid rgba(255, 255, 255, 0.3);
    backdrop-filter: blur(10px);
    font-size: 1rem;
    padding: 12px 30px;
    border-radius: 30px;
    transition: all 0.3s ease;
    cursor: pointer;
    letter-spacing: 0.5px;
}

.sign-in-btn:hover {
    background: rgba(255, 255, 255, 0.3);
    transform: translateY(-2px);
    box-shadow: 0 5px 15px rgba(255, 255, 255, 0.2);
}

/* 右侧：注册区 */
.right-section {
    width: 100%;
    height: 100%;
    background: #f9fafb;
    display: flex;
    align-items: center;
    justify-content: center;
    padding-top: 10px;
    padding-bottom: 10px;
}

.form-container {
    width: 100%;
    max-width: 420px;
    padding: 2.5rem;
    background: #fff;
    border-radius: 16px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
    border: 1px solid #e5e7eb;
}

.form-title {
    font-size: 1.8rem;
    font-weight: 600;
    color: #111827;
    text-align: center;
    margin-bottom: 1.5rem;
    letter-spacing: 0.5px;
}

.social-login {
    display: flex;
    justify-content: center;
    gap: 1rem;
    margin-bottom: 1.5rem;
}

.social-btn {
    width: 30px;
    height: 30px;
    font-size: 1.2rem;
    background: #f3f4f6;
    border-color: #d1d5db;
    border-radius: 25px;
    color: #4b5563;
    transition: all 0.3s ease;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0;
    overflow: hidden;
}

.social-btn img {
    width: 24px;
    height: 24px;
    object-fit: contain;
    transition: transform 0.3s ease;
}

.social-btn:hover {
    background: #e5e7eb;
    transform: translateY(-2px) scale(1.05);
}

.social-btn:hover img {
    transform: scale(1.1);
}

.divider {
    text-align: center;
    color: #6b7280;
    font-size: 0.9rem;
    margin: 1.5rem 0;
    position: relative;
}

.divider::before,
.divider::after {
    content: '';
    position: absolute;
    top: 50%;
    width: 40%;
    height: 1px;
    background: #e5e7eb;
}

.divider::before {
    left: 0;
}

.divider::after {
    right: 0;
}

.submit-btn {
    width: 100%;
    height: 48px;
    font-size: 1.1rem;
    font-weight: 600;
    border-radius: 12px;
    background: linear-gradient(45deg, #3b82f6, #2563eb);
    border: none;
    box-shadow: 0 5px 15px rgba(59, 130, 246, 0.3);
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    cursor: pointer;
    color: white;
    letter-spacing: 0.5px;
}

.submit-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 20px rgba(59, 130, 246, 0.4);
    background: linear-gradient(45deg, #2563eb, #1d4ed8);
}

.submit-btn.loading {
    background: linear-gradient(45deg, #9ca3af, #6b7280);
    cursor: wait;
}

.submit-btn.loading:hover {
    transform: none;
    box-shadow: none;
}

.login-link {
    text-align: center;
    margin-bottom: 2rem;
    color: #6b7280;
    font-size: 0.95rem;
}

.login-link a {
    color: #3b82f6;
    text-decoration: none;
    font-weight: 500;
    position: relative;
    transition: color 0.3s ease;
}

.login-link a::after {
    content: '';
    position: absolute;
    bottom: -2px;
    left: 0;
    width: 0;
    height: 1px;
    background: #3b82f6;
    transition: width 0.3s ease;
}

.login-link a:hover {
    color: #2563eb;
}

.login-link a:hover::after {
    width: 100%;
}

.remember-group {
    display: flex;
    align-items: center;
    justify-content: space-between;
    width: 100%;
    margin-top: 4px;
}

.remember-checkbox {
    font-size: 0.9rem;
    color: #6b7280;
}

.forgot-link {
    font-size: 0.9rem;
    color: #3b82f6;
    text-decoration: none;
    transition: color 0.3s ease;
}

.forgot-link:hover {
    color: #2563eb;
}

.section-slide {
    position: absolute;
    top: 0;
    bottom: 0;
    width: 50%;
    transition: transform 0.7s cubic-bezier(0.4, 0, 0.2, 1);
    will-change: transform;
}

.left-section {
    left: 0;
}

.right-section {
    right: 0;
}

.swapped .left-section {
    transform: translateX(100%);
}

.swapped .right-section {
    transform: translateX(-100%);
}

/* 输入框样式 */
.el-input__wrapper {
    border-radius: 8px !important;
    border: 1px solid #e5e7eb !important;
    transition: border-color 0.3s ease;
    padding: 10px 12px !important;
}

.el-input__wrapper:focus-within {
    border-color: #3b82f6 !important;
    box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.2) !important;
}

/* 验证码输入框 */
/* 验证码容器：水平排列，等高 */
.captcha-container {
    display: flex;
    align-items: stretch;
    /* 确保输入框和图片高度一致 */
    gap: 8px;
    /* 输入框和图片之间的间距 */
    width: 100%;
}

/* 验证码输入框 */
.captcha-input .el-input__wrapper {
    border-radius: 8px 0 0 8px !important;
    border-right: none !important;
    padding: 0 12px !important;
    height: 40px;
    font-size: 1rem;
}

/* 验证码图片容器 */
.captcha-image-wrapper {
    width: 100px;
    height: 40px;
    border: 1px solid #e5e7eb;
    border-left: none;
    border-radius: 0 8px 8px 0;
    cursor: pointer;
    overflow: hidden;
    position: relative;
    transition: all 0.3s ease;
    display: flex;
    align-items: center;
    justify-content: center;
}

.captcha-image-wrapper:hover {
    border-color: #3b82f6;
    transform: scale(1.02);
    box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.2);
}

/* 验证码图片 */
.captcha-image-wrapper .el-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

/* 加载中的占位图 */
.image-loading {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    background: #f3f4f6;
    color: #6b7280;
    font-size: 0.8rem;
}

/* 刷新覆盖层 */
.captcha-refresh-overlay {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.2);
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0;
    transition: opacity 0.3s ease;
    color: white;
    font-size: 0.8rem;
    pointer-events: none;
    border-radius: 0 8px 8px 0;
}

.captcha-image-wrapper:hover .captcha-refresh-overlay {
    opacity: 1;
}

/* 加载状态 */
.captcha-image-wrapper.loading {
    background: #f3f4f6;
    border-color: #d1d5db;
}

.captcha-image-wrapper.loading .el-image {
    opacity: 0.5;
}

/* 响应式设计 */
@media (max-width: 768px) {
    .signup-container {
        width: 95%;
        height: auto;
        flex-direction: column;
    }

    .left-section,
    .right-section {
        width: 100%;
        height: auto;
        min-height: 300px;
        transform: none !important;
        position: static;
    }

    .form-container {
        padding: 1.5rem;
        max-width: 100%;
    }

    .title {
        font-size: 2rem;
    }

    .subtitle {
        font-size: 1rem;
    }

    .social-login {
        gap: 0.5rem;
    }

    .social-btn {
        width: 40px;
        height: 40px;
        font-size: 1rem;
    }

    .submit-btn {
        height: 44px;
        font-size: 1rem;
    }
}
</style>
