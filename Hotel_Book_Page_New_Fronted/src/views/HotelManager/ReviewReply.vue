<template>
    <div class="orca-container">
        <aside class="orca-nav">
            <div class="brand">
                <span class="brand-text">ORCA</span>
                <span class="brand-sub">{{ isAdmin ? 'Admin Center' : 'Review Manager' }}</span>
            </div>
            <div class="nav-links">
                <div v-for="item in menuItems" :key="item.id"
                    :class="['nav-item', { active: currentSection === item.id }]" @click="currentSection = item.id">
                    <div class="nav-item-content">
                        <el-icon :size="20">
                            <component :is="item.icon" />
                        </el-icon>
                        <span class="nav-label">{{ item.label }}</span>
                    </div>
                    <div class="nav-indicator"></div>
                </div>
            </div>
            <div class="nav-footer">
                <div class="hotel-status">
                    <span class="status-dot active"></span>
                    <span class="status-text">{{ isAdmin ? '系统运行中' : '评论管理在线' }}</span>
                </div>
            </div>
        </aside>

        <main class="orca-main">
            <div class="main-container">
                <div class="review-management-card">
                    <div class="overview-header">
                        <div class="section-title">
                            <span class="section-category">{{ isAdmin ? 'SECURITY & AUDIT' : 'GUEST REVIEWS' }}</span>
                            <h1>{{ isAdmin ? '全网评价内容审核' : '客户评价管理' }}</h1>
                            <p class="section-subtitle">{{ isAdmin ? '处理违规言论，维护平台氛围' : '及时回复客户反馈，提升服务质量' }}</p>
                        </div>
                        <div class="header-actions">
                            <div class="search-filter">
                                <el-input v-model="searchKeyword" placeholder="搜索关键词..." clearable
                                    @change="handleSearch" style="width: 260px">
                                    <template #prefix><el-icon>
                                            <Search />
                                        </el-icon></template>
                                </el-input>

                                <el-select v-if="isAdmin" v-model="filterParams.status" placeholder="审核状态"
                                    style="width: 120px; margin-left: 12px" @change="loadReviews">
                                    <el-option label="待审核" :value="0" />
                                    <el-option label="已通过" :value="1" />
                                    <el-option label="已屏蔽" :value="2" />
                                </el-select>

                                <template v-else>
                                    <el-select v-model="filterParams.score" placeholder="评分筛选"
                                        style="width: 120px; margin-left: 12px" @change="loadReviews">
                                        <el-option label="全部评分" value="" />
                                        <el-option label="5星好评" :value="5" />
                                        <el-option label="4星" :value="4" />
                                        <el-option label="3星" :value="3" />
                                        <el-option label="2星" :value="2" />
                                        <el-option label="1星" :value="1" />
                                    </el-select>
                                    <el-select v-model="filterParams.replyStatus" placeholder="回复状态"
                                        style="width: 120px; margin-left: 12px" @change="loadReviews">
                                        <el-option label="全部" value="" />
                                        <el-option label="未回复" :value="0" />
                                        <el-option label="已回复" :value="1" />
                                    </el-select>
                                </template>
                            </div>
                        </div>
                    </div>

                    <div class="stats-grid">
                        <div class="stat-card total">
                            <div class="stat-icon"><el-icon>
                                    <Message />
                                </el-icon></div>
                            <div class="stat-content">
                                <div class="stat-value">{{ stats.totalReviews }}</div>
                                <div class="stat-label">{{ isAdmin ? '全网评价总数' : '总评价数' }}</div>
                            </div>
                        </div>

                        <div v-if="!isAdmin" class="stat-card avg-rating">
                            <div class="stat-icon"><el-icon>
                                    <Star />
                                </el-icon></div>
                            <div class="stat-content">
                                <div class="stat-value">{{ stats.avgScore }}</div>
                                <div class="stat-label">平均评分</div>
                            </div>
                        </div>
                        <div v-else class="stat-card total" style="border-left: 4px solid #F56C6C;">
                            <div class="stat-icon" style="color: #F56C6C;"><el-icon>
                                    <Warning />
                                </el-icon></div>
                            <div class="stat-content">
                                <div class="stat-value">{{ stats.rejected }}</div>
                                <div class="stat-label">未通过数量</div>
                            </div>
                        </div>

                        <div class="stat-card pending-reply">
                            <div class="stat-icon"><el-icon>
                                    <Clock />
                                </el-icon></div>
                            <div class="stat-content">
                                <div class="stat-value">{{ isAdmin ? stats.pendingAudit : stats.pendingReply }}</div>
                                <div class="stat-label">{{ isAdmin ? '待审核' : '待回复' }}</div>
                            </div>
                        </div>
                        <div class="stat-card replied">
                            <div class="stat-icon"><el-icon>
                                    <ChatDotRound />
                                </el-icon></div>
                            <div class="stat-content">
                                <div class="stat-value">{{ isAdmin ? stats.passed : stats.replied }}</div>
                                <div class="stat-label">{{ isAdmin ? '已通过' : '已回复' }}</div>
                            </div>
                        </div>
                    </div>

                    <div class="reviews-container" v-loading="loading">
                        <div v-for="review in reviewList" :key="review.id"
                            :class="['review-item', `score-${review.score}`, { 'unreplied': !isReplied(review) }]">
                            <div class="review-item-header">
                                <div class="user-info">
                                    <el-avatar :size="40" :src="review.userAvatar || ''" class="user-avatar" />
                                    <div class="user-details">
                                        <div class="user-name">{{ review.userName || '匿名客户' }}</div>
                                        <div class="review-meta">
                                            <span class="review-time">{{ formatTime(review.createTime) }}</span>
                                            <span v-if="isAdmin" class="hotel-tag">酒店: {{ review.hotelName }}</span>
                                            <span v-else class="review-id">评价ID: #{{ review.id }}</span>
                                        </div>
                                    </div>
                                </div>
                                <div class="review-actions">
                                    <div class="score-display">
                                        <el-rate :model-value="review.score" disabled />
                                        <span class="score-value">{{ review.score }}分</span>
                                    </div>
                                    <div class="action-buttons">
                                        <template v-if="isAdmin">
                                            <el-button v-if="review.status === 0" type="success" size="small"
                                                @click="handleAudit(review, 1)">通过</el-button>
                                            <el-button v-if="review.status === 0" type="danger" size="small"
                                                @click="handleAudit(review, 2)">屏蔽</el-button>
                                            <el-tag v-else :type="review.status === 1 ? 'success' : 'danger'"
                                                effect="plain">
                                                {{ review.status === 1 ? '已发布' : '已违规屏蔽' }}
                                            </el-tag>
                                        </template>

                                        <template v-else>
                                            <el-button :type="isReplied(review) ? 'success' : 'primary'" size="small"
                                                @click="openReplyDialog(review)">
                                                <el-icon>
                                                    <Edit />
                                                </el-icon>{{ isReplied(review) ? '查看/再回复' : '回复评价' }}
                                            </el-button>
                                        </template>

                                        <el-button type="text" size="small" @click="openReviewDetail(review)">
                                            <el-icon>
                                                <View />
                                            </el-icon>详情
                                        </el-button>
                                    </div>
                                </div>
                            </div>

                            <div class="review-content-wrapper">
                                <div class="review-content">
                                    <p class="content-text">{{ review.content }}</p>
                                    <div v-if="isReplied(review)" class="quick-reply-preview">
                                        <div class="reply-badge">
                                            <el-icon>
                                                <ChatDotRound />
                                            </el-icon>
                                            <span>已回复 {{ review.replies.length }} 次</span>
                                        </div>
                                        <div class="latest-reply">
                                            <span class="reply-user">{{ review.replies[0].replyUserName }}：</span>
                                            <span class="reply-preview">{{ review.replies[0].replyContent }}</span>
                                        </div>
                                    </div>
                                </div>

                                <div class="order-info-tags">
                                    <el-tag size="small" class="order-tag"><el-icon>
                                            <ShoppingBag />
                                        </el-icon><span>单号 {{ review.orderNo }}</span></el-tag>
                                    <el-tag size="small" class="room-tag" v-if="review.roomName"><el-icon>
                                            <House />
                                        </el-icon><span>{{ review.roomName }}</span></el-tag>
                                    <el-tag v-if="!isAdmin" size="small"
                                        :type="isReplied(review) ? 'success' : 'warning'" class="status-tag">
                                        {{ isReplied(review) ? '已回复' : '待回复' }}
                                    </el-tag>
                                </div>
                            </div>
                        </div>
                        <div v-if="reviewList.length === 0" class="empty-state">
                            <el-empty description="暂无评价数据" />
                        </div>
                    </div>

                    <div class="pagination-wrapper" v-if="reviewList.length > 0">
                        <el-pagination v-model:current-page="pagination.current" v-model:page-size="pagination.size"
                            :page-sizes="[10, 20, 30, 50]" :total="pagination.total"
                            layout="total, sizes, prev, pager, next, jumper" @size-change="handleSizeChange"
                            @current-change="handleCurrentChange" />
                    </div>
                </div>
            </div>
        </main>

        <el-dialog v-model="replyDialogVisible" :title="`回复评价 - ${selectedReview?.userName || '客户'}`" width="600px">
            <div class="reply-dialog-content">
                <div class="review-preview" v-if="selectedReview">
                    <div class="preview-header">
                        <div class="preview-user">
                            <el-avatar :size="36" :src="selectedReview.userAvatar" />
                            <div class="preview-user-info">
                                <h4>{{ selectedReview.userName }}</h4>
                                <div class="preview-meta">
                                    <el-rate :model-value="selectedReview.score" disabled size="small" />
                                    <span class="time-display">{{ formatTime(selectedReview.createTime) }}</span>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="preview-content">
                        <p>{{ selectedReview.content }}</p>
                    </div>
                </div>

                <div v-if="isReplied(selectedReview)" class="reply-history">
                    <h5>回复历史</h5>
                    <div class="history-list">
                        <div v-for="reply in selectedReview.replies" :key="reply.id" class="history-item">
                            <div class="history-header">
                                <span class="reply-user"><el-icon>
                                        <User />
                                    </el-icon> {{ reply.replyUserName }}</span>
                                <span class="reply-time">{{ formatTime(reply.createTime) }}</span>
                            </div>
                            <p class="history-content">{{ reply.replyContent }}</p>
                        </div>
                    </div>
                </div>

                <el-form :model="replyForm" label-position="top">
                    <el-form-item label="回复内容">
                        <el-input v-model="replyForm.content" type="textarea" :rows="4" placeholder="请输入您的回复内容..." />
                    </el-form-item>
                    <el-form-item label="快捷回复">
                        <div class="template-tags">
                            <el-tag v-for="t in replyTemplates" :key="t.id" class="template-tag"
                                @click="replyForm.content = t.content">
                                {{ t.title }}
                            </el-tag>
                        </div>
                    </el-form-item>
                </el-form>
            </div>
            <template #footer>
                <el-button @click="replyDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="submitReply" :loading="replying">发送回复</el-button>
            </template>
        </el-dialog>

        <el-drawer v-model="detailDrawerVisible" title="评价详情" size="500px" destroy-on-close>
            <div class="detail-content" v-if="selectedReview">
                <div class="detail-header" style="display: flex; align-items: center; gap: 15px; margin-bottom: 30px;">
                    <el-avatar :size="60" :src="selectedReview.userAvatar" />
                    <div class="detail-user-info" style="flex: 1;">
                        <h3 style="margin: 0; font-size: 18px;">{{ selectedReview.userName || '匿名客户' }}</h3>
                        <p style="margin: 5px 0; color: #999;"><el-icon>
                                <Phone />
                            </el-icon> {{ selectedReview.userPhone || '未关联手机号' }}</p>
                    </div>
                    <div class="score-circle"
                        style="text-align: center; background: #fdf6ec; padding: 10px; border-radius: 8px;">
                        <span style="font-size: 24px; font-weight: bold; color: #E6A23C;">{{ selectedReview.score
                            }}</span>
                        <div style="font-size: 12px; color: #E6A23C;">评分</div>
                    </div>
                </div>
                <el-divider content-position="left">订单详情</el-divider>
                <div class="info-grid"
                    style="display: grid; grid-template-columns: 1fr 1fr; gap: 15px; margin-bottom: 30px;">
                    <div class="info-item">
                        <span style="color: #999; display: block; font-size: 12px;">订单编号</span>
                        <span style="font-weight: 500;">{{ selectedReview.orderNo }}</span>
                    </div>
                    <div class="info-item">
                        <span style="color: #999; display: block; font-size: 12px;">房型名称</span>
                        <span style="font-weight: 500;">{{ selectedReview.roomName || '未知' }}</span>
                    </div>
                </div>
                <el-divider content-position="left">评价详情</el-divider>
                <div class="content-box"
                    style="background: #f8f9fa; padding: 15px; border-radius: 8px; line-height: 1.6;">
                    <p style="margin: 0; color: #333;">{{ selectedReview.content }}</p>
                </div>
            </div>
        </el-drawer>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Message, ChatDotRound, Star, Clock, Search, ShoppingBag, House, User, Edit, View, Phone, List, Warning } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getHotelReviewService, submitReplyService, getAdminReviewService, auditReviewService } from '@/api/review'
