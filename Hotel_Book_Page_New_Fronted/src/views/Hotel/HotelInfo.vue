<template>
    <div class="luxury-portal">
        <header class="portal-header">
            <div class="brand-info">
                <span class="collection-label">PREMIUM SELECTION</span>
                <h1 class="main-title">Curated <span class="accent">Stays</span></h1>
            </div>

            <div class="action-bar-container">
                <div class="action-bar">
                    <div class="search-group">
                        <el-icon class="search-icon">
                            <Search />
                        </el-icon>
                        <input v-model="queryParams.keyword" placeholder="Search hotel name or address..."
                            class="ghost-input" @keyup.enter="handleSearch" @focus="showSearchTips = true"
                            @blur="hideSearchTips" />

                        <!-- 搜索提示 -->
                        <div v-if="showSearchTips && !queryParams.keyword" class="search-tips">
                            <div class="tip-title">SEARCH TIPS:</div>
                            <div class="tip-item">• 酒店名字 (e.g., "亚朵酒店")</div>
                            <div class="tip-item">• 地址 (e.g., "北京", "朝阳区")</div>
                            <div class="tip-item">• 街道 (e.g., "王府井")</div>
                            <div class="tip-item">• 商业区 (e.g., "CBD")</div>
                        </div>
                    </div>

                    <div class="v-divider"></div>

                    <el-date-picker v-model="dateRange" type="daterange" range-separator="—" start-placeholder="In"
                        end-placeholder="Out" variant="none" size="small" :disabled-date="disabledDate"
                        value-format="YYYY-MM-DD" @change="handleDateChange" class="refined-date-picker" />

                    <div class="v-divider"></div>


                    <div class="filter-group">
                        <span class="filter-label">STAR</span>
                        <el-select v-model="queryParams.starLevel" placeholder="Any" clearable variant="none"
                            class="refined-select" size="small">
                            <el-option label="5 Stars" :value="5" />
                            <el-option label="4 Stars" :value="4" />
                            <el-option label="3 Stars" :value="3" />
                        </el-select>
                    </div>

                    <div class="v-divider"></div>

                    <div class="filter-group">
                        <span class="filter-label">SORT</span>
                        <el-select v-model="queryParams.sortBy" placeholder="Default" variant="none"
                            class="refined-select" size="small">
                            <el-option label="Default" :value="1" />
                            <el-option label="Price Low-High" :value="2" />
                            <el-option label="Price High-Low" :value="3" />
                            <el-option label="Rating High-Low" :value="4" />
                        </el-select>
                    </div>

                    <button class="discover-btn" @click="handleSearch">DISCOVER</button>
                </div>

                <div class="secondary-filters">
                    <div class="filter-item">
                        <span class="sub-label">Min Score:</span>
                        <el-rate v-model="queryParams.minScore" :max="5" allow-half />
                        <span class="rate-num">{{ queryParams.minScore }}</span>
                    </div>

                    <div class="v-divider small"></div>

                    <div class="filter-item">
                        <span class="sub-label">Price Range:</span>
                        <el-input-number v-model="queryParams.minPrice" :min="0" size="small" controls-position="right"
                            placeholder="Min" />
                        <span class="range-sep">-</span>
                        <el-input-number v-model="queryParams.maxPrice" :min="0" size="small" controls-position="right"
                            placeholder="Max" />
                    </div>

                    <!-- 搜索类型提示 -->
                    <div class="v-divider small"></div>
                    <div class="filter-item">
                        <span class="search-type-hint" v-if="shouldUseESSearch">
                            <el-icon>
                                <Search />
                            </el-icon> Full-text Search
                        </span>
                        <span class="search-type-hint" v-else>
                            <el-icon>
                                <List />
                            </el-icon> Standard Filter
                        </span>
                    </div>
                </div>
            </div>
        </header>

        <div class="grid-wrapper" v-loading="loading">
            <div class="compact-grid">
                <div v-for="(hotel, index) in hotelList" :key="hotel.id" class="compact-card"
                    @click="goToDetail(hotel.id)">
                    <div class="thumb-area">
                        <img :src="hotel.cover || 'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=500'"
                            class="thumb-img" />
                        <div class="status-pill" :class="{ 'sold-out': hotel.status === 0 }">
                            {{ hotel.status === 1 ? 'AVAILABLE' : 'OFFLINE' }}
                        </div>
                        <!-- 如果是ES搜索的结果，显示匹配标记 -->
                        <div v-if="shouldUseESSearch && hotel.isRelevant" class="relevance-badge">
                            <el-icon>
                                <StarFilled />
                            </el-icon> Match
                        </div>
                    </div>

                    <div class="detail-area">
                        <div class="meta-tags">
                            <span class="tag-location">{{ hotel.businessDistrictName || 'City Center' }}</span>
                            <span class="tag-rating">★ {{ hotel.score || '--' }}</span>
                        </div>
                        <h3 class="property-name">{{ hotel.name }}</h3>
                        <div class="address-line" v-if="hotel.addressName">
                            <el-icon>
                                <Location />
                            </el-icon>
                            <span class="address-text">{{ hotel.addressName }}</span>
                        </div>
                        <div class="card-footer">
                            <div class="price-section">
                                <span class="price-from">FROM</span>
                                <div class="price-val">
                                    <span class="curr">¥</span>{{ hotel.lowestPrice || '---' }}
                                </div>
                            </div>
                            <div class="action-arrow"><el-icon>
                                    <Right />
                                </el-icon></div>
                        </div>
                    </div>
                </div>
            </div>
            <el-empty v-if="hotelList.length === 0 && !loading"
                :description="shouldUseESSearch ? 'No hotels found matching your search' : 'No properties found matching your criteria'" />
        </div>

        <div class="pagination-container">
            <div class="pagination-info">
                SHOWING {{ totalCount === 0 ? 0 : (queryParams.page - 1) * queryParams.size + 1 }} -
                {{ Math.min(queryParams.page * queryParams.size, totalCount) }}
                OF {{ totalCount }} PROPERTIES
                <span v-if="shouldUseESSearch" class="search-mode-indicator"> | Full-text Search</span>
            </div>
            <el-pagination v-model:current-page="queryParams.page" v-model:page-size="queryParams.size"
                :total="totalCount" layout="prev, pager, next" @current-change="handlePageChange"
                class="agency-pagination" />
        </div>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import {
    Search,
    Right,
    Location,
    StarFilled,
    List
} from '@element-plus/icons-vue'
import { getHotelPageService, searchHotelsService } from '@/api/hotel.js'

