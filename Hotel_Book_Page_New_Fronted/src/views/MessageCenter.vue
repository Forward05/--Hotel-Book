<template>
    <div class="luxury-notifications">
        <!-- 发送消息面板 -->
        <div v-if="senderInfo.canSend && showSendPanel" class="send-panel">
            <div class="panel-header">
                <div class="header-content">
                    <el-icon class="send-icon">
                        <Send />
                    </el-icon>
                    <h2 class="panel-title">发送消息</h2>
                    <span class="role-badge">{{ senderInfo.role }}</span>
                    <span v-if="senderInfo.hotelId" class="hotel-badge">
                        酒店ID: {{ senderInfo.hotelId }}
                    </span>
                </div>
                <div class="header-actions">
                    <button class="secondary-btn" @click="toggleSendHistory">
                        <el-icon>
                            <Clock />
                        </el-icon>
                        {{ showSendHistory ? '返回发送' : '发送记录' }}
                    </button>
                    <button class="secondary-btn" @click="toggleSendPanel">
                        <el-icon>
                            <Close />
                        </el-icon>
                        收起
                    </button>
                </div>
            </div>

            <!-- 发送表单 -->
            <div class="send-form" v-if="!showSendHistory">
                <el-form :model="sendForm" :rules="sendRules" ref="sendFormRef" label-width="100px">
                    <div class="form-row">
                        <el-form-item label="接收范围" prop="targetType" style="flex: 1;">
                            <el-select v-model="sendForm.targetType" placeholder="选择接收范围" @change="handleTargetChange"
                                class="full-width">
                                <el-option v-for="option in senderInfo.sendOptions" :key="option.value"
                                    :label="option.label" :value="option.value">
                                    <div class="option-item">
                                        <span class="option-label">{{ option.label }}</span>
                                        <span class="option-desc">{{ option.description }}</span>
                                    </div>
                                </el-option>
                            </el-select>
                        </el-form-item>

                        <el-form-item v-if="sendForm.targetType === 'SPECIFIC'" label="指定用户" prop="userIds"
                            style="flex: 1;">
                            <el-select v-model="sendForm.userIds" multiple filterable remote reserve-keyword
                                placeholder="请输入用户名或手机号搜索" :remote-method="searchUsersLocal" :loading="userLoading"
                                :remote="true" class="full-width">
                                <el-option v-for="item in userOptions" :key="item.id"
                                    :label="`${item.username} (${item.phone || '无手机号'})`" :value="item.id">
                                    <div class="user-option">
                                        <span class="user-name">{{ item.username }}</span>
                                        <span class="user-phone">{{ item.phone }}</span>
                                        <span class="user-role">{{ item.role }}</span>
                                    </div>
                                </el-option>
                            </el-select>
                            <div class="form-tip" v-if="sendForm.targetType === 'HOTEL_USERS'">
                                将发送给酒店内所有用户 (共 {{ senderInfo.hotelUserCount || 0 }} 人)
                            </div>
                        </el-form-item>
                    </div>

                    <div class="form-row">
                        <el-form-item label="消息类型" prop="type" style="flex: 1;">
                            <el-select v-model="sendForm.type" placeholder="选择消息类型" class="full-width">
                                <el-option v-for="type in senderInfo.messageTypes" :key="type.value" :label="type.label"
                                    :value="type.value">
                                    <div class="type-option">
                                        <el-icon :class="`type-icon type-${type.value}`">
                                            <component :is="type.icon" />
                                        </el-icon>
                                        <span>{{ type.label }}</span>
                                    </div>
                                </el-option>
                            </el-select>
                        </el-form-item>

                        <el-form-item label="优先级" prop="priority" style="flex: 1;">
                            <el-select v-model="sendForm.priority" placeholder="选择优先级" class="full-width">
                                <el-option label="普通" :value="0" />
                                <el-option label="紧急" :value="1" />
                            </el-select>
                        </el-form-item>
                    </div>

                    <el-form-item label="消息标题" prop="title">
                        <el-input v-model="sendForm.title" placeholder="请输入消息标题" maxlength="100" show-word-limit
                            class="title-input" />
                    </el-form-item>

                    <el-form-item label="消息内容" prop="content">
                        <el-input v-model="sendForm.content" type="textarea" :rows="4" placeholder="请输入消息内容"
                            maxlength="500" show-word-limit resize="none" />
                        <div class="form-tip">支持纯文本，最多500字符</div>
                    </el-form-item>

                    <el-form-item>
                        <div class="form-actions">
                            <button type="button" class="secondary-btn" @click="resetSendForm">
                                重置
                            </button>
                            <button type="button" class="discover-btn" @click="handleSend" :disabled="sending">
                                <template v-if="!sending">
                                    <el-icon>
                                        <Send />
                                    </el-icon>
                                    发送消息
                                </template>
                                <template v-else>
                                    发送中...
                                </template>
                            </button>
                            <div class="preview-count" v-if="estimatedCount > 0">
                                预计发送给 {{ estimatedCount }} 位用户
                            </div>
                        </div>
                    </el-form-item>
                </el-form>
            </div>

            <!-- 发送历史记录 -->
            <div class="send-history" v-else>
                <div class="history-header">
                    <h3>发送记录</h3>
                    <div class="history-stats">
                        <div class="stat-item">
                            <span class="stat-label">今日发送:</span>
                            <span class="stat-value">{{ sendStats.todaySent || 0 }}</span>
                        </div>
                        <div class="stat-item">
                            <span class="stat-label">阅读率:</span>
                            <span class="stat-value">{{ sendStats.todayReadRate || '0.0' }}%</span>
                        </div>
                    </div>
                </div>

                <div class="history-list" v-loading="historyLoading">
                    <div v-if="sendHistory.length > 0">
                        <div v-for="item in sendHistory" :key="item.id" class="history-item">
                            <div class="history-main">
                                <div class="history-title">
                                    <span class="title-text">{{ item.title }}</span>
                                    <span class="type-badge" :class="`type-${item.messageType}`">
                                        {{ getMessageTypeText(item.messageType) }}
                                    </span>
                                    <span v-if="item.priority === 1" class="priority-badge">
                                        <el-icon>
                                            <Warning />
                                        </el-icon>
                                        紧急
                                    </span>
                                </div>
                                <div class="history-info">
                                    <span class="target-info">
                                        {{ getTargetLabel(item.targetType) }} • {{ item.recipientCount }} 人
                                    </span>
                                    <span class="time-info">
                                        {{ formatTime(item.sendTime) }}
                                    </span>
                                </div>
                            </div>
                        </div>
                    </div>
                    <el-empty v-else description="暂无发送记录" />
                </div>
            </div>
        </div>

        <!-- 消息中心头部 -->
        <header class="portal-header">
            <div class="brand-info">
                <span class="collection-label">消息中心</span>
                <h1 class="main-title">通知 <span class="accent">中心</span></h1>
            </div>

            <div class="action-bar-container">
                <div class="action-bar">
                    <div class="search-group">
                        <el-icon class="search-icon">
                            <Search />
                        </el-icon>
                        <input v-model="searchText" placeholder="搜索消息标题或内容..." class="ghost-input"
                            @keyup.enter="handleSearch" @input="debouncedSearch" />
                    </div>

                    <div class="v-divider"></div>

                    <div class="filter-group">
                        <span class="filter-label">筛选</span>
                        <el-select v-model="activeFilter" placeholder="全部" variant="none" class="refined-select"
                            size="small" @change="handleFilterChange">
                            <el-option label="全部消息" value="all" />
                            <el-option label="未读" value="unread" />
                            <el-option label="已读" value="read" />
                            <el-option label="紧急" value="urgent" />
                            <el-option v-if="senderInfo.canSend" label="我发送的" value="sent" />
                            <el-option v-for="type in messageTypeFilters" :key="type.value" :label="type.label"
                                :value="`type_${type.value}`" />
                        </el-select>
                    </div>

                    <div class="v-divider"></div>

                    <div class="action-buttons">
                        <button v-if="senderInfo.canSend" class="secondary-btn" @click="toggleSendPanel">
                            <el-icon>
                                <Send />
                            </el-icon>
                            {{ showSendPanel ? '收起发送' : '发送消息' }}
                        </button>
                        <button v-if="unreadCount > 0" class="secondary-btn" @click="markAllAsRead">
                            <el-icon>
                                <Check />
                            </el-icon>
                            全部已读
                        </button>
                        <button class="discover-btn" @click="refreshData">
                            <el-icon>
                                <Refresh />
                            </el-icon>
                            刷新
                        </button>
                    </div>
                </div>

                <div class="secondary-filters">
                    <div class="filter-item">
                        <span class="sub-label">状态:</span>
                        <span class="status-pill unread">未读 {{ unreadCount }}</span>
                        <span class="status-pill urgent">紧急 {{ urgentCount }}</span>
                        <span v-if="senderInfo.canSend" class="status-pill sent">发送 {{ sendStats.totalSent || 0
                            }}</span>
                    </div>

                    <div class="v-divider small"></div>

                    <div class="filter-item">
                        <span class="sub-label">总计:</span>
                        <span class="total-count">{{ total }}</span>
                    </div>

                    <div class="v-divider small"></div>

                    <div class="filter-item">
                        <span class="search-type-hint">
                            <el-icon>
                                <Bell />
                            </el-icon>
                            显示 {{ filteredNotifications.length }} 条消息
                        </span>
                    </div>
                </div>
            </div>
        </header>

        <!-- 主内容区 -->
        <main class="notifications-main">
            <!-- 消息列表 -->
            <section class="messages-section">
                <div class="grid-wrapper" v-loading="loading">
                    <div class="messages-list" v-if="filteredNotifications.length > 0">
                        <div v-for="item in filteredNotifications" :key="item.id" class="message-row" :class="{
                            'unread': item.status === 0,
                            'urgent': item.priority === 1,
                            'sent-by-me': senderInfo.canSend && item.senderId === senderInfo.userId
                        }" @click="handleMessageClick(item)">

                            <!-- 消息图标 -->
                            <div class="message-icon" :class="`type-${item.type}`">
                                <el-icon :size="20">
                                    <component :is="getMessageIcon(item.type)" />
                                </el-icon>
                            </div>

                            <!-- 消息内容 -->
                            <div class="message-content">
                                <div class="message-header">
                                    <div class="message-title">
                                        <span class="title-text">{{ item.title }}</span>
                                        <span class="status-tag" :class="{ 'unread-tag': item.status === 0 }">
                                            {{ item.status === 0 ? '未读' : '已读' }}
                                        </span>
                                        <span v-if="item.priority === 1" class="urgent-tag">
                                            <el-icon>
                                                <Warning />
                                            </el-icon>
                                            紧急
                                        </span>
                                        <!-- 发送者标签 -->
                                        <span v-if="item.senderRole" class="sender-tag"
                                            :class="`sender-${item.senderRole.toLowerCase()}`">
                                            {{ getSenderLabel(item) }}
                                        </span>
                                    </div>
                                    <span class="message-time">
                                        {{ formatRelativeTime(item.createTime) }}
                                    </span>
                                </div>

                                <div class="message-body">
                                    <p class="message-preview">{{ item.content }}</p>
                                </div>

                                <div class="message-footer">
                                    <span class="message-type">{{ getMessageTypeText(item.type) }}</span>
                                    <span class="message-sender">
                                        来源: {{ getSenderDisplay(item) }}
                                    </span>
                                </div>
                            </div>

                            <!-- 操作按钮 -->
                            <div class="message-actions">
                                <div class="action-buttons-mini">
                                    <el-button v-if="item.status === 0" link @click.stop="markAsRead(item)">
                                        <el-icon>
                                            <Check />
                                        </el-icon>
                                        标记已读
                                    </el-button>
                                    <el-button link @click.stop="viewDetail(item)">
                                        <el-icon>
                                            <View />
                                        </el-icon>
                                        查看
                                    </el-button>
                                </div>
                                <div class="action-arrow">
                                    <el-icon>
                                        <Right />
                                    </el-icon>
                                </div>
                            </div>
                        </div>
                    </div>

                    <el-empty v-if="filteredNotifications.length === 0 && !loading" description="没有找到符合条件的消息" />
                </div>

                <!-- 分页 -->
                <div class="pagination-container">
                    <div class="pagination-info">
                        显示 {{ total === 0 ? 0 : (currentPage - 1) * pageSize + 1 }} -
                        {{ Math.min(currentPage * pageSize, total) }}
                        条，共 {{ total }} 条消息
                    </div>
                    <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :total="total"
                        :page-sizes="[10, 20, 50, 100]" layout="total, sizes, prev, pager, next, jumper"
                        @current-change="handlePageChange" @size-change="handleSizeChange" class="agency-pagination" />
                </div>
            </section>

            <!-- 侧边栏 -->
            <aside class="sidebar-panel">
                <!-- 消息统计 -->
                <div class="stats-card">
                    <div class="card-header">
                        <el-icon>
                            <TrendCharts />
                        </el-icon>
                        <h3>消息统计</h3>
                    </div>
                    <div class="stats-content">
                        <div class="stat-item" @click="activeFilter = 'unread'">
                            <div class="stat-icon unread">
                                <el-icon>
                                    <Bell />
                                </el-icon>
                            </div>
                            <div class="stat-info">
                                <span class="stat-label">未读消息</span>
                                <span class="stat-value">{{ unreadCount }}</span>
                            </div>
                        </div>
                        <div class="stat-item" @click="activeFilter = 'urgent'">
                            <div class="stat-icon urgent">
                                <el-icon>
                                    <Warning />
                                </el-icon>
                            </div>
                            <div class="stat-info">
                                <span class="stat-label">紧急消息</span>
                                <span class="stat-value">{{ urgentCount }}</span>
                            </div>
                        </div>
                        <div class="stat-item" @click="activeFilter = 'all'">
                            <div class="stat-icon total">
                                <el-icon>
                                    <Message />
                                </el-icon>
                            </div>
                            <div class="stat-info">
                                <span class="stat-label">总消息数</span>
                                <span class="stat-value">{{ total }}</span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- 发送统计（管理员可见） -->
                <div v-if="senderInfo.canSend" class="stats-card sent-stats">
                    <div class="card-header">
                        <el-icon>
                            <Send />
                        </el-icon>
                        <h3>发送统计</h3>
                    </div>
                    <div class="stats-content">
                        <div class="stat-item">
                            <div class="stat-icon today">
                                <el-icon>
                                    <Sunny />
                                </el-icon>
                            </div>
                            <div class="stat-info">
                                <span class="stat-label">今日发送</span>
                                <span class="stat-value">{{ sendStats.todaySent || 0 }}</span>
                            </div>
                        </div>
                        <div class="stat-item">
                            <div class="stat-icon total-sent">
                                <el-icon>
                                    <DataLine />
                                </el-icon>
                            </div>
                            <div class="stat-info">
                                <span class="stat-label">累计发送</span>
                                <span class="stat-value">{{ sendStats.totalSent || 0 }}</span>
                            </div>
                        </div>
                        <div class="stat-item">
                            <div class="stat-icon read-rate">
                                <el-icon>
                                    <PieChart />
                                </el-icon>
                            </div>
                            <div class="stat-info">
                                <span class="stat-label">阅读率</span>
                                <span class="stat-value">{{ sendStats.todayReadRate || '0.0' }}%</span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- 快速操作 -->
                <div class="quick-actions-card">
                    <div class="card-header">
                        <el-icon>
                            <Operation />
                        </el-icon>
                        <h3>快速操作</h3>
                    </div>
                    <div class="actions-list">
                        <button class="action-btn" @click="clearAllRead">
                            <div class="action-icon">
                                <el-icon>
                                    <Delete />
                                </el-icon>
                            </div>
                            <div class="action-content">
                                <span class="action-title">清空已读</span>
                                <span class="action-desc">移除所有已读消息</span>
                            </div>
                            <el-icon class="action-arrow">
                                <ArrowRight />
                            </el-icon>
                        </button>
                        <button class="action-btn" @click="exportMessages">
                            <div class="action-icon">
                                <el-icon>
                                    <Download />
                                </el-icon>
                            </div>
                            <div class="action-content">
                                <span class="action-title">导出消息</span>
                                <span class="action-desc">导出当前筛选结果</span>
                            </div>
                            <el-icon class="action-arrow">
                                <ArrowRight />
                            </el-icon>
                        </button>
                        <button class="action-btn" @click="openSettings">
                            <div class="action-icon">
                                <el-icon>
                                    <Setting />
                                </el-icon>
                            </div>
                            <div class="action-content">
                                <span class="action-title">通知设置</span>
                                <span class="action-desc">管理通知偏好</span>
                            </div>
                            <el-icon class="action-arrow">
                                <ArrowRight />
                            </el-icon>
                        </button>
                    </div>
                </div>

                <!-- 消息类型分布 -->
                <div class="type-distribution-card">
                    <div class="card-header">
                        <el-icon>
                            <Histogram />
                        </el-icon>
                        <h3>消息类型分布</h3>
                    </div>
                    <div class="type-list">
                        <div v-for="type in messageTypes" :key="type.value" class="type-item"
                            @click="activeFilter = `type_${type.value}`">
                            <div class="type-icon" :class="`type-${type.value}`">
                                <el-icon>
                                    <component :is="type.icon" />
                                </el-icon>
                            </div>
                            <div class="type-info">
                                <span class="type-name">{{ type.label }}</span>
                                <span class="type-count">
                                    {{ getTypeCount(type.value) }} 条
                                </span>
                            </div>
                        </div>
                    </div>
                </div>
            </aside>
        </main>

        <!-- 消息详情抽屉 -->
        <el-drawer v-model="drawerVisible" title="消息详情" :size="isMobile ? '100%' : '500px'" destroy-on-close>
            <div class="message-detail" v-if="currentMessage">
                <div class="detail-header">
                    <div class="detail-title">
                        <h2>{{ currentMessage.title }}</h2>
                        <div class="detail-tags">
                            <span class="status-pill" :class="{
                                'urgent': currentMessage.priority === 1,
                                'unread': currentMessage.status === 0
                            }">
                                {{ currentMessage.status === 0 ? '未读' : '已读' }}
                            </span>
                            <span class="type-tag" :class="`type-${currentMessage.type}`">
                                {{ getMessageTypeText(currentMessage.type) }}
                            </span>
                            <span v-if="currentMessage.senderRole" class="sender-tag-detail">
                                {{ getSenderDisplay(currentMessage) }}
                            </span>
                        </div>
                    </div>
                    <div class="detail-meta">
                        <span class="meta-item">
                            <el-icon>
                                <Clock />
                            </el-icon>
                            {{ formatFullTime(currentMessage.createTime) }}
                        </span>
                        <span class="meta-item" v-if="currentMessage.readTime">
                            <el-icon>
                                <View />
                            </el-icon>
                            阅读于 {{ formatTime(currentMessage.readTime) }}
                        </span>
                    </div>
                </div>
                <div class="detail-content">
                    <div class="content-body">
                        {{ currentMessage.content }}
                    </div>
                </div>
                <div class="detail-actions">
                    <button class="secondary-btn" @click="drawerVisible = false">关闭</button>
                    <button v-if="currentMessage.status === 0" class="discover-btn" @click="markAsRead(currentMessage)">
                        标记为已读
                    </button>
                    <button v-if="senderInfo.canSend && currentMessage.senderId === senderInfo.userId"
                        class="warning-btn" @click="deleteMessage(currentMessage)">
                        删除消息
                    </button>
                </div>
            </div>
        </el-drawer>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useWindowSize } from '@vueuse/core'
