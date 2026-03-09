<template>
    <div class="luxury-experience-container">
        <div class="header-section">
            <div class="title-wrap">
                <span class="title-deco">ESTABLISHED 2025</span>
                <h1 class="main-title">宾客<span class="gold">体验</span></h1>
                <div class="title-divider">
                    <span class="line"></span>
                    <el-icon class="diamond-icon">
                        <StarFilled />
                    </el-icon>
                    <span class="line"></span>
                </div>
                <!-- 添加统计信息 -->
                <div class="stats-info">
                    <span class="stat-item">
                        <el-icon>
                            <Star />
                        </el-icon>
                        共 {{ total }} 条评论
                    </span>
                    <span class="stat-divider">|</span>
                    <span class="stat-item">
                        <el-icon>
                            <View />
                        </el-icon>
                        第 {{ currentPage }} 页 / 共 {{ Math.ceil(total / pageSize) }} 页
                    </span>
                </div>
            </div>
        </div>

        <div v-if="Reviews.length > 0" class="reviews-wrapper">
            <div v-for="item in Reviews" :key="item.id" class="experience-card">
                <div class="card-aside">
                    <div class="score-box">
                        <span class="score-num">{{ item.score.toFixed(1) }}</span>
                        <el-rate v-model="item.score" disabled class="gold-rate" />
                        <div class="review-number">#{{ (currentPage - 1) * pageSize + Reviews.indexOf(item) + 1 }}</div>
                    </div>

                    <div v-if="item.orderItemDTO" class="stay-info">
                        <div class="room-name">房型：{{ item.orderItemDTO.roomTypeName || '未获取到名称' }}</div>
                        <div class="stay-price">价格：{{ formatPrice(item.orderItemDTO.price * item.orderItemDTO.quantity)
                            }}</div>
                    </div>
                    <div v-else class="debug-info">
                        <el-icon>
                            <InfoFilled />
                        </el-icon>
                        订单信息缺失
                    </div>

                    <div :class="['status-badge', `status-bg-${item.status}`]">
                        {{ getStatusText(item.status) }}
                    </div>
                </div>

                <div class="card-main">
                    <div class="hotel-source">
                        <el-icon>
                            <Location />
                        </el-icon>
                        <span class="hotel-name">{{ item.hotelName || '璞邸臻选酒店' }}</span>
                    </div>
                    <div class="quote-icon">"</div>
                    <p class="comment-text">{{ item.content || '一段宁静的时光，虽无言，却胜过万语千言。' }}</p>

                    <div class="card-meta">
                        <span class="guest-sign">— 尊贵宾客</span>
                        <span class="stay-date">评论日期：{{ formatDate(item.createTime) }}</span>
                    </div>

                    <div v-if="item.replyContent" class="hotel-reply-box">
                        <div class="reply-header">
                            <span class="brand-name">MANOR RESPONSE</span>
                            <span class="reply-date">官方回执</span>
                        </div>
                        <p class="reply-content">{{ item.replyContent }}</p>
                    </div>
                </div>
            </div>

            <!-- 分页组件 -->
            <div class="pagination-section">
                <div class="pagination-info">
                    显示 {{ total === 0 ? 0 : (currentPage - 1) * pageSize + 1 }} -
                    {{ Math.min(currentPage * pageSize, total) }}
                    条评论，共 {{ total }} 条
                </div>
                <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :total="total"
                    :page-sizes="[5, 10, 20, 50]" layout="prev, pager, next, sizes" @current-change="handlePageChange"
                    @size-change="handleSizeChange" class="luxury-pagination" />
                <div class="pagination-actions">
                    <button class="pagination-btn" @click="goToFirstPage" :disabled="currentPage === 1">
                        <el-icon>
                            <FirstPage />
                        </el-icon>
                        首页
                    </button>
                    <button class="pagination-btn" @click="goToLastPage"
                        :disabled="currentPage === Math.ceil(total / pageSize)">
                        <el-icon>
                            <LastPage />
                        </el-icon>
                        末页
                    </button>
                </div>
            </div>
        </div>

        <div v-else class="empty-state-full">
            <div class="empty-content">
                <el-icon class="big-gold-icon">
                    <Memo />
                </el-icon>
                <h3>扉页待书</h3>
                <p>每一段非凡的旅程，都值得被文字铭记。</p>
                <button class="write-btn-lg" @click="dialogVisible = true">分享您的故事</button>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import {
    StarFilled,
    Memo,
    Star,
    View,
    InfoFilled,
    Location,
    DArrowLeft,
    DArrowRight
} from '@element-plus/icons-vue';
import { getUserReviewService } from '@/api/review.js';

