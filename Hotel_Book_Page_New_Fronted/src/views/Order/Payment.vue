<template>
    <div class="pay-page">
        <!-- 全局加载 -->
        <div v-if="globalLoading" class="global-loading">
            <div class="loading-content">
                <div class="loading-spinner"></div>
                <div class="loading-text">加载支付信息...</div>
            </div>
        </div>

        <!-- 支付处理中 -->
        <div v-if="paying" class="pay-processing">
            <div class="processing-content">
                <div class="processing-spinner"></div>
                <div class="processing-info">
                    <div class="processing-amount">¥{{ paymentData.paymentAmount.toFixed(0) }}</div>
                    <div class="processing-status">支付处理中</div>
                    <div class="processing-tip">
                        <el-icon>
                            <CircleCheck />
                        </el-icon>
                        请勿关闭页面
                    </div>
                </div>
            </div>
        </div>

        <!-- 主要内容区域 -->
        <div class="pay-content" :class="{ 'processing': paying }">
            <!-- 导航栏 -->
            <nav class="pay-nav">
                <div class="nav-left" @click="handleBack">
                    <el-icon>
                        <ArrowLeft />
                    </el-icon>
                    <span>返回修改</span>
                </div>
                <div class="nav-title">安全支付中心</div>
            </nav>

            <!-- 支付卡片 -->
            <div class="pay-card">
                <!-- 倒计时区域 -->
                <div class="countdown-section">
                    <div class="countdown-label">支付剩余时间</div>
                    <div class="countdown-timer" :class="timerClass">{{ formatTime }}</div>
                    <div class="countdown-progress">
                        <div class="progress-bar" :style="{ width: progressWidth }"></div>
                    </div>
                    <div v-if="timeLeft < 60" class="countdown-warning">
                        <el-icon>
                            <Warning />
                        </el-icon>
                        即将超时，请尽快支付
                    </div>
                </div>

                <!-- 订单信息 -->
                <div class="order-info">
                    <div class="info-header">
                        <span class="info-tag">订单信息</span>
                        <h2>确认支付</h2>
                    </div>

                    <div class="info-grid">
                        <div class="info-item">
                            <span class="label">订单号</span>
                            <span class="value code">{{ paymentData.orderNo }}</span>
                        </div>
                        <div class="info-item">
                            <span class="label">酒店</span>
                            <span class="value">{{ orderDetail.hotelName || '--' }}</span>
                        </div>
                        <div class="info-item">
                            <span class="label">入住</span>
                            <span class="value">{{ orderDetail.checkInDate || '--' }}</span>
                        </div>
                        <div class="info-item">
                            <span class="label">离店</span>
                            <span class="value">{{ orderDetail.checkOutDate || '--' }}</span>
                        </div>
                        <div class="info-item total">
                            <span class="label">支付金额</span>
                            <span class="value price">¥{{ paymentData.paymentAmount.toFixed(2) }}</span>
                        </div>
                    </div>
                </div>

                <!-- 支付方式 -->
                <div class="payment-methods">
                    <div class="methods-title">选择支付方式</div>
                    <div class="methods-grid">
                        <div class="method-card"
                            :class="{ 'active': paymentData.paymentMethod === 1, 'disabled': timeLeft <= 0 }"
                            @click="selectMethod(1)">
                            <div class="method-icon alipay">
                                <el-icon>
                                    <CreditCard />
                                </el-icon>
                            </div>
                            <div class="method-details">
                                <div class="method-name">支付宝</div>
                                <div class="method-desc">安全快捷</div>
                                <span v-if="paymentData.paymentMethod === 1" class="method-recommend">推荐</span>
                            </div>
                            <div class="method-check"></div>
                        </div>

                        <div class="method-card"
                            :class="{ 'active': paymentData.paymentMethod === 2, 'disabled': timeLeft <= 0 }"
                            @click="selectMethod(2)">
                            <div class="method-icon wechat">
                                <el-icon>
                                    <ChatDotRound />
                                </el-icon>
                            </div>
                            <div class="method-details">
                                <div class="method-name">微信支付</div>
                                <div class="method-desc">便捷支付</div>
                                <span v-if="paymentData.paymentMethod === 2" class="method-recommend">推荐</span>
                            </div>
                            <div class="method-check"></div>
                        </div>
                    </div>

                    <div v-if="timeLeft <= 0" class="methods-disabled">
                        <el-icon>
                            <WarningFilled />
                        </el-icon>
                        订单已超时，无法支付
                    </div>
                </div>

                <!-- 操作按钮 -->
                <div class="action-buttons">
                    <button class="btn-pay"
                        :class="{ 'loading': paying, 'disabled': timeLeft <= 0 || !paymentData.paymentMethod || paying }"
                        @click="handlePay" :disabled="timeLeft <= 0 || !paymentData.paymentMethod || paying">
                        <template v-if="!paying">
                            <el-icon>
                                <Lock />
                            </el-icon>
                            {{ timeLeft > 0 ? `支付 ¥${paymentData.paymentAmount.toFixed(2)}` : '已超时' }}
                        </template>
                        <template v-else>
                            <div class="btn-spinner"></div>
                            支付中...
                        </template>
                    </button>

                    <button class="btn-cancel" @click="handleAbortPay" :disabled="paying">
                        取消订单
                    </button>
                </div>

                <!-- 安全提示 -->
                <div class="security-notice">
                    <div class="notice-item">
                        <el-icon>
                            <CircleCheck />
                        </el-icon>
                        <span>加密传输，保障安全</span>
                    </div>
                    <div class="notice-item">
                        <el-icon>
                            <Lock />
                        </el-icon>
                        <span>第三方支付，不保存密码</span>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue';