import { useTokenStore } from '@/stores/token'

const tokenStore = useTokenStore();

// --- 权限判断 ---
const userRole = computed(() => tokenStore.userInfo?.roles?.[0] || '')
const isAdmin = computed(() => userRole.value === 'ADMIN')

// --- 状态控制 ---
const loading = ref(false)
const replying = ref(false)
const currentSection = ref('all')
const replyDialogVisible = ref(false)
const detailDrawerVisible = ref(false)

// --- 数据渲染 ---
const reviewList = ref([])
const selectedReview = ref(null)
const searchKeyword = ref('')
const pagination = reactive({ current: 1, size: 10, total: 0 })
const filterParams = reactive({ score: '', replyStatus: '', status: '' }) // status默认查全部或0
const replyForm = reactive({ content: '' })

// --- 侧边栏菜单 ---
const menuItems = computed(() => {
    return isAdmin.value
        ? [{ id: 'all', label: '审核管理', icon: List }, { id: 'warn', label: '预警内容', icon: Warning }]
        : [{ id: 'all', label: '全部评价', icon: Message }, { id: 'replied', label: '已回复', icon: ChatDotRound }]
})


const stats = computed(() => {
    const list = reviewList.value
    const total = list.length

    // 经理视角
    const avg = total > 0 ? (list.reduce((a, b) => a + b.score, 0) / total).toFixed(1) : 0
    const repliedCount = list.filter(r => r.replies && r.replies.length > 0).length

    // 管理员视角
    const pendingAuditCount = list.filter(r => r.status === 0).length
    const passedCount = list.filter(r => r.status === 1).length
    const rejectedCount = list.filter(r => r.status === 2).length

    return {
        totalReviews: total,
        avgScore: avg,
        pendingReply: total - repliedCount,
        replied: repliedCount,
        pendingAudit: pendingAuditCount,
        passed: passedCount,
        rejected: rejectedCount
    }
})

