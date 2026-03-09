<template>
    <div class="luxury-detail" v-loading="loading">
        <nav class="glass-nav">
            <div class="nav-content">
                <div class="back-link" @click="$router.back()">
                    <el-icon>
                        <ArrowLeft />
                    </el-icon> BACK TO COLLECTION
                </div>
                <div class="nav-brand">PREMIUM <span class="accent">STAYS</span></div>
                <div class="nav-actions">
                    <span class="share-icon">SHARE PROPERTY</span>
                </div>
            </div>
        </nav>

        <section class="gallery-hero">
            <el-carousel trigger="click" height="65vh" class="main-carousel">
                <el-carousel-item v-for="(img, index) in hotel.images" :key="index">
                    <div class="hero-img" :style="{ backgroundImage: `url(${img.imageUrl})` }">
                        <div class="img-overlay"></div>
                    </div>
                </el-carousel-item>
            </el-carousel>

            <div class="hero-info-overlay">
                <div class="info-pill-group">
                    <span class="info-pill">★ {{ hotel.score }} EXCELLENT</span>
                    <span class="info-pill" v-for="tag in hotel.tags" :key="tag.tagName">{{ tag.tagName }}</span>
                </div>
                <h1 class="hotel-display-name">{{ hotel.name }}</h1>
                <div class="location-brief">
                    <el-icon>
                        <Location />
                    </el-icon>
                    {{ hotel.address?.city }} · {{ hotel.businessDistrictName }} · {{ hotel.address?.detail }}
                </div>
            </div>
        </section>

        <main class="content-body">
            <div class="layout-container">
                <div class="main-col">
                    <div class="content-card date-picker-bar">
                        <div class="picker-inner">
                            <div class="picker-label">
                                <span class="title">SELECT YOUR STAY</span>
                                <span class="subtitle">Prices and availability may vary by date</span>
                            </div>
                            <el-date-picker v-model="dateRange" type="daterange" range-separator="TO"
                                start-placeholder="Check-in" end-placeholder="Check-out" value-format="YYYY-MM-DD"
                                :disabled-date="disabledDate" @change="handleDateChange" class="premium-picker" />
                        </div>
                    </div>

                    <div class="content-card">
                        <h2 class="section-title">The <span class="accent">Property</span></h2>
                        <p class="description-text">{{ hotel.description }}</p>
                        <div class="time-tags">
                            <span class="time-tag">OPENED IN {{ formatDate(hotel.openingTime) }}</span>
                            <span class="time-tag">RENOVATED IN {{ formatDate(hotel.renovationTime) }}</span>
                        </div>
                    </div>

                    <div class="content-card">
                        <h2 class="section-title">Amenities & <span class="accent">Services</span></h2>
                        <div class="amenities-grid">
                            <div v-for="f in hotel.facilities" :key="f.facilityName" class="amenity-item">
                                <el-icon class="f-icon">
                                    <CircleCheck />
                                </el-icon>
                                <div class="f-content">
                                    <span class="f-name">{{ f.facilityName }}</span>
                                    <span class="f-des">{{ f.facilityDes }}</span>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="content-card room-section" id="rooms">
                        <h2 class="section-title">Available <span class="accent">Rooms</span></h2>
                        <div class="room-list">
                            <div v-for="room in hotel.roomTypes" :key="room.id" class="room-row">
                                <div class="room-info" @click="openRoomDetail(room)" style="cursor: pointer;">
                                    <h4 class="room-name">{{ room.name }}</h4>
                                    <div class="room-meta">
                                        <span>{{ room.roomArea }}m²</span>
                                        <span class="dot">·</span>
                                        <span>{{ room.bedType }}</span>
                                        <span class="dot">·</span>
                                        <span>UP TO {{ room.maxGuestCount }} GUESTS</span>
                                    </div>
                                    <div class="stock-info" :class="room.availableStock < 5 ? 'low-stock' : ''">
                                        Only {{ room.availableStock }} rooms left for these dates
                                    </div>
                                </div>

                                <div class="room-price-action">
                                    <div class="price-box" v-if="room.availableStock > 0">
                                        <span class="currency">¥</span>
                                        <span class="amount">{{ room.price }}</span>
                                        <span class="per-night">/NIGHT</span>
                                    </div>

                                    <button v-if="room.availableStock > 0 && room.status === 1" class="reserve-btn"
                                        @click.stop="handleReserve(room)">
                                        预订
                                    </button>
                                    <button v-else-if="room.availableStock === 0 && room.status === 1"
                                        class="sold-out-btn" disabled>
                                        售罄
                                    </button>
                                    <button v-else-if="room.status === 0" class="sold-out-btn" disabled>
                                        停售
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- ################## 新增评价模块 ################## -->
                    <div class="content-card review-section" id="reviews">
                        <h2 class="section-title">Guest <span class="accent">Reviews</span></h2>

                        <!-- 评价概览 -->
                        <div class="review-overview-card" v-if="reviewStats">
                            <div class="review-overview">
                                <div class="overview-score">
                                    <div class="score-display">
                                        <span class="score-value">{{ reviewStats.avgScore?.toFixed(1) || '0.0' }}</span>
                                        <span class="score-label">Out of 5</span>
                                    </div>
                                    <div class="score-stars">
                                        <el-rate :model-value="reviewStats.avgScore || 0" disabled show-score
                                            text-color="#c5a059" score-template="{value}">
                                        </el-rate>
                                    </div>
                                    <div class="review-count">{{ reviewStats.reviewCount || 0 }} reviews</div>
                                </div>

                                <div class="score-distribution">
                                    <div v-for="n in 5" :key="n" class="score-bar-item">
                                        <span class="score-label">{{ 6 - n }} stars</span>
                                        <div class="score-bar-bg">
                                            <div class="score-bar-fill"
                                                :style="{ width: getScorePercentage(6 - n) + '%' }"></div>
                                        </div>
                                        <span class="score-count">{{ getScoreCount(6 - n) || 0 }}</span>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- 评价筛选 -->
                        <div class="review-filter-card" v-if="reviewStats && reviewStats.reviewCount > 0">
                            <div class="filter-actions">
                                <div class="filter-buttons">
                                    <button v-for="filter in scoreFilters" :key="filter.score"
                                        :class="['filter-btn', { 'active': activeScoreFilter === filter.score }]"
                                        @click="handleScoreFilter(filter.score)">
                                        {{ filter.label }}
                                        <span class="filter-count">{{ filter.count || 0 }}</span>
                                    </button>
                                </div>

                                <div class="sort-dropdown">
                                    <el-select v-model="sortBy" placeholder="Sort by" @change="handleSortChange"
                                        size="small">
                                        <el-option label="Most Recent" value="latest"></el-option>
                                        <el-option label="Highest Rated" value="highest"></el-option>
                                        <el-option label="Lowest Rated" value="lowest"></el-option>
                                    </el-select>
                                </div>
                            </div>
                        </div>

                        <!-- 评价列表 -->
                        <div class="review-list-card">
                            <div v-if="reviews.length > 0">
                                <div v-for="review in reviews" :key="review.id" class="review-item">
                                    <div class="review-header">
                                        <div class="reviewer-info">
                                            <div class="reviewer-avatar">
                                                {{ review.userName?.charAt(0).toUpperCase() || 'U' }}
                                            </div>
                                            <div class="reviewer-details">
                                                <span class="reviewer-name">{{ review.userName || 'Anonymous User'
                                                    }}</span>
                                                <span class="review-date">{{ formatReviewDate(review.createTime)
                                                    }}</span>
                                            </div>
                                        </div>

                                        <div class="review-rating">
                                            <el-rate :model-value="review.score" disabled size="small"
                                                :colors="['#c5a059', '#c5a059', '#c5a059']">
                                            </el-rate>
                                            <span class="score-text">{{ review.score }}.0</span>
                                        </div>
                                    </div>

                                    <div class="review-content">
                                        <p>{{ review.content || 'No review content provided.' }}</p>
                                    </div>

                                    <div class="review-footer">
                                        <div class="reply-count" v-if="review.replyCount > 0">
                                            <el-icon>
                                                <ChatLineRound />
                                            </el-icon>
                                            {{ review.replyCount }} {{ review.replyCount > 1 ? 'replies' : 'reply' }}
                                        </div>
                                    </div>
                                </div>

                                <!-- 分页 -->
                                <div class="review-pagination" v-if="reviewPage.total > reviewPage.pageSize">
                                    <el-pagination v-model:current-page="reviewPage.current"
                                        v-model:page-size="reviewPage.pageSize" :total="reviewPage.total"
                                        layout="prev, pager, next" @current-change="handlePageChange" background
                                        :hide-on-single-page="true">
                                    </el-pagination>
                                </div>
                            </div>

                            <!-- 空状态 -->
                            <div v-else class="no-reviews">
                                <div class="empty-icon">
                                    <el-icon>
                                        <ChatLineRound />
                                    </el-icon>
                                </div>
                                <p>No reviews yet</p>
                                <p class="empty-subtext">Be the first to share your experience!</p>
                            </div>
                        </div>
                    </div>
                    <!-- ################## 评价模块结束 ################## -->
                </div>

                <aside class="side-col">
                    <div class="sticky-card">
                        <div class="price-preview">
                            <span class="label">STARTING FROM</span>
                            <div class="val">¥{{ hotel.lowestPrice }}</div>
                        </div>
                        <div class="policy-widget">
                            <h3 class="widget-title">Policies</h3>
                            <div v-for="p in hotel.policies" :key="p.policyName" class="policy-mini-item">
                                <span class="p-name">{{ p.policyName }}</span>
                                <span class="p-val">{{ p.policyContent }}</span>
                            </div>
                        </div>
                        <div class="contact-widget">
                            <div class="contact-line">
                                <el-icon>
                                    <Phone />
                                </el-icon> {{ hotel.phone }}
                            </div>
                            <button class="contact-btn">CONTACT CONCIERGE</button>
                        </div>
                    </div>
                </aside>
            </div>
        </main>

        <el-drawer v-model="roomDrawer" direction="rtl" size="480px" :with-header="false">
            <div class="drawer-inner" v-if="selectedRoom">
                <div class="drawer-header-img"
                    style="background-image: url('https://images.unsplash.com/photo-1618773928121-c32242e63f39?w=800')">
                    <div class="close-drawer" @click="roomDrawer = false">
                        <el-icon>
                            <Close />
                        </el-icon>
                    </div>
                </div>
                <div class="drawer-body">
                    <span class="drawer-label">ROOM TYPE DETAILS</span>
                    <h2 class="drawer-title">{{ selectedRoom.name }}</h2>
                    <div class="drawer-specs-grid">
                        <div class="spec-box"><span class="s-label">SPACE</span><span class="s-val">{{
                            selectedRoom.roomArea }} m²</span></div>
                        <div class="spec-box"><span class="s-label">MAX GUESTS</span><span class="s-val">{{
                            selectedRoom.maxGuestCount }} ADULTS</span></div>
                        <div class="spec-box"><span class="s-label">BEDDING</span><span class="s-val">{{
                            selectedRoom.bedType }}</span></div>
                        <div class="spec-box"><span class="s-label">STOCK</span><span class="s-val">{{
                            selectedRoom.availableStock }} LEFT</span></div>
                    </div>
                    <div class="drawer-desc-section">
                        <h3 class="d-sub-title">Description</h3>
                        <p class="drawer-desc-text">{{ selectedRoom.description }}</p>
                    </div>
                    <div class="drawer-action-footer">
                        <div class="d-price"><span class="d-curr">¥</span>{{ selectedRoom.price }}<small>/night</small>
                        </div>
                        <button class="d-book-btn" @click="handleReserve(selectedRoom)">BOOK NOW</button>
                    </div>
                </div>
            </div>
        </el-drawer>

        <footer class="detail-footer">
            <div class="footer-line"></div>
            <p>© 2026 PREMIUM STAYS COLLECTION. ALL RIGHTS RESERVED.</p>
        </footer>
    </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Location, CircleCheck, Phone, Close, ChatLineRound } from '@element-plus/icons-vue'
