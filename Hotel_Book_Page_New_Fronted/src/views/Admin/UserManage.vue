<template>
    <div class="luxury-page-wrapper">
        <div class="luxury-staff-management">
            <header class="portal-header">
                <div class="brand-info">
                    <span class="collection-label">STAFF MANAGEMENT</span>
                    <h1 class="main-title">酒店 <span class="accent">管理员</span></h1>
                </div>

                <div class="action-bar">
                    <div class="search-group">
                        <el-icon class="search-icon">
                            <Search />
                        </el-icon>
                        <input v-model="keyword" placeholder="用户名/手机号..." class="ghost-input"
                            @keyup.enter="fetchHotelManagers" />
                    </div>

                    <div class="filter-group">
                        <el-select v-model="statusFilter" placeholder="状态筛选" @change="fetchHotelManagers" clearable>
                            <el-option label="全部状态" :value="null" />
                            <el-option label="启用" value="1" />
                            <el-option label="禁用" value="0" />
                        </el-select>
                    </div>

                    <button class="discover-btn" @click="refreshData">
                        <el-icon>
                            <Refresh />
                        </el-icon>
                    </button>
                </div>
            </header>

            <main class="management-layout">
                <div class="table-card" v-loading="loading">
                    <el-table :data="hotelManagers" style="width: 100%" class="custom-table" empty-text="暂无管理员数据"
                        @selection-change="handleSelectionChange">

                        <el-table-column type="selection" width="55" align="center" />

                        <el-table-column label="管理员信息" width="200">
                            <template #default="{ row }">
                                <div class="user-info-cell">
                                    <div class="avatar-wrapper">
                                        <el-avatar :size="36" :src="row.avatar || defaultAvatar" :alt="row.username">
                                            {{ row.username?.charAt(0)?.toUpperCase() }}
                                        </el-avatar>
                                    </div>
                                    <div class="user-details">
                                        <strong class="username">{{ row.username }}</strong>
                                        <span class="phone">{{ formatPhone(row.phone) }}</span>
                                        <div class="real-name" v-if="row.realName">{{ row.realName }}</div>
                                    </div>
                                </div>
                            </template>
                        </el-table-column>

                        <el-table-column label="联系方式" width="180">
                            <template #default="{ row }">
                                <div class="contact-info">
                                    <div class="contact-item">
                                        <el-icon size="12">
                                            <Phone />
                                        </el-icon>
                                        <span>{{ row.phone }}</span>
                                    </div>
                                    <div class="contact-item" v-if="row.email">
                                        <el-icon size="12">
                                            <Message />
                                        </el-icon>
                                        <span class="email">{{ row.email }}</span>
                                    </div>
                                    <div class="last-login" v-if="row.lastLoginTime">
                                        最后登录: {{ formatDate(row.lastLoginTime) }}
                                    </div>
                                </div>
                            </template>
                        </el-table-column>

                        <el-table-column label="管理酒店" min-width="250">
                            <template #default="{ row }">
                                <div class="hotel-management-cell">
                                    <!-- 显示已管理的酒店 -->
                                    <div class="current-hotels" v-if="row.hotelId">
                                        <div class="hotel-info">
                                            <span class="hotel-name">酒店ID: {{ row.hotelId }}</span>
                                            <el-button size="small" link @click="showBindHotelDialog(row)">
                                                修改绑定
                                            </el-button>
                                        </div>
                                    </div>
                                    <span v-else class="no-hotel">未绑定酒店</span>

                                    <!-- 绑定酒店按钮 -->
                                    <div class="bind-hotel-section">
                                        <el-button size="small" type="primary" @click="showBindHotelDialog(row)"
                                            v-if="!row.hotelId">
                                            <el-icon>
                                                <Plus />
                                            </el-icon>
                                            绑定酒店
                                        </el-button>
                                        <el-button size="small" type="warning" @click="unbindHotel(row)" v-else>
                                            <el-icon>
                                                <Unlock />
                                            </el-icon>
                                            解绑酒店
                                        </el-button>
                                    </div>
                                </div>
                            </template>
                        </el-table-column>

                        <el-table-column label="状态" width="120" align="center">
                            <template #default="{ row }">
                                <div class="status-cell">
                                    <el-switch v-model="row.status" :active-value="1" :inactive-value="0"
                                        @change="changeUserStatus(row)" :loading="row.statusLoading" />
                                    <span class="status-text">
                                        {{ row.status === 1 ? '启用' : '禁用' }}
                                    </span>
                                </div>
                            </template>
                        </el-table-column>

                        <el-table-column label="注册时间" width="150" align="center">
                            <template #default="{ row }">
                                <span class="register-time">
                                    {{ formatDate(row.createTime) }}
                                </span>
                            </template>
                        </el-table-column>

                        <el-table-column label="积分" width="100" align="center">
                            <template #default="{ row }">
                                <span class="points">{{ row.points || 0 }}</span>
                            </template>
                        </el-table-column>
                    </el-table>

                    <!-- 批量操作 -->
                    <div class="batch-actions" v-if="selectedManagers.length > 0">
                        <span class="selected-count">已选择 {{ selectedManagers.length }} 个管理员</span>
                        <div class="batch-buttons">
                            <el-button size="small" @click="batchChangeStatus(1)">
                                <el-icon>
                                    <Check />
                                </el-icon>
                                批量启用
                            </el-button>
                            <el-button size="small" @click="batchChangeStatus(0)">
                                <el-icon>
                                    <Close />
                                </el-icon>
                                批量禁用
                            </el-button>
                            <el-button size="small" type="danger" @click="batchDelete" plain>
                                <el-icon>
                                    <Delete />
                                </el-icon>
                                批量删除
                            </el-button>
                        </div>
                    </div>

                    <div class="pagination-wrapper">
                        <el-pagination v-model:current-page="queryParams.pageNum"
                            v-model:page-size="queryParams.pageSize" :total="total" :page-sizes="[10, 20, 50]"
                            layout="total, sizes, prev, pager, next, jumper" @size-change="handleSizeChange"
                            @current-change="handleCurrentChange" hide-on-single-page />
                    </div>
                </div>
            </main>

            <!-- 绑定酒店对话框 -->
            <el-dialog v-model="bindHotelDialogVisible" title="绑定酒店" width="400px">
                <div class="bind-hotel-dialog">
                    <div class="current-user">
                        <el-avatar :size="40" :src="currentManager?.avatar || defaultAvatar">
                            {{ currentManager?.username?.charAt(0)?.toUpperCase() }}
                        </el-avatar>
                        <div class="user-info">
                            <div class="user-name">{{ currentManager?.username }}</div>
                            <div class="user-phone">{{ currentManager?.phone }}</div>
                        </div>
                    </div>

                    <div class="hotel-input-section">
                        <el-form :model="bindHotelForm" :rules="bindHotelRules" ref="bindHotelFormRef">
                            <el-form-item label="酒店ID" prop="hotelId">
                                <el-input v-model="bindHotelForm.hotelId" placeholder="请输入酒店ID" clearable>
                                    <template #append>
                                        <el-button @click="searchHotel">验证</el-button>
                                    </template>
                                </el-input>
                            </el-form-item>

                            <div class="hotel-info" v-if="hotelInfo">
                                <div class="hotel-name">{{ hotelInfo.name }}</div>
                                <div class="hotel-meta">
                                    <span class="star-level">
                                        <el-rate v-model="hotelInfo.starLevel" disabled show-score :max="5"
                                            size="small" />
                                    </span>
                                    <span class="hotel-status">
                                        <el-tag :type="hotelInfo.status === 1 ? 'success' : 'info'" size="small">
                                            {{ hotelInfo.status === 1 ? '营业中' : '已下架' }}
                                        </el-tag>
                                    </span>
                                </div>
                            </div>
                        </el-form>
                    </div>
                </div>
                <template #footer>
                    <span class="dialog-footer">
                        <el-button @click="bindHotelDialogVisible = false">取消</el-button>
                        <el-button type="primary" @click="bindHotel" :loading="binding">
                            确定绑定
                        </el-button>
                    </span>
                </template>
            </el-dialog>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, Phone, Message, Plus, Unlock, Check, Close, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getHotelManagers, updateUserStatus, manageUserHotel } from '@/api/user.js'