import { useTokenStore } from '@/stores/token.js';
import { useRoute, useRouter } from 'vue-router';
import {
    ArrowLeft,
    Lock,
    CircleCheck,
    Warning,
    WarningFilled,
    CreditCard,
    ChatDotRound,
} from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { PayService } from '@/api/pay.js';
import { cancelOrderService, getPayDetailService, getOrderDetailService } from '@/api/order.js';

const router = useRouter();
const route = useRoute();
const tokenStore = useTokenStore();

// 状态管理
const globalLoading = ref(false);
const paying = ref(false);
const timeLeft = ref(0);
const timer = ref(null);

// 数据
const orderDetail = reactive({
    hotelName: '',
    checkInDate: '',
    checkOutDate: ''
});

const paymentData = reactive({
    orderNo: route.query.orderNo || '',
    paymentAmount: 0,
    paymentMethod: 1
});

// 计算属性
const formatTime = computed(() => {
    if (timeLeft.value <= 0) return '00:00';
    const m = Math.floor(timeLeft.value / 60);
    const s = timeLeft.value % 60;
    return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
});

const progressWidth = computed(() => {
    const total = 600;
    return `${(timeLeft.value / total) * 100}%`;
});

const timerClass = computed(() => {
    if (timeLeft.value < 30) return 'danger';
    if (timeLeft.value < 60) return 'warning';
    return '';
});

// 方法
const validateOrderNo = () => {
    if (!paymentData.orderNo) {
        ElMessage.error('订单号无效');
        router.push('/myself/order');
        return false;
    }
    return true;
};

const initPayData = async () => {
    if (!validateOrderNo()) return;

    globalLoading.value = true;
    try {
        const [payRes, detailRes] = await Promise.all([
            getPayDetailService(paymentData.orderNo),
            getOrderDetailService(paymentData.orderNo)
        ]);

        if (payRes.code === 200) {
            paymentData.paymentAmount = payRes.data.amount;
            timeLeft.value = payRes.data.remainSeconds || 0;

            if (timeLeft.value > 0) {
                startTimer();
            } else {
                ElMessage.warning('订单已超时，请重新下单');
            }
        } else {
            ElMessage.error(payRes.message || '获取支付信息失败');
            router.push('/myself/order');
        }

        if (detailRes.code === 200) {
            Object.assign(orderDetail, detailRes.data);
        }
    } catch (error) {
        console.error('初始化数据失败:', error);
        ElMessage.error('获取订单信息失败');
        router.push('/myself/order');
    } finally {
        globalLoading.value = false;
    }
};