import { getHotelReviews } from '@/api/review.js'
import { getHotelDetailByIdService } from '@/api/hotel.js'
import { getHotelReviewStat } from '@/api/review.js' // 导入统计API
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

// 响应式数据
const loading = ref(false)
const hotel = ref({})
const roomDrawer = ref(false)
const selectedRoom = ref(null)

// 日期范围绑定（默认从 Query 获取，若无则设为今天和明天）
const dateRange = ref([
    route.query.checkIn || new Date().toISOString().split('T')[0],
    route.query.checkOut || new Date(Date.now() + 86400000).toISOString().split('T')[0]
])

// 新增评价相关响应式数据
const reviews = ref([])
const reviewStats = ref(null)
const activeScoreFilter = ref(null) // null表示显示所有评价
const sortBy = ref('latest')
const reviewPage = ref({
    current: 1,
    pageSize: 10,
    total: 0
})

// 工具函数：格式化年份
const formatDate = (date) => date ? date.split('T')[0].split('-')[0] : '---'

// 格式化评价日期
const formatReviewDate = (dateString) => {
    if (!dateString) return ''
    const date = new Date(dateString)
    const now = new Date()
    const diffTime = Math.abs(now - date)
    const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24))

    if (diffDays === 0) return 'Today'
    if (diffDays === 1) return 'Yesterday'
    if (diffDays < 7) return `${diffDays} days ago`
    if (diffDays < 30) return `${Math.floor(diffDays / 7)} weeks ago`
    return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric'
    })
}

