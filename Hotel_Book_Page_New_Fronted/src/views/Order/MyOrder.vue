<template>
    <div class="order-list-page">
        <header class="page-header">
            <div class="header-content">
                <h1 class="title">我的 <span class="accent-warm">行程管家</span></h1>
                <p class="subtitle">LUXURY RESERVATION MANAGEMENT</p>
            </div>
        </header>

        <main class="list-container">
            <div class="filter-tabs">
                <div v-for="tab in tabs" :key="tab.value" class="tab-item"
                    :class="{ active: queryStatus === tab.value }" @click="queryStatus = tab.value">
                    {{ tab.label }}
                </div>
            </div>

            <div class="orders-grid" v-if="orders.length > 0">
                <div v-for="order in orders" :key="order.id" class="order-card">
                    <div class="card-header">
                        <div class="order-meta">
                            <span class="order-no">NO. {{ order.orderNo }}</span>
                            <span class="create-date">预订于 {{ formatDate(order.createTime) }}</span>
                        </div>
                        <span class="status-tag" :class="`status-${order.status}`">
                            {{ getStatusLabel(order.status) }}
                        </span>
                    </div>

                    <div class="card-body">
                        <div class="info-main">
                            <h3 class="hotel-title">{{ order.hotelName }}</h3>
                            <div class="guest-info">
                                <span class="name">{{ order.contactName }}</span>
                                <span class="divider">/</span>
                                <span class="phone">{{ order.contactPhone }}</span>
                            </div>

                            <div class="stay-details">
                                <div class="date-box">
                                    <div class="date-item">
                                        <span class="label">CHECK IN</span>
                                        <span class="date">{{ order.checkInDate }}</span>
                                    </div>
                                    <div class="stay-line">
                                        <span class="nights">{{ calculateNights(order.checkInDate, order.checkOutDate)
                                            }} NIGHTS</span>
                                    </div>
                                    <div class="date-item">
                                        <span class="label">CHECK OUT</span>
                                        <span class="date">{{ order.checkOutDate }}</span>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div class="price-section">
                            <div class="total-box">
                                <span class="label">TOTAL AMOUNT</span>
                                <span class="amount">¥{{ (order.totalAmount || 0).toFixed(0) }}</span>
                            </div>
                            <div v-if="order.paymentMethod" class="pay-method">
                                <el-icon>
                                    <CreditCard />
                                </el-icon>
                                {{ order.paymentMethod === 1 ? '支付宝' : '微信支付' }}
                            </div>
                        </div>
                    </div>

                    <div class="card-footer">
                        <div class="remark-box">
                            <span v-if="order.remark" class="remark">备注: {{ order.remark }}</span>
                        </div>
                        <div class="actions">
                            <button v-if="order.status === 4 && !order.hasReview" class="btn-primary"
                                @click="openReviewDrawer(order)">
                                立即评价
                            </button>

                            <span v-else-if="order.status === 4 && order.hasReview" class="reviewed-tag">
                                <el-icon>
                                    <Check />
                                </el-icon> 已评价
                            </span>

                            <button v-if="order.status === 1" class="btn-primary" @click="handlePay(order)">
                                立即支付
                            </button>

                            <button class="btn-outline" @click="viewOrderDetail(order)">详情</button>

                            <button v-if="order.status === 1 || order.status === 2" @click="handleCancel(order)"
                                class="btn-text">
                                取消订单
                            </button>
                        </div>
                    </div>
                </div>

                <div class="pagination-container">
                    <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :total="totalOrders"
                        layout="prev, pager, next" @current-change="loadOrders" prev-text="PREV" next-text="NEXT" />
                </div>
            </div>

            <div v-else class="empty-state">
                <div class="empty-icon">♢</div>
                <p>尚未发现您的精彩旅程</p>
                <button class="go-book" @click="$router.push('/')">浏览酒店清单</button>
            </div>
        </main>

        <!-- 订单详情抽屉 -->
        <el-drawer v-model="detailDrawerVisible" :size="detailDrawerSize" destroy-on-close>
            <template #header>
                <div class="drawer-header">
                    <h2 class="drawer-title">订单详情</h2>
                    <span class="order-ref">NO. {{ currentOrderDetail?.orderNo }}</span>
                </div>
            </template>

            <div class="order-detail" v-if="currentOrderDetail">
                <div class="detail-header">
                    <div class="status-display">
                        <span class="status-tag-detail" :class="`status-${currentOrderDetail.status}`">
                            {{ getStatusLabel(currentOrderDetail.status) }}
                        </span>
                        <span class="create-time">
                            {{ formatFullTime(currentOrderDetail.createTime) }}
                        </span>
                    </div>
                </div>

                <div class="detail-section">
                    <h3 class="section-title">入住信息</h3>
                    <div class="info-grid">
                        <div class="info-item">
                            <span class="label">入住时间</span>
                            <span class="value">{{ currentOrderDetail.checkInDate }}</span>
                        </div>
                        <div class="info-item">
                            <span class="label">离店时间</span>
                            <span class="value">{{ currentOrderDetail.checkOutDate }}</span>
                        </div>
                        <div class="info-item">
                            <span class="label">入住天数</span>
                            <span class="value">{{ calculateNights(currentOrderDetail.checkInDate,
                                currentOrderDetail.checkOutDate)
                                }} 晚</span>
                        </div>
                        <div class="info-item">
                            <span class="label">入住人数</span>
                            <span class="value">{{ currentOrderDetail.guestCount }} 人</span>
                        </div>
                    </div>
                </div>

                <div class="detail-section">
                    <h3 class="section-title">联系人信息</h3>
                    <div class="info-grid">
                        <div class="info-item">
                            <span class="label">联系人</span>
                            <span class="value">{{ currentOrderDetail.contactName }}</span>
                        </div>
                        <div class="info-item">
                            <span class="label">联系电话</span>
                            <span class="value">{{ currentOrderDetail.contactPhone }}</span>
                        </div>
                    </div>
                </div>

                <div class="detail-section">
                    <h3 class="section-title">费用信息</h3>
                    <div class="price-grid">
                        <div class="price-item">
                            <span class="label">订单总额</span>
                            <span class="value">¥{{ currentOrderDetail.totalAmount.toFixed(2) }}</span>
                        </div>
                        <div class="price-item">
                            <span class="label">实际支付</span>
                            <span class="value">¥{{ currentOrderDetail.actualAmount.toFixed(2) }}</span>
                        </div>
                        <div v-if="currentOrderDetail.paymentMethod" class="price-item">
                            <span class="label">支付方式</span>
                            <span class="value">{{ currentOrderDetail.paymentMethod === 1 ? '支付宝' : '微信支付' }}</span>
                        </div>
                    </div>
                </div>

                <div v-if="currentOrderDetail.remark" class="detail-section">
                    <h3 class="section-title">订单备注</h3>
                    <div class="remark-content">
                        {{ currentOrderDetail.remark }}
                    </div>
                </div>

                <div class="detail-section timeline-section">
                    <h3 class="section-title">时间记录</h3>
                    <div class="timeline-list">
                        <div class="timeline-item">
                            <span class="label">创建时间</span>
                            <span class="time">{{ formatFullTime(currentOrderDetail.createTime) }}</span>
                        </div>
                        <div v-if="currentOrderDetail.paymentTime" class="timeline-item">
                            <span class="label">支付时间</span>
                            <span class="time">{{ formatFullTime(currentOrderDetail.paymentTime) }}</span>
                        </div>
                        <div v-if="currentOrderDetail.cancelTime" class="timeline-item">
                            <span class="label">取消时间</span>
                            <span class="time">{{ formatFullTime(currentOrderDetail.cancelTime) }}</span>
                        </div>
                        <div v-if="currentOrderDetail.completeTime" class="timeline-item">
                            <span class="label">完成时间</span>
                            <span class="time">{{ formatFullTime(currentOrderDetail.completeTime) }}</span>
                        </div>
                        <div class="timeline-item">
                            <span class="label">最后更新</span>
                            <span class="time">{{ formatFullTime(currentOrderDetail.updateTime) }}</span>
                        </div>
                    </div>
                </div>

                <div class="detail-actions">
                    <button class="btn-close" @click="detailDrawerVisible = false">关闭</button>
                    <button v-if="currentOrderDetail.status === 1" class="btn-primary"
                        @click="handlePay(currentOrderDetail)">
                        立即支付
                    </button>
                    <button v-if="currentOrderDetail.status === 1 || currentOrderDetail.status === 2" class="btn-cancel"
                        @click="handleCancel(currentOrderDetail)">
                        取消订单
                    </button>
                </div>
            </div>
        </el-drawer>

        <!-- 评价抽屉 -->
        <el-drawer v-model="reviewDrawerVisible" direction="rtl" size="400px" custom-class="luxury-drawer">
            <template #header>
                <div class="drawer-header">
                    <h2 class="playfair">撰写<span class="accent-warm">评价</span></h2>
                    <p class="order-ref">ORDER NO. {{ currentOrder?.orderNo }}</p>
                </div>
            </template>

            <div class="review-form">
                <el-form :model="reviewForm" label-position="top">
                    <el-form-item label="您的评分 (RATING)">
                        <el-rate v-model="reviewForm.score" allow-half />
                    </el-form-item>
                    <el-form-item label="您的评语 (THOUGHTS)">
                        <el-input type="textarea" v-model="reviewForm.content" rows="8"
                            placeholder="请分享您对客房、服务或餐饮的真实感受..." />
                    </el-form-item>
                </el-form>
                <button class="submit-review-btn" @click="submitReview">发布评价</button>
            </div>
        </el-drawer>
    </div>