import {
    Bell, Check, Refresh, Search, User, ArrowRight,
    Delete, Setting, Clock, Message, Warning, Operation,
    MessageBox, TrendCharts, Document, Right, Close,
    View, DataLine, PieChart, Sunny, Download, Histogram,
    Promotion, OfficeBuilding, ShoppingCart, Service,
    DocumentChecked
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'
import {
    getNotificationList,
    markRead,
    markAllRead,
    sendNotification,
    getSenderInfo,
    searchUsers,
    getSendStats,
    deleteNotification
} from '@/api/user.js'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const router = useRouter()
const { width } = useWindowSize()

// 响应式判断
const isMobile = computed(() => width.value <= 768)

// 数据状态
const notifications = ref([])
const loading = ref(false)
const searchText = ref('')
const activeFilter = ref('all')
const drawerVisible = ref(false)
const currentMessage = ref(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 发送相关
const showSendPanel = ref(false)
const showSendHistory = ref(false)
const sending = ref(false)
const userLoading = ref(false)
const historyLoading = ref(false)

// 发送表单
const sendForm = ref({
    title: '',
    content: '',
    type: 1,
    priority: 0,
    targetType: '',
    userIds: []
})

const sendFormRef = ref(null)

const sendRules = {
    title: [
        { required: true, message: '请输入标题', trigger: 'blur' },
        { min: 2, max: 100, message: '标题长度2-100字符', trigger: 'blur' }
    ],
    content: [
        { required: true, message: '请输入内容', trigger: 'blur' },
        { min: 1, max: 500, message: '内容长度1-500字符', trigger: 'blur' }
    ],
    targetType: [
        { required: true, message: '请选择接收范围', trigger: 'change' }
    ],
    type: [
        { required: true, message: '请选择消息类型', trigger: 'change' }
    ]
}

// 用户信息
const senderInfo = ref({
    canSend: false,
    role: '',
    userId: null,
    username: '',
    hotelId: null,
    sendOptions: [],
    messageTypes: [],
    hotelUserCount: 0
})

// 搜索用户选项
const userOptions = ref([])

// 发送统计
const sendStats = ref({
    todaySent: 0,
    totalSent: 0,
    todayReadRate: '0.0'
})

// 发送历史
const sendHistory = ref([])

// 计算属性
const unreadCount = computed(() =>
    notifications.value.filter(n => n.status === 0).length
)

const urgentCount = computed(() =>
    notifications.value.filter(n => n.priority === 1).length
)

const messageTypes = computed(() => {
    const allTypes = [
        { value: 1, label: '系统通知', icon: Bell },
        { value: 2, label: '平台公告', icon: MessageBox },
        { value: 3, label: '审核结果', icon: DocumentChecked },
        { value: 4, label: '紧急通知', icon: Warning },
        { value: 5, label: '酒店通知', icon: OfficeBuilding },
        { value: 6, label: '订单通知', icon: ShoppingCart },
        { value: 7, label: '服务提醒', icon: Service }
    ]

    if (senderInfo.value.role === 'ADMIN') {
        return allTypes.filter(t => t.value <= 4)
    } else if (senderInfo.value.role === 'HOTEL_MANAGER') {
        return allTypes.filter(t => t.value >= 5)
    }
    return []
})

const messageTypeFilters = computed(() => {
    return messageTypes.value
})

const estimatedCount = computed(() => {
    const targetType = sendForm.value.targetType
    if (targetType === 'ALL') return '所有'
    if (targetType === 'HOTEL_USERS') return senderInfo.value.hotelUserCount || 0
    if (targetType === 'SPECIFIC') return sendForm.value.userIds?.length || 0
    return 0
})

// 过滤消息
const filteredNotifications = computed(() => {
    let filtered = [...notifications.value]

    // 应用筛选
    if (activeFilter.value === 'unread') {
        filtered = filtered.filter(n => n.status === 0)
    } else if (activeFilter.value === 'read') {
        filtered = filtered.filter(n => n.status === 1)
    } else if (activeFilter.value === 'urgent') {
        filtered = filtered.filter(n => n.priority === 1)
    } else if (activeFilter.value === 'sent') {
        filtered = filtered.filter(n => n.senderId === senderInfo.value.userId)
    } else if (activeFilter.value.startsWith('type_')) {
        const type = parseInt(activeFilter.value.split('_')[1])
        filtered = filtered.filter(n => n.type === type)
    }

    // 应用搜索
    if (searchText.value.trim()) {
        const keyword = searchText.value.toLowerCase().trim()
        filtered = filtered.filter(n =>
            n.title.toLowerCase().includes(keyword) ||
            n.content.toLowerCase().includes(keyword) ||
            (n.senderRole && n.senderRole.toLowerCase().includes(keyword))
        )
    }

    // 计算总数
    total.value = filtered.length

    // 应用分页
    const startIndex = (currentPage.value - 1) * pageSize.value
    const endIndex = startIndex + pageSize.value
    return filtered.slice(startIndex, endIndex)

})
// 工具函数
const getMessageIcon = (type) => {
    const iconMap = {
        1: Bell,           // 系统通知
        2: MessageBox,     // 平台公告
        3: DocumentChecked, // 审核结果
        4: Warning,        // 紧急通知
        5: OfficeBuilding, // 酒店通知
        6: ShoppingCart,   // 订单通知
        7: Service         // 服务提醒
    }
    return iconMap[type] || Bell
}

const getMessageTypeText = (type) => {
    const typeMap = {
        1: '系统通知',
        2: '平台公告',
        3: '审核结果',
        4: '紧急通知',
        5: '酒店通知',
        6: '订单通知',
        7: '服务提醒'
    }
    return typeMap[type] || '通知'
}

const getSenderLabel = (item) => {
    if (item.senderId === senderInfo.value.userId) {
        return '我发送的'
    }
    return item.senderRole === 'ADMIN' ? '管理员' : '酒店管理员'
}

const getSenderDisplay = (item) => {
    if (!item.senderRole) return '系统'
    if (item.senderId === senderInfo.value.userId) return '我'
    return item.senderRole === 'ADMIN' ? '系统管理员' : '酒店管理员'
}

const getTargetLabel = (targetType) => {
    const map = {
        'ALL': '全部用户',
        'HOTEL_MANAGERS': '酒店管理员',
        'USERS': '普通用户',
        'HOTEL_USERS': '本酒店用户',
        'SPECIFIC': '指定用户'
    }
    return map[targetType] || targetType
}

const getTypeCount = (type) => {
    return notifications.value.filter(n => n.type === type).length
}

const formatRelativeTime = (time) => {
    return dayjs(time).fromNow()
}

const formatTime = (time) => {
    return dayjs(time).format('MM-DD HH:mm')
}

const formatFullTime = (time) => {
    return dayjs(time).format('YYYY年MM月DD日 HH:mm:ss')
}

// 搜索防抖
let searchTimer = null
const debouncedSearch = () => {
    clearTimeout(searchTimer)
    searchTimer = setTimeout(() => {
        currentPage.value = 1
        fetchNotifications()
    }, 300)
}

// API调用
const fetchNotifications = async () => {
    loading.value = true
    try {
        const res = await getNotificationList({
            pageNum: currentPage.value,
            pageSize: pageSize.value
        })

        if (res.code === 200) {
            notifications.value = res.data.list || res.data
            total.value = res.data.total || notifications.value.length
            console.log('获取消息列表成功:', res.data)
        }
    } catch (error) {
        console.error('获取消息失败:', error)
        ElMessage.error('获取消息失败')
    } finally {
        loading.value = false
    }
}

const fetchSenderInfo = async () => {
    try {
        const res = await getSenderInfo()
        if (res.code === 200) {
            senderInfo.value = res.data

            // 设置默认值
            if (senderInfo.value.canSend && senderInfo.value.sendOptions.length > 0) {
                sendForm.value.targetType = senderInfo.value.sendOptions[0].value
            }
            if (senderInfo.value.messageTypes.length > 0) {
                sendForm.value.type = senderInfo.value.messageTypes[0].value
            }

            console.log('获取发送者信息:', senderInfo.value)
        }
    } catch (error) {
        console.error('获取发送者信息失败:', error)
    }
}

const fetchSendStats = async () => {
    if (!senderInfo.value.canSend) return

    try {
        const res = await getSendStats()
        if (res.code === 200) {
            sendStats.value = res.data
        }
    } catch (error) {
        console.error('获取发送统计失败:', error)
    }
}

// 用户操作
const handleMessageClick = async (item) => {
    currentMessage.value = item
    drawerVisible.value = true

    // 如果是未读消息，标记为已读
    if (item.status === 0) {
        await markAsRead(item)
    }
}

const viewDetail = (item) => {
    currentMessage.value = item
    drawerVisible.value = true
}

const markAsRead = async (item) => {
    try {
        await markRead(item.id)
        item.status = 1
        item.readTime = new Date()

        // 如果正在查看该消息详情，也更新详情
        if (currentMessage.value && currentMessage.value.id === item.id) {
            currentMessage.value.status = 1
            currentMessage.value.readTime = item.readTime
        }

        ElMessage.success('已标记为已读')
    } catch (error) {
        ElMessage.error('操作失败')
    }
}

const markAllAsRead = async () => {
    try {
        await markAllRead()
        notifications.value.forEach(item => {
            if (item.status === 0) {
                item.status = 1
                item.readTime = new Date()
            }
        })
        ElMessage.success('全部标记为已读')
    } catch (error) {
        ElMessage.error('操作失败')
    }
}

const clearAllRead = async () => {
    try {
        await ElMessageBox.confirm(
            '确定要清空所有已读消息吗？此操作不可恢复。',
            '确认清空',
            { type: 'warning' }
        )

        // 过滤掉已读消息
        notifications.value = notifications.value.filter(n => n.status === 0)
        total.value = notifications.value.length
        ElMessage.success('已清空已读消息')
    } catch {
        // 用户取消
    }
}

const deleteMessage = async (item) => {
    try {
        await ElMessageBox.confirm(
            '确定要删除这条消息吗？此操作不可恢复。',
            '确认删除',
            { type: 'warning' }
        )

        await deleteNotification(item.id)
        notifications.value = notifications.value.filter(n => n.id !== item.id)
        drawerVisible.value = false
        ElMessage.success('删除成功')
    } catch {
        // 用户取消
    }
}

// 发送相关
const toggleSendPanel = () => {
    showSendPanel.value = !showSendPanel.value
    if (showSendPanel.value) {
        showSendHistory.value = false
    }
}

const toggleSendHistory = () => {
    showSendHistory.value = !showSendHistory.value
    if (showSendHistory.value) {
        loadSendHistory()
    }
}

const handleTargetChange = (value) => {
    if (value !== 'SPECIFIC') {
        sendForm.value.userIds = []
    }
}

const searchUsersLocal = async (query) => {
    if (!query.trim()) {
        userOptions.value = []
        return
    }

    userLoading.value = true
    try {
        const res = await searchUsers(query)
        if (res.code === 200) {
            userOptions.value = res.data || []
        }
    } catch (error) {
        console.error('搜索用户失败:', error)
        ElMessage.error('搜索用户失败')
    } finally {
        userLoading.value = false
    }
}

const handleSend = async () => {
    await sendFormRef.value?.validate(async (valid) => {
        if (!valid) return

        sending.value = true
        try {
            const res = await sendNotification(sendForm.value)
            if (res.code === 200) {
                ElMessage.success(res.message || '发送成功')
                resetSendForm()

                // 刷新数据
                await Promise.all([
                    fetchNotifications(),
                    fetchSendStats()
                ])

                // 显示成功通知
                ElNotification({
                    title: '发送成功',
                    message: res.message || '消息已成功发送',
                    type: 'success',
                    duration: 3000
                })
            } else {
                ElMessage.error(res.message || '发送失败')
            }
        } catch (error) {
            console.error('发送失败:', error)
            ElMessage.error('发送失败: ' + (error.message || '未知错误'))
        } finally {
            sending.value = false
        }
    })
}

const resetSendForm = () => {
    sendFormRef.value?.resetFields()
    sendForm.value = {
        title: '',
        content: '',
        type: senderInfo.value.messageTypes[0]?.value || 1,
        priority: 0,
        targetType: senderInfo.value.sendOptions[0]?.value || '',
        userIds: []
    }
}

const loadSendHistory = async () => {
    historyLoading.value = true
    try {
        // 这里可以根据实际情况调用发送历史API
        // 暂时用通知列表模拟
        const res = await getNotificationList({ pageNum: 1, pageSize: 20 })
        if (res.code === 200) {
            sendHistory.value = (res.data.list || res.data)
                .filter(n => n.senderId === senderInfo.value.userId)
                .map(n => ({
                    id: n.id,
                    title: n.title,
                    messageType: n.type,
                    priority: n.priority,
                    targetType: 'SPECIFIC',
                    recipientCount: 1,
                    sendTime: n.createTime
                }))
        }
    } catch (error) {
        console.error('加载发送历史失败:', error)
    } finally {
        historyLoading.value = false
    }
}

// 其他功能
const handleSearch = () => {
    currentPage.value = 1
    fetchNotifications()
}

const handleFilterChange = () => {
    currentPage.value = 1
    fetchNotifications()
}

const handlePageChange = (page) => {
    currentPage.value = page
    fetchNotifications()
    window.scrollTo({ top: 0, behavior: 'smooth' })
}

const handleSizeChange = (size) => {
    pageSize.value = size
    currentPage.value = 1
    fetchNotifications()
}

const refreshData = async () => {
    await Promise.all([
        fetchNotifications(),
        fetchSenderInfo(),
        fetchSendStats()
    ])
    ElMessage.success('数据已刷新')
}

const exportMessages = () => {
    ElMessage.info('导出功能开发中')
}

const openSettings = () => {
    ElMessage.info('设置功能开发中')
}

// WebSocket连接
let ws = null
const connectWebSocket = () => {
    const userId = senderInfo.value.userId
    if (!userId) return

    const wsUrl = `ws://${window.location.host}/ws/notification?userId=${userId}`
    ws = new WebSocket(wsUrl)

    ws.onopen = () => {
        console.log('WebSocket连接成功')
    }

    ws.onmessage = (event) => {
        try {
            const message = JSON.parse(event.data)
            if (message.type === 'notification') {
                // 收到新消息，刷新列表
                fetchNotifications()

                // 显示桌面通知（如果浏览器支持）
                if ('Notification' in window && Notification.permission === 'granted') {
                    new Notification('新消息通知', {
                        body: `${message.title}: ${message.content}`,
                        icon: '/favicon.ico'
                    })
                }

                // 显示Element通知
                ElNotification({
                    title: '新消息',
                    message: message.title,
                    type: 'info',
                    duration: 5000,
                    onClick: () => {
                        // 点击通知可以跳转到消息详情
                    }
                })
            }
        } catch (error) {
            console.error('WebSocket消息解析失败:', error)
        }
    }

    ws.onerror = (error) => {
        console.error('WebSocket连接错误:', error)
    }

    ws.onclose = () => {
        console.log('WebSocket连接关闭')
        // 5秒后重连
        setTimeout(connectWebSocket, 5000)
    }
}

// 初始化
onMounted(async () => {
    await Promise.all([
        fetchSenderInfo(),
        fetchNotifications()
    ])

    if (senderInfo.value.canSend) {
        await fetchSendStats()
    }

    // 请求通知权限
    if ('Notification' in window && Notification.permission === 'default') {
        Notification.requestPermission()
    }
})

onUnmounted(() => {
    if (ws) {
        ws.close()
    }
})

// 监听发送者信息变化
watch(() => senderInfo.value.userId, (newVal) => {
    if (newVal) {
        connectWebSocket()
    }
}, { immediate: true })
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:wght@700&family=Inter:wght@300;400;600;800&display=swap');

.luxury-notifications {
    padding: 40px;
    background-color: #fdfdfd;
    font-family: 'Inter', sans-serif;
    min-height: 100vh;
}

/* Header & Action Bar */
.portal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 60px;
}

.collection-label {
    font-size: 10px;
    letter-spacing: 4px;
    color: #c5a059;
    font-weight: 800;
}

.main-title {
    font-family: 'Playfair Display', serif;
    font-size: 2.8rem;
    margin: 8px 0 0 0;
}

.main-title .accent {
    font-style: italic;
    color: #c5a059;
    font-weight: 400;
}

.action-bar-container {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 20px;
}

.action-bar {
    display: flex;
    align-items: center;
    background: #fff;
    padding: 6px 6px 6px 24px;
    border: 1px solid #e0e0e0;
    border-radius: 100px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.03);
}