// --- 辅助方法 ---
const isReplied = (r) => {
  return r &&
    Array.isArray(r.replies) &&
    r.replies.length > 0 &&
    r.replies[0].id != null &&          // 非 null/undefined
    r.replies[0].replyContent?.trim(); // 有实质内容
}
const formatTime = (t) => t ? t.split(' ')[0] : ''
const replyTemplates = [
    { id: 1, title: '感谢好评', content: '感谢您的好评！期待您的再次光临！' },
    { id: 2, title: '解决投诉', content: '非常抱歉给您带来了不便，我们会立即改进。' }
]

const loadReviews = async () => {
    loading.value = true
    try {
        let res;
        if (isAdmin.value) {
            const params = {
                keyword: searchKeyword.value,
                status: filterParams.status
            };
            res = await getAdminReviewService(params);
        } else {
            const params = {
                score: filterParams.score,
                replyStatus: filterParams.replyStatus,
                status: filterParams.status
            };
            res = await getHotelReviewService(params);
        }

        if (res.code === 200) {
            reviewList.value = res.data || []
            pagination.total = reviewList.value.length
        }
        console.log("评论列表:", reviewList.value);

    } catch (e) {
        ElMessage.error('数据加载失败')
    } finally {
        loading.value = false
    }
}
const handleAudit = async (review, targetStatus) => {
    const actionName = targetStatus === 1 ? '通过' : '屏蔽';
    try {
        await ElMessageBox.confirm(`确认要${actionName}此评价吗？`, '安全审核');
        const res = await auditReviewService({ reviewId: review.id, status: targetStatus });
        if (res.code === 200) {
            ElMessage.success(`操作完成：评价已${actionName}`);
            loadReviews();
        }
    } catch (e) { }
}