</template>

<script setup>
import { ElMessage, ElMessageBox } from 'element-plus'
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useWindowSize } from '@vueuse/core'
import { CreditCard, Check } from '@element-plus/icons-vue'
import { getOrderListService, cancelOrderService } from '@/api/order.js'
import { useTokenStore } from '@/stores/token'

const router = useRouter()
const tokenStore = useTokenStore()
const { width } = useWindowSize()

// 响应式判断
const isMobile = computed(() => width.value <= 768)
const detailDrawerSize = computed(() => isMobile.value ? '100%' : '500px')

// 状态管理
const queryStatus = ref(0)
const orders = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(5)
const totalOrders = ref(0)

// 详情抽屉
const detailDrawerVisible = ref(false)
const currentOrderDetail = ref(null)

// 评价抽屉
const reviewDrawerVisible = ref(false)
const currentOrder = ref(null)
const reviewForm = ref({
    score: 5,
    content: ''
})

// 筛选标签
const tabs = [
    { label: '全部', value: 0 },
    { label: '待支付', value: 1 },
    { label: '已支付', value: 2 },
    { label: '已取消', value: 3 },
    { label: '已完成', value: 4 },
    { label: '已退款', value: 5 },
]

// 工具函数
const getStatusLabel = (status) => {
    const map = {
        1: '待支付',
        2: '已支付',
        3: '已取消',
        4: '已完成',
        5: '已退款'
    }
    return map[status] || '未知状态'
}