.search-group {
    position: relative;
    width: 280px;
    display: flex;
    align-items: center;
}

.ghost-input {
    border: none;
    outline: none;
    font-size: 14px;
    width: 100%;
    background: transparent;
    font-weight: 500;
}

.v-divider {
    width: 1px;
    height: 24px;
    background: #eee;
    margin: 0 20px;
}

.filter-label {
    font-size: 10px;
    font-weight: 800;
    color: #bbb;
    margin-right: 10px;
}

.refined-select :deep(.el-select__wrapper) {
    box-shadow: none !important;
    font-weight: 600;
    width: 140px;
}

.action-buttons {
    display: flex;
    gap: 12px;
    align-items: center;
}

.secondary-btn {
    background: #f5f5f5;
    color: #1a1a1a;
    border: 1px solid #e0e0e0;
    padding: 10px 20px;
    border-radius: 100px;
    font-size: 11px;
    font-weight: 800;
    cursor: pointer;
    transition: 0.3s;
    display: flex;
    align-items: center;
    gap: 6px;
}

.secondary-btn:hover {
    background: #e8e8e8;
}

.discover-btn {
    background: #1a1a1a;
    color: #fff;
    border: none;
    padding: 12px 28px;
    border-radius: 100px;
    font-size: 11px;
    font-weight: 800;
    cursor: pointer;
    transition: 0.3s;
    display: flex;
    align-items: center;
    gap: 6px;
}

