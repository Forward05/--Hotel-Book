<template>
    <div class="luxury-admin-audit">
        <header class="portal-header">
            <div class="brand-info">
                <span class="collection-label">酒店申请审核</span>
                <h1 class="main-title">入驻 <span class="accent">审核</span></h1>
            </div>

            <div class="action-bar-container">
                <div class="action-bar">
                    <div class="search-group">
                        <el-icon class="search-icon">
                            <Search />
                        </el-icon>
                        <input v-model="searchKeyword" placeholder="搜索酒店名称、联系电话..." class="ghost-input"
                            @keyup.enter="handleSearch" />
                    </div>

                    <div class="v-divider"></div>

                    <div class="filter-group">
                        <span class="filter-label">状态</span>
                        <el-select v-model="filterStatus" placeholder="所有状态" variant="none" class="refined-select"
                            size="small" clearable @change="handleSearch">
                            <el-option label="待审核" :value="0" />
                            <el-option label="已通过" :value="1" />
                            <el-option label="已拒绝" :value="2" />
                        </el-select>
                    </div>

                    <div class="v-divider"></div>

                    <div class="filter-group">
                        <span class="filter-label">酒店类型</span>
                        <el-select v-model="filterHotelType" placeholder="所有类型" variant="none" class="refined-select"
                            size="small" clearable @change="handleSearch">
                            <el-option label="经济型" :value="0" />
                            <el-option label="商务型" :value="1" />
                            <el-option label="豪华型" :value="2" />
                            <el-option label="度假型" :value="3" />
                        </el-select>
                    </div>

                    <div class="v-divider"></div>

                    <div class="filter-group">
                        <span class="filter-label">星级</span>
                        <el-select v-model="filterStarLevel" placeholder="所有星级" variant="none" class="refined-select"
                            size="small" clearable @change="handleSearch">
                            <el-option label="一星" :value="1" />
                            <el-option label="二星" :value="2" />
                            <el-option label="三星" :value="3" />
                            <el-option label="四星" :value="4" />
                            <el-option label="五星" :value="5" />
                        </el-select>
                    </div>

                    <button class="discover-btn" @click="handleSearch">
                        查询
                    </button>
                </div>

                <div class="secondary-filters">
                    <div class="filter-item">
                        <span class="filter-text">共 {{ totalCount }} 条申请</span>
                        <span class="filter-divider">|</span>
                        <span class="filter-text pending">待审核: {{ pendingCount }}</span>
                        <span class="filter-divider">|</span>
                        <span class="filter-text approved">已通过: {{ approvedCount }}</span>
                        <span class="filter-divider">|</span>
                        <span class="filter-text rejected">已拒绝: {{ rejectedCount }}</span>
                    </div>
                </div>
            </div>
        </header>

        <main class="audit-main">
            <div class="table-container" v-loading="loading">
                <div class="table-wrapper">
                    <el-table :data="applicationList" stripe style="width: 100%" class="modern-table">
                        <el-table-column prop="id" label="ID" width="80" align="center">
                            <template #default="{ row }">
                                <span class="id-cell">#{{ row.id }}</span>
                            </template>
                        </el-table-column>

                        <el-table-column prop="hotelName" label="酒店信息" min-width="200">
                            <template #default="{ row }">
                                <div class="hotel-cell">
                                    <div class="hotel-name">{{ row.hotelName }}</div>
                                    <div class="hotel-meta">
                                        <span class="meta-tag type-tag" :class="`type-${row.hotelType}`">
                                            {{ getHotelTypeText(row.hotelType) }}
                                        </span>
                                        <span class="meta-tag star-tag">
                                            {{ row.starLevel }}星
                                        </span>
                                        <span class="meta-tag room-tag">
                                            房间: {{ row.roomCount }}
                                        </span>
                                    </div>
                                </div>
                            </template>
                        </el-table-column>

                        <el-table-column prop="contactName" label="联系人" min-width="150">
                            <template #default="{ row }">
                                <div class="contact-cell">
                                    <div class="contact-name">{{ row.contactName }}</div>
                                    <div class="contact-phone">{{ row.contactPhone }}</div>
                                </div>
                            </template>
                        </el-table-column>

                        <el-table-column prop="email" label="邮箱" min-width="180">
                            <template #default="{ row }">
                                <span class="email-cell">{{ row.email }}</span>
                            </template>
                        </el-table-column>

                        <el-table-column prop="status" label="状态" width="120" align="center">
                            <template #default="{ row }">
                                <span class="status-badge" :class="getStatusClass(row.status)">
                                    {{ getStatusText(row.status) }}
                                </span>
                            </template>
                        </el-table-column>

                        <el-table-column prop="createTime" label="申请时间" width="160">
                            <template #default="{ row }">
                                <div class="time-cell">
                                    <div class="date">{{ formatDate(row.createTime) }}</div>
                                    <div class="time">{{ formatTime(row.createTime) }}</div>
                                </div>
                            </template>
                        </el-table-column>

                        <el-table-column label="操作" width="180" fixed="right">
                            <template #default="{ row }">
                                <div class="action-buttons">
                                    <button class="detail-btn" @click="showDetail(row)">
                                        <i class="fas fa-eye"></i>
                                        详情
                                    </button>
                                    <button v-if="row.status === 0" class="reject-btn" @click="handleReject(row)">
                                        <i class="fas fa-times"></i>
                                        拒绝
                                    </button>
                                    <button v-if="row.status === 0" class="approve-btn" @click="handleApprove(row)">
                                        <i class="fas fa-check"></i>
                                        通过
                                    </button>
                                    <span v-if="row.status !== 0" class="processed-text">
                                        已处理
                                    </span>
                                </div>
                            </template>
                        </el-table-column>
                    </el-table>
                </div>

                <div class="empty-state" v-if="applicationList.length === 0 && !loading">
                    <div class="empty-icon">
                        <el-icon>
                            <Document />
                        </el-icon>
                    </div>
                    <div class="empty-text">暂无申请记录</div>
                    <div class="empty-subtext">当前没有匹配的申请信息</div>
                </div>
            </div>

            <div class="pagination-wrapper" v-if="totalCount > queryParams.size">
                <el-pagination v-model:current-page="queryParams.page" v-model:page-size="queryParams.size"
                    :total="totalCount" :page-sizes="[10, 20, 50, 100]" layout="total, sizes, prev, pager, next, jumper"
                    @size-change="handleSizeChange" @current-change="handlePageChange" class="modern-pagination" />
            </div>
        </main>

        <!-- 详情对话框 -->
        <el-dialog v-model="detailDialog.visible" title="申请详情" width="800px" :close-on-click-modal="false">
            <div class="detail-container" v-if="currentApplication">
                <div class="detail-grid">
                    <!-- 左侧基本信息 -->
                    <div class="detail-section">
                        <h3 class="section-title">
                            <i class="fas fa-hotel"></i>
                            酒店基本信息
                        </h3>
                        <div class="info-grid">
                            <div class="info-item">
                                <label class="info-label">酒店名称</label>
                                <div class="info-value">{{ currentApplication.hotelName }}</div>
                            </div>
                            <div class="info-item">
                                <label class="info-label">酒店类型</label>
                                <div class="info-value">
                                    <span class="type-tag" :class="`type-${currentApplication.hotelType}`">
                                        {{ getHotelTypeText(currentApplication.hotelType) }}
                                    </span>
                                </div>
                            </div>
                            <div class="info-item">
                                <label class="info-label">星级</label>
                                <div class="info-value">
                                    <span class="star-rating">
                                        <i v-for="n in currentApplication.starLevel" :key="n" class="fas fa-star"></i>
                                    </span>
                                    ({{ currentApplication.starLevel }}星)
                                </div>
                            </div>
                            <div class="info-item">
                                <label class="info-label">房间数量</label>
                                <div class="info-value">{{ currentApplication.roomCount }} 间</div>
                            </div>
                            <div class="info-item">
                                <label class="info-label">地址</label>
                                <div class="info-value">{{ currentApplication.address || '未填写' }}</div>
                            </div>
                        </div>
                    </div>

                    <!-- 右侧联系人信息 -->
                    <div class="detail-section">
                        <h3 class="section-title">
                            <i class="fas fa-user-circle"></i>
                            联系人信息
                        </h3>
                        <div class="info-grid">
                            <div class="info-item">
                                <label class="info-label">申请人</label>
                                <div class="info-value">
                                    用户ID: {{ currentApplication.userId }}
                                </div>
                            </div>
                            <div class="info-item">
                                <label class="info-label">联系人</label>
                                <div class="info-value">{{ currentApplication.contactName }}</div>
                            </div>
                            <div class="info-item">
                                <label class="info-label">联系电话</label>
                                <div class="info-value">{{ currentApplication.contactPhone }}</div>
                            </div>
                            <div class="info-item">
                                <label class="info-label">邮箱</label>
                                <div class="info-value">{{ currentApplication.email }}</div>
                            </div>
                            <div class="info-item">
                                <label class="info-label">状态</label>
                                <div class="info-value">
                                    <span class="status-badge large" :class="getStatusClass(currentApplication.status)">
                                        {{ getStatusText(currentApplication.status) }}
                                    </span>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- 营业执照 -->
                    <div class="detail-section full-width" v-if="currentApplication.licenseUrl">
                        <h3 class="section-title">
                            <i class="fas fa-file-contract"></i>
                            营业执照
                        </h3>
                        <div class="license-container">
                            <img :src="currentApplication.licenseUrl" alt="营业执照" class="license-image"
                                @click="previewImage(currentApplication.licenseUrl)" />
                            <div class="license-hint">点击图片查看大图</div>
                        </div>
                    </div>

                    <!-- 备注信息 -->
                    <div class="detail-section full-width">
                        <h3 class="section-title">
                            <i class="fas fa-comment-alt"></i>
                            备注信息
                        </h3>
                        <div class="remark-container">
                            <div class="remark-box applicant">
                                <div class="remark-header">
                                    <i class="fas fa-user-edit"></i>
                                    <span>申请备注</span>
                                </div>
                                <div class="remark-content">
                                    {{ currentApplication.remark || '无备注' }}
                                </div>
                            </div>
                            <div class="remark-box admin" v-if="currentApplication.adminRemark">
                                <div class="remark-header">
                                    <i class="fas fa-user-check"></i>
                                    <span>审核备注</span>
                                </div>
                                <div class="remark-content">
                                    {{ currentApplication.adminRemark }}
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- 时间信息 -->
                    <div class="detail-section full-width">
                        <h3 class="section-title">
                            <i class="fas fa-clock"></i>
                            时间信息
                        </h3>
                        <div class="time-container">
                            <div class="time-item">
                                <label class="time-label">申请时间</label>
                                <div class="time-value">{{ formatDateTime(currentApplication.createTime) }}</div>
                            </div>
                            <div class="time-item" v-if="currentApplication.updateTime">
                                <label class="time-label">处理时间</label>
                                <div class="time-value">{{ formatDateTime(currentApplication.updateTime) }}</div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <template #footer>
                <div class="detail-actions">
                    <button class="close-btn" @click="detailDialog.visible = false">关闭</button>
                </div>
            </template>
        </el-dialog>

        <!-- 审核对话框 -->
        <el-dialog v-model="auditDialog.visible" :title="auditDialog.title" width="500px" :close-on-click-modal="false">
            <div class="audit-form">
                <div class="form-info">
                    <div class="info-row">
                        <div class="info-label">酒店名称</div>
                        <div class="info-value">{{ currentApplication?.hotelName }}</div>
                    </div>
                    <div class="info-row">
                        <div class="info-label">联系人</div>
                        <div class="info-value">{{ currentApplication?.contactName }}</div>
                    </div>
                    <div class="info-row">
                        <div class="info-label">联系电话</div>
                        <div class="info-value">{{ currentApplication?.contactPhone }}</div>
                    </div>
                </div>

                <div class="form-remark">
                    <div class="remark-title">{{ auditDialog.placeholder }}</div>
                    <el-input v-model="auditDialog.remark" type="textarea" :rows="4" :maxlength="200" show-word-limit />
                </div>
            </div>

            <template #footer>
                <div class="form-actions">
                    <button class="cancel-btn" @click="auditDialog.visible = false">取消</button>
                    <button class="confirm-btn" :class="{ 'reject': !auditDialog.pass }" @click="confirmAudit"
                        :disabled="!auditDialog.pass && !auditDialog.remark.trim()" :loading="auditDialog.loading">
                        {{ auditDialog.actionText }}
                    </button>
                </div>
            </template>
        </el-dialog>

        <!-- 图片预览对话框 -->
        <el-dialog v-model="previewDialog.visible" title="营业执照预览" width="800px" align-center>
            <img :src="previewDialog.imageUrl" alt="预览" style="width: 100%;" />
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
    Search,
    Document
} from '@element-plus/icons-vue'
import { auditHotelApply, getHotelApplyList } from '@/api/hotel.js'
import dayjs from 'dayjs'

