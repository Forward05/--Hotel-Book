<template>
    <div class="welcome-container">
        <div class="orca-background">
            <div class="blob blob-1"></div>
            <div class="blob blob-2"></div>
            <div class="blob blob-3"></div>
        </div>

        <transition name="orca-fade" appear>
            <div class="content-glass">
                <div class="text-section">
                    <div class="status-badge">
                        <span class="dot-inner"></span>
                        <span class="status-text">SYSTEM ACTIVE</span>
                    </div>

                    <h1 class="welcome-text">
                        <span class="greeting">Hi,</span>
                        <span class="username">{{ userName }}</span>
                    </h1>
                    <p class="motto">探索舒适与科技的完美交汇</p>

                    <div class="stats-row">
                        <div class="stat-item">
                            <span class="stat-label">Local Time</span>
                            <span class="stat-value">{{ currentTime.split(' ')[1] }}</span>
                        </div>
                        <div class="stat-divider"></div>
                        <div class="stat-item">
                            <span class="stat-label">Status</span>
                            <span class="stat-value">Online</span>
                        </div>
                    </div>

                    <div class="action-row">
                        <el-button class="btn-primary" @click="$router.push('/user/self')">
                            进入个人中心
                        </el-button>
                        <el-button class="btn-ghost" @click="showTip">系统公告</el-button>
                    </div>
                </div>

                <div class="visual-section">
                    <div class="abstract-shape">
                        <el-icon class="icon-focus">
                            <Management />
                        </el-icon>
                        <div class="pulse-ring"></div>
                        <div class="pulse-ring delay"></div>
                    </div>
                </div>
            </div>
        </transition>
    </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { Management } from '@element-plus/icons-vue'
import { useTokenStore } from '@/stores/token.js'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
const router=useRouter()

const tokenStore = useTokenStore()
const userName = ref(tokenStore.userInfo?.username || 'Guest')
const currentTime = ref(new Date().toLocaleString())
let timer = null

onMounted(() => {
    timer = setInterval(() => {
        currentTime.value = new Date().toLocaleString()
    }, 1000)
})

onUnmounted(() => {
    if (timer) clearInterval(timer)
})

const showTip = () => {
    router.push('/user/messagecenter')
}
</script>

<style scoped>
.welcome-container {
    height: calc(100vh - 120px);
    display: flex;
    align-items: center;
    justify-content: center;
    position: relative;
    overflow: hidden;
    background: linear-gradient(135deg, #fffcf5 0%, #f7e8d0 100%);
}

/* ---- ORCA 流体背景 ---- */
.orca-background {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    z-index: 0;
}

.blob {
    position: absolute;
    filter: blur(80px);
    border-radius: 50%;
    opacity: 0.4;
    animation: move 20s infinite alternate;
}

.blob-1 {
    width: 400px;
    height: 400px;
    background: #fffcf5;
    top: -100px;
    right: -100px;
}

.blob-2 {
    width: 300px;
    height: 300px;
    background: #f7e8d0;
    bottom: -50px;
    left: -50px;
    animation-duration: 15s;
}

.blob-3 {
    width: 250px;
    height: 250px;
    background: #2dd4bf;
    top: 20%;
    left: 10%;
    animation-duration: 25s;
}

/* ---- 玻璃态卡片 ---- */
.content-glass {
    z-index: 1;
    width: 90%;
    max-width: 1000px;
    padding: 80px;
    background: rgba(255, 255, 255, 0.7);
    backdrop-filter: blur(20px);
    -webkit-backdrop-filter: blur(20px);
    border-radius: 40px;
    border: 1px solid rgba(255, 255, 255, 0.5);
    display: flex;
    align-items: center;
    box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.05);
}

/* ---- 文字设计 ---- */
.status-badge {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 6px 16px;
    background: #000;
    border-radius: 100px;
    margin-bottom: 24px;
}

.dot-inner {
    width: 6px;
    height: 6px;
    background: #2dd4bf;
    border-radius: 50%;
    box-shadow: 0 0 10px #2dd4bf;
}

.status-text {
    color: #fff;
    font-size: 10px;
    letter-spacing: 2px;
    font-weight: bold;
}

.welcome-text {
    font-size: 4rem;
    font-weight: 800;
    margin: 0;
    line-height: 1.1;
    color: #1e293b;
}

.greeting {
    display: block;
    font-weight: 300;
    color: #64748b;
}

.motto {
    margin-top: 15px;
    font-size: 1.1rem;
    color: #94a3b8;
    letter-spacing: 1px;
}

/* ---- 数据统计样式 ---- */
.stats-row {
    display: flex;
    align-items: center;
    gap: 30px;
    margin: 40px 0;
}

.stat-item {
    display: flex;
    flex-direction: column;
}

.stat-label {
    font-size: 12px;
    color: #94a3b8;
    text-transform: uppercase;
}

.stat-value {
    font-size: 1.5rem;
    font-weight: 600;
    color: #1e293b;
}

.stat-divider {
    width: 1px;
    height: 30px;
    background: #e2e8f0;
}

/* ---- 按钮 ---- */
.action-row {
    display: flex;
    gap: 15px;
}

.btn-primary {
    height: 50px;
    padding: 0 30px;
    border-radius: 15px;
    background: #000;
    border: none;
    color: #fff;
    font-weight: 600;
    transition: transform 0.3s;
}

.btn-primary:hover {
    background: #333;
    transform: translateY(-2px);
}

.btn-ghost {
    height: 50px;
    padding: 0 30px;
    border-radius: 15px;
    border: 1px solid #e2e8f0;
    background: transparent;
    font-weight: 600;
}

/* ---- 视觉动画 ---- */
.visual-section {
    flex: 1;
    display: flex;
    justify-content: flex-end;
}

.abstract-shape {
    position: relative;
    width: 200px;
    height: 200px;
    display: flex;
    align-items: center;
    justify-content: center;
}

.icon-focus {
    font-size: 80px;
    color: #000;
    z-index: 2;
}

.pulse-ring {
    position: absolute;
    width: 100%;
    height: 100%;
    border: 1px solid #000;
    border-radius: 50%;
    animation: pulse-out 4s infinite;
    opacity: 0;
}

.pulse-ring.delay {
    animation-delay: 2s;
}

/* ---- 关键帧动画 ---- */
@keyframes move {
    from {
        transform: translate(0, 0);
    }

    to {
        transform: translate(50px, 100px);
    }
}

@keyframes pulse-out {
    0% {
        transform: scale(0.5);
        opacity: 0.5;
    }

    100% {
        transform: scale(1.5);
        opacity: 0;
    }
}

/* 进场动画 */
.orca-fade-enter-active {
    transition: all 1s cubic-bezier(0.22, 1, 0.36, 1);
}

.orca-fade-enter-from {
    opacity: 0;
    transform: scale(0.95) translateY(30px);
}

/* 响应式 */
@media (max-width: 900px) {
    .content-glass {
        flex-direction: column;
        padding: 40px;
        text-align: center;
    }

    .visual-section {
        display: none;
    }

    .stats-row,
    .action-row {
        justify-content: center;
    }

    .welcome-text {
        font-size: 2.5rem;
    }
}
</style>