.discover-btn:hover {
    background: #c5a059;
}

/* 二级筛选器 */
.secondary-filters {
    display: flex;
    align-items: center;
    gap: 30px;
    background: #f9f9f9;
    padding: 10px 30px;
    border-radius: 50px;
    border: 1px solid #f0f0f0;
}

.filter-item {
    display: flex;
    align-items: center;
    gap: 12px;
}

.sub-label {
    font-size: 11px;
    font-weight: 800;
    color: #999;
    text-transform: uppercase;
}

.status-pill {
    font-size: 9px;
    font-weight: 800;
    padding: 4px 10px;
    letter-spacing: 1px;
    border-radius: 4px;
}

.status-pill.unread {
    background: rgba(102, 126, 234, 0.1);
    color: #667eea;
}

.status-pill.urgent {
    background: rgba(255, 59, 48, 0.1);
    color: #ff3b30;
}

.total-count {
    font-size: 14px;
    font-weight: 700;
    color: #1a1a1a;
}

.v-divider.small {
    height: 15px;
}

.search-type-hint {
    font-size: 11px;
    font-weight: 700;
    color: #666;
    display: flex;
    align-items: center;
    gap: 6px;
}

.search-type-hint .el-icon {
    font-size: 14px;
}

/* 主内容区 */
.notifications-main {
    display: flex;
    gap: 30px;
    min-height: 600px;
}