const Reviews = ref([]);
const dialogVisible = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

// 加载数据
const loadData = async () => {
    try {
        const params = {
            pageNum: currentPage.value,
            pageSize: pageSize.value
        };

        const res = await getUserReviewService(params);
        console.log('API响应:', res);

        if (res.data?.pages) {
            Reviews.value = res.data.pages.list || [];
            total.value = res.data.pages.total || 0;
        } else if (res.data?.list) {
            Reviews.value = res.data.list || [];
            total.value = res.data.total || 0;
        } else {
            Reviews.value = [];
            total.value = 0;
        }

        console.log('当前页数据:', Reviews.value);
        console.log('总数:', total.value);
    } catch (e) {
        console.error('加载数据失败:', e);
        Reviews.value = [];
        total.value = 0;
    }
};

// 页面变化处理
const handlePageChange = (page) => {
    currentPage.value = page;
    loadData();
    window.scrollTo({ top: 0, behavior: 'smooth' });
};

// 每页数量变化处理
const handleSizeChange = (size) => {
    pageSize.value = size;
    currentPage.value = 1; // 重置到第一页
    loadData();
};

// 跳转到首页
const goToFirstPage = () => {
    if (currentPage.value !== 1) {
        currentPage.value = 1;
        loadData();
    }
};

// 跳转到末页
const goToLastPage = () => {
    const lastPage = Math.ceil(total.value / pageSize.value);
    if (currentPage.value !== lastPage) {
        currentPage.value = lastPage;
        loadData();
    }
};

// 工具函数
const getStatusText = (s) => ({ 0: '审核中', 1: '已展示', 2: '已隐藏' }[s] || '处理中');

const formatDate = (d) => d ? d.split('T')[0] : '近期';

const formatPrice = (price) => {
    if (!price) return '未获取到价格';
    return `¥${price.toLocaleString()}`;
};

// 监听分页参数变化（可选）
watch([currentPage, pageSize], () => {
});

// 初始加载
onMounted(() => {
    loadData();
});
</script>

<style scoped>
/* 统计信息 */
.stats-info {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 20px;
    margin-top: 30px;
    font-size: 12px;
    color: #999;
    letter-spacing: 1px;
}

.stat-item {
    display: flex;
    align-items: center;
    gap: 6px;
}

.stat-divider {
    color: #e0e0e0;
}

/* 评论编号 */
.review-number {
    position: absolute;
    top: 20px;
    right: 20px;
    font-size: 11px;
    color: #c5a059;
    font-weight: 700;
    letter-spacing: 1px;
    background: #fcfaf7;
    padding: 2px 8px;
    border-radius: 10px;
    border: 1px solid #e5d5b5;
}

/* 分页区域 */
.pagination-section {
    margin-top: 60px;
    padding: 40px 0;
    border-top: 1px solid #f0f0f0;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 20px;
}

.pagination-info {
    font-size: 11px;
    color: #999;
    letter-spacing: 2px;
    margin-bottom: 10px;
}

/* 分页器样式 */
:deep(.luxury-pagination .el-pager li) {
    background: transparent !important;
    color: #aaa;
    font-weight: 400;
    font-size: 13px;
    margin: 0 5px;
    min-width: 32px;
    height: 32px;
    line-height: 32px;
    border-radius: 4px;
    border: 1px solid #f0f0f0;
    transition: all 0.3s ease;
}

:deep(.luxury-pagination .el-pager li:hover) {
    color: #c5a059;
    border-color: #e5d5b5;
    background: #fcfaf7 !important;
}