const submitReply = async () => {
    if (!replyForm.content.trim()) return
    replying.value = true
    try {
        const res = await submitReplyService({
            reviewId: selectedReview.value.id,
            replyContent: replyForm.content,
            replyUserId: tokenStore.userInfo?.id
        })
        if (res.code === 200) {
            ElMessage.success('已发送回复')
            replyDialogVisible.value = false
            loadReviews()
        }
    } catch (e) {
        ElMessage.error('回复失败')
    } finally {
        replying.value = false
    }
}

const handleSearch = () => loadReviews()
const handleSizeChange = (val) => { pagination.size = val; loadReviews() }
const handleCurrentChange = (val) => { pagination.current = val; loadReviews() }
const openReplyDialog = (review) => { selectedReview.value = review; replyForm.content = ''; replyDialogVisible.value = true }
const openReviewDetail = (review) => { selectedReview.value = review; detailDrawerVisible.value = true }

onMounted(() => loadReviews())
</script>


<style scoped>
.orca-container {
    display: flex;
    min-height: 100vh;
    background: linear-gradient(135deg, #F9F8F5 0%, #F5F4F0 100%);
    font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}

/* 左侧导航样式 */
.orca-nav {
    width: 80px;
    background: rgba(255, 255, 255, 0.95);
    backdrop-filter: blur(10px);
    border-right: 1px solid rgba(212, 175, 55, 0.1);
    display: flex;
    flex-direction: column;
    padding: 32px 0;
    height: 100vh;
    position: sticky;
    top: 0;
    z-index: 100;
}

.brand {
    text-align: center;
    margin-bottom: 48px;
    padding: 0 16px;
}

.brand-text {
    font-size: 20px;
    font-weight: 900;
    color: #D4AF37;
    display: block;
    letter-spacing: 2px;
}

.brand-sub {
    font-size: 10px;
    color: #999;
    margin-top: 4px;
    display: block;
    font-weight: 500;
}

.nav-links {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
}

.nav-item {
    width: 64px;
    height: 64px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    position: relative;
    transition: all 0.3s ease;
    border-radius: 12px;
    margin: 4px 0;
}

.nav-item-content {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 6px;
}

.nav-item .el-icon {
    color: #BBB;
    transition: all 0.3s ease;
}

.nav-label {
    font-size: 11px;
    font-weight: 500;
    color: #999;
    letter-spacing: 0.5px;
    transition: all 0.3s ease;
}

.nav-indicator {
    position: absolute;
    left: -4px;
    top: 50%;
    transform: translateY(-50%);
    width: 3px;
    height: 0;
    background: #D4AF37;
    border-radius: 0 2px 2px 0;
    transition: all 0.3s ease;
    opacity: 0;
}

.nav-item.active {
    background: rgba(212, 175, 55, 0.08);
}

.nav-item.active .nav-indicator {
    height: 24px;
    opacity: 1;
}

.nav-item.active .el-icon {
    color: #D4AF37;
}

.nav-item.active .nav-label {
    color: #D4AF37;
    font-weight: 600;
}

.nav-item:hover:not(.active) {
    background: rgba(212, 175, 55, 0.05);
}

.nav-item:hover:not(.active) .el-icon {
    color: #D4AF37;
}

.nav-footer {
    padding: 20px 16px;
    border-top: 1px solid rgba(212, 175, 55, 0.1);
}

.hotel-status {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
}

.status-dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: #27AE60;
    box-shadow: 0 0 0 3px rgba(39, 174, 96, 0.1);
}