// 计算属性：评分筛选器
const scoreFilters = computed(() => [
    { score: null, label: 'All', count: reviewStats.value?.reviewCount || 0 },
    { score: 5, label: '5 Stars', count: reviewStats.value?.fiveStarCount || 0 },
    { score: 4, label: '4 Stars', count: reviewStats.value?.fourStarCount || 0 },
    { score: 3, label: '3 Stars', count: reviewStats.value?.threeStarCount || 0 },
    { score: 2, label: '2 Stars', count: reviewStats.value?.twoStarCount || 0 },
    { score: 1, label: '1 Star', count: reviewStats.value?.oneStarCount || 0 }
])

// 获取特定评分的数量
const getScoreCount = (score) => {
    if (!reviewStats.value) return 0
    switch (score) {
        case 5: return reviewStats.value.fiveStarCount || 0
        case 4: return reviewStats.value.fourStarCount || 0
        case 3: return reviewStats.value.threeStarCount || 0
        case 2: return reviewStats.value.twoStarCount || 0
        case 1: return reviewStats.value.oneStarCount || 0
        default: return 0
    }
}

// 获取评分百分比
const getScorePercentage = (score) => {
    const count = getScoreCount(score)
    const total = reviewStats.value?.reviewCount || 1
    return total > 0 ? (count / total) * 100 : 0
}