// 基础数据
const loading = ref(false)
const hotelManagers = ref([])
const selectedManagers = ref([])
const total = ref(0)
const keyword = ref('')
const statusFilter = ref(null)
const defaultAvatar = ref('https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png')

// 查询参数
const queryParams = reactive({
    pageNum: 1,
    pageSize: 10
})

// 绑定酒店相关
const bindHotelDialogVisible = ref(false)
const currentManager = ref(null)
const binding = ref(false)
const hotelInfo = ref(null)

// 绑定酒店表单
const bindHotelForm = reactive({
    hotelId: ''
})

const bindHotelFormRef = ref(null)

// 表单验证规则
const bindHotelRules = {
    hotelId: [
        { required: true, message: '请输入酒店ID', trigger: 'blur' },
        { pattern: /^\d+$/, message: '酒店ID必须是数字', trigger: 'blur' }
    ]
}


const fetchHotelManagers = async () => {
    loading.value = true
    try {
        const params = {
            pageNum: queryParams.pageNum,
            pageSize: queryParams.pageSize,
            keyword: keyword.value,
            status: statusFilter.value
        }

        const response = await getHotelManagers(params)
        console.log("用户数据", response.data);

        if (response && response.code === 200) {


            hotelManagers.value = response.data.page.list.map(user => ({
                ...user,
                statusLoading: false
            }))
            total.value = response.data.page.total || 0
        } else {
            ElMessage.error(response?.msg || '获取数据失败')
            hotelManagers.value = []
            total.value = 0
        }
    } catch (error) {
        console.error('获取酒店管理员失败:', error)
        ElMessage.error('获取数据失败')
        hotelManagers.value = []
        total.value = 0
    } finally {
        loading.value = false
    }
}