:deep(.luxury-pagination .el-pager li.is-active) {
    color: #fff !important;
    background: #1a1a1a !important;
    border-color: #1a1a1a;
    font-weight: 600;
}

:deep(.luxury-pagination button) {
    background: transparent !important;
    color: #1a1a1a;
    border: 1px solid #f0f0f0;
    border-radius: 4px;
    padding: 8px 12px;
    transition: all 0.3s ease;
}

:deep(.luxury-pagination button:hover) {
    color: #c5a059;
    border-color: #e5d5b5;
    background: #fcfaf7 !important;
}

:deep(.luxury-pagination button:disabled) {
    color: #ddd !important;
    background: #f9f9f9 !important;
    cursor: not-allowed;
}

:deep(.luxury-pagination .el-select .el-input__wrapper) {
    box-shadow: none !important;
    border: 1px solid #f0f0f0;
    border-radius: 4px;
}

/* 分页按钮组 */
.pagination-actions {
    display: flex;
    gap: 10px;
    margin-top: 10px;
}

.pagination-btn {
    background: transparent;
    border: 1px solid #f0f0f0;
    color: #666;
    padding: 8px 16px;
    border-radius: 4px;
    cursor: pointer;
    font-size: 12px;
    display: flex;
    align-items: center;
    gap: 6px;
    transition: all 0.3s ease;
}

.pagination-btn:hover:not(:disabled) {
    background: #fcfaf7;
    border-color: #e5d5b5;
    color: #c5a059;
}

.pagination-btn:disabled {
    color: #ddd;
    cursor: not-allowed;
    background: #f9f9f9;
}

/* 调试信息样式 */
.debug-info {
    font-size: 11px;
    color: #999;
    display: flex;
    align-items: center;
    gap: 5px;
    margin: 10px 0;
    padding: 8px;
    background: #f9f9f9;
    border-radius: 4px;
}

/* 空状态样式保持不变 */
.empty-state-full {
    padding: 100px 0;
    text-align: center;
    border: 1px dashed #e0e0e0;
    border-radius: 8px;
    margin-top: 40px;
}

.big-gold-icon {
    font-size: 50px;
    color: #e5d5b5;
    margin-bottom: 20px;
}

.write-btn-lg {
    background: #1a1a1a;
    color: #fff;
    border: none;
    padding: 20px 60px;
    font-size: 14px;
    letter-spacing: 4px;
    cursor: pointer;
    transition: 0.4s;
    margin-top: 30px;
    border-radius: 4px;
}

.write-btn-lg:hover {
    background: #c5a059;
    box-shadow: 0 10px 20px rgba(197, 160, 89, 0.2);
}

/* 响应式设计 */
@media (max-width: 768px) {
    .luxury-experience-container {
        padding: 40px 20px;
    }

    .main-title {
        font-size: 2.5rem;
    }

    .experience-card {
        flex-direction: column;
    }

    .card-aside {
        width: 100%;
        padding: 30px;
        border-right: none;
        border-bottom: 1px solid #f0f0f0;
    }

    .pagination-section {
        flex-direction: column;
        gap: 15px;
    }

    .pagination-actions {
        width: 100%;
        justify-content: center;
    }

    :deep(.luxury-pagination .el-pager li) {
        margin: 0 2px;
        min-width: 28px;
        height: 28px;
        line-height: 28px;
        font-size: 12px;
    }
}

/* 容器：大幅度增加宽度 */
.luxury-experience-container {
    max-width: 1100px;
    margin: 0 auto;
    padding: 80px 40px;
    background-color: #fdfdfd;
    color: #1a1a1a;
}

/* 标题区：更具仪式感 */
.header-section {
    text-align: center;
    margin-bottom: 80px;
}

.title-deco {
    font-size: 10px;
    letter-spacing: 5px;
    color: #c5a059;
    display: block;
    margin-bottom: 10px;
}

.main-title {
    font-family: "Playfair Display", "Times New Roman", serif;
    font-size: 3.5rem;
    margin: 0;
    font-weight: 400;
}