const router = useRouter()
const hotelList = ref([])
const totalCount = ref(0)
const loading = ref(false)
const showSearchTips = ref(false)

const dateRange = ref([])

const disabledDate = (time) => {
    const today = new Date()
    today.setHours(0, 0, 0, 0)

    return time.getTime() < today.getTime()
}

const handleDateChange = (val) => {
    if (val && val.length === 2) {
        queryParams.checkIn = val[0]
        queryParams.checkOut = val[1]
    } else {
        dateRange.value = []
        queryParams.checkIn = null
        queryParams.checkOut = null
    }
}

const queryParams = reactive({
    page: 1,
    size: 8,
    keyword: '',
    starLevel: null,
    minScore: 0,
    minPrice: null,
    maxPrice: null,
    sortBy: 1,
    businessDistrictId: null,
    city: null,
    checkIn: null,
    checkOut: null
})
const shouldUseESSearch = computed(() => {
    return queryParams.keyword && queryParams.keyword.trim().length > 0
})

// 搜索防抖定时器
const searchTimer = ref(null)

// 监听搜索参数变化
watch(
    () => [queryParams.starLevel, queryParams.sortBy, queryParams.minScore,
    queryParams.minPrice, queryParams.maxPrice, queryParams.keyword,
    queryParams.checkIn, queryParams.checkOut],
    () => {
        // 关键词变化时，等待用户输入完成（防抖）
        if (queryParams.keyword && queryParams.keyword.trim().length > 0) {
            clearTimeout(searchTimer.value)
            searchTimer.value = setTimeout(() => {
                handleSearch()
            }, 500) // 500ms防抖
        } else {
            handleSearch()
        }
    }
)