.messages-section {
    flex: 3;
    display: flex;
    flex-direction: column;
}

/* 消息列表 - 横向长条样式 */
.grid-wrapper {
    flex: 1;
    min-height: 400px;
}

.messages-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.message-row {
    display: flex;
    align-items: flex-start;
    gap: 20px;
    padding: 20px;
    background: #fff;
    border: 1px solid #e0e0e0;
    border-radius: 12px;
    cursor: pointer;
    transition: all 0.3s ease;
    position: relative;
}

.message-row:hover {
    transform: translateX(4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
    border-color: #d0d0d0;
}

.message-row.unread {
    border-left: 4px solid #667eea;
    background: linear-gradient(90deg, rgba(102, 126, 234, 0.02) 0%, #fff 100%);
}

.message-row.urgent {
    border-left: 4px solid #ff3b30;
    background: linear-gradient(90deg, rgba(255, 59, 48, 0.02) 0%, #fff 100%);
}

/* 消息图标 */
.message-icon {
    width: 50px;
    height: 50px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    background: rgba(197, 160, 89, 0.1);
    color: #c5a059;
}

.message-icon.type-1 {
    background: rgba(52, 199, 89, 0.1);
    color: #34c759;
}

.message-icon.type-2 {
    background: rgba(0, 122, 255, 0.1);
    color: #007aff;
}

.message-icon.type-3 {
    background: rgba(197, 160, 89, 0.1);
    color: #c5a059;
}

/* 消息内容区域 */
.message-content {
    flex: 1;
    min-width: 0;
}

.message-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 12px;
}

.message-title {
    display: flex;
    align-items: center;
    gap: 10px;
    flex-wrap: wrap;
}

.title-text {
    font-size: 16px;
    font-weight: 600;
    color: #1a1a1a;
    line-height: 1.4;
}

.status-tag {
    font-size: 10px;
    font-weight: 800;
    padding: 3px 8px;
    border-radius: 4px;
    letter-spacing: 1px;
}

.status-tag.unread-tag {
    background: rgba(102, 126, 234, 0.1);
    color: #667eea;
}

.urgent-tag {
    font-size: 10px;
    font-weight: 800;
    padding: 3px 8px;
    border-radius: 4px;
    letter-spacing: 1px;
    background: rgba(255, 59, 48, 0.1);
    color: #ff3b30;
    display: flex;
    align-items: center;
    gap: 4px;
}

.message-time {
    font-size: 12px;
    color: #8e8e93;
    flex-shrink: 0;
    margin-left: 12px;
}

.message-body {
    margin-bottom: 12px;
}

.message-preview {
    font-size: 14px;
    color: #666;
    line-height: 1.6;
    margin: 0;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    text-overflow: ellipsis;
}

.message-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 12px;
    color: #8e8e93;
    border-top: 1px solid #f5f5f5;
    padding-top: 12px;
}

.message-type {
    font-weight: 600;
    color: #c5a059;
}

.message-sender {
    font-style: italic;
}

/* 右侧操作区域 */
.message-actions {
    display: flex;
    align-items: center;
    padding-left: 12px;
    border-left: 1px solid #f0f0f0;
}

.action-arrow {
    width: 36px;
    height: 36px;
    background: #f5f5f5;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: 0.3s;
    color: #666;
}

.message-row:hover .action-arrow {
    background: #1a1a1a;
    color: #fff;
}

/* 侧边栏 */
.sidebar-panel {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 30px;
    min-width: 280px;
}

/* 卡片通用样式 */
.stats-card,
.quick-actions-card,
.recent-activity-card {
    background: #fff;
    border: 1px solid #f0f0f0;
    border-radius: 16px;
    padding: 24px;
    transition: all 0.3s ease;
}

.stats-card:hover,
.quick-actions-card:hover,
.recent-activity-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.06);
}

