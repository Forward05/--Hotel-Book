<template>
    <div class="booking-page" v-loading="submitting">
        <nav class="booking-nav">
            <div class="nav-content">
                <div class="back-link" @click="$router.back()">
                    <el-icon>
                        <ArrowLeft />
                    </el-icon> 返回酒店详情
                </div>
                <div class="step-indicator">订单确认与预订</div>
            </div>
        </nav>

        <main class="booking-container">
            <div class="booking-layout">
                <div class="form-section">
                    <h2 class="form-title">预订 <span class="accent-warm">详情</span></h2>

                    <el-form :model="orderForm" label-position="top" class="custom-form">
                        <div class="form-row">
                            <el-form-item label="入住及退房日期" class="flex-1">
                                <el-date-picker v-model="dateRange" type="daterange" range-separator="至"
                                    start-placeholder="入住日期" end-placeholder="离店日期" format="YYYY-MM-DD"
                                    value-format="YYYY-MM-DD" @change="handleDateChange" />
                            </el-form-item>
                            <el-form-item label="入住人数" style="width: 140px;">
                                <el-input-number v-model="orderForm.guestCount" :min="1" :max="4"
                                    controls-position="right" />
                            </el-form-item>
                        </div>

                        <div class="form-row">
                            <el-form-item label="入住人姓名" class="flex-1">
                                <el-input v-model="orderForm.contactName" placeholder="请填写实际入住人姓名" />
                            </el-form-item>
                            <el-form-item label="联系电话" class="flex-1">
                                <el-input v-model="orderForm.contactPhone" placeholder="用于接收预订成功短信" />
                            </el-form-item>
                        </div>

                        <el-form-item label="特别要求 (选填)">
                            <el-input v-model="orderForm.remark" type="textarea" rows="3"
                                placeholder="例如：尽量安排高楼层、需要婴儿床等..." />
                        </el-form-item>
                    </el-form>

                    <div class="policy-notice">
                        <p>点击“确认预订”即表示您同意我们的 <strong>《取消与退款政策》</strong>。您的个人信息将通过 256 位 SSL 加密技术进行保护。</p>
                    </div>
                </div>

                <aside class="summary-section">
                    <div class="summary-card">
                        <div class="hotel-mini-info">
                            <span class="category">您选择的房型</span>
                            <h3 class="resort-name">{{ hotelName }}</h3>
                            <p class="room-type-label">{{ roomTypeName }}</p>
                        </div>

                        <div class="price-breakdown">
                            <div class="price-line">
                                <span>单价 ¥{{ roomPrice }} x {{ totalNights }} 晚</span>
                                <span>¥{{ baseTotalPrice }}</span>
                            </div>

                            <div class="price-total">
                                <span>总计金额</span>
                                <span class="total-val">¥{{ baseTotalPrice }}</span>
                            </div>
                        </div>

                        <button class="confirm-btn" @click="submitOrder">
                            确认预订并支付
                        </button>
                        <div class="secure-label">
                            <el-icon>
                                <Lock />
                            </el-icon> 安全支付保障
                        </div>
                    </div>
                </aside>
            </div>
        </main>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { createOrderService } from '@/api/order.js' // 假设你封装了接口
import { useTokenStore } from '@/stores/token'
const tokenStore = useTokenStore()
const router = useRouter()
const route = useRoute()
const submitting = ref(false)

// 页面显示用的基础信息，从 route.query 中获取
const hotelName = ref(route.query.hotelName || '尊享酒店')
const roomTypeName = ref(route.query.roomName || '豪华大床房')
const roomPrice = ref(Number(route.query.price) || 0)

const dateRange = ref([])
const totalNights = ref(1)

// 严格对应你的 OrderRequestDTO 结构
const orderForm = reactive({
    userId: tokenStore.userInfo.id,
    hotelId: Number(route.query.hotelId),
    roomTypeId: Number(route.query.roomTypeId),
    quantity: 1,      // 默认1间
    checkInDate: '',
    checkOutDate: '',
    contactName: '',
    contactPhone: '',
    remark: '',
    guestCount: 2
})

// 定义总价计算属性（自动随 roomPrice 和 totalNights 变化）
const baseTotalPrice = computed(() => roomPrice.value * totalNights.value)
const taxPrice = computed(() => Number((baseTotalPrice.value * 0.1).toFixed(0)))

// 提交订单
const submitOrder = async () => {
    // 基础校验
    if (!orderForm.contactName || !orderForm.contactPhone) {
        ElMessage.warning('请填写完整的住客信息')
        return
    }
    if (!orderForm.checkInDate) {
        ElMessage.warning('请选择入住日期')
        return
    }

    submitting.value = true
    try {
        const totalPrice = Number((roomPrice.value * totalNights.value * 1.1).toFixed(0))
        console.log("发给后端订单信息：", orderForm);

        // 调用后端 OrderController 的 /create 接口
        const res = await createOrderService(orderForm)
        console.log("createOrder返回结果：", res.data);

        if (res.code === 200) {
            const orderNo = res.data // 获取后端返回的订单号
            ElMessage.success('订单创建成功，正在进入支付...')
            router.push({
                path: '/payment',
                query: {
                    orderNo: orderNo,
                    amount: totalPrice
                }
            })
        }
    } catch (error) {
        ElMessage.error(error.message || '系统繁忙，请稍后再试')
    } finally {
        submitting.value = false
    }
}
// 计算间夜量的独立函数
const calculateNights = (startStr, endStr) => {
    if (startStr && endStr) {
        const start = new Date(startStr)
        const end = new Date(endStr)
        // 使用 Math.round 防止夏令时导致的 0.99 误差
        const diff = Math.round((end - start) / (1000 * 60 * 60 * 24))
        totalNights.value = diff > 0 ? diff : 1
    }
}