const calculateNights = (start, end) => {
    const startDate = new Date(start)
    const endDate = new Date(end)
    const diffTime = Math.abs(endDate - startDate)
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
    return diffDays > 0 ? diffDays : 1
}

const formatDate = (dateStr) => {
    if (!dateStr) return ''
    return dateStr.split('T')[0]
}

const formatFullTime = (dateStr) => {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    const seconds = String(date.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 加载订单列表
const loadOrders = async () => {
    loading.value = true
    try {
        const userId = tokenStore.userInfo.id
        const res = await getOrderListService(
            userId,
            currentPage.value,
            pageSize.value,
            queryStatus.value
        )

        console.log("订单信息:",res.data);
        

        if (res.code === 200) {
            orders.value = res.data.list
            totalOrders.value = res.data.total
        }
    } catch (error) {
        console.error('获取订单失败:', error)
        ElMessage.error('获取订单列表失败')
    } finally {
        loading.value = false
    }
}

// 查看订单详情
const viewOrderDetail = (order) => {
    currentOrderDetail.value = order
    detailDrawerVisible.value = true
}

// 支付订单
const handlePay = (order) => {
    router.push({
        path: '/payment',
        query: {
            orderNo: order.orderNo,
            amount: order.totalAmount
        }
    })
}

// 取消订单
const handleCancel = (order) => {
    ElMessageBox.confirm(
        `确定要取消订单 NO.${order.orderNo} 吗？`,
        '提示',
        {
            confirmButtonText: '确定取消',
            cancelButtonText: '再想想',
            type: 'warning',
        }
    ).then(async () => {
        try {
            const res = await cancelOrderService(order.orderNo)
            if (res.code === 200) {
                ElMessage.success('订单已成功取消')
                loadOrders()
                detailDrawerVisible.value = false
            }
        } catch (error) {
            ElMessage.error('取消失败')
        }
    }).catch(() => { })
}

// 打开评价抽屉
const openReviewDrawer = (order) => {
    currentOrder.value = order
    reviewForm.value = { score: 5, content: '' }
    reviewDrawerVisible.value = true
}

// 提交评价
import { submitReviewServie } from '@/api/review.js'
const submitReview = async () => {
    if (!reviewForm.value.content.trim()) {
        return ElMessage.warning('请输入评语')
    }
    const payload = {
        orderId: currentOrder.value.id,
        hotelId: currentOrder.value.hotelId,
        ...reviewForm.value
    }

    const res = await submitReviewServie(payload)
    if (res.code == 200) {
        ElMessage.success('评价已提交，感谢您的分享')
        reviewDrawerVisible.value = false
        loadOrders()
    }
}

// 监听筛选状态变化
watch(queryStatus, () => {
    currentPage.value = 1
    loadOrders()
})

// 初始化加载
onMounted(() => {
    loadOrders()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,700;1,400&family=Inter:wght@300;400;600;800&display=swap');

.order-list-page {
    background-color: #f9f7f2;
    min-height: 100vh;
    font-family: 'Inter', sans-serif;
    color: #2c2c2c;
}

.accent-warm {
    font-family: 'Playfair Display', serif;
    font-style: italic;
    color: #b38e4d;
}

.page-header {
    height: 240px;
    background: #1a1a1a;
    display: flex;
    align-items: center;
    justify-content: center;
    text-align: center;
    color: #fff;
}

.title {
    font-size: 2.8rem;
    letter-spacing: -1px;
    margin-bottom: 8px;
}

.subtitle {
    font-size: 11px;
    letter-spacing: 5px;
    color: #b38e4d;
    font-weight: 800;
}

.list-container {
    max-width: 900px;
    margin: -50px auto 0;
    padding: 0 20px;
}

.filter-tabs {
    display: flex;
    background: #fff;
    padding: 0 20px;
    height: 70px;
    border: 1px solid #e8e4db;
    margin-bottom: 30px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.03);
}

.tab-item {
    padding: 0 25px;
    font-size: 13px;
    font-weight: 800;
    color: #a09d94;
    cursor: pointer;
    display: flex;
    align-items: center;
    letter-spacing: 1px;
    transition: 0.3s;
}

.tab-item.active {
    color: #1a1a1a;
    position: relative;
}

.tab-item.active::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 20%;
    width: 60%;
    height: 3px;
    background: #b38e4d;
}

.orders-grid {
    min-height: 400px;
}

.order-card {
    background: #fff;
    border: 1px solid #e8e4db;
    margin-bottom: 30px;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.02);
}

.card-header {
    padding: 20px 30px;
    border-bottom: 1px solid #f9f7f2;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.order-meta {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.order-no {
    font-weight: 800;
    font-size: 12px;
    letter-spacing: 1px;
}

.create-date {
    font-size: 11px;
    color: #a09d94;
}

.status-tag {
    font-size: 11px;
    font-weight: 800;
    padding: 6px 16px;
    border-radius: 20px;
    letter-spacing: 1px;
}

.status-1 {
    background: #fff1f0;
    color: #cf1322;
}

.status-2 {
    background: #f6ffed;
    color: #52c41a;
}

.status-3 {
    background: #f6f6f6;
    color: #8c8c8c;
}

.status-4 {
    background: #f0f5ff;
    color: #2f54eb;
}

.status-5 {
    background: #fff7e6;
    color: #fa8c16;
}

.card-body {
    padding: 30px;
    display: flex;
    justify-content: space-between;
}

.hotel-title {
    font-family: 'Playfair Display', serif;
    font-size: 1.6rem;
    margin-bottom: 10px;
}

.guest-info {
    font-size: 14px;
    color: #666;
    margin-bottom: 25px;
}

.divider {
    margin: 0 10px;
    color: #ddd;
}

.date-box {
    display: flex;
    align-items: center;
    gap: 20px;
}

.date-item {
    display: flex;
    flex-direction: column;
}

.date-item .label {
    font-size: 10px;
    font-weight: 800;
    color: #b38e4d;
    margin-bottom: 5px;
}

.date-item .date {
    font-family: 'Playfair Display', serif;
    font-size: 1.2rem;
    font-weight: 700;
}

.stay-line {
    position: relative;
    width: 80px;
    height: 1px;
    background: #e8e4db;
    text-align: center;
}

.nights {
    position: absolute;
    top: -12px;
    left: 50%;
    transform: translateX(-50%);
    background: #fff;
    padding: 0 8px;
    font-size: 10px;
    font-weight: 800;
    color: #a09d94;
    white-space: nowrap;
}

.price-section {
    text-align: right;
    display: flex;
    flex-direction: column;
    justify-content: center;
}

.price-section .label {
    font-size: 10px;
    font-weight: 800;
    color: #a09d94;
    letter-spacing: 1px;
}

.price-section .amount {
    font-family: 'Playfair Display', serif;
    font-size: 2.2rem;
    font-weight: 700;
    color: #1a1a1a;
    display: block;
}

.pay-method {
    font-size: 12px;
    color: #b38e4d;
    margin-top: 5px;
    display: flex;
    align-items: center;
    gap: 4px;
    justify-content: flex-end;
}

.card-footer {
    padding: 20px 30px;
    background: #fafafa;
    border-top: 1px solid #f0eee8;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.remark {
    font-size: 12px;
    color: #a09d94;
    font-style: italic;
}

.actions {
    display: flex;
    gap: 15px;
}

.reviewed-tag {
    font-size: 12px;
    color: #a09d94;
    display: flex;
    align-items: center;
    gap: 4px;
    padding: 10px 12px;
    font-weight: 800;
    letter-spacing: 1px;
}

.actions button {
    padding: 10px 24px;
    font-size: 11px;
    font-weight: 800;
    letter-spacing: 1px;
    text-transform: uppercase;
    cursor: pointer;
    transition: 0.3s;
}

.btn-primary {
    background: #1a1a1a;
    color: #fff;
    border: none;
}

.btn-primary:hover {
    background: #b38e4d;
}

.btn-outline {
    background: transparent;
    border: 1px solid #1a1a1a;
}

.btn-outline:hover {
    background: #f0eee8;
}

.btn-text {
    border: none;
    background: none;
    color: #a09d94;
}

.btn-text:hover {
    color: #cf1322;
}

.empty-state {
    text-align: center;
    padding: 80px 0;
}

.empty-icon {
    font-size: 40px;
    color: #e8e4db;
    margin-bottom: 20px;
}

.go-book {
    background: #1a1a1a;
    color: #fff;
    border: none;
    padding: 15px 40px;
    font-weight: 800;
    cursor: pointer;
}

.pagination-container {
    margin-top: 50px;
    display: flex;
    justify-content: center;
    padding-bottom: 40px;
}

:deep(.el-pagination) {
    --el-pagination-bg-color: transparent;
    --el-pagination-hover-color: #b38e4d;
}

:deep(.el-pagination .btn-next),
:deep(.el-pagination .btn-prev) {
    background-color: transparent !important;
    color: #1a1a1a !important;
    font-weight: 800;
    font-size: 11px;
    letter-spacing: 1px;
}

:deep(.el-pager li) {
    background: transparent !important;
    color: #a09d94 !important;
    font-family: 'Playfair Display', serif;
    font-size: 16px;
    font-weight: 700;
}

:deep(.el-pager li.is-active) {
    color: #b38e4d !important;
    border-bottom: 2px solid #b38e4d;
}

/* 订单详情抽屉样式 */
.drawer-header {
    display: flex;
    flex-direction: column;
    gap: 5px;
}

.drawer-title {
    font-size: 20px;
    font-weight: 700;
    color: #1a1a1a;
    margin: 0;
}

.order-ref {
    font-size: 11px;
    color: #a09d94;
    letter-spacing: 1px;
}

.order-detail {
    padding: 20px;
}

.detail-header {
    margin-bottom: 30px;
    padding-bottom: 20px;
    border-bottom: 1px solid #f0f0f0;
}

.status-display {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.status-tag-detail {
    font-size: 12px;
    font-weight: 800;
    padding: 6px 16px;
    border-radius: 20px;
    letter-spacing: 1px;
    display: inline-block;
    width: fit-content;
}

.create-time {
    font-size: 12px;
    color: #8c8c8c;
}

.detail-section {
    margin-bottom: 30px;
}

.section-title {
    font-size: 16px;
    font-weight: 700;
    color: #1a1a1a;
    margin-bottom: 20px;
    padding-bottom: 10px;
    border-bottom: 1px solid #f5f5f5;
}

.info-grid,
.price-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 15px;
}

.info-item,
.price-item {
    display: flex;
    flex-direction: column;
}

.info-item .label,
.price-item .label {
    font-size: 12px;
    color: #8c8c8c;
    margin-bottom: 5px;
}

.info-item .value,
.price-item .value {
    font-size: 14px;
    color: #1a1a1a;
    font-weight: 500;
}

.price-item .value {
    font-weight: 600;
    color: #b38e4d;
}

.remark-content {
    background: #f9f9f9;
    padding: 15px;
    border-radius: 8px;
    font-size: 14px;
    line-height: 1.6;
    color: #666;
}

.timeline-section {
    background: #fafafa;
    padding: 20px;
    border-radius: 8px;
}

.timeline-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.timeline-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px 0;
    border-bottom: 1px dashed #f0f0f0;
}

