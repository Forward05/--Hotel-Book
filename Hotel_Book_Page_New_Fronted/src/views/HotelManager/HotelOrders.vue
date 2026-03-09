<template>
    <div class="luxury-page-wrapper">
        <div class="luxury-orders">
            <header class="portal-header">
                <div class="brand-info">
                    <span class="collection-label">REAL-TIME DATA</span>
                    <h1 class="main-title">订单 <span class="accent">中心</span></h1>
                </div>

                <div class="action-bar">
                    <div class="search-group">
                        <el-icon class="search-icon">
                            <Search />
                        </el-icon>
                        <input v-model="keyword" placeholder="订单号/住客姓名/手机号..." class="ghost-input"
                            @keyup.enter="fetchOrders" />
                    </div>
                    <div class="v-divider"></div>

                    <!-- 筛选按钮 -->
                    <div class="filter-container" v-click-outside="closeFilterPanel">
                        <button class="filter-btn" @click="toggleFilterPanel">
                            <el-icon>
                                <Filter />
                            </el-icon>
                            <span v-if="activeFilterCount > 0" class="filter-badge">{{ activeFilterCount }}</span>
                        </button>

                        <!-- 筛选面板 -->
                        <div class="filter-panel" v-if="showFilterPanel">
                            <div class="filter-header">
                                <h4>高级筛选</h4>
                                <button class="clear-btn" @click="clearFilters">清除所有</button>
                            </div>

                            <div class="filter-group">
                                <label>入住日期</label>
                                <div class="date-range-filter">
                                    <el-date-picker v-model="filterData.checkInRange" type="daterange"
                                        range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" size="small"
                                        style="width: 100%" />
                                </div>
                            </div>

                            <div class="filter-group">
                                <label>订单状态</label>
                                <div class="status-filter">
                                    <el-checkbox-group v-model="filterData.statusList">
                                        <el-checkbox :label="1">待支付</el-checkbox>
                                        <el-checkbox :label="2">已支付</el-checkbox>
                                        <el-checkbox :label="4">已完成</el-checkbox>
                                        <el-checkbox :label="5">已退款</el-checkbox>
                                        <el-checkbox :label="3">已取消</el-checkbox>
                                    </el-checkbox-group>
                                </div>
                            </div>

                            <div class="filter-group">
                                <label>金额区间</label>
                                <div class="price-range">
                                    <el-input-number v-model="filterData.minAmount" :min="0" :step="100"
                                        placeholder="最低" size="small" />
                                    <span class="range-separator">-</span>
                                    <el-input-number v-model="filterData.maxAmount" :min="0" :step="100"
                                        placeholder="最高" size="small" />
                                </div>
                            </div>

                            <div class="filter-group">
                                <label>支付方式</label>
                                <div class="payment-filter">
                                    <el-checkbox-group v-model="filterData.paymentMethods">
                                        <el-checkbox :label="1">支付宝</el-checkbox>
                                        <el-checkbox :label="2">微信支付</el-checkbox>
                                    </el-checkbox-group>
                                </div>
                            </div>

                            <div class="filter-footer">
                                <button class="cancel-btn" @click="closeFilterPanel">取消</button>
                                <button class="confirm-btn" @click="applyFilters">应用筛选</button>
                            </div>
                        </div>
                    </div>

                    <button class="discover-btn" @click="refreshOrders">
                        <el-icon>
                            <Refresh />
                        </el-icon>
                    </button>
                </div>
            </header>

            <main class="orders-layout">
                <section class="list-section">
                    <div class="table-card" v-loading="loading">
                        <!-- 筛选标签 -->
                        <div class="quick-filters" v-if="activeFilterCount > 0">
                            <div class="filter-tags">
                                <el-tag v-for="tag in activeFilterTags" :key="tag.key" closable
                                    @close="removeFilter(tag.key)" size="small" class="filter-tag">
                                    {{ tag.label }}
                                </el-tag>
                            </div>
                            <button class="clear-all-btn" @click="clearFilters">清除所有</button>
                        </div>

                        <el-table :data="orders" style="width: 100%" class="custom-table" empty-text="暂无订单数据">
                            <el-table-column label="订单详情" width="220">
                                <template #default="{ row }">
                                    <div class="order-no-cell">
                                        <span class="no">#{{ row.orderNo }}</span>
                                        <span class="time">{{ formatDate(row.createTime) }}</span>
                                        <span v-if="row.hasReview" class="review-badge">已评价</span>
                                    </div>
                                </template>
                            </el-table-column>

                            <el-table-column label="住客" width="150">
                                <template #default="{ row }">
                                    <div class="guest-info">
                                        <strong>{{ row.contactName }}</strong>
                                        <span>{{ formatPhone(row.contactPhone) }}</span>
                                    </div>
                                </template>
                            </el-table-column>

                            <el-table-column label="行程">
                                <template #default="{ row }">
                                    <div class="date-range">
                                        <span>{{ formatSimpleDate(row.checkInDate) }}</span>
                                        <i class="el-icon-arrow-right"></i>
                                        <span>{{ formatSimpleDate(row.checkOutDate) }}</span>
                                        <span class="days-tag">{{ calcDays(row.checkInDate, row.checkOutDate) }}晚</span>
                                    </div>
                                </template>
                            </el-table-column>

                            <el-table-column label="金额" width="120" align="right">
                                <template #default="{ row }">
                                    <div class="amount-cell">
                                        <div class="actual-amount">¥{{ formatAmount(row.actualAmount) }}</div>
                                        <div v-if="row.totalAmount !== row.actualAmount" class="original-amount">
                                            ¥{{ formatAmount(row.totalAmount) }}
                                        </div>
                                    </div>
                                </template>
                            </el-table-column>

                            <el-table-column label="支付方式" width="100" align="center">
                                <template #default="{ row }">
                                    <span class="payment-method">
                                        {{ getPaymentMethodText(row.paymentMethod) }}
                                    </span>
                                </template>
                            </el-table-column>

                            <el-table-column label="状态" align="center" width="100">
                                <template #default="{ row }">
                                    <span :class="['dot-status', `status-dot-${row.status}`]">
                                        {{ getStatusText(row.status) }}
                                    </span>
                                </template>
                            </el-table-column>

                            <el-table-column label="操作" fixed="right" width="100" align="right">
                                <template #default="{ row }">
                                    <div class="action-buttons">
                                        <el-dropdown trigger="click" @command="(s) => changeStatus(row.id, s)">
                                            <el-button link class="op-link">管理</el-button>
                                            <template #dropdown>
                                                <el-dropdown-item v-for="s in availableActions(row.status)" :key="s.val"
                                                    :command="s.val" :disabled="!s.available">
                                                    {{ s.label }}
                                                </el-dropdown-item>
                                            </template>
                                        </el-dropdown>
                                    </div>
                                </template>
                            </el-table-column>
                        </el-table>

                        <div class="pagination-wrapper">
                            <el-pagination v-model:current-page="queryParams.pageNum"
                                v-model:page-size="queryParams.pageSize" :total="total" :page-sizes="[5, 8, 10, 20]"
                                layout="total, sizes, prev, pager, next, jumper" @size-change="handleSizeChange"
                                @current-change="handleCurrentChange" hide-on-single-page />
                        </div>
                    </div>
                </section>

                <aside class="sidebar-section">
                    <!-- 统计数据卡片 -->
                    <div class="glass-card stat-primary">
                        <span class="card-label">统计概览</span>
                        <div class="today-stats">
                            <div class="stat-item">
                                <span class="stat-label">总订单数</span>
                                <span class="stat-value">{{ total }}</span>
                            </div>
                            <div class="stat-item">
                                <span class="stat-label">总金额</span>
                                <span class="stat-value">¥{{ formatAmount(totalRevenue) }}</span>
                            </div>
                        </div>
                    </div>

                    <div class="glass-card stat-secondary">
                        <div class="mini-stat">
                            <span class="label">待支付</span>
                            <span class="value status-1">{{ statusCounts[1] || 0 }}</span>
                        </div>
                        <div class="mini-stat">
                            <span class="label">已支付</span>
                            <span class="value status-2">{{ statusCounts[2] || 0 }}</span>
                        </div>
                        <div class="mini-stat">
                            <span class="label">已完成</span>
                            <span class="value status-4">{{ statusCounts[4] || 0 }}</span>
                        </div>
                        <div class="mini-stat">
                            <span class="label">已取消</span>
                            <span class="value status-3">{{ statusCounts[3] || 0 }}</span>
                        </div>
                    </div>

                    <div class="glass-card stat-tertiary">
                        <h4 class="card-title">支付方式</h4>
                        <div class="payment-distribution">
                            <div class="payment-item">
                                <span class="payment-label">支付宝</span>
                                <span class="payment-count">{{ paymentStats.alipayCount }}</span>
                            </div>
                            <div class="payment-item">
                                <span class="payment-label">微信支付</span>
                                <span class="payment-count">{{ paymentStats.wechatCount }}</span>
                            </div>
                        </div>
                    </div>

                    <div class="action-card">
                        <button class="luxury-outline-btn" @click="exportData">
                            <el-icon>
                                <Download />
                            </el-icon> 导出报表
                        </button>
                    </div>
                </aside>
            </main>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Search, Refresh, Download, Filter } from '@element-plus/icons-vue'