// 禁止选择今天之前的日期
const disabledDate = (time) => {
    return time.getTime() < Date.now() - 86400000
}

// 获取酒店评价统计数据
const fetchHotelReviewStats = async () => {
    const hotelId = route.params.id || route.query.id
    if (!hotelId) return

    try {
        const res = await getHotelReviewStat(hotelId)
        console.log('评价统计响应:', res)

        if (res.code === 200 && res.data) {
            reviewStats.value = res.data
            console.log('评价统计数据:', reviewStats.value)
        } else {
            // 如果没有数据，设置默认值
            reviewStats.value = {
                hotelId: hotelId,
                reviewCount: 0,
                avgScore: 0,
                fiveStarCount: 0,
                fourStarCount: 0,
                threeStarCount: 0,
                twoStarCount: 0,
                oneStarCount: 0
            }
        }
    } catch (error) {
        console.error('获取评价统计失败:', error)
        // 出错时设置默认值
        reviewStats.value = {
            hotelId: hotelId,
            reviewCount: 0,
            avgScore: 0,
            fiveStarCount: 0,
            fourStarCount: 0,
            threeStarCount: 0,
            twoStarCount: 0,
            oneStarCount: 0
        }
    }
}

// 获取酒店评价列表数据
const fetchHotelReviews = async () => {
    const hotelId = route.params.id || route.query.id
    if (!hotelId) return

    try {
        // 构建请求参数
        const params = {
            page: reviewPage.value.current,
            limit: reviewPage.value.pageSize
        }

        // 添加评分筛选
        if (activeScoreFilter.value !== null) {
            params.score = activeScoreFilter.value
        }

        // 添加排序参数映射
        if (sortBy.value === 'highest') {
            // 如果后端支持score_desc排序
            params.sort = 'score_desc'
        } else if (sortBy.value === 'lowest') {
            params.sort = 'score_asc'
        } else {
            params.sort = 'create_time_desc' // 默认按最新排序
        }

        console.log('请求评价列表参数:', params)

        const res = await getHotelReviews(hotelId, params)
        console.log('评价列表响应:', res)

        if (res.code === 200) {
            reviews.value = res.data.page?.list || []
            reviewPage.value.total = res.data.page?.total || 0
            reviewPage.value.pages = res.data.page?.pages || 0
        } else {
            reviews.value = []
            reviewPage.value.total = 0
        }
    } catch (error) {
        console.error('获取评价列表失败:', error)
        ElMessage.error('Failed to load reviews')
        reviews.value = []
        reviewPage.value.total = 0
    }
}