.timeline-item:last-child {
    border-bottom: none;
}

.timeline-item .label {
    font-size: 13px;
    color: #666;
}

.timeline-item .time {
    font-size: 13px;
    color: #1a1a1a;
    font-weight: 500;
}

.detail-actions {
    display: flex;
    gap: 15px;
    justify-content: flex-end;
    margin-top: 40px;
    padding-top: 20px;
    border-top: 1px solid #f0f0f0;
}

.detail-actions button {
    padding: 10px 20px;
    font-size: 14px;
    font-weight: 600;
    border-radius: 4px;
    cursor: pointer;
    transition: all 0.3s;
}

.btn-close {
    background: #f5f5f5;
    border: 1px solid #d9d9d9;
    color: #666;
}

.btn-close:hover {
    background: #e8e8e8;
}

.btn-primary {
    background: #1a1a1a;
    border: none;
    color: white;
}

.btn-primary:hover {
    background: #b38e4d;
}

.btn-cancel {
    background: transparent;
    border: 1px solid #ff4d4f;
    color: #ff4d4f;
}

.btn-cancel:hover {
    background: #fff1f0;
}

/* 评价抽屉样式（原有） */
.luxury-drawer .drawer-header .playfair {
    font-size: 1.8rem;
    margin: 0;
}