import { getHotelAllOrders, updateOrderStatus } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

// 点击外部关闭指令
const vClickOutside = {
    mounted(el, binding) {
        el.clickOutsideEvent = event => {
            if (!(el === event.target || el.contains(event.target))) {
                binding.value()
            }
        }
        document.body.addEventListener('click', el.clickOutsideEvent)
    },
    unmounted(el) {
        document.body.removeEventListener('click', el.clickOutsideEvent)
    }
}

const loading = ref(false)
const orders = ref([])
const total = ref(0)
const keyword = ref('')
const showFilterPanel = ref(false)

// 筛选数据
const filterData = reactive({
    checkInRange: [],
    statusList: [1, 2, 4],
    minAmount: null,
    maxAmount: null,
    paymentMethods: []
})

// 查询参数（直接传给API的）
const queryParams = reactive({
    pageNum: 1,
    pageSize: 8,
    orderNo: '',
    contactName: '',
    contactPhone: '',
    checkInDateStart: '',
    checkInDateEnd: '',
    status: '',
    minAmount: null,
    maxAmount: null,
    paymentMethod: ''
})

// 计算属性
const totalRevenue = computed(() => {
    return orders.value.reduce((sum, order) => sum + (order.actualAmount || 0), 0)
})

const statusCounts = computed(() => {
    return orders.value.reduce((acc, cur) => {
        acc[cur.status] = (acc[cur.status] || 0) + 1
        return acc
    }, {})
})