// 获取数据的统一方法
const fetchHotelData = async () => {
    loading.value = true
    try {
        let res

        if (shouldUseESSearch.value) {
            // 使用ES全文搜索
            console.log('使用ES全文搜索，关键词:', queryParams.keyword)
            res = await searchHotelsService({
                ...queryParams,
                keyword: queryParams.keyword.trim()
            })
            if (res.data && res.data.page && res.data.page.list) {
                const keyword = queryParams.keyword.toLowerCase()
                res.data.page.list = res.data.page.list.map(hotel => ({
                    ...hotel,
                    // 简单判断是否相关（可以根据实际需求调整）
                    isRelevant: hotel.name.toLowerCase().includes(keyword) ||
                        (hotel.addressName && hotel.addressName.toLowerCase().includes(keyword))
                }))
            }
        } else {
            // 使用原来的MySQL分页查询
            console.log('使用标准筛选查询')
            res = await getHotelPageService(queryParams)
        }

        console.log('搜索结果:', res.data.page)

        if (res.data && res.data.page) {
            // ================ 关键修复：处理ID精度 ================
            const processedList = processHotelListForLongIds(res.data.page.list || [])

            hotelList.value = processedList
            totalCount.value = res.data.page.total || 0

            // 如果是ES搜索，可以在这里做一些特殊处理
            if (shouldUseESSearch.value) {
                console.log('ES搜索完成，找到', hotelList.value.length, '条结果')

                // 打印处理后的ID以验证
                if (hotelList.value.length > 0) {
                    console.log('第一个酒店处理后的ID:', {
                        original: res.data.page.list[0]?.id,
                        processed: hotelList.value[0]?.id,
                        type: typeof hotelList.value[0]?.id
                    })
                }
            }
        }
    } catch (error) {
        console.error("获取数据失败:", error)
        // 可以添加用户提示
        hotelList.value = []
        totalCount.value = 0
    } finally {
        loading.value = false
    }
}

// ================ 新增：处理酒店列表中的Long类型ID ================
/**
 * 处理酒店列表中的Long类型ID，防止精度丢失
 */
const processHotelListForLongIds = (hotelList) => {
    if (!Array.isArray(hotelList)) return []

    return hotelList.map(hotel => {
        if (!hotel) return hotel

        const processedHotel = { ...hotel }

        // 处理主要ID字段
        const idFields = ['id', 'hotelId', 'parentId', 'categoryId', 'brandId']

        idFields.forEach(field => {
            if (processedHotel[field] !== undefined && processedHotel[field] !== null) {
                processedHotel[field] = convertToSafeId(processedHotel[field])
            }
        })

        // 处理可能的房间ID数组
        if (Array.isArray(processedHotel.roomTypes)) {
            processedHotel.roomTypes = processedHotel.roomTypes.map(room => {
                const processedRoom = { ...room }
                if (processedRoom.id !== undefined && processedRoom.id !== null) {
                    processedRoom.id = convertToSafeId(processedRoom.id)
                }
                return processedRoom
            })
        }

        // 保留原始ID作为参考（调试用）
        if (process.env.NODE_ENV === 'development') {
            processedHotel._originalId = hotel.id
        }

        return processedHotel
    })
}

/**
 * 将ID转换为安全的字符串格式
 */
const convertToSafeId = (id) => {
    if (id === null || id === undefined) return ''

    // 如果已经是字符串，直接返回
    if (typeof id === 'string') return id

    // 如果是数字
    if (typeof id === 'number') {
        // 检查是否超过JavaScript安全整数范围
        if (Math.abs(id) > Number.MAX_SAFE_INTEGER) {
            console.warn(`检测到大数字ID: ${id}，转为字符串防止精度丢失`)

            // 尝试使用BigInt
            try {
                return BigInt(id).toString()
            } catch (error) {
                console.error('BigInt转换失败:', error)
                // 回退到字符串
                return id.toString()
            }
        }

        // 对于安全范围内的数字，也转为字符串以保持一致
        return id.toString()
    }

    // 其他类型（如BigInt）
    try {
        return String(id)
    } catch {
        return ''
    }
}
// 搜索处理
const handleSearch = () => {
    queryParams.page = 1
    fetchHotelData()
}

// 分页处理
const handlePageChange = (val) => {
    queryParams.page = val
    fetchHotelData()
    window.scrollTo({ top: 0, behavior: 'smooth' })
}

// 查看详情
const goToDetail = (id) => {

    router.push({
        path: `/Hotel/Detail/${id}`, query: {
            checkIn: queryParams.checkIn,
            checkOut: queryParams.checkOut
        }
    })
}

// 搜索提示控制
const hideSearchTips = () => {
    setTimeout(() => {
        showSearchTips.value = false
    }, 200)
}

// 组件挂载时加载数据
onMounted(() => {
    fetchHotelData()
})