// 评分筛选处理
const handleScoreFilter = (score) => {
    activeScoreFilter.value = score
    reviewPage.value.current = 1
    fetchHotelReviews()
}

// 排序处理
const handleSortChange = () => {
    reviewPage.value.current = 1
    fetchHotelReviews()
}

// 分页处理
const handlePageChange = (page) => {
    reviewPage.value.current = page
    fetchHotelReviews()
    window.scrollTo({
        top: document.getElementById('reviews').offsetTop - 100,
        behavior: 'smooth'
    })
}

const fetchDetail = async () => {
    const id = route.params.id || route.query.id
    if (!id) return

    const [checkIn, checkOut] = dateRange.value

    loading.value = true
    try {
        // 获取酒店详情
        const res = await getHotelDetailByIdService(id, checkIn, checkOut)
        hotel.value = res.data

        // 获取评价统计数据
        const res1=await fetchHotelReviewStats()
   
        

        // 获取评价列表数据
        const res2=await fetchHotelReviews()
       

    } catch (err) {
        console.error("加载详情失败:", err)
        ElMessage.error("Failed to load hotel details for selected dates.")
    } finally {
        loading.value = false
    }
}

// 日期改变时的处理
const handleDateChange = () => {
    if (!dateRange.value) {
        // 如果用户清空了日期，重置为默认值
        dateRange.value = [
            new Date().toISOString().split('T')[0],
            new Date(Date.now() + 86400000).toISOString().split('T')[0]
        ]
    }

    // 1. 重新拉取数据
    fetchDetail()

    // 2. 更新 URL 记录（replace 不产生新历史记录，但保持刷新后日期不变）
    router.replace({
        query: {
            ...route.query,
            checkIn: dateRange.value[0],
            checkOut: dateRange.value[1]
        }
    })
}

// 开启房型抽屉
const openRoomDetail = (room) => {
    selectedRoom.value = room
    roomDrawer.value = true
}

// 预订跳转
const handleReserve = (room) => {
    router.push({
        path: '/booking',
        query: {
            hotelId: hotel.value.id,
            hotelName: hotel.value.name,
            roomTypeId: room.id,
            roomName: room.name,
            price: room.price,
            checkIn: dateRange.value[0],
            checkOut: dateRange.value[1]
        }
    })
}