.card-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 24px;
    color: #1a1a1a;
}

.card-header h3 {
    margin: 0;
    font-size: 16px;
    font-weight: 700;
}

.card-header .el-icon {
    color: #c5a059;
    font-size: 20px;
}

/* 统计卡片 */
.stats-content {
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.stat-item {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 12px;
    background: #f9f9f9;
    border-radius: 12px;
    transition: 0.3s;
}

.stat-item:hover {
    background: #f0f0f0;
}

.stat-icon {
    width: 40px;
    height: 40px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}

.stat-icon.unread {
    background: rgba(102, 126, 234, 0.1);
    color: #667eea;
}

.stat-icon.total {
    background: rgba(197, 160, 89, 0.1);
    color: #c5a059;
}

.stat-icon.urgent {
    background: rgba(255, 59, 48, 0.1);
    color: #ff3b30;
}

.stat-info {
    flex: 1;
}

.stat-label {
    display: block;
    font-size: 12px;
    color: #666;
    margin-bottom: 4px;
}

.stat-value {
    display: block;
    font-size: 20px;
    font-weight: 800;
    color: #1a1a1a;
}

/* 快速操作 */
.actions-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.action-btn {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 16px;
    background: #f9f9f9;
    border: none;
    border-radius: 12px;
    cursor: pointer;
    transition: all 0.3s ease;
    width: 100%;
    text-align: left;
}

.action-btn:hover {
    background: #f0f0f0;
    transform: translateX(4px);
}

.action-icon {
    width: 40px;
    height: 40px;
    border-radius: 10px;
    background: white;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #c5a059;
}

.action-content {
    flex: 1;
}

.action-title {
    display: block;
    font-weight: 600;
    color: #1a1a1a;
    margin-bottom: 2px;
    font-size: 14px;
}

.action-desc {
    display: block;
    font-size: 11px;
    color: #8e8e93;
}

.action-arrow {
    color: #8e8e93;
    transition: 0.3s;
}

.action-btn:hover .action-arrow {
    transform: translateX(4px);
    color: #c5a059;
}

/* 最近活动 */
.activity-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.activity-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    background: #f9f9f9;
    border-radius: 12px;
    transition: 0.3s;
}