const loading = ref(false)
const searchKeyword = ref('')
const filterStatus = ref('')
const filterHotelType = ref('')
const filterStarLevel = ref('')

const queryParams = reactive({
    page: 1,
    size: 10
})

const applicationList = ref([])
const totalCount = ref(0)
const currentApplication = ref(null)

const detailDialog = reactive({
    visible: false
})

const auditDialog = reactive({
    visible: false,
    title: '',
    actionText: '',
    placeholder: '',
    remark: '',
    loading: false,
    pass: false
})

const previewDialog = reactive({
    visible: false,
    imageUrl: ''
})

// 计算属性
const pendingCount = computed(() => {
    return applicationList.value.filter(item => item.status === 0).length
})

const approvedCount = computed(() => {
    return applicationList.value.filter(item => item.status === 1).length
})

const rejectedCount = computed(() => {
    return applicationList.value.filter(item => item.status === 2).length
})

// 获取状态文本
const getStatusText = (status) => {
    const statusMap = {
        0: '待审核',
        1: '已通过',
        2: '已拒绝'
    }
    return statusMap[status] || '未知'
}

// 获取状态类名
const getStatusClass = (status) => {
    const classMap = {
        0: 'pending',
        1: 'approved',
        2: 'rejected'
    }
    return classMap[status] || ''
}