.status-text {
    font-size: 10px;
    color: #666;
    font-weight: 500;
}

/* 主内容区 */
.orca-main {
    flex: 1;
    padding: 32px 48px;
    max-width: 1400px;
    margin: 0 auto;
}

.main-container {
    max-width: 1200px;
    margin: 0 auto;
}

/* 评价管理卡片 */
.review-management-card {
    background: rgba(255, 255, 255, 0.95);
    border-radius: 20px;
    border: 1px solid rgba(212, 175, 55, 0.1);
    padding: 40px;
    box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
    backdrop-filter: blur(10px);
}

.overview-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 40px;
    padding-bottom: 32px;
    border-bottom: 1px solid rgba(212, 175, 55, 0.1);
}

.section-title {
    flex: 1;
}

.section-category {
    font-size: 12px;
    color: #D4AF37;
    font-weight: 600;
    letter-spacing: 1.5px;
    text-transform: uppercase;
    margin-bottom: 12px;
    display: block;
}

.section-title h1 {
    font-size: 32px;
    font-weight: 300;
    color: #1a1a1a;
    margin: 0 0 8px 0;
}

.section-subtitle {
    color: #666;
    font-size: 14px;
    margin: 0;
}

.header-actions {
    display: flex;
    flex-direction: column;
    gap: 16px;
    align-items: flex-end;
}