.activity-item:hover {
    background: #f0f0f0;
}

.activity-icon {
    width: 32px;
    height: 32px;
    border-radius: 10px;
    background: white;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #667eea;
    flex-shrink: 0;
}

.activity-content {
    flex: 1;
    min-width: 0;
}

.activity-text {
    display: block;
    font-size: 13px;
    color: #1a1a1a;
    margin-bottom: 2px;
    line-height: 1.4;
}

.activity-time {
    display: block;
    font-size: 11px;
    color: #8e8e93;
}

/* 分页条 */
.pagination-container {
    margin-top: 60px;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 20px;
}

.pagination-info {
    font-size: 10px;
    font-weight: 800;
    letter-spacing: 2px;
    color: #bbb;
}

.agency-pagination :deep(.el-pager li) {
    background: transparent !important;
    color: #aaa;
    font-weight: 400;
    font-size: 14px;
    margin: 0 10px;
}

.agency-pagination :deep(.el-pager li.is-active) {
    color: #1a1a1a !important;
    font-weight: 800;
    border-bottom: 2px solid #1a1a1a;
    border-radius: 0;
}

.agency-pagination :deep(button) {
    background: transparent !important;
    color: #1a1a1a;
}

/* 消息详情样式 */
.message-detail {
    padding: 20px;
}

.detail-header {
    margin-bottom: 24px;
    padding-bottom: 20px;
    border-bottom: 1px solid #f0f0f0;
}

.detail-title h2 {
    margin: 0 0 16px 0;
    font-family: 'Playfair Display', serif;
    font-size: 24px;
    color: #1a1a1a;
}

.detail-tags {
    display: flex;
    gap: 8px;
    align-items: center;
    flex-wrap: wrap;
}

.type-tag {
    font-size: 11px;
    font-weight: 800;
    padding: 6px 12px;
    background: rgba(197, 160, 89, 0.1);
    color: #c5a059;
    border-radius: 4px;
    letter-spacing: 1px;
}

.detail-meta {
    display: flex;
    gap: 24px;
    margin-top: 12px;
    font-size: 13px;
    color: #666;
}

.meta-item {
    display: flex;
    align-items: center;
    gap: 6px;
}

.meta-item .el-icon {
    font-size: 14px;
}

.detail-content {
    margin-bottom: 32px;
}

.content-body {
    color: #333;
    line-height: 1.8;
    font-size: 15px;
    padding: 20px;
    background: #f9f9f9;
    border-radius: 12px;
}

.detail-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    padding-top: 24px;
    border-top: 1px solid #f0f0f0;
}

/* 空状态 */
.empty-state {
    text-align: center;
    padding: 80px 0;
}

/* 响应式设计 */
@media (max-width: 1200px) {
    .notifications-main {
        flex-direction: column;
    }

    .sidebar-panel {
        flex-direction: row;
        flex-wrap: wrap;
        gap: 20px;
    }

    .stats-card,
    .quick-actions-card,
    .recent-activity-card {
        flex: 1;
        min-width: 280px;
    }
}

@media (max-width: 768px) {
    .luxury-notifications {
        padding: 20px;
    }

    .portal-header {
        flex-direction: column;
        gap: 30px;
        align-items: flex-start;
    }

    .action-bar {
        flex-wrap: wrap;
        padding: 12px;
        border-radius: 20px;
        gap: 12px;
    }

    .search-group {
        width: 100%;
        margin-bottom: 10px;
    }

    .v-divider {
        display: none;
    }

    .filter-group {
        flex: 1;
        min-width: 120px;
    }

    .action-buttons {
        width: 100%;
        justify-content: center;
        margin-top: 10px;
    }

    .message-row {
        flex-direction: column;
        gap: 16px;
    }

    .message-actions {
        border-left: none;
        border-top: 1px solid #f0f0f0;
        padding-left: 0;
        padding-top: 12px;
        width: 100%;
        justify-content: flex-end;
    }

    .secondary-filters {
        flex-wrap: wrap;
        gap: 15px;
        padding: 12px 20px;
    }
}

.send-panel {
    background: white;
    border-radius: 16px;
    padding: 30px;
    margin-bottom: 40px;
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.04);
    border: 1px solid #f0f0f0;
    animation: slideDown 0.3s ease;
}

@keyframes slideDown {
    from {
        opacity: 0;
        transform: translateY(-20px);
    }

    to {
        opacity: 1;
        transform: translateY(0);
    }
}

.panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30px;
    padding-bottom: 20px;
    border-bottom: 1px solid #f5f5f5;
}

.header-content {
    display: flex;
    align-items: center;
    gap: 15px;
    flex-wrap: wrap;
}

.send-icon {
    font-size: 24px;
    color: #c5a059;
}

.panel-title {
    margin: 0;
    font-family: 'Playfair Display', serif;
    font-size: 1.8rem;
    color: #1a1a1a;
}

.role-badge {
    font-size: 10px;
    font-weight: 800;
    padding: 4px 12px;
    background: rgba(197, 160, 89, 0.1);
    color: #c5a059;
    border-radius: 100px;
    letter-spacing: 1px;
}

.hotel-badge {
    font-size: 10px;
    font-weight: 600;
    padding: 4px 12px;
    background: rgba(0, 122, 255, 0.1);
    color: #007aff;
    border-radius: 100px;
    letter-spacing: 1px;
}

.header-actions {
    display: flex;
    gap: 12px;
    align-items: center;
}

/* 发送表单 */
.send-form {
    padding: 10px 0;
}

.form-row {
    display: flex;
    gap: 20px;
    margin-bottom: 20px;
}

@media (max-width: 768px) {
    .form-row {
        flex-direction: column;
        gap: 0;
    }
}

.full-width {
    width: 100%;
}

.option-item {
    display: flex;
    flex-direction: column;
    padding: 8px 0;
}

.option-label {
    font-weight: 600;
    color: #1a1a1a;
    font-size: 14px;
}

.option-desc {
    font-size: 12px;
    color: #8e8e93;
    margin-top: 2px;
}

.user-option {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 8px 0;
}

.user-name {
    font-weight: 600;
    color: #1a1a1a;
}

.user-phone {
    font-size: 12px;
    color: #8e8e93;
}

.user-role {
    font-size: 11px;
    padding: 2px 6px;
    background: #f5f5f5;
    border-radius: 4px;
    color: #666;
}

.type-option {
    display: flex;
    align-items: center;
    gap: 10px;
}

.type-icon {
    font-size: 16px;
}