// 组件卸载时清除定时器
onUnmounted(() => {
    if (searchTimer.value) {
        clearTimeout(searchTimer.value)
    }
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:wght@700&family=Inter:wght@300;400;600;800&display=swap');

.luxury-portal {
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
    width: 120px;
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
}

.discover-btn:hover {
    background: #c5a059;
}

/* 搜索提示 */
.search-tips {
    position: absolute;
    top: 100%;
    left: 0;
    right: 0;
    background: white;
    border: 1px solid #e0e0e0;
    border-radius: 8px;
    padding: 16px;
    margin-top: 8px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
    z-index: 1000;
}

.tip-title {
    font-size: 11px;
    font-weight: 800;
    color: #c5a059;
    margin-bottom: 8px;
    letter-spacing: 1px;
}

.tip-item {
    font-size: 12px;
    color: #666;
    margin: 4px 0;
    padding-left: 8px;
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

.rate-num {
    font-size: 12px;
    font-weight: 700;
    color: #c5a059;
    min-width: 20px;
}

.range-sep {
    color: #ccc;
    font-size: 12px;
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

/* Grid 布局 */
.compact-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
    gap: 30px;
}

.compact-card {
    background: #fff;
    border: 1px solid #f0f0f0;
    cursor: pointer;
    transition: all 0.5s cubic-bezier(0.19, 1, 0.22, 1);
    position: relative;
}

.compact-card:hover {
    transform: translateY(-10px);
    box-shadow: 0 20px 40px rgba(0, 0, 0, 0.06);
}

.thumb-area {
    height: 180px;
    overflow: hidden;
    position: relative;
}

.thumb-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: 1s;
}

.compact-card:hover .thumb-img {
    transform: scale(1.1);
}

.status-pill {
    position: absolute;
    top: 15px;
    left: 15px;
    font-size: 9px;
    font-weight: 800;
    padding: 4px 10px;
    background: #fff;
    letter-spacing: 1px;
    z-index: 2;
}

.status-pill.sold-out {
    background: #eee;
    color: #999;
}

.relevance-badge {
    position: absolute;
    top: 15px;
    right: 15px;
    font-size: 9px;
    font-weight: 800;
    padding: 4px 8px;
    background: #c5a059;
    color: white;
    letter-spacing: 1px;
    border-radius: 4px;
    display: flex;
    align-items: center;
    gap: 4px;
    z-index: 2;
}

.detail-area {
    padding: 20px;
}

.meta-tags {
    display: flex;
    justify-content: space-between;
    margin-bottom: 10px;
    font-size: 10px;
    font-weight: 800;
    color: #c5a059;
}

.property-name {
    font-family: 'Playfair Display', serif;
    font-size: 1.25rem;
    margin: 0 0 10px 0;
    line-height: 1.3;
}

.address-line {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 11px;
    color: #888;
    margin-bottom: 15px;
}

.address-line .el-icon {
    font-size: 12px;
}

.address-text {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.card-footer {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    border-top: 1px solid #f9f9f9;
    padding-top: 15px;
}

.price-from {
    font-size: 9px;
    font-weight: 800;
    color: #aaa;
}

.price-val {
    font-size: 1.4rem;
    font-weight: 800;
    color: #1a1a1a;
}

.action-arrow {
    width: 36px;
    height: 36px;
    background: #f5f5f5;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: 0.3s;
}

.compact-card:hover .action-arrow {
    background: #1a1a1a;
    color: #fff;
}

/* 分页条 */
.pagination-container {
    margin-top: 80px;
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
    display: flex;
    align-items: center;
    gap: 10px;
}

.search-mode-indicator {
    color: #c5a059;
    font-weight: 700;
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

/* 空状态 */
.grid-wrapper {
    min-height: 400px;
}

/* 添加到 <style scoped> 底部 */

.date-group {
    display: flex;
    align-items: center;
    width: 240px;
    /* 根据需要调整宽度 */
}

/* 彻底重置 Element Plus 日期选择器样式 */
.refined-date-picker.el-range-editor.el-input__wrapper {
    box-shadow: none !important;
    background: transparent !important;
    padding: 0 !important;
    border: none !important;
}

/* 隐藏自带的日历图标 */
.refined-date-picker :deep(.el-input__prefix) {
    display: none !important;
}

/* 修改输入文字样式，使其像普通文本 */
.refined-date-picker :deep(.el-range-input) {
    font-family: 'Inter', sans-serif;
    font-size: 13px;
    font-weight: 600;
    color: #1a1a1a;
    width: 85px;
    background: transparent;
}

/* 修改连接符颜色 */
.refined-date-picker :deep(.el-range-separator) {
    color: #c5a059;
    font-weight: 400;
    padding: 0 5px;
    flex: 0;
}

/* 鼠标悬停时的占位符颜色 */
.refined-date-picker :deep(.el-range-input::placeholder) {
    color: #bbb;
    font-weight: 400;
}
</style>