const paymentStats = computed(() => {
    const alipayCount = orders.value.filter(o => o.paymentMethod === 1).length
    const wechatCount = orders.value.filter(o => o.paymentMethod === 2).length

    return {
        alipayCount,
        wechatCount
    }
})

const activeFilterCount = computed(() => {
    let count = 0
    if (filterData.checkInRange?.length === 2) count++
    if (filterData.minAmount !== null || filterData.maxAmount !== null) count++
    if (filterData.paymentMethods.length > 0) count++
    return count
})

const activeFilterTags = computed(() => {
    const tags = []

    // 日期筛选标签
    if (filterData.checkInRange?.length === 2) {
        tags.push({
            key: 'date',
            label: `${formatSimpleDate(filterData.checkInRange[0])} 至 ${formatSimpleDate(filterData.checkInRange[1])}`
        })
    }

    // 金额筛选标签
    if (filterData.minAmount !== null || filterData.maxAmount !== null) {
        let label = '金额'
        if (filterData.minAmount !== null && filterData.maxAmount !== null) {
            label = `¥${filterData.minAmount}-${filterData.maxAmount}`
        } else if (filterData.minAmount !== null) {
            label = `≥¥${filterData.minAmount}`
        } else if (filterData.maxAmount !== null) {
            label = `≤¥${filterData.maxAmount}`
        }
        tags.push({ key: 'price', label })
    }

    // 支付方式标签
    if (filterData.paymentMethods.length > 0) {
        const methods = filterData.paymentMethods.map(m => m === 1 ? '支付宝' : '微信').join('、')
        tags.push({ key: 'payment', label: `支付: ${methods}` })
    }

    return tags
})