.search-filter {
    display: flex;
    gap: 12px;
    align-items: center;
}

/* 统计卡片 */
.stats-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-bottom: 40px;
}

.stat-card {
    background: white;
    border-radius: 16px;
    padding: 24px;
    border: 1px solid rgba(212, 175, 55, 0.1);
    display: flex;
    align-items: center;
    gap: 20px;
    transition: all 0.3s ease;
}

.stat-card:hover {
    transform: translateY(-4px);
    border-color: rgba(212, 175, 55, 0.3);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
}

.stat-card.total {
    border-left: 4px solid #D4AF37;
}

.stat-card.avg-rating {
    border-left: 4px solid #E6A23C;
}

.stat-card.pending-reply {
    border-left: 4px solid #F56C6C;
}

.stat-card.replied {
    border-left: 4px solid #67C23A;
}

.stat-icon {
    width: 60px;
    height: 60px;
    border-radius: 12px;
    background: rgba(212, 175, 55, 0.08);
    display: flex;
    align-items: center;
    justify-content: center;
}

.stat-icon .el-icon {
    font-size: 28px;
    color: #D4AF37;
}

.stat-card.avg-rating .stat-icon {
    background: rgba(230, 162, 60, 0.08);
}

.stat-card.avg-rating .stat-icon .el-icon {
    color: #E6A23C;
}

.stat-card.pending-reply .stat-icon {
    background: rgba(245, 108, 108, 0.08);
}

.stat-card.pending-reply .stat-icon .el-icon {
    color: #F56C6C;
}

.stat-card.replied .stat-icon {
    background: rgba(103, 194, 58, 0.08);
}

.stat-card.replied .stat-icon .el-icon {
    color: #67C23A;
}

.stat-content {
    flex: 1;
}

.stat-value {
    font-size: 32px;
    font-weight: 700;
    color: #1a1a1a;
    margin-bottom: 4px;
}

.stat-label {
    font-size: 14px;
    color: #666;
    font-weight: 500;
}

/* 评价列表 */
.reviews-container {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.review-item {
    background: white;
    border-radius: 16px;
    border: 1px solid rgba(212, 175, 55, 0.1);
    padding: 24px;
    transition: all 0.3s ease;
}

.review-item:hover {
    border-color: rgba(212, 175, 55, 0.3);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
}

.review-item.unreplied {
    border-left: 4px solid #F56C6C;
    background: rgba(245, 108, 108, 0.02);
}

.review-item.score-5 {
    border-top: 3px solid #D4AF37;
}

.review-item.score-4 {
    border-top: 3px solid #67C23A;
}

.review-item.score-3 {
    border-top: 3px solid #E6A23C;
}

.review-item.score-2 {
    border-top: 3px solid #F56C6C;
}

.review-item.score-1 {
    border-top: 3px solid #909399;
}

.review-item-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 20px;
}

.user-info {
    display: flex;
    align-items: center;
    gap: 16px;
    flex: 1;
}

.user-avatar {
    flex-shrink: 0;
}

.user-details {
    flex: 1;
}

.user-name {
    font-weight: 600;
    color: #1a1a1a;
    font-size: 16px;
    margin-bottom: 6px;
}

.review-meta {
    display: flex;
    gap: 16px;
}

.review-time {
    font-size: 12px;
    color: #999;
}

.review-id {
    font-size: 12px;
    color: #666;
    font-family: monospace;
}

.review-actions {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 12px;
}

.score-display {
    display: flex;
    align-items: center;
    gap: 8px;
}

.score-value {
    font-size: 14px;
    font-weight: 600;
    color: #D4AF37;
}

.action-buttons {
    display: flex;
    gap: 8px;
}