.gold {
    color: #c5a059;
    font-style: italic;
}

.title-divider {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 20px;
    margin-top: 15px;
}

.line {
    width: 60px;
    height: 1px;
    background: #e0e0e0;
}

.diamond-icon {
    color: #c5a059;
    font-size: 14px;
}

/* 卡片：左右结构，增加分量感 */
.experience-card {
    display: flex;
    background: #fff;
    border: 1px solid #f0f0f0;
    margin-bottom: 50px;
    box-shadow: 0 20px 40px rgba(0, 0, 0, 0.03);
    transition: transform 0.3s ease;
}

.experience-card:hover {
    transform: translateY(-5px);
    border-color: #e5d5b5;
}

/* 左侧边栏 */
.card-aside {
    width: 220px;
    background: #fcfaf7;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 40px;
    border-right: 1px solid #f0f0f0;
}

.score-num {
    font-size: 3rem;
    font-family: "Georgia", serif;
    color: #1a1a1a;
    line-height: 1;
}

.gold-rate {
    margin: 15px 0;
}

.status-badge {
    font-size: 11px;
    letter-spacing: 2px;
    padding: 4px 12px;
    border: 1px solid #ddd;
    color: #888;
}

.status-bg-1 {
    border-color: #c5a059;
    color: #c5a059;
}

/* 右侧主内容 */
.card-main {
    flex: 1;
    padding: 50px 60px;
    position: relative;
}

.quote-icon {
    position: absolute;
    top: 20px;
    left: 30px;
    font-size: 6rem;
    color: #f0f0f0;
    font-family: "Georgia", serif;
    z-index: 0;
}

.comment-text {
    font-size: 1.2rem;
    line-height: 1.8;
    color: #444;
    position: relative;
    z-index: 1;
    margin-bottom: 30px;
}

.card-meta {
    display: flex;
    justify-content: space-between;
    border-top: 1px solid #f9f9f9;
    padding-top: 20px;
    color: #999;
    font-size: 13px;
}

.guest-sign {
    font-style: italic;
    color: #1a1a1a;
    font-weight: bold;
}

/* 商家回复：设计得像封公函 */
.hotel-reply-box {
    margin-top: 40px;
    padding: 30px;
    background: #1a1a1a;
    color: #fff;
    position: relative;
}

.reply-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 15px;
    border-bottom: 1px solid #333;
    padding-bottom: 10px;
}

.brand-name {
    font-size: 11px;
    color: #c5a059;
    letter-spacing: 3px;
}

.reply-date {
    font-size: 10px;
    color: #666;
}

.reply-content {
    font-size: 14px;
    line-height: 1.6;
    color: #ccc;
    font-style: italic;
}

/* 按钮：大尺寸黑金风格 */
.write-btn-lg {
    background: #1a1a1a;
    color: #fff;
    border: none;
    padding: 20px 60px;
    font-size: 14px;
    letter-spacing: 4px;
    cursor: pointer;
    transition: 0.4s;
}

.write-btn-lg:hover {
    background: #c5a059;
    box-shadow: 0 10px 20px rgba(197, 160, 89, 0.2);
}

.footer-actions {
    text-align: center;
    margin-top: 60px;
}

/* 空状态 */
.empty-state-full {
    padding: 100px 0;
    text-align: center;
    border: 1px dashed #e0e0e0;
}

.big-gold-icon {
    font-size: 50px;
    color: #e5d5b5;
    margin-bottom: 20px;
}

/* 深度选择器修改 Rate 颜色 */
:deep(.el-rate__icon) {
    color: #c5a059 !important;
}

/* 方案一配套样式 */
.stay-info {
    text-align: center;
    margin: 15px 0;
    padding: 10px 0;
    border-top: 1px double #e5d5b5;
    /* 双线更有质感 */
    border-bottom: 1px double #e5d5b5;
}

.room-name {
    font-size: 13px;
    color: #1a1a1a;
    font-weight: 500;
}

.stay-price {
    font-size: 11px;
    color: #c5a059;
    margin-top: 5px;
    letter-spacing: 1px;
}
</style>