.review-form {
    padding: 0 20px 30px;
}

:deep(.el-form-item__label) {
    font-size: 11px;
    font-weight: 800;
    letter-spacing: 1px;
    color: #1a1a1a;
}

.submit-review-btn {
    width: 100%;
    padding: 15px;
    background: #1a1a1a;
    color: white;
    border: none;
    font-weight: 800;
    letter-spacing: 2px;
    cursor: pointer;
    margin-top: 20px;
    transition: 0.3s;
}

.submit-review-btn:hover {
    background: #b38e4d;
}

/* 响应式调整 */
@media (max-width: 768px) {
    .list-container {
        padding: 0 15px;
    }

    .filter-tabs {
        padding: 0 10px;
        overflow-x: auto;
    }

    .tab-item {
        padding: 0 15px;
        white-space: nowrap;
    }

    .card-body {
        flex-direction: column;
        gap: 20px;
    }

    .price-section {
        text-align: left;
        align-items: flex-start;
    }

    .info-grid,
    .price-grid {
        grid-template-columns: 1fr;
    }

    .card-footer {
        flex-direction: column;
        gap: 15px;
        align-items: flex-start;
    }

    .actions {
        width: 100%;
        flex-wrap: wrap;
    }

    .actions button {
        flex: 1;
        min-width: 100px;
        text-align: center;
    }

    .detail-actions {
        flex-direction: column;
    }

    .detail-actions button {
        width: 100%;
    }
}

@media (max-width: 480px) {
    .page-header {
        height: 200px;
    }

    .title {
        font-size: 2rem;
    }

    .hotel-title {
        font-size: 1.3rem;
    }

    .price-section .amount {
        font-size: 1.8rem;
    }
}
</style>