onMounted(async () => {
    await fetchDetail()
    window.scrollTo(0, 0)
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,700;1,400&family=Inter:wght@300;400;600;800&display=swap');

.luxury-detail {
    background-color: #fdfdfd;
    font-family: 'Inter', sans-serif;
    color: #1a1a1a;
    min-height: 100vh;
}

.accent {
    font-family: 'Playfair Display', serif;
    font-style: italic;
    color: #c5a059;
    font-weight: 400;
}

/* 导航栏 */
.glass-nav {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 70px;
    z-index: 1000;
    background: rgba(255, 255, 255, 0.8);
    backdrop-filter: blur(10px);
    border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

.nav-content {
    max-width: 1400px;
    margin: 0 auto;
    height: 100%;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 40px;
}

.back-link {
    font-size: 10px;
    font-weight: 800;
    letter-spacing: 2px;
    cursor: pointer;
    display: flex;
    align-items: center;
    gap: 8px;
}

.nav-brand {
    font-weight: 800;
    letter-spacing: 4px;
    font-size: 14px;
}

/* 画廊区 */
/* 新增日期栏样式 */
.date-picker-bar {
    margin-bottom: 2rem;
    border-left: 4px solid #b89052;
    /* 金色装饰条 */
}

.picker-inner {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 1rem 0;
}

.picker-label .title {
    display: block;
    font-size: 0.8rem;
    font-weight: 700;
    letter-spacing: 2px;
    color: #1a1a1a;
}

.picker-label .subtitle {
    font-size: 0.7rem;
    color: #888;
}

/* 房型库存样式 */
.stock-info {
    font-size: 0.75rem;
    color: #67c23a;
    margin-top: 8px;
    font-weight: 500;
}

.low-stock {
    color: #f56c6c;
}

.gallery-hero {
    position: relative;
    margin-top: 0;
}

.hero-img {
    width: 100%;
    height: 100%;
    background-size: cover;
    background-position: center;
}

.img-overlay {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: linear-gradient(to bottom, transparent 50%, rgba(0, 0, 0, 0.7));
}

.hero-info-overlay {
    position: absolute;
    bottom: 60px;
    left: 10%;
    color: #fff;
    z-index: 10;
}

.info-pill {
    background: rgba(255, 255, 255, 0.2);
    backdrop-filter: blur(5px);
    padding: 6px 16px;
    border-radius: 100px;
    font-size: 10px;
    font-weight: 800;
    margin-right: 12px;
}

.hotel-display-name {
    font-family: 'Playfair Display', serif;
    font-size: 4.5rem;
    margin: 20px 0;
}

.location-brief {
    font-size: 14px;
    letter-spacing: 1px;
    opacity: 0.9;
}

/* 内容布局 */
.content-body {
    max-width: 1400px;
    margin: -40px auto 0;
    padding: 0 40px 100px;
    position: relative;
    z-index: 20;
}

.layout-container {
    display: grid;
    grid-template-columns: 1fr 380px;
    gap: 60px;
}

.content-card {
    background: #fff;
    padding: 50px;
    margin-bottom: 30px;
    border: 1px solid #f0f0f0;
}

.section-title {
    font-family: 'Inter', sans-serif;
    font-weight: 800;
    font-size: 1.8rem;
    margin-bottom: 30px;
    letter-spacing: -1px;
}

.description-text {
    font-size: 16px;
    line-height: 1.8;
    color: #555;
}

.time-tags {
    margin-top: 30px;
    display: flex;
    gap: 20px;
}

.time-tag {
    font-size: 10px;
    font-weight: 800;
    color: #bbb;
    letter-spacing: 1px;
}

/* 设施 */
.amenities-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 30px;
}

.amenity-item {
    display: flex;
    gap: 15px;
}

.f-icon {
    color: #c5a059;
    font-size: 20px;
}

.f-name {
    display: block;
    font-weight: 700;
    font-size: 14px;
}

.f-des {
    font-size: 12px;
    color: #999;
}

/* 房型列表 */
.room-list {
    display: flex;
    flex-direction: column;
    gap: 0;
}

.room-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 30px 0;
    border-bottom: 1px solid #f0f0f0;
}

.room-name {
    font-family: 'Playfair Display', serif;
    font-size: 1.5rem;
    margin-bottom: 8px;
}

.room-meta {
    font-size: 11px;
    font-weight: 800;
    color: #bbb;
    display: flex;
    align-items: center;
    gap: 8px;
}

.dot {
    font-size: 18px;
    color: #c5a059;
}

.price-box {
    text-align: right;
    margin-bottom: 10px;
}

.price-box .amount {
    font-size: 1.8rem;
    font-weight: 800;
}

.per-night {
    font-size: 10px;
    font-weight: 800;
    color: #bbb;
}

.reserve-btn {
    background: #1a1a1a;
    color: #fff;
    border: none;
    padding: 12px 35px;
    font-weight: 800;
    font-size: 11px;
    cursor: pointer;
    transition: 0.3s;
}

.reserve-btn:hover {
    background: #c5a059;
}

/* 边栏 */
.sticky-card {
    position: sticky;
    top: 110px;
    background: #fff;
    border: 1px solid #1a1a1a;
    padding: 40px;
}

.price-preview .label {
    font-size: 10px;
    font-weight: 800;
    color: #bbb;
    letter-spacing: 2px;
}

.price-preview .val {
    font-size: 2.5rem;
    font-weight: 800;
    margin: 10px 0 30px;
}

.policy-mini-item {
    margin-bottom: 20px;
}

.p-name {
    display: block;
    font-size: 11px;
    font-weight: 800;
    color: #bbb;
    text-transform: uppercase;
}

.p-val {
    font-size: 14px;
    font-weight: 600;
}

.contact-btn {
    width: 100%;
    border: 1px solid #1a1a1a;
    background: transparent;
    padding: 15px;
    font-size: 11px;
    font-weight: 800;
    margin-top: 20px;
    cursor: pointer;
}

.detail-footer {
    padding: 60px 0;
    text-align: center;
    font-size: 10px;
    font-weight: 800;
    color: #bbb;
    letter-spacing: 2px;
}

.footer-line {
    width: 50px;
    height: 1px;
    background: #c5a059;
    margin: 0 auto 20px;
}

/* 以下是抽屉内的辅助样式，不会影响原有主页面布局 */
.drawer-header-img {
    height: 240px;
    background-size: cover;
    background-position: center;
    position: relative;
}

.close-drawer {
    position: absolute;
    top: 20px;
    right: 20px;
    background: #fff;
    width: 35px;
    height: 35px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
}

.drawer-body {
    padding: 40px;
}

.drawer-label {
    font-size: 10px;
    font-weight: 800;
    color: #c5a059;
    letter-spacing: 2px;
}

.drawer-title {
    font-family: 'Playfair Display', serif;
    font-size: 2.2rem;
    margin: 10px 0 30px;
}

.drawer-specs-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 20px;
    margin-bottom: 30px;
}