// 状态映射
const statusMap = {
    1: { text: '待支付', color: '#ff9f0a' },
    2: { text: '已支付', color: '#32d74b' },
    3: { text: '已取消', color: '#ff453a' },
    4: { text: '已完成', color: '#007aff' },
    5: { text: '已退款', color: '#9b59b6' }
}

const paymentMethodMap = {
    1: '支付宝',
    2: '微信支付'
}

// 可用操作列表
const actionOptions = [
    { val: 1, label: '标记为待支付' },
    { val: 2, label: '标记为已支付' },
    { val: 4, label: '标记为已完成' },
    { val: 5, label: '标记为已退款' },
    { val: 3, label: '标记为已取消' }
]

// 方法
const toggleFilterPanel = () => {
    showFilterPanel.value = !showFilterPanel.value
}

const closeFilterPanel = () => {
    showFilterPanel.value = false
}

// 构建查询参数
const buildQueryParams = () => {
    const params = {
        pageNum: queryParams.pageNum,
        pageSize: queryParams.pageSize
    }

    // 关键词搜索（多个字段共用）
    if (keyword.value) {
        params.orderNo = keyword.value
        params.contactName = keyword.value
        params.contactPhone = keyword.value
    }

    // 入住日期范围
    if (filterData.checkInRange?.length === 2) {
        params.checkInDateStart = formatDateForApi(filterData.checkInRange[0])
        params.checkInDateEnd = formatDateForApi(filterData.checkInRange[1])
    }

    // 订单状态
    if (filterData.statusList?.length > 0) {
        params.status = filterData.statusList.join(',')
    }

    // 金额范围
    if (filterData.minAmount !== null) {
        params.minAmount = filterData.minAmount
    }
    if (filterData.maxAmount !== null) {
        params.maxAmount = filterData.maxAmount
    }

    // 支付方式
    if (filterData.paymentMethods?.length > 0) {
        params.paymentMethod = filterData.paymentMethods.join(',')
    }

    return params
}

const applyFilters = () => {
    queryParams.pageNum = 1
    fetchOrders()
    closeFilterPanel()
}

const clearFilters = () => {
    filterData.checkInRange = []
    filterData.minAmount = null
    filterData.maxAmount = null
    filterData.paymentMethods = []
    filterData.statusList = [1, 2, 4]
    queryParams.pageNum = 1
    fetchOrders()
}

const removeFilter = (key) => {
    switch (key) {
        case 'date':
            filterData.checkInRange = []
            break
        case 'price':
            filterData.minAmount = null
            filterData.maxAmount = null
            break
        case 'payment':
            filterData.paymentMethods = []
            break
    }
    fetchOrders()
}

const getStatusText = (status) => {
    return statusMap[status]?.text || '未知状态'
}

const getPaymentMethodText = (method) => {
    return paymentMethodMap[method] || '-'
}

const availableActions = (currentStatus) => {
    return actionOptions.map(item => ({
        ...item,
        available: item.val !== currentStatus
    }))
}

const calcDays = (start, end) => {
    if (!start || !end) return 0
    return Math.ceil((new Date(end) - new Date(start)) / (1000 * 60 * 60 * 24))
}