// 获取酒店类型文本
const getHotelTypeText = (type) => {
    const typeMap = {
        0: '经济型',
        1: '商务型',
        2: '豪华型',
        3: '度假型'
    }
    return typeMap[type] || '未知'
}

// 格式化日期
const formatDate = (time) => {
    return dayjs(time).format('YYYY-MM-DD')
}

// 格式化时间
const formatTime = (time) => {
    return dayjs(time).format('HH:mm')
}

// 格式化日期时间
const formatDateTime = (time) => {
    return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

// 获取申请列表
const fetchApplications = async () => {
    loading.value = true
    try {
        const params = {
            pageNum: queryParams.page,
            pageSize: queryParams.size,
            keyword: searchKeyword.value.trim(),
            status: filterStatus.value !== '' ? filterStatus.value : undefined,
            hotelType: filterHotelType.value !== '' ? filterHotelType.value : undefined,
            starLevel: filterStarLevel.value !== '' ? filterStarLevel.value : undefined
        }

        // 移除空参数
        Object.keys(params).forEach(key => {
            if (params[key] === undefined || params[key] === '') {
                delete params[key]
            }
        })

        const res = await getHotelApplyList(params)

        if (res.code === 200) {
            // 根据不同的响应结构处理数据
            if (res.data && res.data.page) {
                applicationList.value = res.data.page.list || []
                totalCount.value = res.data.page.total || 0
            } else if (res.data && Array.isArray(res.data.list)) {
                applicationList.value = res.data.list || []
                totalCount.value = res.data.total || 0
            } else if (Array.isArray(res.data)) {
                applicationList.value = res.data
                totalCount.value = res.data.length
            } else {
                applicationList.value = []
                totalCount.value = 0
            }
        } else {
            ElMessage.error(res.msg || '获取申请列表失败')
            applicationList.value = []
            totalCount.value = 0
        }
    } catch (error) {
        console.error('获取申请列表失败:', error)
        ElMessage.error('获取申请列表失败，请稍后重试')
        applicationList.value = []
        totalCount.value = 0
    } finally {
        loading.value = false
    }
}

// 搜索处理
const handleSearch = () => {
    queryParams.page = 1
    fetchApplications()
}

// 分页处理
const handlePageChange = (page) => {
    queryParams.page = page
    fetchApplications()
    window.scrollTo({ top: 0, behavior: 'smooth' })
}

// 分页大小改变
const handleSizeChange = (size) => {
    queryParams.size = size
    queryParams.page = 1
    fetchApplications()
}

// 显示详情
const showDetail = (item) => {
    currentApplication.value = item
    detailDialog.visible = true
}

// 打开拒绝对话框
const handleReject = (item) => {
    currentApplication.value = item
    auditDialog.title = '拒绝申请'
    auditDialog.actionText = '确认拒绝'
    auditDialog.placeholder = '请输入拒绝原因（必填）'
    auditDialog.pass = false
    auditDialog.remark = ''
    auditDialog.visible = true
}

// 打开通过对话框
const handleApprove = (item) => {
    currentApplication.value = item
    auditDialog.title = '通过申请'
    auditDialog.actionText = '确认通过'
    auditDialog.placeholder = '审核备注（可选）'
    auditDialog.pass = true
    auditDialog.remark = ''
    auditDialog.visible = true
}

// 预览图片
const previewImage = (url) => {
    previewDialog.imageUrl = url
    previewDialog.visible = true
}

// 确认审核
const confirmAudit = async () => {
    if (!currentApplication.value) return

    // 如果是拒绝，必须填写原因
    if (!auditDialog.pass && !auditDialog.remark.trim()) {
        ElMessage.warning('请填写拒绝原因')
        return
    }

    auditDialog.loading = true
    try {
        const params = {
            applyId: currentApplication.value.id,
            pass: auditDialog.pass,
            remark: auditDialog.remark
        }

        const res = await auditHotelApply(params)

        if (res.code === 200) {
            ElMessage.success('审核成功')
            auditDialog.visible = false
            fetchApplications() // 刷新列表
        } else {
            ElMessage.error(res.msg || '审核失败')
        }
    } catch (error) {
        console.error('审核失败:', error)
        ElMessage.error('审核失败，请稍后重试')
    } finally {
        auditDialog.loading = false
    }
}

// 组件挂载时加载数据
onMounted(() => {
    fetchApplications()
})
</script>

<style scoped>
.luxury-admin-audit {
    padding: 24px 32px;
    background-color: #fafafa;
    min-height: 100vh;
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
}

/* Header & Action Bar */
.portal-header {
    margin-bottom: 32px;
}

.collection-label {
    font-size: 12px;
    letter-spacing: 2px;
    color: #888;
    font-weight: 500;
    text-transform: uppercase;
}

.main-title {
    font-size: 28px;
    margin: 8px 0 0 0;
    font-weight: 600;
    color: #333;
}

.main-title .accent {
    color: #1890ff;
    font-weight: 700;
}

.action-bar-container {
    margin-top: 24px;
}

.action-bar {
    display: flex;
    align-items: center;
    background: #fff;
    padding: 4px 4px 4px 16px;
    border-radius: 8px;
    border: 1px solid #e8e8e8;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.03);
}

.search-group {
    position: relative;
    width: 260px;
    display: flex;
    align-items: center;
}

.ghost-input {
    border: none;
    outline: none;
    font-size: 14px;
    width: 100%;
    background: transparent;
    font-weight: 400;
    padding: 8px 0;
}

.search-icon {
    color: #bfbfbf;
    margin-right: 8px;
    font-size: 16px;
}

.v-divider {
    width: 1px;
    height: 20px;
    background: #f0f0f0;
    margin: 0 16px;
}

.filter-label {
    font-size: 12px;
    font-weight: 500;
    color: #8c8c8c;
    margin-right: 8px;
    white-space: nowrap;
}

.refined-select :deep(.el-select__wrapper) {
    box-shadow: none !important;
    font-weight: 400;
    width: 120px;
    padding: 2px 8px;
}

.discover-btn {
    background: #1890ff;
    color: #fff;
    border: none;
    padding: 8px 20px;
    border-radius: 6px;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.2s;
    margin-left: 8px;
}

.discover-btn:hover {
    background: #40a9ff;
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(24, 144, 255, 0.2);
}

/* 二级筛选器 */
.secondary-filters {
    margin-top: 16px;
    padding: 12px 16px;
    background: #f8f9fa;
    border-radius: 6px;
    border: 1px solid #f0f0f0;
}

.filter-item {
    display: flex;
    align-items: center;
    gap: 16px;
    flex-wrap: wrap;
}

.filter-text {
    font-size: 13px;
    color: #666;
}

.filter-text.pending {
    color: #fa8c16;
    font-weight: 500;
}

.filter-text.approved {
    color: #52c41a;
    font-weight: 500;
}

.filter-text.rejected {
    color: #ff4d4f;
    font-weight: 500;
}

.filter-divider {
    color: #d9d9d9;
}

/* 表格容器 */
.table-container {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
    min-height: 400px;
}

.table-wrapper {
    overflow-x: auto;
}

/* 表格样式 */
.modern-table :deep(.el-table) {
    --el-table-border-color: #f0f0f0;
    --el-table-header-bg-color: #fafafa;
    --el-table-row-hover-bg-color: #f6faff;
}

.modern-table :deep(.el-table__header-wrapper) {
    border-radius: 8px 8px 0 0;
    overflow: hidden;
}

.modern-table :deep(.el-table__header th) {
    background: #fafafa;
    font-weight: 600;
    color: #262626;
    font-size: 14px;
    padding: 16px 0;
    border-bottom: 2px solid #f0f0f0;
}

.modern-table :deep(.el-table__body td) {
    padding: 16px 0;
    border-bottom: 1px solid #f5f5f5;
    font-size: 14px;
}

/* 表格单元格样式 */
.id-cell {
    font-family: 'SF Mono', Monaco, Consolas, monospace;
    font-weight: 600;
    color: #1890ff;
    font-size: 14px;
}

.hotel-cell {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.hotel-name {
    font-weight: 600;
    color: #262626;
    font-size: 15px;
    line-height: 1.4;
}

.hotel-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
}

.meta-tag {
    padding: 2px 8px;
    border-radius: 4px;
    font-size: 12px;
    font-weight: 500;
}

.type-tag {
    background: rgba(24, 144, 255, 0.1);
    color: #1890ff;
}

.type-0 {
    background: rgba(22, 119, 255, 0.1);
    color: #1677ff;
}

.type-1 {
    background: rgba(82, 196, 26, 0.1);
    color: #52c41a;
}

.type-2 {
    background: rgba(245, 34, 45, 0.1);
    color: #f5222d;
}

.type-3 {
    background: rgba(114, 46, 209, 0.1);
    color: #722ed1;
}

.star-tag {
    background: rgba(250, 140, 22, 0.1);
    color: #fa8c16;
}

.room-tag {
    background: rgba(64, 169, 255, 0.1);
    color: #40a9ff;
}

.contact-cell {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.contact-name {
    font-weight: 500;
    color: #262626;
}

.contact-phone {
    font-size: 13px;
    color: #8c8c8c;
}

.email-cell {
    color: #1890ff;
    font-weight: 500;
}

.status-badge {
    display: inline-block;
    padding: 4px 12px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;
    letter-spacing: 0.5px;
}

.status-badge.pending {
    background: linear-gradient(135deg, #fff7e6 0%, #ffe8cc 100%);
    color: #fa8c16;
    border: 1px solid rgba(250, 140, 22, 0.2);
}

.status-badge.approved {
    background: linear-gradient(135deg, #f6ffed 0%, #d9f7be 100%);
    color: #52c41a;
    border: 1px solid rgba(82, 196, 26, 0.2);
}

.status-badge.rejected {
    background: linear-gradient(135deg, #fff1f0 0%, #ffccc7 100%);
    color: #ff4d4f;
    border: 1px solid rgba(255, 77, 79, 0.2);
}

.status-badge.large {
    padding: 8px 16px;
    font-size: 14px;
}

.time-cell {
    display: flex;
    flex-direction: column;
    gap: 2px;
}

.date {
    font-weight: 500;
    color: #262626;
}

.time {
    font-size: 12px;
    color: #8c8c8c;
}

/* 操作按钮 */
.action-buttons {
    display: flex;
    gap: 8px;
    align-items: center;
}

.detail-btn,
.reject-btn,
.approve-btn {
    padding: 6px 12px;
    border-radius: 6px;
    font-size: 12px;
    font-weight: 500;
    cursor: pointer;
    border: none;
    display: flex;
    align-items: center;
    gap: 4px;
    transition: all 0.2s;
}

.detail-btn {
    background: rgba(24, 144, 255, 0.1);
    color: #1890ff;
    border: 1px solid rgba(24, 144, 255, 0.3);
}

.detail-btn:hover {
    background: rgba(24, 144, 255, 0.2);
    transform: translateY(-1px);
}

.reject-btn {
    background: rgba(255, 77, 79, 0.1);
    color: #ff4d4f;
    border: 1px solid rgba(255, 77, 79, 0.3);
}

.reject-btn:hover {
    background: rgba(255, 77, 79, 0.2);
    transform: translateY(-1px);
}

.approve-btn {
    background: rgba(82, 196, 26, 0.1);
    color: #52c41a;
    border: 1px solid rgba(82, 196, 26, 0.3);
}

.approve-btn:hover {
    background: rgba(82, 196, 26, 0.2);
    transform: translateY(-1px);
}

.processed-text {
    font-size: 12px;
    color: #bfbfbf;
    font-style: italic;
}

/* 详情对话框样式 */
.detail-container {
    max-height: 70vh;
    overflow-y: auto;
    padding-right: 8px;
}

.detail-grid {
    display: flex;
    flex-direction: column;
    gap: 24px;
}

.detail-section {
    background: #fafafa;
    border-radius: 12px;
    padding: 20px;
    border: 1px solid #f0f0f0;
}

.detail-section.full-width {
    width: 100%;
}

.section-title {
    font-size: 16px;
    font-weight: 600;
    color: #262626;
    margin: 0 0 16px 0;
    display: flex;
    align-items: center;
    gap: 8px;
}

.section-title i {
    color: #1890ff;
}

.info-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 16px;
}

.info-item {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.info-label {
    font-size: 13px;
    color: #8c8c8c;
    font-weight: 500;
}

.info-value {
    font-size: 14px;
    color: #262626;
    font-weight: 500;
}

.star-rating {
    color: #faad14;
    margin-right: 8px;
}

/* 营业执照样式 */
.license-container {
    text-align: center;
    padding: 16px;
    background: white;
    border-radius: 8px;
    border: 1px solid #f0f0f0;
}

.license-image {
    max-width: 100%;
    max-height: 300px;
    border-radius: 8px;
    cursor: pointer;
    transition: transform 0.2s;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.license-image:hover {
    transform: scale(1.02);
}

.license-hint {
    margin-top: 8px;
    font-size: 13px;
    color: #8c8c8c;
}

/* 备注容器 */
.remark-container {
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.remark-box {
    padding: 16px;
    border-radius: 8px;
    border: 1px solid #f0f0f0;
}

.remark-box.applicant {
    background: linear-gradient(135deg, #f8f9fa 0%, #f1f3f5 100%);
    border-left: 4px solid #1890ff;
}

.remark-box.admin {
    background: linear-gradient(135deg, #f6ffed 0%, #e6ffd9 100%);
    border-left: 4px solid #52c41a;
}

.remark-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    font-weight: 600;
    color: #262626;
    margin-bottom: 8px;
}

.remark-content {
    font-size: 14px;
    color: #434343;
    line-height: 1.6;
    padding-left: 24px;
}

/* 时间容器 */
.time-container {
    display: flex;
    gap: 32px;
    flex-wrap: wrap;
}

.time-item {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.time-label {
    font-size: 13px;
    color: #8c8c8c;
    font-weight: 500;
}

.time-value {
    font-size: 14px;
    color: #262626;
    font-weight: 500;
    font-family: 'SF Mono', Monaco, Consolas, monospace;
}

/* 对话框按钮 */
.detail-actions {
    display: flex;
    justify-content: flex-end;
}

.close-btn {
    padding: 8px 24px;
    background: #1890ff;
    color: white;
    border: none;
    border-radius: 6px;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.2s;
}

.close-btn:hover {
    background: #40a9ff;
    transform: translateY(-1px);
}

/* 空状态 */
.empty-state {
    padding: 80px 20px;
    text-align: center;
}

.empty-icon {
    font-size: 64px;
    color: #bfbfbf;
    margin-bottom: 16px;
    opacity: 0.6;
}

.empty-text {
    font-size: 16px;
    color: #8c8c8c;
    margin-bottom: 8px;
}

.empty-subtext {
    font-size: 14px;
    color: #bfbfbf;
}

/* 分页器 */
.pagination-wrapper {
    display: flex;
    justify-content: center;
    padding: 20px 0;
}

.modern-pagination :deep(.el-pagination) {
    --el-pagination-bg-color: #fff;
    --el-pagination-button-color: #262626;
    --el-pagination-button-disabled-bg-color: #fff;
}

.modern-pagination :deep(.el-pagination.is-background .btn-next),
.modern-pagination :deep(.el-pagination.is-background .btn-prev),
.modern-pagination :deep(.el-pagination.is-background .el-pager li) {
    background-color: #fff;
    border: 1px solid #f0f0f0;
    border-radius: 6px;
    margin: 0 4px;
}

.modern-pagination :deep(.el-pagination.is-background .el-pager li.is-active) {
    background-color: #1890ff;
    border-color: #1890ff;
    color: #fff;
}

/* 审核对话框样式 */
.audit-form {
    padding: 8px 0;
}

.form-info {
    background: #f8f9fa;
    padding: 16px;
    border-radius: 8px;
    margin-bottom: 24px;
}

.info-row {
    display: flex;
    align-items: center;
    margin-bottom: 12px;
}

.info-row:last-child {
    margin-bottom: 0;
}

.info-label {
    width: 80px;
    font-size: 14px;
    color: #595959;
    font-weight: 500;
}

.info-value {
    flex: 1;
    font-size: 14px;
    color: #262626;
}

.form-remark {
    margin-top: 16px;
}

.remark-title {
    font-size: 14px;
    color: #262626;
    font-weight: 500;
    margin-bottom: 8px;
}

.form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
}

.cancel-btn {
    padding: 8px 24px;
    border: 1px solid #d9d9d9;
    background: #fff;
    color: #262626;
    border-radius: 6px;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.2s;
}

.cancel-btn:hover {
    border-color: #1890ff;
    color: #1890ff;
}

.confirm-btn {
    padding: 8px 24px;
    border: 1px solid #1890ff;
    background: #1890ff;
    color: #fff;
    border-radius: 6px;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.2s;
}

.confirm-btn:hover {
    background: #40a9ff;
    border-color: #40a9ff;
}

.confirm-btn:disabled {
    background: #bfbfbf;
    border-color: #bfbfbf;
    cursor: not-allowed;
    opacity: 0.6;
}

.confirm-btn.reject {
    background: #ff4d4f;
    border-color: #ff4d4f;
}

.confirm-btn.reject:hover {
    background: #ff7875;
    border-color: #ff7875;
}

/* 响应式设计 */
@media (max-width: 1200px) {
    .action-bar {
        flex-wrap: wrap;
        gap: 12px;
        padding: 12px;
    }

    .search-group {
        width: 100%;
        order: 1;
    }

    .v-divider {
        display: none;
    }

    .filter-group {
        flex: 1;
        min-width: calc(33.333% - 8px);
        order: 2;
    }

    .discover-btn {
        order: 3;
        width: 100%;
        margin-left: 0;
        margin-top: 8px;
    }
}

@media (max-width: 768px) {
    .luxury-admin-audit {
        padding: 16px;
    }

    .action-bar {
        flex-direction: column;
        gap: 12px;
    }

    .filter-group {
        width: 100%;
        min-width: 100%;
    }

    .info-grid {
        grid-template-columns: 1fr;
    }

    .time-container {
        flex-direction: column;
        gap: 16px;
    }

    .action-buttons {
        flex-direction: column;
        align-items: stretch;
    }

    .detail-btn,
    .reject-btn,
    .approve-btn {
        width: 100%;
        justify-content: center;
    }
}
</style>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