const startTimer = () => {
    if (timer.value) clearInterval(timer.value);

    timer.value = setInterval(() => {
        if (timeLeft.value > 0) {
            timeLeft.value--;
            if (timeLeft.value === 30) {
                ElMessage.warning('订单将在30秒后过期，请尽快完成支付');
            }
        } else {
            clearInterval(timer.value);
            handleTimeOut();
        }
    }, 1000);
};

const handleTimeOut = () => {
    ElMessage.warning('订单支付已超时');
};

const selectMethod = (method) => {
    if (timeLeft.value <= 0 || paying.value) return;
    paymentData.paymentMethod = method;
};

const handlePay = async () => {
    if (timeLeft.value <= 0 || paying.value) return;

    try {
        await ElMessageBox.confirm(
            `确认支付 ¥${paymentData.paymentAmount.toFixed(2)} 吗？`,
            '确认支付',
            {
                confirmButtonText: '确认支付',
                cancelButtonText: '取消',
                type: 'warning',
                center: true
            }
        );
    } catch {
        return;
    }

    paying.value = true;

    try {
        const res = await PayService({
            userId: tokenStore.userInfo?.id,
            orderNo: paymentData.orderNo,
            paymentAmount: paymentData.paymentAmount,
            paymentMethod: paymentData.paymentMethod
        });

        if (res.code === 200) {
            ElMessage.success('支付成功！');
            localStorage.removeItem(`pay_expire_${paymentData.orderNo}`);

            setTimeout(() => {
                router.push({
                    path: '/myself/order',
                    query: {
                        paymentSuccess: 'true',
                        orderNo: paymentData.orderNo
                    }
                });
            }, 1500);
        } else {
            ElMessage.error(res.message || '支付失败');
            paying.value = false;
        }
    } catch (error) {
        console.error('支付请求失败:', error);
        ElMessage.error('网络异常');
        paying.value = false;
    }
};

const handleAbortPay = async () => {
    if (paying.value) return;

    try {
        await ElMessageBox.confirm(
            '确认取消订单吗？',
            '取消订单',
            {
                confirmButtonText: '确定取消',
                cancelButtonText: '继续支付',
                type: 'warning'
            }
        );

        const res = await cancelOrderService(paymentData.orderNo);
        if (res.code === 200) {
            ElMessage.success('订单已取消');
            localStorage.removeItem(`pay_expire_${paymentData.orderNo}`);
            router.push('/myself/order');
        } else {
            ElMessage.error(res.message || '取消失败');
        }
    } catch (error) {
        if (error !== 'cancel') {
            ElMessage.error('操作失败');
        }
    }
};

const handleBack = () => {
    if (paying.value) {
        ElMessage.warning('支付处理中');
        return;
    }

    ElMessageBox.confirm(
        '返回将取消支付流程，确认返回吗？',
        '确认返回',
        {
            confirmButtonText: '返回',
            cancelButtonText: '继续支付',
            type: 'warning'
        }
    ).then(() => {
        router.back();
    }).catch(() => { });
};

onMounted(() => {
    initPayData();
});

onUnmounted(() => {
    if (timer.value) clearInterval(timer.value);
});
</script>

<style scoped>
.pay-page {
    min-height: 100vh;
    background: #f8f9fa;
    position: relative;
}

/* 全局加载 */
.global-loading {
    position: fixed;
    inset: 0;
    background: rgba(255, 255, 255, 0.95);
    z-index: 9999;
    display: flex;
    align-items: center;
    justify-content: center;
}

.loading-content {
    text-align: center;
    padding: 40px;
    background: white;
    border-radius: 16px;
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}

.loading-spinner {
    width: 50px;
    height: 50px;
    border: 3px solid #f3f3f3;
    border-top: 3px solid #b38e4d;
    border-radius: 50%;
    animation: spin 1s linear infinite;
    margin: 0 auto 20px;
}

.loading-text {
    font-size: 14px;
    color: #666;
    font-weight: 500;
}