const formatDate = (dateStr) => {
    if (!dateStr) return '-'
    const date = new Date(dateStr)
    return date.toLocaleString('zh-CN', {
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    }).replace(/\//g, '-')
}

const formatSimpleDate = (dateStr) => {
    if (!dateStr) return '-'
    return dateStr.split('-').slice(1).join('-') // 显示 MM-DD
}

const formatDateForApi = (date) => {
    if (!date) return ''
    const d = new Date(date)
    return d.toISOString().split('T')[0]
}

const formatAmount = (amount) => {
    if (!amount) return '0.00'
    return Number(amount).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const formatPhone = (phone) => {
    if (!phone) return ''
    return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

const fetchOrders = async () => {
    loading.value = true
    try {
        const params = buildQueryParams()
        console.log('请求参数:', params)

        const { data } = await getHotelAllOrders(params)
        console.log('响应数据:', data)

        orders.value = data.list || []
        total.value = data.total || 0
    } catch (error) {
        console.error('获取订单失败:', error)
        ElMessage.error('获取订单失败')
    } finally {
        loading.value = false
    }
}

const handleSizeChange = (size) => {
    queryParams.pageSize = size
    queryParams.pageNum = 1
    fetchOrders()
}

const handleCurrentChange = (page) => {
    queryParams.pageNum = page
    fetchOrders()
}

const refreshOrders = () => {
    queryParams.pageNum = 1
    fetchOrders()
}

const changeStatus = async (orderId, newStatus) => {
    try {
        await ElMessageBox.confirm(
            `确定要更改订单状态吗？`,
            '确认操作',
            { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
        )

        await updateOrderStatus({ id: orderId, status: newStatus })
        ElMessage.success('状态更新成功')
        fetchOrders()
    } catch (error) {
        if (error !== 'cancel') {
            ElMessage.error('操作失败')
        }
    }
}

const exportData = () => {
    ElMessage.info('导出功能开发中...')
}

onMounted(() => {
    fetchOrders()
})
</script>

<style scoped>
/* 容器：自适应宽度 */
.luxury-page-wrapper {
    background-color: #f8f9fa;
    min-height: 100vh;
}

.luxury-orders {
    width: 100%;
    max-width: 1200px;
    margin: 0 auto;
    padding: 30px 20px;
}

/* 极简头部 */
.portal-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    margin-bottom: 30px;
}

.main-title {
    font-size: 1.8rem;
    font-weight: 700;
    color: #1a1a1a;
    letter-spacing: -0.5px;
}

.main-title .accent {
    color: #c5a059;
    font-weight: 300;
}

.action-bar {
    background: #fff;
    padding: 8px 16px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    gap: 12px;
    border: 1px solid #eee;
}

.search-group {
    display: flex;
    align-items: center;
    gap: 8px;
}

.ghost-input {
    border: none;
    outline: none;
    font-size: 13px;
    width: 160px;
    background: transparent;
}

.v-divider {
    width: 1px;
    height: 20px;
    background: #eee;
}

/* 筛选相关样式 */
.filter-container {
    position: relative;
}

.filter-btn {
    background: #fff;
    border: 1px solid #eee;
    border-radius: 6px;
    padding: 6px 12px;
    cursor: pointer;
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: #666;
    position: relative;
}

.filter-btn:hover {
    border-color: #c5a059;
    color: #c5a059;
}

.filter-badge {
    position: absolute;
    top: -6px;
    right: -6px;
    background: #ff4444;
    color: white;
    font-size: 11px;
    min-width: 16px;
    height: 16px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 4px;
}

.filter-panel {
    position: absolute;
    top: 100%;
    right: 0;
    width: 300px;
    background: white;
    border-radius: 12px;
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
    padding: 20px;
    z-index: 1000;
    margin-top: 8px;
}

.filter-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 10px;
    border-bottom: 1px solid #f0f0f0;
}

.filter-header h4 {
    margin: 0;
    font-size: 14px;
    font-weight: 600;
    color: #333;
}

.clear-btn {
    background: none;
    border: none;
    color: #999;
    cursor: pointer;
    font-size: 12px;
    padding: 4px 8px;
}

.clear-btn:hover {
    color: #ff4444;
}

.filter-group {
    margin-bottom: 16px;
}

.filter-group label {
    display: block;
    margin-bottom: 8px;
    font-size: 12px;
    color: #666;
    font-weight: 500;
}

.date-range-filter {
    width: 100%;
}

.price-range {
    display: flex;
    align-items: center;
    gap: 8px;
}

.price-range :deep(.el-input-number) {
    width: 100px;
}

.range-separator {
    color: #999;
}

.status-filter,
.payment-filter {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
}

.status-filter :deep(.el-checkbox),
.payment-filter :deep(.el-checkbox) {
    margin-right: 8px;
}

.filter-footer {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #f0f0f0;
}

.cancel-btn,
.confirm-btn {
    padding: 8px 16px;
    border-radius: 6px;
    font-size: 13px;
    cursor: pointer;
    border: 1px solid #e0e0e0;
    background: none;
    color: #666;
    transition: all 0.3s;
}

.confirm-btn {
    background: #1a1a1a;
    border-color: #1a1a1a;
    color: white;
}

.confirm-btn:hover {
    background: #c5a059;
    border-color: #c5a059;
}

.cancel-btn:hover {
    border-color: #999;
    color: #333;
}

.discover-btn {
    background: none;
    border: none;
    cursor: pointer;
    color: #666;
    padding: 6px;
    border-radius: 6px;
    display: flex;
    align-items: center;
    justify-content: center;
}

.discover-btn:hover {
    background: #f0f0f0;
    color: #c5a059;
}

/* 快捷筛选标签 */
.quick-filters {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 1px solid #f0f0f0;
}

.filter-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
}

.filter-tag {
    background: #f8f9fa;
    border: 1px solid #e0e0e0;
    font-size: 12px;
}

.clear-all-btn {
    background: none;
    border: none;
    color: #999;
    cursor: pointer;
    font-size: 12px;
    padding: 4px 8px;
    white-space: nowrap;
}

.clear-all-btn:hover {
    color: #ff4444;
}

/* 布局 */
.orders-layout {
    display: grid;
    grid-template-columns: 1fr 320px;
    gap: 24px;
}

/* 表格卡片化 */
.table-card {
    background: #fff;
    border-radius: 16px;
    padding: 20px;
    border: 1px solid #f0f0f0;
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.02);
}