.review-content-wrapper {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.review-content {
    position: relative;
}

.content-text {
    color: #333;
    line-height: 1.6;
    font-size: 14px;
    margin: 0;
}

.quick-reply-preview {
    margin-top: 16px;
    padding: 16px;
    background: rgba(103, 194, 58, 0.03);
    border: 1px solid rgba(103, 194, 58, 0.1);
    border-radius: 12px;
}

.reply-badge {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: #67C23A;
    font-weight: 500;
    margin-bottom: 8px;
}

.latest-reply {
    display: flex;
    gap: 8px;
    align-items: flex-start;
}

.reply-user {
    font-size: 12px;
    color: #666;
    font-weight: 500;
    flex-shrink: 0;
}

.reply-preview {
    font-size: 13px;
    color: #333;
    line-height: 1.5;
    flex: 1;
}

.order-info-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    align-items: center;
}

.order-tag,
.room-tag {
    background: rgba(212, 175, 55, 0.08);
    border-color: rgba(212, 175, 55, 0.2);
    color: #D4AF37;
}

.order-tag .el-icon,
.room-tag .el-icon {
    margin-right: 4px;
}

.status-tag {
    font-size: 11px;
    font-weight: 500;
}

/* 空状态 */
.empty-state {
    padding: 60px 0;
}

.empty-illustration {
    width: 100px;
    height: 100px;
    border-radius: 50%;
    background: rgba(212, 175, 55, 0.08);
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 20px;
}

.empty-illustration .el-icon {
    font-size: 48px;
    color: #D4AF37;
}

/* 分页 */
.pagination-wrapper {
    display: flex;
    justify-content: center;
    margin-top: 40px;
    padding-top: 30px;
    border-top: 1px solid rgba(212, 175, 55, 0.1);
}

/* 回复对话框样式 */
.reply-dialog-content {
    display: flex;
    flex-direction: column;
    gap: 30px;
}

.review-preview {
    background: rgba(212, 175, 55, 0.03);
    border: 1px solid rgba(212, 175, 55, 0.1);
    border-radius: 12px;
    padding: 24px;
}

.preview-header {
    margin-bottom: 16px;
}

.preview-user {
    display: flex;
    align-items: center;
    gap: 16px;
}

.preview-user-info {
    flex: 1;
}

.preview-user-info h4 {
    margin: 0 0 6px 0;
    font-size: 16px;
    font-weight: 600;
    color: #1a1a1a;
}

.preview-meta {
    display: flex;
    align-items: center;
    gap: 12px;
}

.score-display {
    font-size: 14px;
    color: #D4AF37;
    font-weight: 600;
}

.time-display {
    font-size: 12px;
    color: #999;
}

.preview-content {
    color: #333;
    font-size: 14px;
    line-height: 1.6;
}

.preview-content p {
    margin: 0;
}

/* 回复历史 */
.reply-history {
    margin-top: 20px;
}

.reply-history h5 {
    font-size: 14px;
    font-weight: 600;
    color: #333;
    margin: 0 0 16px 0;
}

.history-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.history-item {
    background: rgba(212, 175, 55, 0.03);
    border: 1px solid rgba(212, 175, 55, 0.1);
    border-radius: 8px;
    padding: 16px;
}

.history-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
}

.reply-user {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: #666;
    font-weight: 500;
}

.reply-time {
    font-size: 11px;
    color: #999;
}

.history-content {
    font-size: 13px;
    color: #333;
    line-height: 1.5;
    margin: 0;
}

/* 回复表单 */
.template-section {
    margin-top: 20px;
}

.template-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 12px;
}

.template-tag {
    cursor: pointer;
    background: rgba(212, 175, 55, 0.08);
    border-color: rgba(212, 175, 55, 0.2);
    color: #D4AF37;
    transition: all 0.2s ease;
}

.template-tag:hover {
    background: rgba(212, 175, 55, 0.15);
    transform: translateY(-2px);
}

/* 详情抽屉样式 */
.detail-content {
    padding: 24px;
}

.detail-review {
    display: flex;
    flex-direction: column;
    gap: 32px;
}

/* 详情头部 */
.detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-bottom: 24px;
    border-bottom: 1px solid rgba(212, 175, 55, 0.1);
}

.detail-user {
    display: flex;
    align-items: center;
    gap: 20px;
}

.detail-user-info h3 {
    margin: 0 0 8px 0;
    font-size: 20px;
    font-weight: 600;
    color: #1a1a1a;
}