/* 支付处理中 */
.pay-processing {
    position: fixed;
    inset: 0;
    background: rgba(255, 255, 255, 0.98);
    z-index: 10000;
    display: flex;
    align-items: center;
    justify-content: center;
}

.processing-content {
    text-align: center;
    max-width: 360px;
    width: 90%;
}

.processing-spinner {
    width: 60px;
    height: 60px;
    border: 4px solid rgba(179, 142, 77, 0.1);
    border-top: 4px solid #b38e4d;
    border-radius: 50%;
    animation: spin 1s linear infinite;
    margin: 0 auto 30px;
}

.processing-info {
    padding: 30px;
    background: white;
    border-radius: 16px;
    box-shadow: 0 15px 50px rgba(0, 0, 0, 0.1);
}

.processing-amount {
    font-family: 'Playfair Display', serif;
    font-size: 2.5rem;
    font-weight: 700;
    color: #b38e4d;
    margin-bottom: 10px;
}

.processing-status {
    font-size: 16px;
    color: #666;
    margin-bottom: 20px;
}

.processing-tip {
    font-size: 12px;
    color: #999;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    padding-top: 20px;
    border-top: 1px solid #f0f0f0;
}

/* 导航栏 */
.pay-nav {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 20px 0;
    margin-bottom: 30px;
    border-bottom: 1px solid #eee;
}

.nav-left {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #666;
    cursor: pointer;
    transition: color 0.3s;
    font-size: 14px;
}

.nav-left:hover {
    color: #b38e4d;
}

.nav-title {
    font-size: 18px;
    font-weight: 600;
    color: #333;
}

/* 支付卡片 */
.pay-card {
    max-width: 500px;
    margin: 0 auto;
    background: white;
    border-radius: 20px;
    padding: 30px;
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.05);
}

/* 倒计时区域 */
.countdown-section {
    text-align: center;
    margin-bottom: 40px;
}

.countdown-label {
    font-size: 12px;
    color: #999;
    text-transform: uppercase;
    letter-spacing: 1px;
    margin-bottom: 10px;
}

.countdown-timer {
    font-family: 'Courier New', monospace;
    font-size: 3rem;
    font-weight: 700;
    color: #333;
    margin-bottom: 15px;
}

.countdown-timer.warning {
    color: #e6a23c;
}

.countdown-timer.danger {
    color: #f56c6c;
    animation: pulse 1s infinite;
}

.countdown-progress {
    height: 4px;
    background: #eee;
    border-radius: 2px;
    margin: 0 auto 15px;
    max-width: 300px;
    overflow: hidden;
}

.progress-bar {
    height: 100%;
    background: linear-gradient(90deg, #b38e4d, #d4b483);
    transition: width 1s linear;
}

.countdown-warning {
    font-size: 12px;
    color: #e6a23c;
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 16px;
    background: rgba(230, 162, 60, 0.1);
    border-radius: 20px;
}

/* 订单信息 */
.order-info {
    margin-bottom: 40px;
}

.info-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 20px;
}

.info-tag {
    font-size: 11px;
    color: #b38e4d;
    background: rgba(179, 142, 77, 0.1);
    padding: 4px 12px;
    border-radius: 12px;
    font-weight: 600;
}

.info-header h2 {
    font-size: 20px;
    font-weight: 600;
    color: #333;
    margin: 0;
}

.info-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
}

.info-item {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.info-item.total {
    grid-column: 1 / -1;
    border-top: 2px solid #f5f5f5;
    padding-top: 16px;
    margin-top: 8px;
}

.label {
    font-size: 12px;
    color: #999;
}

.value {
    font-size: 14px;
    color: #333;
    font-weight: 500;
}

.value.code {
    font-family: 'Courier New', monospace;
    font-weight: 600;
}

.value.price {
    font-family: 'Playfair Display', serif;
    font-size: 1.8rem;
    font-weight: 700;
    color: #b38e4d;
}

/* 支付方式 */
.payment-methods {
    margin-bottom: 40px;
}

.methods-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 20px;
}