// 处理日期变更（用户在预订页手动改日期时触发）
const handleDateChange = (val) => {
    if (val && val.length === 2) {
        orderForm.checkInDate = val[0]
        orderForm.checkOutDate = val[1]
        calculateNights(val[0], val[1])
    }
}

onMounted(() => {
    const queryIn = route.query.checkIn
    const queryOut = route.query.checkOut

    let finalIn, finalOut

    if (queryIn && queryOut) {
        finalIn = queryIn
        finalOut = queryOut
    } else {
        const today = new Date()
        const tomorrow = new Date(today)
        tomorrow.setDate(tomorrow.getDate() + 1)
        finalIn = today.toISOString().split('T')[0]
        finalOut = tomorrow.toISOString().split('T')[0]
    }

    dateRange.value = [finalIn, finalOut]
    orderForm.checkInDate = finalIn
    orderForm.checkOutDate = finalOut

    calculateNights(finalIn, finalOut)
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,700;1,400&family=Inter:wght@300;400;600;800&display=swap');

.booking-page {
    background-color: #f9f7f2;
    /* 暖沙色背景 */
    min-height: 100vh;
    font-family: 'Inter', sans-serif;
    color: #2c2c2c;
}

.accent-warm {
    font-family: 'Playfair Display', serif;
    font-style: italic;
    color: #b38e4d;
}

.booking-nav {
    height: 80px;
    background: #fff;
    border-bottom: 1px solid #f0eee8;
    display: flex;
    align-items: center;
}

.nav-content {
    max-width: 1200px;
    margin: 0 auto;
    width: 100%;
    padding: 0 40px;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.back-link {
    font-size: 12px;
    font-weight: 800;
    cursor: pointer;
    display: flex;
    align-items: center;
    gap: 5px;
}

.step-indicator {
    font-size: 13px;
    font-weight: 600;
    color: #b38e4d;
    letter-spacing: 1px;
}

.booking-container {
    max-width: 1200px;
    margin: 50px auto;
    padding: 0 40px;
}

.booking-layout {
    display: grid;
    grid-template-columns: 1fr 400px;
    gap: 60px;
}

.form-title {
    font-size: 2.2rem;
    font-weight: 800;
    margin-bottom: 40px;
    letter-spacing: -1px;
}

.custom-form :deep(.el-form-item__label) {
    font-size: 12px;
    font-weight: 800;
    color: #a09d94;
    margin-bottom: 8px;
}

.form-row {
    display: flex;
    gap: 20px;
    margin-bottom: 10px;
}

.flex-1 {
    flex: 1;
}

.policy-notice {
    margin-top: 40px;
    padding: 25px;
    background: #fff;
    border-left: 4px solid #b38e4d;
    font-size: 13px;
    color: #8c8980;
    line-height: 1.7;
}

/* 侧边价格卡片 */
.summary-card {
    background: #fff;
    padding: 40px;
    border: 1px solid #e8e4db;
    position: sticky;
    top: 110px;
}

.category {
    font-size: 10px;
    font-weight: 800;
    color: #b38e4d;
    letter-spacing: 2px;
}

.resort-name {
    font-family: 'Playfair Display', serif;
    font-size: 1.6rem;
    margin: 12px 0 6px;
}

.room-type-label {
    font-size: 15px;
    color: #999;
    margin-bottom: 30px;
}

.price-breakdown {
    border-top: 1px solid #f8f7f2;
    padding-top: 25px;
}

.price-line {
    display: flex;
    justify-content: space-between;
    font-size: 14px;
    margin-bottom: 16px;
    color: #777;
}

.price-total {
    display: flex;
    justify-content: space-between;
    border-top: 1px solid #f0eee8;
    margin-top: 20px;
    padding-top: 20px;
    font-weight: 800;
}

.total-val {
    font-size: 2rem;
    color: #b38e4d;
}

.confirm-btn {
    width: 100%;
    background: #1a1a1a;
    color: #fff;
    border: none;
    padding: 20px;
    font-weight: 800;
    font-size: 13px;
    letter-spacing: 2px;
    margin-top: 40px;
    cursor: pointer;
    transition: 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.confirm-btn:hover {
    background: #b38e4d;
    transform: translateY(-2px);
}

.secure-label {
    text-align: center;
    margin-top: 20px;
    font-size: 11px;
    font-weight: 800;
    color: #d1cfc7;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
}
</style>