.custom-table :deep(.el-table__header) th {
    background: #fff;
    color: #999;
    font-size: 11px;
    text-transform: uppercase;
    letter-spacing: 1px;
    border: none;
    font-weight: 600;
}

.custom-table :deep(.el-table__row) {
    height: 60px;
}

.order-no-cell {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.order-no-cell .no {
    font-weight: 700;
    color: #1a1a1a;
    font-size: 13px;
}

.order-no-cell .time {
    font-size: 11px;
    color: #bbb;
}

.review-badge {
    background: #e6f7ff;
    color: #1890ff;
    font-size: 10px;
    padding: 2px 6px;
    border-radius: 3px;
    display: inline-block;
    margin-top: 4px;
}

.guest-info {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.guest-info strong {
    color: #333;
    font-size: 13px;
    font-weight: 600;
}

.guest-info span {
    font-size: 11px;
    color: #888;
}

.date-range {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: #333;
}

.date-range i {
    font-size: 12px;
    color: #999;
}

.days-tag {
    background: #f0f0f0;
    padding: 2px 8px;
    border-radius: 10px;
    font-size: 11px;
    color: #666;
    margin-left: 4px;
}

.amount-cell {
    text-align: right;
}

.actual-amount {
    font-weight: 700;
    color: #1a1a1a;
    font-size: 13px;
}

.original-amount {
    font-size: 11px;
    color: #999;
    text-decoration: line-through;
    margin-top: 2px;
}

.payment-method {
    font-size: 12px;
    color: #666;
    background: #f8f9fa;
    padding: 4px 8px;
    border-radius: 4px;
    display: inline-block;
}

/* 状态点样式 */
.dot-status {
    font-size: 12px;
    position: relative;
    padding-left: 14px;
    font-weight: 500;
}

.dot-status::before {
    content: '';
    position: absolute;
    left: 0;
    top: 50%;
    transform: translateY(-50%);
    width: 8px;
    height: 8px;
    border-radius: 50%;
}

.status-dot-1::before {
    background: #ff9f0a;
}

.status-dot-2::before {
    background: #32d74b;
}

.status-dot-3::before {
    background: #ff453a;
}

.status-dot-4::before {
    background: #007aff;
}

.status-dot-5::before {
    background: #9b59b6;
}

.action-buttons {
    display: flex;
    align-items: center;
    justify-content: flex-end;
}

/* 右侧卡片 */
.sidebar-section {
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.glass-card {
    background: #fff;
    border-radius: 16px;
    padding: 20px;
    border: 1px solid #f0f0f0;
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.02);
}

.stat-primary {
    background: #1a1a1a;
    color: #fff;
}

.stat-primary .card-label {
    color: #aaa;
    font-size: 12px;
    font-weight: 500;
    text-transform: uppercase;
    letter-spacing: 1px;
}

.today-stats {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 20px;
    margin-top: 15px;
}

.stat-item {
    text-align: center;
}

.stat-label {
    display: block;
    font-size: 12px;
    color: #888;
    margin-bottom: 6px;
}

.stat-value {
    display: block;
    font-size: 20px;
    font-weight: 700;
    color: #c5a059;
}

.stat-secondary .mini-stat {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 0;
    border-bottom: 1px solid #f5f5f5;
}

.stat-secondary .mini-stat:last-child {
    border-bottom: none;
}

.mini-stat .label {
    color: #666;
    font-size: 13px;
}

.mini-stat .value {
    font-weight: 700;
    font-size: 14px;
}

.status-1 {
    color: #ff9f0a;
}

.status-2 {
    color: #32d74b;
}

.status-3 {
    color: #ff453a;
}

.status-4 {
    color: #007aff;
}

.card-title {
    margin: 0 0 15px 0;
    font-size: 14px;
    font-weight: 600;
    color: #333;
}

.payment-distribution {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.payment-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px 0;
    border-bottom: 1px solid #f5f5f5;
}

.payment-item:last-child {
    border-bottom: none;
}

.payment-label {
    font-size: 13px;
    color: #666;
}

.payment-count {
    font-size: 14px;
    font-weight: 600;
    color: #333;
}

.luxury-outline-btn {
    width: 100%;
    padding: 12px;
    background: transparent;
    border: 1px dashed #ddd;
    border-radius: 12px;
    cursor: pointer;
    font-weight: 500;
    font-size: 13px;
    color: #666;
    transition: all 0.3s;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
}

.luxury-outline-btn:hover {
    border-color: #c5a059;
    color: #c5a059;
}

.pagination-wrapper {
    margin-top: 24px;
    display: flex;
    justify-content: center;
}

.pagination-wrapper :deep(.el-pagination) {
    justify-content: center;
}

/* 响应式调整 */
@media (max-width: 1024px) {
    .luxury-orders {
        max-width: 100%;
        padding: 20px 16px;
    }

    .orders-layout {
        grid-template-columns: 1fr;
    }

    .portal-header {
        flex-direction: column;
        align-items: flex-start;
        gap: 16px;
    }

    .action-bar {
        width: 100%;
        flex-wrap: wrap;
        justify-content: space-between;
    }

    .filter-panel {
        right: -80px;
        width: 280px;
    }
}

@media (max-width: 768px) {
    .main-title {
        font-size: 1.5rem;
    }

    .action-bar {
        padding: 8px 12px;
    }

    .ghost-input {
        width: 120px;
    }

    .table-card {
        padding: 16px;
    }

    .filter-panel {
        right: -40px;
        width: 260px;
    }
}
</style>