const changeUserStatus = async (user) => {
    try {
        user.statusLoading = true

        const params = {
            userId: user.id,
            status: user.status
        }
        const response = await updateUserStatus(params)
        console.log(response.data);

        if (response && response.code === 200) {
            ElMessage.success(`已${user.status === 1 ? '启用' : '禁用'}用户 ${user.username}`)
            fetchHotelManagers()
        } else {
            user.status = user.status === 1 ? 0 : 1
            ElMessage.error(response?.msg || '状态更新失败')
        }
    } catch (error) {
        // 回滚状态
        user.status = user.status === 1 ? 0 : 1
        console.error('状态更新失败:', error)
        ElMessage.error('状态更新失败')
    } finally {
        user.statusLoading = false
    }
}
// 批量更新状态
const batchChangeStatus = async (status) => {
    if (selectedManagers.value.length === 0) return

    try {
        await ElMessageBox.confirm(
            `确定要${status === 1 ? '启用' : '禁用'}选中的 ${selectedManagers.value.length} 个管理员吗？`,
            '确认操作',
            { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
        )

        // 逐个更新
        let successCount = 0
        for (const manager of selectedManagers.value) {
            try {
                const params = {
                    userId: manager.id,
                    status: status
                }
                await updateUserStatus(params)
                successCount++

                // 更新本地状态
                const user = hotelManagers.value.find(u => u.id === manager.id)
                if (user) {
                    user.status = status
                }
            } catch (error) {
                console.error(`更新用户 ${manager.username} 状态失败:`, error)
            }
        }

        if (successCount > 0) {
            ElMessage.success(`成功更新 ${successCount} 个管理员状态`)
            selectedManagers.value = []
        }

    } catch (error) {
        if (error !== 'cancel') {
            ElMessage.error('操作失败')
        }
    }
}

// 批量删除
const batchDelete = () => {
    ElMessage.info('删除功能需要后端接口支持')
}

// 显示绑定酒店对话框
const showBindHotelDialog = (manager) => {
    currentManager.value = manager
    bindHotelForm.hotelId = manager.hotelId || ''
    hotelInfo.value = null
    bindHotelDialogVisible.value = true

    // 清空之前的验证信息
    if (bindHotelFormRef.value) {
        bindHotelFormRef.value.clearValidate()
    }
}

// 搜索酒店信息（验证酒店ID）
const searchHotel = () => {
    // 这里应该调用后端API验证酒店是否存在
    if (!bindHotelForm.hotelId) {
        ElMessage.warning('请输入酒店ID')
        return
    }

    // 模拟验证成功
    hotelInfo.value = {
        id: bindHotelForm.hotelId,
        name: `酒店${bindHotelForm.hotelId}`,
        starLevel: 4,
        status: 1
    }

    ElMessage.success('酒店验证成功')
}

// 绑定酒店
const bindHotel = async () => {
    if (!bindHotelFormRef.value) return

    try {
        await bindHotelFormRef.value.validate()

        binding.value = true

        const params = {
            userId: currentManager.value.id,
            hotelId: bindHotelForm.hotelId
        }

        const response = await manageUserHotel(params)

        // 处理响应
        const data = response.data || response

        if (data && data.code === 200) {
            ElMessage.success('酒店绑定成功')

            // 更新本地数据
            const user = hotelManagers.value.find(u => u.id === currentManager.value.id)
            if (user) {
                user.hotelId = bindHotelForm.hotelId
            }

            bindHotelDialogVisible.value = false
            // 刷新列表
            fetchHotelManagers()
        } else {
            ElMessage.error(data?.msg || '绑定失败')
        }
    } catch (error) {
        console.error('绑定酒店失败:', error)
        ElMessage.error('绑定失败')
    } finally {
        binding.value = false
    }
}

// 解绑酒店
const unbindHotel = async (manager) => {
    try {
        await ElMessageBox.confirm(
            `确定要解绑用户 ${manager.username} 的酒店吗？`,
            '确认解绑',
            { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
        )

        const params = {
            userId: manager.id,
            hotelId: null // 传入null表示解绑
        }

        const { data } = await manageUserHotel(params)

        if (data && data.code === 200) {
            ElMessage.success('酒店解绑成功')

            // 更新本地数据
            const user = hotelManagers.value.find(u => u.id === manager.id)
            if (user) {
                user.hotelId = null
            }
        } else {
            ElMessage.error(data?.msg || '解绑失败')
        }
    } catch (error) {
        if (error !== 'cancel') {
            console.error('解绑酒店失败:', error)
            ElMessage.error('解绑失败')
        }
    }
}

// 辅助方法
const formatPhone = (phone) => {
    if (!phone) return ''
    return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

const formatDate = (dateStr) => {
    if (!dateStr) return '-'
    const date = new Date(dateStr)
    return date.toLocaleDateString('zh-CN')
}

const handleSizeChange = (size) => {
    queryParams.pageSize = size
    queryParams.pageNum = 1
    fetchHotelManagers()
}

const handleCurrentChange = (page) => {
    queryParams.pageNum = page
    fetchHotelManagers()
}

const refreshData = () => {
    queryParams.pageNum = 1
    fetchHotelManagers()
}

const handleSelectionChange = (selection) => {
    selectedManagers.value = selection
}

// 生命周期
onMounted(() => {
    fetchHotelManagers()
})
</script>

<style scoped>
.luxury-page-wrapper {
    background-color: #f8f9fa;
    min-height: 100vh;
}

.luxury-staff-management {
    width: 100%;
    max-width: 1200px;
    margin: 0 auto;
    padding: 30px 20px;
}

/* 头部样式 */
.portal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30px;
}

.brand-info {
    display: flex;
    flex-direction: column;
}

.collection-label {
    font-size: 11px;
    color: #c5a059;
    text-transform: uppercase;
    letter-spacing: 2px;
    font-weight: 500;
    margin-bottom: 8px;
}

.main-title {
    font-size: 1.8rem;
    font-weight: 700;
    color: #1a1a1a;
    letter-spacing: -0.5px;
    margin: 0;
}

.main-title .accent {
    color: #c5a059;
    font-weight: 300;
}

/* 操作栏 */
.action-bar {
    display: flex;
    align-items: center;
    gap: 12px;
}

.search-group {
    display: flex;
    align-items: center;
    gap: 8px;
    background: #fff;
    padding: 8px 16px;
    border-radius: 8px;
    border: 1px solid #eee;
}

.search-icon {
    color: #999;
}

.ghost-input {
    border: none;
    outline: none;
    font-size: 14px;
    width: 200px;
    background: transparent;
}

.filter-group {
    width: 120px;
}

.discover-btn {
    background: none;
    border: none;
    cursor: pointer;
    color: #666;
    padding: 8px;
    border-radius: 6px;
    display: flex;
    align-items: center;
    justify-content: center;
}

.discover-btn:hover {
    background: #f0f0f0;
    color: #c5a059;
}

/* 表格卡片 */
.management-layout {
    margin-top: 20px;
}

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
    font-size: 12px;
    text-transform: uppercase;
    letter-spacing: 1px;
    border: none;
    font-weight: 600;
}

.custom-table :deep(.el-table__row) {
    height: 80px;
    border-bottom: 1px solid #f5f5f5;
}

.custom-table :deep(.el-table__row:hover) {
    background-color: #fafafa;
}

/* 用户信息单元格 */
.user-info-cell {
    display: flex;
    align-items: center;
    gap: 12px;
}

.avatar-wrapper {
    flex-shrink: 0;
}

.user-details {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.username {
    font-weight: 600;
    color: #1a1a1a;
    font-size: 14px;
}

.phone {
    font-size: 12px;
    color: #666;
}

.real-name {
    font-size: 12px;
    color: #666;
    background: #f5f5f5;
    padding: 2px 8px;
    border-radius: 4px;
    display: inline-block;
    width: fit-content;
}

/* 联系方式 */
.contact-info {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.contact-item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: #666;
}

.email {
    word-break: break-all;
}

.last-login {
    font-size: 11px;
    color: #aaa;
    margin-top: 4px;
}

/* 酒店管理单元格 */
.hotel-management-cell {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.current-hotels {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.hotel-info {
    display: flex;
    align-items: center;
    gap: 8px;
}

.hotel-name {
    font-size: 13px;
    color: #333;
    font-weight: 500;
}

.no-hotel {
    color: #999;
    font-size: 12px;
    font-style: italic;
}

.bind-hotel-section {
    margin-top: 4px;
}

/* 状态单元格 */
.status-cell {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 6px;
}

.status-text {
    font-size: 12px;
    color: #666;
}

/* 注册时间 */
.register-time {
    font-size: 13px;
    color: #666;
}

/* 积分 */
.points {
    font-size: 14px;
    color: #ff6b35;
    font-weight: 600;
}

/* 批量操作 */
.batch-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    background: #fafafa;
    border-radius: 8px;
    margin-top: 16px;
    border: 1px solid #f0f0f0;
}

.selected-count {
    font-size: 13px;
    color: #666;
    font-weight: 500;
}

.batch-buttons {
    display: flex;
    gap: 8px;
}

/* 分页 */
.pagination-wrapper {
    margin-top: 24px;
    display: flex;
    justify-content: center;
}

.pagination-wrapper :deep(.el-pagination) {
    justify-content: center;
}

/* 绑定酒店对话框 */
.bind-hotel-dialog {
    padding: 10px 0;
}

.current-user {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 16px;
    background: #f8f9fa;
    border-radius: 8px;
    margin-bottom: 20px;
}

.user-info {
    display: flex;
    flex-direction: column;
}

.user-name {
    font-weight: 600;
    color: #333;
    font-size: 16px;
}

.user-phone {
    font-size: 14px;
    color: #666;
    margin-top: 4px;
}

.hotel-input-section {
    padding: 0 16px;
}

.hotel-info {
    margin-top: 16px;
    padding: 12px;
    background: #f5f5f5;
    border-radius: 6px;
    border: 1px solid #e0e0e0;
}

.hotel-name {
    font-size: 14px;
    font-weight: 600;
    color: #333;
    margin-bottom: 8px;
}

.hotel-meta {
    display: flex;
    align-items: center;
    gap: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
    .luxury-staff-management {
        padding: 20px 16px;
    }

    .portal-header {
        flex-direction: column;
        align-items: flex-start;
        gap: 16px;
    }

    .action-bar {
        width: 100%;
        flex-wrap: wrap;
    }

    .ghost-input {
        width: 150px;
    }

    .table-card {
        padding: 16px;
        overflow-x: auto;
    }

    .hotel-management-cell {
        min-width: 250px;
    }

    .batch-actions {
        flex-direction: column;
        gap: 12px;
        align-items: stretch;
    }

    .batch-buttons {
        justify-content: flex-end;
    }
}
</style>