.type-icon.type-1 {
    color: #667eea;
}

.type-icon.type-2 {
    color: #34c759;
}

.type-icon.type-3 {
    color: #ff9500;
}

.type-icon.type-4 {
    color: #ff3b30;
}

.type-icon.type-5 {
    color: #c5a059;
}

.type-icon.type-6 {
    color: #007aff;
}

.type-icon.type-7 {
    color: #5856d6;
}

.title-input {
    font-size: 16px;
    font-weight: 500;
}

.form-tip {
    font-size: 12px;
    color: #8e8e93;
    margin-top: 6px;
}

.form-actions {
    display: flex;
    gap: 15px;
    justify-content: flex-end;
    align-items: center;
    padding-top: 20px;
    border-top: 1px solid #f5f5f5;
}

.preview-count {
    font-size: 12px;
    color: #34c759;
    font-weight: 600;
    margin-left: auto;
}

/* 发送历史 */
.send-history {
    background: #fafafa;
    border-radius: 12px;
    padding: 20px;
    min-height: 200px;
}

.history-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
}

.history-header h3 {
    margin: 0;
    font-size: 18px;
    color: #1a1a1a;
}

.history-stats {
    display: flex;
    gap: 20px;
    align-items: center;
}

.stat-item {
    display: flex;
    align-items: center;
    gap: 8px;
}

.stat-label {
    font-size: 12px;
    color: #8e8e93;
}

.stat-value {
    font-size: 14px;
    font-weight: 700;
    color: #1a1a1a;
}

.history-list {
    min-height: 100px;
}

.history-item {
    padding: 16px;
    background: white;
    border-radius: 12px;
    margin-bottom: 12px;
    border: 1px solid #f0f0f0;
    transition: all 0.3s ease;
}

.history-item:hover {
    transform: translateX(4px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.history-main {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.history-title {
    display: flex;
    align-items: center;
    gap: 10px;
    flex-wrap: wrap;
}

.title-text {
    font-weight: 600;
    color: #1a1a1a;
    font-size: 14px;
}

.type-badge {
    font-size: 10px;
    font-weight: 800;
    padding: 3px 8px;
    border-radius: 4px;
    letter-spacing: 1px;
}

.type-badge.type-1 {
    background: rgba(102, 126, 234, 0.1);
    color: #667eea;
}

.type-badge.type-2 {
    background: rgba(52, 199, 89, 0.1);
    color: #34c759;
}

.type-badge.type-3 {
    background: rgba(255, 149, 0, 0.1);
    color: #ff9500;
}

.type-badge.type-4 {
    background: rgba(255, 59, 48, 0.1);
    color: #ff3b30;
}

.type-badge.type-5 {
    background: rgba(197, 160, 89, 0.1);
    color: #c5a059;
}

.type-badge.type-6 {
    background: rgba(0, 122, 255, 0.1);
    color: #007aff;
}

.type-badge.type-7 {
    background: rgba(88, 86, 214, 0.1);
    color: #5856d6;
}

.priority-badge {
    font-size: 10px;
    font-weight: 800;
    padding: 3px 8px;
    background: rgba(255, 59, 48, 0.1);
    color: #ff3b30;
    border-radius: 4px;
    letter-spacing: 1px;
    display: flex;
    align-items: center;
    gap: 4px;
}

.history-info {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 12px;
    color: #8e8e93;
}

.target-info {
    font-weight: 500;
}

.time-info {
    font-style: italic;
}

/* 发送者标签 */
.sender-tag {
    font-size: 10px;
    font-weight: 600;
    padding: 3px 8px;
    border-radius: 4px;
    letter-spacing: 1px;
}

.sender-tag.sender-admin {
    background: rgba(102, 126, 234, 0.1);
    color: #667eea;
}

.sender-tag.sender-hotel_manager {
    background: rgba(197, 160, 89, 0.1);
    color: #c5a059;
}

.sender-tag-detail {
    font-size: 12px;
    font-weight: 600;
    padding: 6px 12px;
    background: rgba(197, 160, 89, 0.1);
    color: #c5a059;
    border-radius: 4px;
    letter-spacing: 1px;
}

/* 消息类型分布 */
.type-distribution-card {
    background: #fff;
    border: 1px solid #f0f0f0;
    border-radius: 16px;
    padding: 24px;
    transition: all 0.3s ease;
}

.type-distribution-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.06);
}

.type-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.type-item {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 12px;
    background: #f9f9f9;
    border-radius: 12px;
    cursor: pointer;
    transition: 0.3s;
}

.type-item:hover {
    background: #f0f0f0;
    transform: translateX(4px);
}

.type-icon {
    width: 36px;
    height: 36px;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}

.type-info {
    flex: 1;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.type-name {
    font-weight: 500;
    color: #1a1a1a;
    font-size: 14px;
}

.type-count {
    font-size: 12px;
    color: #8e8e93;
}

/* 发送统计 */
.sent-stats .stat-icon.today {
    background: rgba(255, 204, 0, 0.1);
    color: #ffcc00;
}

.sent-stats .stat-icon.total-sent {
    background: rgba(197, 160, 89, 0.1);
    color: #c5a059;
}

.sent-stats .stat-icon.read-rate {
    background: rgba(52, 199, 89, 0.1);
    color: #34c759;
}

/* 消息操作按钮 */
.action-buttons-mini {
    display: flex;
    gap: 8px;
    margin-right: 12px;
}

.message-row.sent-by-me {
    border-left: 4px solid #34c759;
    background: linear-gradient(90deg, rgba(52, 199, 89, 0.02) 0%, #fff 100%);
}

/* 警告按钮 */
.warning-btn {
    background: #ff3b30;
    color: white;
    border: none;
    padding: 10px 20px;
    border-radius: 8px;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    transition: 0.3s;
}

.warning-btn:hover {
    background: #e0352b;
}

/* 响应式调整 */
@media (max-width: 768px) {
    .send-panel {
        padding: 20px;
        margin-bottom: 20px;
    }

    .panel-header {
        flex-direction: column;
        align-items: flex-start;
        gap: 15px;
    }

    .header-actions {
        width: 100%;
        justify-content: space-between;
    }

    .history-header {
        flex-direction: column;
        align-items: flex-start;
        gap: 15px;
    }

    .history-stats {
        width: 100%;
        justify-content: space-between;
    }

    .form-actions {
        flex-direction: column;
        align-items: stretch;
    }

    .preview-count {
        margin-left: 0;
        text-align: center;
    }
}

/* 暗色模式支持 */
@media (prefers-color-scheme: dark) {
    .send-panel {
        background: #1a1a1a;
        border-color: #333;
    }

    .send-history {
        background: #2a2a2a;
    }

    .history-item {
        background: #2a2a2a;
        border-color: #333;
    }

    .type-distribution-card {
        background: #1a1a1a;
        border-color: #333;
    }

    .type-item {
        background: #2a2a2a;
    }
}

/* 动画效果 */
.fade-enter-active,
.fade-leave-active {
    transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
    opacity: 0;
}

/* 滚动条美化 */
.messages-list::-webkit-scrollbar {
    width: 6px;
}

.messages-list::-webkit-scrollbar-track {
    background: #f5f5f5;
    border-radius: 3px;
}

.messages-list::-webkit-scrollbar-thumb {
    background: #c5a059;
    border-radius: 3px;
}

.messages-list::-webkit-scrollbar-thumb:hover {
    background: #b08c45;
}
</style>