.methods-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    margin-bottom: 16px;
}

.method-card {
    border: 2px solid #e8e6e1;
    border-radius: 12px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    cursor: pointer;
    transition: all 0.3s;
    position: relative;
}

.method-card:hover:not(.disabled) {
    border-color: #b38e4d;
    transform: translateY(-2px);
}

.method-card.active {
    border-color: #b38e4d;
    background: linear-gradient(135deg, #fdfaf5 0%, #f9f7f2 100%);
}

.method-card.disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

.method-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 24px;
}

.method-icon.alipay {
    background: linear-gradient(135deg, #1677ff, #4096ff);
}

.method-icon.wechat {
    background: linear-gradient(135deg, #07c160, #5dd192);
}

.method-details {
    flex: 1;
}

.method-name {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 4px;
}

.method-desc {
    font-size: 12px;
    color: #999;
}

.method-recommend {
    position: absolute;
    top: 10px;
    right: 10px;
    font-size: 10px;
    color: #b38e4d;
    background: rgba(179, 142, 77, 0.1);
    padding: 2px 8px;
    border-radius: 10px;
    font-weight: 600;
}

.method-check {
    width: 20px;
    height: 20px;
    border: 2px solid #ddd;
    border-radius: 50%;
    transition: all 0.3s;
}

.method-card.active .method-check {
    background: #b38e4d;
    border-color: #b38e4d;
    position: relative;
}

.method-card.active .method-check::after {
    content: '';
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    width: 8px;
    height: 8px;
    background: white;
    border-radius: 50%;
}

.methods-disabled {
    font-size: 12px;
    color: #f56c6c;
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 12px;
    background: rgba(245, 108, 108, 0.1);
    border-radius: 8px;
}

/* 操作按钮 */
.action-buttons {
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.btn-pay {
    background: linear-gradient(135deg, #1a1a1a 0%, #333 100%);
    color: white;
    border: none;
    padding: 18px;
    border-radius: 12px;
    font-size: 16px;
    font-weight: 600;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    transition: all 0.3s;
}

.btn-pay:hover:not(.disabled) {
    background: linear-gradient(135deg, #b38e4d 0%, #d4b483 100%);
    transform: translateY(-2px);
    box-shadow: 0 10px 20px rgba(179, 142, 77, 0.2);
}

.btn-pay.disabled {
    background: #e0e0e0;
    cursor: not-allowed;
    transform: none;
    box-shadow: none;
}

.btn-pay.loading {
    background: linear-gradient(135deg, #b38e4d 0%, #d4b483 100%);
    color: transparent;
    position: relative;
}

.btn-spinner {
    position: absolute;
    width: 24px;
    height: 24px;
    border: 3px solid rgba(255, 255, 255, 0.3);
    border-top: 3px solid white;
    border-radius: 50%;
    animation: spin 1s linear infinite;
}

.btn-cancel {
    background: transparent;
    color: #666;
    border: 1px solid #ddd;
    padding: 14px;
    border-radius: 12px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.3s;
}

.btn-cancel:hover:not(:disabled) {
    color: #f56c6c;
    border-color: #f56c6c;
}

.btn-cancel:disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

/* 安全提示 */
.security-notice {
    margin-top: 30px;
    padding-top: 20px;
    border-top: 1px solid #f0f0f0;
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.notice-item {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 12px;
    color: #999;
}

/* 动画 */
@keyframes spin {
    0% {
        transform: rotate(0deg);
    }

    100% {
        transform: rotate(360deg);
    }
}

@keyframes pulse {
    0% {
        opacity: 1;
    }

    50% {
        opacity: 0.7;
    }

    100% {
        opacity: 1;
    }
}

/* 响应式 */
@media (max-width: 640px) {
    .pay-card {
        padding: 20px;
        margin: 0 16px;
    }

    .info-grid {
        grid-template-columns: 1fr;
    }

    .methods-grid {
        grid-template-columns: 1fr;
    }

    .countdown-timer {
        font-size: 2.5rem;
    }

    .nav-title {
        font-size: 16px;
    }
}
</style>