.user-contact {
    display: flex;
    align-items: center;
    gap: 6px;
    color: #666;
    font-size: 14px;
    margin: 0;
}

.detail-score {
    display: flex;
    align-items: center;
    gap: 16px;
}

.score-circle {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    background: rgba(212, 175, 55, 0.08);
    border: 3px solid #D4AF37;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-direction: column;
}

.score-number {
    font-size: 32px;
    font-weight: 700;
    color: #D4AF37;
    line-height: 1;
}

.score-label {
    font-size: 14px;
    color: #999;
    margin-top: 4px;
}

/* 详情部分 */
.detail-section {
    margin-bottom: 24px;
}

.detail-section h4 {
    font-size: 16px;
    font-weight: 600;
    color: #1a1a1a;
    margin: 0 0 16px 0;
}

.content-box {
    background: rgba(212, 175, 55, 0.03);
    border: 1px solid rgba(212, 175, 55, 0.1);
    border-radius: 8px;
    padding: 20px;
}

.content-box p {
    color: #333;
    line-height: 1.6;
    font-size: 15px;
    margin: 0;
}

/* 信息网格 */
.info-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
}

.info-item {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.info-label {
    font-size: 12px;
    color: #999;
    font-weight: 500;
}

.info-value {
    font-size: 14px;
    color: #333;
    font-weight: 600;
}

/* 回复记录 */
.section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
}

.reply-records {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.reply-record {
    background: white;
    border-radius: 12px;
    border: 1px solid rgba(212, 175, 55, 0.1);
    padding: 20px;
}

.record-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
}

.record-user {
    display: flex;
    align-items: center;
    gap: 10px;
}

.record-name {
    font-weight: 500;
    color: #333;
    font-size: 14px;
}

.record-time {
    font-size: 12px;
    color: #999;
}

.record-content {
    color: #666;
    font-size: 14px;
    line-height: 1.5;
}

.record-content p {
    margin: 0;
}

.no-replies {
    padding: 40px 0;
    text-align: center;
    background: rgba(212, 175, 55, 0.03);
    border: 1px dashed rgba(212, 175, 55, 0.3);
    border-radius: 12px;
}

/* 自定义滚动条 */
::-webkit-scrollbar {
    width: 6px;
    height: 6px;
}

::-webkit-scrollbar-track {
    background: rgba(212, 175, 55, 0.05);
    border-radius: 3px;
}

::-webkit-scrollbar-thumb {
    background: rgba(212, 175, 55, 0.3);
    border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
    background: rgba(212, 175, 55, 0.5);
}

.hotel-tag {
    margin-left: 10px;
    font-size: 11px;
    background: #eef5fe;
    color: #409eff;
    padding: 2px 6px;
    border-radius: 4px;
}

.review-item.is-pending {
    border-left: 4px solid #409eff;
    background-color: #f0f7ff;
}

.quick-reply-preview {
    margin-top: 12px;
    padding: 10px;
    background: #f8f9fa;
    border-radius: 6px;
    border-left: 3px solid #67c23a;
}

.reply-badge {
    font-size: 11px;
    color: #67c23a;
    font-weight: bold;
    margin-bottom: 4px;
}

.tag-item {
    margin-right: 8px;
}

.drawer-detail {
    padding: 20px;
}

.dialog-review-content {
    padding: 15px;
    background: #f4f4f5;
    border-radius: 4px;
    color: #606266;
}

.orca-button {
    background: #D4AF37 !important;
    border-color: #D4AF37 !important;
}

.el-button--primary.is-plain {
    color: #D4AF37;
    border-color: #D4AF37;
    background: transparent;
}

.el-button--primary.is-plain:hover {
    background: rgba(212, 175, 55, 0.1);
    color: #D4AF37;
}

/* 响应式调整 */
@media (max-width: 768px) {
    .orca-nav {
        width: 60px;
        padding: 20px 0;
    }

    .orca-main {
        padding: 20px;
    }

    .review-management-card {
        padding: 24px;
    }

    .overview-header {
        flex-direction: column;
        gap: 20px;
    }

    .header-actions {
        width: 100%;
    }

    .search-filter {
        flex-wrap: wrap;
    }

    .review-item-header {
        flex-direction: column;
        gap: 16px;
    }

    .review-actions {
        width: 100%;
        align-items: stretch;
    }
}
</style>