.spec-box {
    border-bottom: 1px solid #f0f0f0;
    padding-bottom: 15px;
}

.s-label {
    font-size: 9px;
    font-weight: 800;
    color: #bbb;
    display: block;
    margin-bottom: 5px;
}

.s-val {
    font-weight: 700;
    font-size: 14px;
}

.drawer-desc-text {
    font-size: 14px;
    line-height: 1.8;
    color: #666;
}

.d-sub-title {
    font-size: 12px;
    font-weight: 800;
    margin-bottom: 15px;
    text-transform: uppercase;
}

.drawer-action-footer {
    margin-top: 40px;
    border-top: 1px solid #f0f0f0;
    padding-top: 30px;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.d-price {
    font-size: 24px;
    font-weight: 800;
}

.d-price small {
    font-size: 12px;
    color: #999;
    margin-left: 5px;
}

.d-book-btn {
    background: #c5a059;
    color: #fff;
    border: none;
    padding: 15px 40px;
    font-weight: 800;
    cursor: pointer;
}

/* 售罄房型整体变淡 */
.room-sold-out {
    opacity: 0.6;
    filter: grayscale(0.8);
}

/* 库存紧缺样式 */
.stock-indicator {
    color: #4caf50;
    font-weight: bold;
    font-size: 12px;
}

.stock-indicator.urgent {
    color: #e63946;
    /* 红色提醒 */
}

/* 售罄按钮样式 */
.sold-out-btn {
    background: #ccc !important;
    color: #fff;
    border: none;
    padding: 10px 20px;
    cursor: not-allowed;
    border-radius: 4px;
}

/* ################## 新增评价模块样式 ################## */
.review-overview-card {
    margin-bottom: 30px;
    padding: 30px;
    background: linear-gradient(135deg, #f9f7f2 0%, #f5f1e8 100%);
    border: 1px solid #e8e4db;
}

.review-overview {
    display: flex;
    gap: 60px;
    align-items: center;
}

.overview-score {
    text-align: center;
    flex-shrink: 0;
}

.score-display {
    margin-bottom: 10px;
}

.score-value {
    font-family: 'Playfair Display', serif;
    font-size: 3.5rem;
    font-weight: 700;
    color: #1a1a1a;
    line-height: 1;
}

.score-label {
    display: block;
    font-size: 12px;
    color: #8c8c8c;
    margin-top: 4px;
}

.score-stars {
    margin: 15px 0;
}

.review-count {
    font-size: 12px;
    color: #8c8c8c;
}

.score-distribution {
    flex: 1;
}

.score-bar-item {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
}

.score-bar-item .score-label {
    width: 60px;
    font-size: 12px;
    color: #666;
    text-align: right;
}

.score-bar-bg {
    flex: 1;
    height: 8px;
    background: #f0f0f0;
    border-radius: 4px;
    overflow: hidden;
}

.score-bar-fill {
    height: 100%;
    background: linear-gradient(90deg, #c5a059, #e6c78c);
    border-radius: 4px;
    transition: width 0.5s ease;
}

.score-bar-item .score-count {
    width: 40px;
    font-size: 12px;
    color: #8c8c8c;
    text-align: right;
}

/* 评价筛选 */
.review-filter-card {
    padding: 25px 30px;
    border-bottom: 1px solid #f0f0f0;
}

.filter-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.filter-buttons {
    display: flex;
    gap: 10px;
    flex-wrap: wrap;
}

.filter-btn {
    padding: 8px 16px;
    background: #f5f5f5;
    border: 1px solid #e0e0e0;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;
    color: #666;
    cursor: pointer;
    display: flex;
    align-items: center;
    gap: 6px;
    transition: all 0.3s;
}

.filter-btn:hover {
    border-color: #c5a059;
    color: #c5a059;
}

.filter-btn.active {
    background: #c5a059;
    border-color: #c5a059;
    color: white;
}

.filter-count {
    font-size: 10px;
    background: rgba(255, 255, 255, 0.2);
    padding: 2px 6px;
    border-radius: 10px;
}

.sort-dropdown {
    width: 160px;
}

/* 评价列表 */
.review-list-card {
    padding: 30px;
}

.review-item {
    padding: 25px 0;
    border-bottom: 1px solid #f0f0f0;
}

.review-item:last-child {
    border-bottom: none;
}

.review-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 15px;
}

.reviewer-info {
    display: flex;
    gap: 15px;
    align-items: center;
}

.reviewer-avatar {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    background: #c5a059;
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 700;
    font-size: 16px;
}

.reviewer-details {
    display: flex;
    flex-direction: column;
}

.reviewer-name {
    font-weight: 600;
    color: #1a1a1a;
    margin-bottom: 4px;
}

.review-date {
    font-size: 12px;
    color: #8c8c8c;
}

.review-rating {
    display: flex;
    align-items: center;
    gap: 8px;
}

.score-text {
    font-size: 14px;
    font-weight: 600;
    color: #1a1a1a;
}

.review-content {
    margin-bottom: 15px;
}

.review-content p {
    font-size: 14px;
    line-height: 1.6;
    color: #333;
}

.review-footer {
    display: flex;
    justify-content: flex-end;
}

.reply-count {
    font-size: 12px;
    color: #c5a059;
    display: flex;
    align-items: center;
    gap: 4px;
    cursor: pointer;
}

.reply-count:hover {
    color: #b89052;
}

/* 空状态 */
.no-reviews {
    text-align: center;
    padding: 60px 20px;
}

.no-reviews .empty-icon {
    font-size: 48px;
    color: #e8e4db;
    margin-bottom: 20px;
}

.no-reviews p {
    font-size: 16px;
    color: #8c8c8c;
    margin-bottom: 8px;
}

.no-reviews .empty-subtext {
    font-size: 14px;
    color: #a09d94;
}

/* 分页 */
.review-pagination {
    margin-top: 40px;
    display: flex;
    justify-content: center;
}

/* 响应式调整 */
@media (max-width: 768px) {
    .review-overview {
        flex-direction: column;
        gap: 30px;
        text-align: center;
    }

    .score-distribution {
        width: 100%;
    }

    .filter-actions {
        flex-direction: column;
        gap: 20px;
        align-items: flex-start;
    }

    .filter-buttons {
        width: 100%;
        overflow-x: auto;
        padding-bottom: 10px;
    }

    .sort-dropdown {
        width: 100%;
    }

    .review-header {
        flex-direction: column;
        gap: 15px;
    }
}
</style>