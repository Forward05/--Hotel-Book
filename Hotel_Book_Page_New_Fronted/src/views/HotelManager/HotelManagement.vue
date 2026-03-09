<template>
    <div class="orca-container">
        <!-- 骨架屏加载 -->
        <div v-if="isLoading" class="skeleton-container">
            <!-- 导航骨架 -->
            <aside class="orca-nav skeleton-nav">
                <div class="skeleton-brand"></div>
                <div class="skeleton-nav-items">
                    <div class="skeleton-nav-item"></div>
                    <div class="skeleton-nav-item"></div>
                    <div class="skeleton-nav-item"></div>
                    <div class="skeleton-nav-item"></div>
                </div>
            </aside>

            <!-- 主内容骨架 -->
            <main class="orca-main">
                <div class="skeleton-header">
                    <div class="skeleton-title"></div>
                    <div class="skeleton-button"></div>
                </div>
                <div class="dashboard-skeleton-grid">
                    <div class="dashboard-skeleton-card"></div>
                    <div class="dashboard-skeleton-card"></div>
                    <div class="dashboard-skeleton-card"></div>
                    <div class="dashboard-skeleton-card"></div>
                </div>
            </main>
        </div>
        <template v-else>
            <!-- 左侧导航 -->
            <aside class="orca-nav">
                <div class="brand">
                    <span class="brand-text">ORCA</span>
                    <span class="brand-sub">Hotel CMS</span>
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
                        <span class="status-dot" :class="{ active: hotelInfo.status === 1 }"></span>
                        <span class="status-text">{{ hotelInfo.status === 1 ? '运营中' : '已停售' }}</span>
                    </div>
                </div>
            </aside>

            <!-- 主内容区 -->
            <main class="orca-main">
                <div class="main-container">
                    <!-- 酒店概览卡片 -->
                    <div class="overview-card" v-if="currentSection === 'hotel'">
                        <div class="overview-header">
                            <div class="hotel-basic">
                                <span class="hotel-category">Property Asset</span>
                                <div class="hotel-title-section">
                                    <h1 class="hotel-name">{{ hotelInfo.name }}</h1>
                                    <p class="district">{{ hotelInfo.businessDistrictName }}</p>
                                    <div class="hotel-meta">
                                        <div class="meta-item">
                                            <span class="meta-value">{{ reviewStats.avgScore || 0 }}</span>
                                            <span class="meta-label">平均评分</span>
                                        </div>
                                        <div class="meta-divider"></div>
                                        <div class="meta-item">
                                            <el-rate v-model="hotelInfo.starLevel" disabled
                                                :colors="['#D4AF37', '#D4AF37', '#D4AF37']" :max="5" />
                                            <span class="meta-label">{{ hotelInfo.starLevel }} 星级</span>
                                        </div>
                                        <div class="meta-divider"></div>
                                        <div class="meta-item">
                                            <span class="meta-value">￥{{ hotelInfo.lowestPrice }}</span>
                                            <span class="meta-label">最低起价</span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div class="hotel-actions">
                                <button class="action-btn edit-btn" @click="openEdit('hotel')">
                                    <el-icon>
                                        <Edit />
                                    </el-icon>
                                    <span>编辑品牌</span>
                                </button>
                            </div>
                        </div>

                        <!-- 主要信息卡片 -->
                        <div class="info-grid">
                            <!-- 品牌故事 -->
                            <div class="info-card brand-card" @click="openEdit('hotel')">
                                <div class="card-header">
                                    <el-icon :size="16" color="#D4AF37">
                                        <Collection />
                                    </el-icon>
                                    <h3>品牌故事</h3>
                                </div>
                                <div class="card-content">
                                    <p class="description">{{ hotelInfo.description }}</p>
                                    <div class="tags-section">
                                        <div class="tag-list">
                                            <span v-for="(tag, index) in hotelInfo.tags" :key="index"
                                                class="elegant-tag">
                                                #{{ tag.tagName }}
                                            </span>
                                        </div>
                                    </div>
                                </div>

                                <div class="card-hover">
                                    <el-icon :size="20">
                                        <Edit />
                                    </el-icon>
                                    <span>编辑品牌与标签</span>
                                </div>
                            </div>

                            <!-- 地理位置卡片 -->
                            <div class="info-card location-card" @click="openEdit('address')">
                                <div class="card-header">
                                    <el-icon :size="16" color="#D4AF37">
                                        <Location />
                                    </el-icon>
                                    <h3>地理位置</h3>
                                </div>
                                <div class="card-content">
                                    <!-- 无坐标时的占位符 -->
                                    <div v-if="!hotelInfo.longitude || !hotelInfo.latitude" class="no-map-placeholder">
                                        <el-icon>
                                            <LocationInformation />
                                        </el-icon>
                                        <span>暂无位置信息</span>
                                        <small>点击编辑设置位置</small>
                                    </div>

                                    <div class="location-main">
                                        <h4>{{ hotelInfo.address?.city || '未设置' }}</h4>
                                        <p class="address-line">{{ hotelInfo.address?.province || '' }}
                                            <template v-if="hotelInfo.address?.province && hotelInfo.address?.district">
                                                · </template>
                                            {{ hotelInfo.address?.district || '' }}
                                        </p>
                                        <p class="address-detail">{{ hotelInfo.address?.detail || '未设置详细地址' }}</p>
                                        <p v-if="hotelInfo.address?.zipCode" class="address-zipcode">No.{{
                                            hotelInfo.address.zipCode }}</p>
                                    </div>
                                    <div class="coordinates">
                                        <div class="coord-item">
                                            <span class="coord-label">经度</span>
                                            <span class="coord-value">{{ hotelInfo.longitude || '未设置' }}</span>
                                        </div>
                                        <div class="coord-item">
                                            <span class="coord-label">纬度</span>
                                            <span class="coord-value">{{ hotelInfo.latitude || '未设置' }}</span>
                                        </div>
                                    </div>
                                </div>
                                <div class="card-hover">
                                    <el-icon :size="20">
                                        <Edit />
                                    </el-icon>
                                    <span>修改位置信息</span>
                                </div>
                            </div>

                            <!-- 经营政策 -->
                            <div class="info-card policy-card" @click="openEdit('policy')">
                                <div class="card-header">
                                    <el-icon :size="16" color="#D4AF37">
                                        <Document />
                                    </el-icon>
                                    <h3>经营政策</h3>
                                </div>
                                <div class="card-content">
                                    <div class="policy-list">
                                        <div v-for="(policy, index) in hotelInfo.policies" :key="index"
                                            class="policy-item">
                                            <div class="policy-name">{{ policy.policyName }}</div>
                                            <div class="policy-content">{{ policy.policyContent }}</div>
                                        </div>
                                    </div>
                                </div>
                                <div class="card-hover">
                                    <el-icon :size="20">
                                        <Edit />
                                    </el-icon>
                                    <span>编辑经营政策</span>
                                </div>
                            </div>

                            <!-- 配套设施 -->
                            <div class="info-card facility-card" @click="openEdit('facility')">
                                <div class="card-header">
                                    <el-icon :size="16" color="#D4AF37">
                                        <Service />
                                    </el-icon>
                                    <h3>核心设施</h3>
                                </div>
                                <div class="card-content">
                                    <div class="facility-grid">
                                        <div v-for="(facility, index) in hotelInfo.facilities" :key="index"
                                            class="facility-item">
                                            <el-icon :size="14" color="#27AE60">
                                                <CircleCheck />
                                            </el-icon>
                                            <span>{{ facility.facilityName }}</span>
                                            <span>{{ facility.facilityDes }}</span>
                                        </div>
                                    </div>
                                </div>
                                <div class="card-hover">
                                    <el-icon :size="20">
                                        <Edit />
                                    </el-icon>
                                    <span>管理配套设施</span>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- 房型管理 -->
                    <div class="room-section" v-else-if="currentSection === 'room'">
                        <div class="section-header">
                            <div class="section-title">
                                <span class="section-category">INVENTORY</span>
                                <h1>房型运营管理</h1>
                                <p class="section-subtitle">当前 {{hotelInfo.roomTypes.filter(r => r.status ===
                                    1).length}}
                                    种可售房型</p>
                            </div>
                            <button class="action-btn gold" @click="addNewRoom">
                                <el-icon>
                                    <Plus />
                                </el-icon>
                                <span>新增房型</span>
                            </button>
                        </div>

                        <div class="room-grid">
                            <!-- 修改房型卡片中的显示内容 -->
                            <div class="room-card" v-for="room in hotelInfo.roomTypes" :key="room.id"
                                :class="{ inactive: room.status === 0 }" @click="openEdit('room', room)">
                                <div class="room-card-header">
                                    <h3>{{ room.name }}</h3>
                                    <div class="room-status">
                                        <div class="status-indicator" :class="{ active: room.status === 1 }"></div>
                                        <span>{{ room.status === 1 ? '可售' : '停售' }}</span>
                                    </div>
                                </div>
                                <div class="room-card-body">
                                    <p class="room-description" v-if="room.description">{{ room.description }}</p>

                                    <div class="room-specs">
                                        <div class="spec-item">
                                            <el-icon>
                                                <User />
                                            </el-icon>
                                            <span>{{ room.bedType }} · {{ room.maxGuestCount }}人</span>
                                        </div>
                                        <div class="spec-item">
                                            <el-icon>
                                                <Expand />
                                            </el-icon>
                                            <span>{{ room.roomArea }}m²</span>
                                        </div>
                                        <div class="spec-item">
                                            <el-icon>
                                                <House />
                                            </el-icon>
                                            <span>剩余: {{ room.totalQuantity }}间</span>
                                        </div>
                                    </div>

                                    <div class="room-price">
                                        <span class="price-amount">￥{{ room.price }}</span>
                                        <span class="price-label">/ 晚</span>
                                    </div>
                                </div>
                                <div class="room-card-actions" @click.stop>
                                    <el-switch v-model="room.status" :active-value="1" :inactive-value="0"
                                        @change="updateRoomStatus(room)" />
                                </div>
                                <div class="card-hover">
                                    <el-icon :size="20">
                                        <Edit />
                                    </el-icon>
                                    <span>编辑房型细节</span>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- 视觉资产管理 -->
                    <div class="gallery-section" v-else-if="currentSection === 'gallery'">
                        <div class="section-header">
                            <div class="section-title">
                                <span class="section-category">VISUAL ASSETS</span>
                                <h1>视觉画廊管理</h1>
                                <p class="section-subtitle">高品质图片展示酒店形象</p>
                            </div>
                            <button class="action-btn gold" @click="openEdit('image_add')">
                                <el-icon>
                                    <Plus />
                                </el-icon>
                                <span>上传图片</span>
                            </button>
                        </div>

                        <div class="image-grid">
                            <div v-for="(img, index) in hotelInfo.images" :key="index" class="image-card">
                                <div class="image-wrapper">
                                    <el-image :src="img.imageUrl" fit="cover" :preview-src-list="[img.imageUrl]"
                                        :initial-index="0" class="gallery-image">
                                        <template #error>
                                            <div class="image-error">
                                                <el-icon>
                                                    <Picture />
                                                </el-icon>
                                                <span>图片加载失败</span>
                                            </div>
                                        </template>
                                    </el-image>
                                    <div class="image-overlay">
                                        <div class="overlay-actions">
                                            <button class="icon-btn"
                                                @click.stop="openEdit('image_edit', { img, index })">
                                                <el-icon>
                                                    <Edit />
                                                </el-icon>
                                            </button>
                                            <button class="icon-btn delete" @click.stop="removeImage(index)">
                                                <el-icon>
                                                    <Delete />
                                                </el-icon>
                                            </button>
                                        </div>
                                    </div>
                                </div>
                                <div class="image-meta">
                                    <div class="meta-item">
                                        <span class="meta-label">类型</span>
                                        <span class="meta-value">{{ getImageTypeLabel(img.imageType) }}</span>
                                    </div>
                                    <div class="meta-item">
                                        <span class="meta-label">排序</span>
                                        <span class="meta-value">{{ img.sortOrder }}</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- 数据看板 -->
                    <div class="dashboard-section" v-else-if="currentSection === 'dashboard'">
                        <div class="section-header">
                            <div class="section-title">
                                <span class="section-category">ANALYTICS</span>
                                <h1>数据看板</h1>
                                <p class="section-subtitle">实时运营数据与趋势分析</p>
                            </div>
                            <div class="dashboard-actions">
                                <el-select v-model="timeRange" placeholder="选择时间范围" style="width: 140px;"
                                    @change="loadDashboardData">
                                    <el-option label="今日" value="today" />
                                    <el-option label="近7天" value="7d" />
                                    <el-option label="近30天" value="30d" />
                                </el-select>
                                <el-button type="primary" text @click="refreshDashboard">
                                    <el-icon>
                                        <Refresh />
                                    </el-icon>
                                    刷新
                                </el-button>
                            </div>
                        </div>

                        <!-- 数据概览卡片 -->
                        <div class="stats-grid">
                            <div class="stat-card revenue">
                                <div class="stat-icon">
                                    <el-icon :size="24" color="#D4AF37">
                                        <Money />
                                    </el-icon>
                                </div>
                                <div class="stat-content">
                                    <div class="stat-value">￥{{ formatNumber(dashboardData.todayRevenue || 0) }}</div>
                                    <div class="stat-label">今日营收</div>
                                    <div class="stat-change" :class="{
                                        positive: (dashboardData.todayRevenueChange || 0) > 0,
                                        negative: (dashboardData.todayRevenueChange || 0) < 0
                                    }">
                                        <el-icon v-if="(dashboardData.todayRevenueChange || 0) > 0">
                                            <ArrowUp />
                                        </el-icon>
                                        <el-icon v-else-if="(dashboardData.todayRevenueChange || 0) < 0">
                                            <ArrowDown />
                                        </el-icon>
                                        <span v-if="dashboardData.todayRevenueChange !== undefined">
                                            {{ Math.abs(dashboardData.todayRevenueChange) }}%
                                        </span>
                                    </div>
                                </div>
                            </div>

                            <div class="stat-card orders">
                                <div class="stat-icon">
                                    <el-icon :size="24" color="#27AE60">
                                        <DocumentChecked />
                                    </el-icon>
                                </div>
                                <div class="stat-content">
                                    <div class="stat-value">{{ dashboardData.todayOrderCount || 0 }}</div>
                                    <div class="stat-label">今日订单</div>
                                    <div class="stat-trend">
                                        <span>待支付: {{ dashboardData.pendingPayCount || 0 }}单</span>
                                    </div>
                                </div>
                            </div>

                            <div class="stat-card occupancy">
                                <div class="stat-icon">
                                    <el-icon :size="24" color="#3498DB">
                                        <House />
                                    </el-icon>
                                </div>
                                <div class="stat-content">
                                    <div class="stat-value">{{ reviewStats.avgScore || 0 }}</div>
                                    <div class="stat-label">平均评分</div>
                                    <div class="stat-progress">
                                        <div class="progress-bar">
                                            <div class="progress-fill"
                                                :style="{ width: `${(reviewStats.avgScore || 0) * 20}%` }">
                                            </div>
                                        </div>
                                        <span class="progress-text">共{{ reviewStats.reviewCount || 0 }}条评价</span>
                                    </div>
                                </div>
                            </div>

                            <div class="stat-card avg-price">
                                <div class="stat-icon">
                                    <el-icon :size="24" color="#9B59B6">
                                        <Coin />
                                    </el-icon>
                                </div>
                                <div class="stat-content">
                                    <div class="stat-value">{{ calculateTotalRooms() }}</div>
                                    <div class="stat-label">可用房间</div>
                                    <div class="stat-compare">
                                        <span>已锁定: {{ calculateLockedRooms() }}间</span>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- 图表区域 -->
                        <div class="charts-container">
                            <!-- 营收趋势图表 -->
                            <div class="chart-card">
                                <div class="chart-header">
                                    <h3>近7天营收趋势</h3>
                                    <div class="chart-actions">
                                        <span class="chart-period">近7天营收</span>
                                    </div>
                                </div>
                                <div class="chart-wrapper">
                                    <div ref="revenueChart" class="chart-area" style="width: 100%; height: 320px;">
                                    </div>
                                </div>
                            </div>

                            <!-- 房型分布图表 -->
                            <div class="chart-card">
                                <div class="chart-header">
                                    <h3>房型库存分布</h3>
                                    <div class="chart-actions">
                                        <span class="chart-period">房间数量占比</span>
                                    </div>
                                </div>
                                <div class="chart-wrapper">
                                    <div ref="roomTypeChart" class="chart-area" style="width: 100%; height: 320px;">
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- 评价分布 -->
                        <div class="data-table-section" v-if="reviewStats.reviewCount > 0">
                            <div class="table-header">
                                <h3>评价分布</h3>
                            </div>
                            <div class="review-distribution">
                                <div class="review-item" v-for="star in [5, 4, 3, 2, 1]" :key="star">
                                    <div class="review-star">
                                        <el-rate :model-value="star" disabled class="custom-rate" />
                                        <span class="star-text">{{ star }}星</span>
                                    </div>
                                    <div class="review-bar">
                                        <div class="bar-bg">
                                            <div class="bar-fill" :style="{
                                                width: `${getStarCount(star) / reviewStats.reviewCount * 100}%`
                                            }"></div>
                                        </div>
                                        <span class="review-count">{{ getStarCount(star) }}</span>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- 房型详细数据 -->
                        <div class="data-table-section">
                            <div class="table-header">
                                <h3>房型运营数据</h3>
                            </div>
                            <el-table :data="roomStats" class="dashboard-table" stripe>
                                <el-table-column prop="roomTypeName" label="房型" width="180" />
                                <el-table-column prop="currentPrice" label="当前价格" width="120" align="right">
                                    <template #default="{ row }">
                                        ￥{{ formatNumber(row.currentPrice) }}
                                    </template>
                                </el-table-column>
                                <el-table-column prop="availableQuantity" label="可售数量" width="120" align="center" />
                                <el-table-column prop="lockedQuantity" label="锁定数量" width="120" align="center" />
                                <el-table-column prop="totalQuantity" label="总数量" width="120" align="center" />
                                <el-table-column label="可售率" width="120" align="center">
                                    <template #default="{ row }">
                                        <el-progress
                                            :percentage="Math.round((row.availableQuantity / row.totalQuantity) * 100)"
                                            :color="getProgressColor(row.availableQuantity / row.totalQuantity)"
                                            :show-text="false" />
                                        <span class="progress-text">{{ Math.round((row.availableQuantity /
                                            row.totalQuantity) * 100) }}%</span>
                                    </template>
                                </el-table-column>
                            </el-table>
                        </div>
                    </div>
                </div>
            </main>

            <!-- 编辑抽屉 -->
            <el-drawer v-model="drawerVisible" :title="editTitle" size="480px" custom-class="orca-drawer"
                destroy-on-close>
                <div class="drawer-content">
                    <el-form :model="editBuffer" label-position="top" class="orca-form" :key="editMode">
                        <!-- 图片编辑 -->
                        <template v-if="editMode === 'image_edit' || editMode === 'image_add'">
                            <el-form-item label="图片预览" class="image-preview-item">
                                <div class="image-upload-area" @click="triggerFileUpload">
                                    <div v-if="editBuffer.imageUrl" class="preview-container">
                                        <img :src="editBuffer.imageUrl" class="preview-image" />
                                        <div class="preview-overlay">
                                            <el-icon>
                                                <Upload />
                                            </el-icon>
                                            <span>重新上传</span>
                                        </div>
                                    </div>
                                    <div v-else class="upload-placeholder">
                                        <el-icon>
                                            <Upload />
                                        </el-icon>
                                        <span>点击上传图片</span>
                                        <p class="upload-tip">支持 JPG、PNG 格式，建议尺寸 1200x800</p>
                                    </div>
                                    <input ref="fileInput" type="file" accept="image/*" style="display: none"
                                        @change="handleFileUpload" />
                                </div>
                            </el-form-item>
                            <div class="form-row">
                                <el-form-item label="图片类型" class="half">
                                    <el-select v-model="editBuffer.imageType" style="width: 100%">
                                        <el-option :value="1" label="外观展示" />
                                        <el-option :value="2" label="室内环境" />
                                        <el-option :value="3" label="设施设备" />
                                        <el-option :value="4" label="周边景观" />
                                    </el-select>
                                </el-form-item>
                                <el-form-item label="排序权重" class="half">
                                    <el-input-number v-model="editBuffer.sortOrder" :min="0" :max="999"
                                        controls-position="right" style="width: 100%" />
                                </el-form-item>
                            </div>
                            <el-form-item label="图片链接" v-if="editBuffer.imageUrl">
                                <el-input v-model="editBuffer.imageUrl" placeholder="图片链接地址" readonly>
                                    <template #append>
                                        <el-button @click="copyImageUrl">复制</el-button>
                                    </template>
                                </el-input>
                            </el-form-item>
                        </template>

                        <!-- 酒店信息编辑 -->
                        <template v-if="editMode === 'hotel'">
                            <el-form-item label="酒店品牌名称">
                                <el-input v-model="editBuffer.name" placeholder="请输入酒店品牌全称" size="large" />
                            </el-form-item>
                            <el-form-item label="酒店星级">
                                <div class="star-rating-editor">
                                    <el-rate v-model="editBuffer.starLevel" :colors="['#D4AF37', '#D4AF37', '#D4AF37']"
                                        :max="5" show-score />
                                </div>
                            </el-form-item>
                            <el-form-item label="酒店状态">
                                <el-switch v-model="editBuffer.status" :active-value="1" :inactive-value="0"
                                    active-text="上架" inactive-text="下架" />
                            </el-form-item>
                            <el-form-item label="联系电话">
                                <el-input v-model="editBuffer.phone" placeholder="请输入联系电话" />
                            </el-form-item>
                            <el-form-item label="商圈名称">
                                <el-input v-model="editBuffer.businessDistrictName" placeholder="请输入商圈名称" />
                            </el-form-item>
                            <el-form-item label="装修时间">
                                <el-date-picker v-model="editBuffer.renovationTime" type="datetime" placeholder="选择装修时间"
                                    style="width: 100%" format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DDTHH:mm:ss" />
                            </el-form-item>
                            <el-form-item label="品牌描述">
                                <el-input v-model="editBuffer.description" type="textarea" :rows="4"
                                    placeholder="请输入品牌故事和特色描述" resize="none" />
                            </el-form-item>

                            <el-form-item label="品牌标签">
                                <div class="tags-editor">
                                    <el-tag v-for="(tag, index) in editBuffer.tags" :key="index" closable
                                        class="edit-tag" @close="removeTag(index)">
                                        {{ tag.tagName }}
                                    </el-tag>
                                    <el-input v-if="inputVisible" ref="tagInputRef" v-model="inputValue"
                                        class="input-new-tag" size="small" @keyup.enter="addTag" @blur="addTag" />
                                    <el-button v-else class="button-new-tag" size="small" @click="showInput">
                                        + 新标签
                                    </el-button>
                                </div>
                            </el-form-item>
                        </template>

                        <!-- 地址编辑 -->
                        <template v-if="editMode === 'address'">
                            <div class="form-row">
                                <el-form-item label="省份" class="half">
                                    <el-select v-model="editBuffer.address.province" placeholder="请选择省份"
                                        style="width: 100%">
                                        <el-option label="上海市" value="上海市" />
                                        <el-option label="北京市" value="北京市" />
                                        <el-option label="广东省" value="广东省" />
                                    </el-select>
                                </el-form-item>
                                <el-form-item label="城市" class="half">
                                    <el-select v-model="editBuffer.address.city" placeholder="请选择城市"
                                        style="width: 100%">
                                        <el-option label="上海市" value="上海市" />
                                    </el-select>
                                </el-form-item>
                            </div>
                            <el-form-item label="区域">
                                <el-select v-model="editBuffer.address.district" placeholder="请选择区域"
                                    style="width: 100%">
                                    <el-option label="黄浦区" value="黄浦区" />
                                    <el-option label="徐汇区" value="徐汇区" />
                                    <el-option label="浦东新区" value="浦东新区" />
                                </el-select>
                            </el-form-item>
                            <el-form-item label="详细地址">
                                <el-input v-model="editBuffer.address.detail" placeholder="请输入详细地址" />
                            </el-form-item>
                            <div class="form-row">
                                <el-form-item label="经度" class="half">
                                    <el-input v-model="editBuffer.longitude" placeholder="请输入经度" />
                                </el-form-item>
                                <el-form-item label="纬度" class="half">
                                    <el-input v-model="editBuffer.latitude" placeholder="请输入纬度" />
                                </el-form-item>
                            </div>
                        </template>

                        <!-- 政策编辑 -->
                        <template v-if="editMode === 'policy'">
                            <div class="policy-editor">
                                <div v-for="(policy, index) in editBuffer.policies" :key="index"
                                    class="policy-edit-item">
                                    <div class="policy-edit-header">
                                        <el-form-item label="政策名称" style="flex: 1">
                                            <el-input v-model="policy.policyName" placeholder="例如：入住政策" />
                                        </el-form-item>
                                        <el-button type="danger" text @click="removePolicy(index)"
                                            class="remove-policy-btn">
                                            <el-icon>
                                                <Delete />
                                            </el-icon>
                                        </el-button>
                                    </div>
                                    <el-form-item label="政策内容">
                                        <el-input v-model="policy.policyContent" type="textarea" :rows="3"
                                            placeholder="请输入政策详细内容" />
                                    </el-form-item>
                                </div>
                                <el-button type="primary" plain @click="addPolicy" class="add-policy-btn">
                                    <el-icon>
                                        <Plus />
                                    </el-icon>
                                    <span>添加新政策</span>
                                </el-button>
                            </div>
                        </template>

                        <!-- 设施编辑 -->
                        <template v-if="editMode === 'facility'">
                            <el-form-item label="现有设施">
                                <div class="facility-edit-list">
                                    <div v-for="(facility, index) in editBuffer.facilities" :key="index"
                                        class="facility-edit-item">
                                        <el-icon>
                                            <CircleCheck />
                                        </el-icon>
                                        <span>{{ facility.facilityName }}</span>
                                        <el-button type="danger" text size="small" @click="removeFacility(index)">
                                            <el-icon>
                                                <Delete />
                                            </el-icon>
                                        </el-button>
                                    </div>
                                </div>
                            </el-form-item>
                            <el-form-item label="添加新设施">
                                <div class="facility-add">
                                    <el-input v-model="newFacility.facilityName" placeholder="输入设施名称"
                                        style="margin-bottom: 10px;"></el-input>
                                    <el-input v-model="newFacility.facilityDes" placeholder="输入设施介绍"></el-input>
                                    <div class="facility-suggestions">
                                        <span v-for="suggestion in facilitySuggestions" :key="suggestion"
                                            class="suggestion-tag" @click="addSuggestion(suggestion)">
                                            {{ suggestion }}
                                        </span>
                                    </div>
                                    <el-button type="primary" @click="addFacility"
                                        style="margin-top: 10px; width: 100%;">
                                        添加设施
                                    </el-button>
                                </div>
                            </el-form-item>
                        </template>

                        <!-- 房型编辑 -->
                        <template v-if="editMode === 'room'">
                            <el-form-item label="房型名称" required>
                                <el-input v-model="editBuffer.name" placeholder="请输入房型名称" size="large" />
                            </el-form-item>

                            <el-form-item label="房型描述">
                                <el-input v-model="editBuffer.description" type="textarea" :rows="3"
                                    placeholder="请输入房型特色描述" resize="none" />
                            </el-form-item>

                            <div class="form-row">
                                <el-form-item label="床型" class="half">
                                    <el-select v-model="editBuffer.bedType" placeholder="请选择床型" style="width: 100%">
                                        <el-option label="2.0m超大床" value="2.0m超大床" />
                                        <el-option label="2.0m大床" value="2.0m大床" />
                                        <el-option label="1.8m大床" value="1.8m大床" />
                                        <el-option label="1.5m大床" value="1.5m大床" />
                                        <el-option label="1.2m双床" value="1.2m双床" />
                                        <el-option label="1.1m双床" value="1.1m双床" />
                                        <el-option label="特大床 2.2m" value="2.2m特大床" />
                                        <el-option label="加床" value="加床" />
                                    </el-select>
                                </el-form-item>

                                <el-form-item label="容纳人数" class="half">
                                    <el-input-number v-model="editBuffer.maxGuestCount" :min="1" :max="6"
                                        controls-position="right" style="width: 100%" />
                                </el-form-item>
                            </div>

                            <div class="form-row">
                                <el-form-item label="房间面积 (m²)" class="half">
                                    <el-input-number v-model="editBuffer.roomArea" :min="15" :max="200" :precision="1"
                                        controls-position="right" style="width: 100%" />
                                </el-form-item>

                                <el-form-item label="房间数量" class="half">
                                    <el-input-number v-model="editBuffer.totalQuantity" :min="1" :max="999"
                                        controls-position="right" style="width: 100%" />
                                </el-form-item>
                            </div>

                            <el-form-item label="基础价格">
                                <div class="price-input">
                                    <span class="price-prefix">￥</span>
                                    <el-input-number v-model="editBuffer.price" :min="1" :max="99999" :precision="0"
                                        controls-position="right" style="width: 100%" />
                                </div>

                            </el-form-item>

                            <el-form-item label="房型状态">
                                <el-switch v-model="editBuffer.status" :active-value="1" :inactive-value="0"
                                    active-text="可售" inactive-text="停售" />
                            </el-form-item>
                        </template>
                    </el-form>
                </div>
                <template #footer>
                    <div class="drawer-footer">
                        <button class="orca-btn ghost" @click="drawerVisible = false">
                            取消
                        </button>
                        <button class="orca-btn primary" @click="saveChanges">
                            <span v-if="editMode === 'image_add'">添加图片</span>
                            <span v-else>保存更改</span>
                        </button>
                    </div>
                </template>
            </el-drawer>
        </template>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch, onBeforeUnmount } from 'vue'
import {
    OfficeBuilding,
    House,
    Picture,
    CircleCheck,
    Delete,
    Edit,
    Location,
    Document,
    Service,
    Collection,
    Plus,
    Upload,
    User,
    Expand,
    Money,
    Coin,
    Refresh,
    DocumentChecked,
    ArrowUp,
    ArrowDown,
    LocationInformation
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

// API
import { hotelForManagerService, updateTagsService, updatePolicyService, updateFacilityService, updateHotelInfoService, updateAddressService, hotelDashBoardService } from '@/api/hotel.js'
import { updateRoomtypeService, saveRoomTypeService } from '@/api/room.js'

// 状态
const currentSection = ref('hotel')
const drawerVisible = ref(false)
const editMode = ref('hotel')
const editBuffer = ref({})
const editIndex = ref(-1)
const isLoading = ref(true)

// 数据看板
const timeRange = ref('today')
const dashboardData = ref({
    todayRevenue: 0,
    todayOrderCount: 0,
    pendingPayCount: 0,
    lastSevenDaysRevenue: [],
    todayRevenueChange: 0
})

const roomStats = ref([])
const reviewStats = ref({
    avgScore: 0,
    reviewCount: 0,
    fiveStarCount: 0,
    fourStarCount: 0,
    threeStarCount: 0,
    twoStarCount: 0,
    oneStarCount: 0
})

// ECharts
const revenueChart = ref(null)
const roomTypeChart = ref(null)
let revenueChartInstance = null
let roomTypeChartInstance = null

const newFacility = ref({
    facilityName: '',
    facilityDes: ''
})
const inputVisible = ref(false)
const inputValue = ref('')
const tagInputRef = ref()
const fileInput = ref()

// 菜单项
const menuItems = [
    { id: 'hotel', label: '核心资产', icon: OfficeBuilding },
    { id: 'room', label: '房型运营', icon: House },
    { id: 'gallery', label: '视觉资产', icon: Picture },
    { id: 'dashboard', label: '数据看板', icon: Document }
]

// 酒店信息
const hotelInfo = ref({
    id: 1,
    name: '',
    description: '',
    starLevel: 0,
    status: 1,
    phone: '',
    lowestPrice: 0,
    businessDistrictName: '',
    longitude: 0,
    latitude: 0,
    address: {},
    tags: [],
    facilities: [],
    policies: [],
    images: [],
    roomTypes: []
})

const facilitySuggestions = [
    '无线网络', '停车场', '游泳池', '健身房', '餐厅', '酒吧',
    '水疗中心', '会议室', '商务中心', '洗衣服务', '机场接送'
]

// 计算属性
const editTitle = computed(() => {
    const map = {
        hotel: '编辑酒店信息',
        address: '编辑地理位置',
        room: '编辑房型信息',
        facility: '管理配套设施',
        policy: '编辑经营政策',
        image_edit: '编辑图片信息',
        image_add: '上传新图片'
    }
    return map[editMode.value]
})

// 工具函数
const getImageTypeLabel = (type) => {
    const map = { 1: '外观展示', 2: '室内环境', 3: '设施设备', 4: '周边景观' }
    return map[type] || '其他'
}

const formatNumber = (num) => {
    if (typeof num !== 'number') return '0'
    return num.toLocaleString('zh-CN', { minimumFractionDigits: 0, maximumFractionDigits: 2 })
}

const calculateTotalRooms = () => {
    return roomStats.value.reduce((sum, room) => sum + room.availableQuantity, 0)
}

const calculateLockedRooms = () => {
    return roomStats.value.reduce((sum, room) => sum + room.lockedQuantity, 0)
}

const getProgressColor = (ratio) => {
    if (ratio >= 0.5) return '#27AE60'
    if (ratio >= 0.3) return '#F39C12'
    return '#E74C3C'
}

// 添加一个标志来跟踪图表是否已初始化
const chartsInitialized = ref(false)

// =============== 图表相关方法 ===============

// 计算属性：格式化星级数据
const formattedStarData = computed(() => {
    const stars = [5, 4, 3, 2, 1]
    return stars.map(star => {
        const key = {
            5: 'fiveStarCount',
            4: 'fourStarCount',
            3: 'threeStarCount',
            2: 'twoStarCount',
            1: 'oneStarCount'
        }[star]

        return {
            star,
            count: reviewStats.value[key] || 0,
            percentage: reviewStats.value.reviewCount > 0
                ? (reviewStats.value[key] || 0) / reviewStats.value.reviewCount * 100
                : 0
        }
    })
})

// 辅助方法：根据星级获取对应的数量
const getStarCount = (star) => {
    const starMap = {
        5: 'fiveStarCount',
        4: 'fourStarCount',
        3: 'threeStarCount',
        2: 'twoStarCount',
        1: 'oneStarCount'
    }
    const key = starMap[star]
    return reviewStats.value[key] || 0
}
const initRevenueChart = () => {
    if (!revenueChart.value) {
        console.error('营收图表容器不存在')
        return
    }

    if (revenueChartInstance) {
        revenueChartInstance.dispose()
    }

    try {
        revenueChartInstance = echarts.init(revenueChart.value)
        const lastSevenDaysRevenue = dashboardData.value.lastSevenDaysRevenue || []

        // 创建日期到金额的映射
        const revenueMap = {}
        lastSevenDaysRevenue.forEach(item => {
            // 处理日期格式
            let dateStr = item.date
            if (dateStr.includes('T')) {
                dateStr = dateStr.split('T')[0]
            }
            revenueMap[dateStr] = item.amount
        })

        // 生成最近7天的日期
        const dates = []
        const amounts = []
        const today = new Date()

        for (let i = 6; i >= 0; i--) {
            const date = new Date(today)
            date.setDate(date.getDate() - i)

            // 使用本地时间生成日期字符串
            const dateStr = `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`
            const displayDate = `${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`

            dates.push(displayDate)
            amounts.push(revenueMap[dateStr] || 0)
        }

        const option = {
            backgroundColor: 'transparent',
            color: ['#D4AF37'],
            tooltip: {
                trigger: 'axis',
                backgroundColor: 'rgba(255, 255, 255, 0.95)',
                borderColor: '#D4AF37',
                borderWidth: 1,
                textStyle: { color: '#333' },
                formatter: (params) => {
                    let result = `<div style="font-weight: bold; margin-bottom: 5px;">${params[0].axisValue}</div>`
                    params.forEach(item => {
                        result += `<div>${item.marker} ${item.seriesName}: <span style="font-weight: bold; color: #D4AF37;">￥${formatNumber(item.value)}</span></div>`
                    })
                    return result
                }
            },
            grid: {
                left: '3%',
                right: '4%',
                bottom: '3%',
                top: '10%',
                containLabel: true
            },
            xAxis: {
                type: 'category',
                boundaryGap: false,
                data: dates,
                axisLine: { lineStyle: { color: 'rgba(212, 175, 55, 0.3)' } },
                axisLabel: { color: '#666' }
            },
            yAxis: {
                type: 'value',
                axisLine: { show: false },
                axisTick: { show: false },
                splitLine: { lineStyle: { color: 'rgba(212, 175, 55, 0.1)', type: 'dashed' } },
                axisLabel: { color: '#666', formatter: '￥{value}' }
            },
            series: [{
                name: '日营收',
                type: 'line',
                smooth: true,
                symbol: 'circle',
                symbolSize: 8,
                lineStyle: { width: 3, color: '#D4AF37' },
                itemStyle: { color: '#D4AF37', borderColor: '#fff', borderWidth: 2 },
                areaStyle: {
                    color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                        { offset: 0, color: 'rgba(212, 175, 55, 0.3)' },
                        { offset: 1, color: 'rgba(212, 175, 55, 0.05)' }
                    ])
                },
                data: amounts
            }]
        }

        revenueChartInstance.setOption(option)

        // 添加窗口大小变化监听
        const handleResize = () => {
            if (revenueChartInstance) {
                revenueChartInstance.resize()
            }
        }
        window.addEventListener('resize', handleResize)

        // 在组件卸载时移除监听器
        onBeforeUnmount(() => {
            window.removeEventListener('resize', handleResize)
        })

    } catch (error) {
        console.error('初始化营收图表失败:', error)
    }
}

const initRoomTypeChart = () => {
    if (!roomTypeChart.value) {
        console.error('房型图表容器不存在')
        return
    }

    if (roomTypeChartInstance) {
        roomTypeChartInstance.dispose()
    }

    try {
        roomTypeChartInstance = echarts.init(roomTypeChart.value)

        const roomTypeData = roomStats.value.length > 0
            ? roomStats.value.map(room => ({
                name: room.roomTypeName,
                value: room.totalQuantity
            }))
            : [{ name: '商务大床房', value: 30 }, { name: '商务双床房', value: 25 }]

        const option = {
            backgroundColor: 'transparent',
            color: ['#D4AF37', '#27AE60', '#3498DB', '#9B59B6', '#E74C3C', '#F39C12'],
            tooltip: {
                trigger: 'item',
                backgroundColor: 'rgba(255, 255, 255, 0.95)',
                borderColor: '#D4AF37',
                borderWidth: 1,
                textStyle: { color: '#333' },
                formatter: (params) => {
                    const room = roomStats.value.find(r => r.roomTypeName === params.name)
                    if (room) {
                        return `${params.name}<br/>总数量: ${room.totalQuantity}<br/>可售: ${room.availableQuantity}<br/>锁定: ${room.lockedQuantity}<br/>占比: ${params.percent}%`
                    }
                    return `${params.name}: ${params.value}间 (${params.percent}%)`
                }
            },
            legend: {
                type: 'scroll',
                orient: 'vertical',
                right: 10,
                top: 'center',
                textStyle: { color: '#666' }
            },
            series: [{
                name: '房型分布',
                type: 'pie',
                radius: ['40%', '70%'],
                center: ['35%', '50%'],
                avoidLabelOverlap: false,
                label: { show: false, position: 'center' },
                emphasis: {
                    label: {
                        show: true,
                        fontSize: '14',
                        fontWeight: 'bold',
                        formatter: '{b}\n{c}间'
                    }
                },
                labelLine: { show: false },
                data: roomTypeData
            }]
        }

        roomTypeChartInstance.setOption(option)

        // 添加窗口大小变化监听
        const handleResize = () => {
            if (roomTypeChartInstance) {
                roomTypeChartInstance.resize()
            }
        }
        window.addEventListener('resize', handleResize)

        // 在组件卸载时移除监听器
        onBeforeUnmount(() => {
            window.removeEventListener('resize', handleResize)
        })

    } catch (error) {
        console.error('初始化房型图表失败:', error)
    }
}

// 初始化所有图表
const initAllCharts = () => {
    if (currentSection.value === 'dashboard') {
        // 使用 setTimeout 确保 DOM 完全渲染
        setTimeout(() => {
            initRevenueChart()
            initRoomTypeChart()
            chartsInitialized.value = true
        }, 100)
    }
}


// =============== 业务逻辑方法 ===============
const loadDashboardData = async () => {
    try {
        const result = await hotelDashBoardService()
        console.log("酒店数据板：", result.data)

        if (result.code === 200 && result.data) {
            const data = result.data

            if (data.orderStats) {
                dashboardData.value.todayRevenue = data.orderStats.todayRevenue || 0
                dashboardData.value.todayOrderCount = data.orderStats.todayOrderCount || 0
                dashboardData.value.pendingPayCount = data.orderStats.pendingPayCount || 0
                dashboardData.value.lastSevenDaysRevenue = data.orderStats.lastSevenDaysRevenue || []
            }

            if (data.roomStats) {
                roomStats.value = data.roomStats.map(room => ({
                    ...room,
                    availableQuantity: room.availableQuantity || 0,
                    lockedQuantity: room.lockedQuantity || 0,
                    totalQuantity: room.totalQuantity || 0
                }))
            }

            if (data.reviewStats) {
                reviewStats.value = {
                    avgScore: data.reviewStats.avgScore || 0,
                    reviewCount: data.reviewStats.reviewCount || 0,
                    fiveStarCount: data.reviewStats.fiveStarCount || 0,
                    fourStarCount: data.reviewStats.fourStarCount || 0,
                    threeStarCount: data.reviewStats.threeStarCount || 0,
                    twoStarCount: data.reviewStats.twoStarCount || 0,
                    oneStarCount: data.reviewStats.oneStarCount || 0
                }
            }

            dashboardData.value.todayRevenueChange = 12.5

            // 数据加载完成后初始化图表
            nextTick(() => {
                initAllCharts()
            })

            ElMessage.success('数据已更新')
        }
    } catch (error) {
        console.error('加载仪表盘数据失败:', error)
        ElMessage.error('加载数据失败')
    }
}

const refreshDashboard = () => {
    loadDashboardData()
}

// 编辑相关
const openEdit = async (mode, data = null) => {
    editMode.value = mode

    if (mode === 'image_edit') {
        editBuffer.value = { ...data.img }
        editIndex.value = data.index
    } else if (mode === 'image_add') {
        editBuffer.value = { imageUrl: '', imageType: 1, sortOrder: hotelInfo.value.images.length }
    } else if (mode === 'room') {
        editBuffer.value = data || {
            id: -1,
            name: '新房间',
            description: '',
            bedType: '2.0m大床',
            roomArea: 35,
            price: 1000,
            status: 1,
            maxGuestCount: 2,
            totalQuantity: 1
        }
    } else {
        editBuffer.value = {
            ...hotelInfo.value,
            address: hotelInfo.value.address ? { ...hotelInfo.value.address } : {},
            tags: [...(hotelInfo.value.tags || [])],
            facilities: [...(hotelInfo.value.facilities || [])],
            policies: [...(hotelInfo.value.policies || [])]
        }
    }

    drawerVisible.value = true
}

const addNewRoom = () => {
    openEdit('room', {
        id: -1,
        name: '新房间',
        description: '',
        bedType: '2.0m大床',
        roomArea: 35,
        price: 1000,
        status: 1,
        maxGuestCount: 2,
        totalQuantity: 1
    })
}

const showInput = () => {
    inputVisible.value = true
    nextTick(() => {
        tagInputRef.value?.focus()
    })
}

const addTag = async () => {
    if (inputValue.value) {
        if (!editBuffer.value.tags) editBuffer.value.tags = []
        editBuffer.value.tags.push({ tagName: inputValue.value })

        try {
            const res = await updateTagsService(editBuffer.value.tags)
            if (res.code === 200) {
                ElMessage.success("更新成功！")
                hotelInfo.value.tags = [...editBuffer.value.tags]
            }
        } catch (error) {
            console.error("更新标签失败:", error)
            ElMessage.error("更新失败")
        }

        inputValue.value = ''
        inputVisible.value = false
    }
}

const removeTag = async (index) => {
    editBuffer.value.tags.splice(index, 1)
    try {
        const res = await updateTagsService(editBuffer.value.tags)
        if (res.code === 200) {
            ElMessage.success("更新成功！")
            hotelInfo.value.tags = [...editBuffer.value.tags]
        }
    } catch (error) {
        console.error("更新标签失败:", error)
        ElMessage.error("更新失败")
    }
}

const addFacility = async () => {
    if (newFacility.value.facilityName && newFacility.value.facilityDes) {
        if (!editBuffer.value.facilities) editBuffer.value.facilities = []
        editBuffer.value.facilities.push({
            facilityName: newFacility.value.facilityName.trim(),
            facilityDes: newFacility.value.facilityDes.trim()
        })

        try {
            const res = await updateFacilityService(editBuffer.value.facilities)
            if (res.code === 200) {
                ElMessage.success("设施添加成功！")
                hotelInfo.value.facilities = [...editBuffer.value.facilities]
                newFacility.value.facilityName = ''
                newFacility.value.facilityDes = ''
            }
        } catch (error) {
            console.error("添加设施失败:", error)
            ElMessage.error("添加失败")
        }
    } else {
        ElMessage.warning("请填写设施名称和介绍")
    }
}

const addSuggestion = (suggestion) => {
    if (!editBuffer.value.facilities?.some(f => f.facilityName === suggestion)) {
        newFacility.value.facilityName = suggestion
        newFacility.value.facilityDes = '设施介绍'
    }
}

const removeFacility = async (index) => {
    editBuffer.value.facilities.splice(index, 1)
    try {
        const res = await updateFacilityService(editBuffer.value.facilities)
        if (res.code === 200) {
            ElMessage.success("设施删除成功！")
            hotelInfo.value.facilities = [...editBuffer.value.facilities]
        }
    } catch (error) {
        console.error("删除设施失败:", error)
        ElMessage.error("删除失败")
    }
}

const addPolicy = () => {
    if (!editBuffer.value.policies) editBuffer.value.policies = []
    editBuffer.value.policies.push({ policyName: '', policyContent: '' })
}

const removePolicy = async (index) => {
    editBuffer.value.policies.splice(index, 1)
    try {
        const res = await updatePolicyService(editBuffer.value.policies)
        if (res.code === 200) {
            ElMessage.success("政策删除成功！")
            hotelInfo.value.policies = [...editBuffer.value.policies]
        }
    } catch (error) {
        console.error("删除政策失败:", error)
        ElMessage.error("删除失败")
    }
}

const triggerFileUpload = () => {
    fileInput.value?.click()
}

const handleFileUpload = (event) => {
    const file = event.target.files[0]
    if (file) {
        const reader = new FileReader()
        reader.onload = (e) => {
            editBuffer.value.imageUrl = e.target.result
        }
        reader.readAsDataURL(file)
    }
}

const copyImageUrl = async () => {
    try {
        await navigator.clipboard.writeText(editBuffer.value.imageUrl)
        ElMessage.success('图片链接已复制')
    } catch (err) {
        ElMessage.error('复制失败')
    }
}

const removeImage = async (index) => {
    try {
        await ElMessageBox.confirm(
            '确定要删除这张图片吗？',
            '删除确认',
            { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
        )
        hotelInfo.value.images.splice(index, 1)
        ElMessage.success('图片已删除')
    } catch {
        // 用户取消
    }
}

const updateRoomStatus = (room) => {
    ElMessage.success(`房型 "${room.name}" 已${room.status === 1 ? '上架' : '下架'}`)
}

const saveChanges = async () => {
    try {
        switch (editMode.value) {
            case 'image_add':
                hotelInfo.value.images.push({ ...editBuffer.value })
                ElMessage.success('图片添加成功')
                break

            case 'image_edit':
                hotelInfo.value.images[editIndex.value] = { ...editBuffer.value }
                ElMessage.success('图片更新成功')
                break

            case 'room':
                await saveRoomChanges()
                break

            case 'hotel':
                await updateHotelInfo()
                break

            case 'policy':
                await updatePolicyInfo()
                break

            case 'facility':
                await updateFacilityInfo()
                break

            case 'address':
                await updateAddressInfo()
                break
        }

        drawerVisible.value = false
    } catch (error) {
        console.error('保存失败:', error)
        ElMessage.error('保存失败')
    }
}

const saveRoomChanges = async () => {
    const roomData = {
        id: editBuffer.value.id,
        name: editBuffer.value.name,
        description: editBuffer.value.description,
        bedType: editBuffer.value.bedType,
        roomArea: editBuffer.value.roomArea,
        price: editBuffer.value.price,
        status: editBuffer.value.status,
        maxGuestCount: editBuffer.value.maxGuestCount,
        totalQuantity: editBuffer.value.totalQuantity
    }

    if (editBuffer.value.id === -1) {
        roomData.id = Date.now()
        hotelInfo.value.roomTypes.push(roomData)
        const result = await saveRoomTypeService(roomData)
        if (result.code === 200) {
            ElMessage.success('房型添加成功')
        }
    } else {
        const res = await updateRoomtypeService(roomData)
        if (res.code === 200) {
            const idx = hotelInfo.value.roomTypes.findIndex(r => r.id === editBuffer.value.id)
            if (idx !== -1) {
                hotelInfo.value.roomTypes[idx] = { ...roomData }
                ElMessage.success('房型更新成功')
            }
        }
    }
}

const updateHotelInfo = async () => {
    const basicInfo = {
        name: editBuffer.value.name,
        description: editBuffer.value.description,
        starLevel: editBuffer.value.starLevel,
        businessDistrictName: editBuffer.value.businessDistrictName,
        status: editBuffer.value.status,
        phone: editBuffer.value.phone,
        renovationTime: editBuffer.value.renovationTime
    }

    const res = await updateHotelInfoService(basicInfo)
    if (res.code === 200) {
        Object.assign(hotelInfo.value, basicInfo)
        ElMessage.success('酒店信息更新成功')
    }
}

const updatePolicyInfo = async () => {
    const res = await updatePolicyService(editBuffer.value.policies)
    if (res.code === 200) {
        hotelInfo.value.policies = [...editBuffer.value.policies]
        ElMessage.success('政策更新成功')
    }
}

const updateFacilityInfo = async () => {
    const res = await updateFacilityService(editBuffer.value.facilities)
    if (res.code === 200) {
        hotelInfo.value.facilities = [...editBuffer.value.facilities]
        ElMessage.success('设施更新成功')
    }
}

const updateAddressInfo = async () => {
    const res = await updateAddressService(editBuffer.value.address)
    if (res.code === 200) {
        hotelInfo.value.address = { ...editBuffer.value.address }
        hotelInfo.value.longitude = editBuffer.value.longitude
        hotelInfo.value.latitude = editBuffer.value.latitude
        ElMessage.success('地址更新成功')
    }
}

// 生命周期
onMounted(async () => {
    try {
        const result = await hotelForManagerService()
        if (result.data) {
            hotelInfo.value = result.data
        }

        // 确保在数据加载完成后再初始化图表
        await loadDashboardData()

    } catch (error) {
        console.error('加载数据失败:', error)
        ElMessage.error('加载酒店数据失败')
    } finally {
        setTimeout(() => {
            isLoading.value = false
        }, 500)
    }
})

// 监听页面切换
watch(currentSection, (newSection) => {
    console.log('切换到页面:', newSection)

    if (newSection === 'dashboard') {
        // 确保图表在页面切换时重新初始化
        if (chartsInitialized.value) {
            // 如果已经初始化过，重新渲染
            setTimeout(() => {
                if (revenueChartInstance) {
                    revenueChartInstance.resize()
                }
                if (roomTypeChartInstance) {
                    roomTypeChartInstance.resize()
                }
            }, 100)
        } else {
            // 第一次进入，初始化图表
            nextTick(() => {
                initAllCharts()
            })
        }
    }
})

// 清理资源
onBeforeUnmount(() => {
    if (revenueChartInstance) {
        revenueChartInstance.dispose()
        revenueChartInstance = null
    }
    if (roomTypeChartInstance) {
        roomTypeChartInstance.dispose()
        roomTypeChartInstance = null
    }
})
</script>


<style scoped>
.location-map {
    width: 100%;
    height: 200px;
    min-height: 200px;
    position: relative;
    border: 1px solid #ddd;
}


.edit-map-container {
    border-radius: 8px;
    overflow: hidden;
    border: 1px solid rgba(212, 175, 55, 0.2);
}

.map-search-container {
    margin-bottom: 16px;
}

.map-search-input {
    margin-bottom: 8px;
}

.map-coordinates {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 12px;
    padding: 8px 12px;
    background: rgba(212, 175, 55, 0.05);
    border-radius: 6px;
}

.coordinate-display {
    display: flex;
    flex-direction: column;
    gap: 4px;
    font-size: 12px;
    color: #666;
}

.map-info-window {
    padding: 8px;
}

.map-info-window h3 {
    margin: 0 0 4px 0;
    font-size: 14px;
    color: #333;
}

.map-info-window p {
    margin: 0;
    font-size: 12px;
    color: #666;
}

/* 响应式调整 */
@media (max-width: 768px) {
    .map-coordinates {
        flex-direction: column;
        align-items: stretch;
        gap: 8px;
    }
}

.review-distribution {
    background: white;
    border-radius: 12px;
    padding: 24px;
}

.review-item {
    display: flex;
    align-items: center;
    margin-bottom: 16px;
    height: 32px;
}

.review-item:last-child {
    margin-bottom: 0;
}

.review-star {
    display: flex;
    align-items: center;
    width: 120px;
    min-width: 120px;
}

.star-display {
    width: 100px;
    margin-right: 12px;
}

/* 确保星星图标显示 */
:deep(.el-rate__icon) {
    font-size: 16px !important;
    margin-right: 2px !important;
}

:deep(.el-rate) {
    display: flex !important;
    align-items: center !important;
    height: 20px !important;
}

.star-text {
    font-size: 14px;
    color: #666;
    min-width: 32px;
    white-space: nowrap;
}

.review-bar {
    display: flex;
    align-items: center;
    flex: 1;
    height: 100%;
}

.bar-bg {
    flex: 1;
    height: 8px;
    background: #f0f0f0;
    border-radius: 4px;
    overflow: hidden;
    margin-right: 12px;
}

.bar-fill {
    height: 100%;
    background: linear-gradient(90deg, #FFD700, #D4AF37);
    border-radius: 4px;
    transition: width 0.5s ease;
}

.review-count {
    font-size: 14px;
    font-weight: 600;
    color: #333;
    min-width: 40px;
    text-align: right;
}

/* 响应式调整 */
@media (max-width: 768px) {
    .review-star {
        width: 100px;
        min-width: 100px;
    }

    .star-display {
        width: 80px;
    }

    .star-text {
        font-size: 12px;
    }
}

.progress-text {
    font-size: 12px;
    color: #666;
    margin-left: 8px;
}

.orca-container {
    display: flex;
    min-height: 100vh;
    background: linear-gradient(135deg, #F9F8F5 0%, #F5F4F0 100%);
    font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}

/* ===== 左侧导航 ===== */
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
    padding: 0 10px;
}

.brand-text {
    font-size: 16px;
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
    background: #DCDFE6;
}

.status-dot.active {
    background: #27AE60;
    box-shadow: 0 0 0 3px rgba(39, 174, 96, 0.1);
}

.status-text {
    font-size: 10px;
    color: #666;
    font-weight: 500;
}

/* ===== 主内容区 ===== */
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

/* ===== 数据看板样式 ===== */
.dashboard-section {
    animation: fadeIn 0.5s ease;
}

@keyframes fadeIn {
    from {
        opacity: 0;
        transform: translateY(20px);
    }

    to {
        opacity: 1;
        transform: translateY(0);
    }
}

.dashboard-actions {
    display: flex;
    align-items: center;
    gap: 12px;
}

/* 数据概览卡片 */
.stats-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-bottom: 32px;
}

.stat-card {
    background: white;
    border-radius: 16px;
    padding: 24px;
    border: 1px solid rgba(212, 175, 55, 0.1);
    transition: all 0.3s ease;
    display: flex;
    align-items: flex-start;
    gap: 16px;
}

.stat-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
    border-color: rgba(212, 175, 55, 0.3);
}

.stat-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(212, 175, 55, 0.1);
}

.stat-content {
    flex: 1;
}

.stat-value {
    font-size: 28px;
    font-weight: 700;
    color: #1a1a1a;
    margin-bottom: 4px;
    line-height: 1;
}

.stat-label {
    font-size: 14px;
    color: #666;
    margin-bottom: 8px;
}

.stat-change {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    font-weight: 500;
}

.stat-change.positive {
    color: #27AE60;
}

.stat-change.negative {
    color: #E74C3C;
}

.stat-trend {
    font-size: 12px;
    color: #666;
}

.stat-progress {
    margin-top: 8px;
}

.progress-bar {
    height: 6px;
    background: rgba(212, 175, 55, 0.1);
    border-radius: 3px;
    overflow: hidden;
    margin-bottom: 4px;
}

.progress-fill {
    height: 100%;
    background: linear-gradient(90deg, #3498DB, #2980B9);
    border-radius: 3px;
    transition: width 1s ease;
}

.progress-text {
    font-size: 12px;
    color: #666;
}

.stat-compare {
    font-size: 12px;
    color: #666;
}

/* 图表区域 */
.charts-container {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 24px;
    margin-bottom: 32px;
}

.chart-card {
    background: white;
    border-radius: 16px;
    border: 1px solid rgba(212, 175, 55, 0.1);
    overflow: hidden;
}

.chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px 24px;
    border-bottom: 1px solid rgba(212, 175, 55, 0.1);
}

.chart-header h3 {
    font-size: 18px;
    font-weight: 600;
    color: #1a1a1a;
    margin: 0;
}

.chart-actions {
    display: flex;
    align-items: center;
    gap: 12px;
}

.chart-period {
    font-size: 12px;
    color: #999;
    background: rgba(212, 175, 55, 0.05);
    padding: 4px 8px;
    border-radius: 6px;
}

.chart-wrapper {
    padding: 16px 24px 24px;
}

.chart-area {
    border-radius: 8px;
}

/* 数据表格 */
.data-table-section {
    background: white;
    border-radius: 16px;
    border: 1px solid rgba(212, 175, 55, 0.1);
    overflow: hidden;
    margin-bottom: 24px;
}

.table-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px 24px;
    border-bottom: 1px solid rgba(212, 175, 55, 0.1);
}

.table-header h3 {
    font-size: 18px;
    font-weight: 600;
    color: #1a1a1a;
    margin: 0;
}

.dashboard-table {
    border: none;
}

.dashboard-table :deep(.el-table__header) th {
    background: rgba(212, 175, 55, 0.05);
    color: #666;
    font-weight: 600;
    border-bottom: 1px solid rgba(212, 175, 55, 0.1);
}

.dashboard-table :deep(.el-table__body) tr:hover {
    background: rgba(212, 175, 55, 0.05);
}

/* 骨架屏 */
.dashboard-skeleton-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-bottom: 32px;
}

.dashboard-skeleton-card {
    height: 120px;
    background: #f6f7f8;
    border-radius: 16px;
    animation: shimmer 1s linear infinite forwards;
}

/* 原有样式保持不变... */
.overview-card {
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

.hotel-basic {
    flex: 1;
}

.hotel-category {
    font-size: 12px;
    color: #D4AF37;
    font-weight: 600;
    letter-spacing: 1.5px;
    text-transform: uppercase;
    margin-bottom: 12px;
    display: block;
}

.hotel-title-section {
    margin-top: 8px;
}

.hotel-name {
    font-size: 36px;
    font-weight: 300;
    color: #1a1a1a;
    margin: 0 0 20px 0;
    line-height: 1.2;
}

.hotel-meta {
    display: flex;
    align-items: center;
    gap: 24px;
}

.meta-item {
    display: flex;
    align-items: center;
    gap: 8px;
}

.meta-value {
    font-size: 20px;
    font-weight: 600;
    color: #1a1a1a;
}

.meta-label {
    font-size: 13px;
    color: #666;
    font-weight: 500;
}

.meta-divider {
    width: 1px;
    height: 20px;
    background: rgba(212, 175, 55, 0.2);
}

.hotel-actions {
    display: flex;
    gap: 12px;
}

.action-btn {
    padding: 10px 20px;
    border-radius: 10px;
    border: 1px solid rgba(212, 175, 55, 0.2);
    background: white;
    color: #D4AF37;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.3s ease;
    display: flex;
    align-items: center;
    gap: 8px;
}

.action-btn:hover {
    background: rgba(212, 175, 55, 0.08);
    border-color: #D4AF37;
}

.action-btn.gold {
    background: linear-gradient(135deg, #D4AF37 0%, #C19A2C 100%);
    color: white;
    border: none;
}

.action-btn.gold:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(212, 175, 55, 0.3);
}

/* 信息网格 */
.info-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 24px;
    margin-top: 24px;
}

.info-card {
    background: white;
    border: 1px solid rgba(212, 175, 55, 0.1);
    border-radius: 16px;
    padding: 24px;
    position: relative;
    cursor: pointer;
    transition: all 0.3s ease;
    overflow: hidden;
}

.info-card:hover {
    transform: translateY(-4px);
    border-color: rgba(212, 175, 55, 0.3);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
}

.card-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid rgba(212, 175, 55, 0.1);
}

.card-header h3 {
    font-size: 18px;
    font-weight: 600;
    color: #1a1a1a;
    margin: 0;
}

.card-content {
    position: relative;
    z-index: 1;
}

.description {
    color: #666;
    line-height: 1.6;
    font-size: 14px;
    margin-bottom: 20px;
}

.tags-section {
    margin-top: 20px;
}

.tag-list {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
}

.elegant-tag {
    padding: 6px 12px;
    background: rgba(212, 175, 55, 0.08);
    color: #D4AF37;
    border-radius: 8px;
    font-size: 12px;
    font-weight: 500;
    transition: all 0.2s ease;
}

.elegant-tag:hover {
    background: rgba(212, 175, 55, 0.15);
}

.location-main h4 {
    font-size: 18px;
    color: #1a1a1a;
    margin: 0 0 4px 0;
}

.district {
    color: #D4AF37;
    font-size: 14px;
    font-weight: 500;
    margin-bottom: 8px;
}

.address-line {
    color: #666;
    font-size: 13px;
    margin-bottom: 4px;
}

.address-detail {
    color: #333;
    font-size: 14px;
    font-weight: 500;
}

.address-zipcode {
    color: #333;
    font-size: 14px;
    font-weight: 500;
}

.coordinates {
    display: flex;
    gap: 16px;
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid rgba(212, 175, 55, 0.1);
}

.coord-item {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.coord-label {
    font-size: 11px;
    color: #999;
    text-transform: uppercase;
    letter-spacing: 1px;
}

.coord-value {
    font-size: 14px;
    font-weight: 600;
    color: #333;
    font-family: 'SF Mono', monospace;
}

.policy-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.policy-item {
    padding: 16px;
    background: rgba(212, 175, 55, 0.03);
    border-radius: 12px;
    border: 1px solid rgba(212, 175, 55, 0.1);
}

.policy-name {
    font-weight: 600;
    color: #D4AF37;
    margin-bottom: 8px;
    font-size: 14px;
}

.policy-content {
    color: #666;
    font-size: 13px;
    line-height: 1.5;
}

.facility-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
}

.facility-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 10px 12px;
    background: rgba(39, 174, 96, 0.05);
    border-radius: 10px;
    color: #27AE60;
    font-size: 13px;
    font-weight: 500;
    transition: all 0.2s ease;
}

.facility-item:hover {
    background: rgba(39, 174, 96, 0.1);
    transform: translateX(4px);
}

.card-hover {
    position: absolute;
    inset: 0;
    background: rgba(212, 175, 55, 0.1);
    backdrop-filter: blur(4px);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-direction: column;
    gap: 12px;
    color: #D4AF37;
    opacity: 0;
    transition: all 0.3s ease;
    border-radius: 16px;
    z-index: 2;
}

.info-card:hover .card-hover {
    opacity: 1;
}

/* ===== 房型管理 ===== */
.section-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 40px;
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

.room-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 20px;
}

.room-card {
    background: white;
    border: 1px solid rgba(212, 175, 55, 0.1);
    border-radius: 16px;
    padding: 24px;
    position: relative;
    cursor: pointer;
    transition: all 0.3s ease;
    overflow: hidden;
}

.room-card:hover {
    transform: translateY(-4px);
    border-color: rgba(212, 175, 55, 0.3);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
}

.room-card.inactive {
    opacity: 0.7;
    background: rgba(0, 0, 0, 0.02);
}

.room-card-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 20px;
}

.room-card-header h3 {
    font-size: 18px;
    font-weight: 600;
    color: #1a1a1a;
    margin: 0;
    flex: 1;
}

.room-status {
    display: flex;
    align-items: center;
    gap: 8px;
}

.status-indicator {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: #DCDFE6;
}

.status-indicator.active {
    background: #27AE60;
    box-shadow: 0 0 0 3px rgba(39, 174, 96, 0.1);
}

.room-card-body {
    margin-bottom: 20px;
}

.room-specs {
    display: flex;
    gap: 16px;
    margin-bottom: 16px;
}

.spec-item {
    display: flex;
    align-items: center;
    gap: 6px;
    color: #666;
    font-size: 13px;
}

.spec-item .el-icon {
    color: #D4AF37;
}

.room-price {
    display: flex;
    align-items: baseline;
    gap: 4px;
}

.price-amount {
    font-size: 24px;
    font-weight: 600;
    color: #D4AF37;
}

.price-label {
    color: #999;
    font-size: 13px;
}

.room-card-actions {
    position: relative;
    z-index: 2;
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
}

/* ===== 视觉资产管理 ===== */
.image-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 24px;
}

.image-card {
    background: white;
    border-radius: 16px;
    overflow: hidden;
    border: 1px solid rgba(212, 175, 55, 0.1);
    transition: all 0.3s ease;
}

.image-card:hover {
    transform: translateY(-4px);
    border-color: rgba(212, 175, 55, 0.3);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
}

.image-wrapper {
    position: relative;
    width: 100%;
    height: 200px;
    overflow: hidden;
}

.gallery-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.5s ease;
}

.image-wrapper:hover .gallery-image {
    transform: scale(1.05);
}

.image-overlay {
    position: absolute;
    inset: 0;
    background: rgba(0, 0, 0, 0.4);
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0;
    transition: opacity 0.3s ease;
}

.image-wrapper:hover .image-overlay {
    opacity: 1;
}

.overlay-actions {
    display: flex;
    gap: 16px;
}

.icon-btn {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.9);
    border: none;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.2s ease;
    color: #333;
}

.icon-btn:hover {
    background: white;
    transform: scale(1.1);
}

.icon-btn.delete:hover {
    color: #F56C6C;
}

.image-error {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: #f5f5f5;
    color: #999;
}

.image-error .el-icon {
    font-size: 32px;
    margin-bottom: 8px;
}

.image-meta {
    padding: 16px;
    background: white;
}

.meta-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px 0;
}

.meta-label {
    font-size: 12px;
    color: #999;
    text-transform: uppercase;
    letter-spacing: 1px;
}

.meta-value {
    font-size: 14px;
    font-weight: 500;
    color: #333;
}

/* ===== 表单样式 ===== */
.drawer-content {
    padding: 24px;
    max-height: calc(100vh - 120px);
    overflow-y: auto;
}

.orca-form {
    padding-right: 8px;
}

.orca-form .el-form-item {
    margin-bottom: 24px;
}

.orca-form .el-form-item__label {
    font-size: 13px;
    font-weight: 600;
    color: #666;
    margin-bottom: 8px;
    display: block;
}

.form-row {
    display: flex;
    gap: 16px;
    margin-bottom: 24px;
}

.form-row .half {
    flex: 1;
}

/* 图片上传 */
.image-upload-area {
    width: 100%;
    height: 200px;
    border: 2px dashed rgba(212, 175, 55, 0.3);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.3s ease;
    overflow: hidden;
}

.image-upload-area:hover {
    border-color: #D4AF37;
    background: rgba(212, 175, 55, 0.05);
}

.preview-container {
    position: relative;
    width: 100%;
    height: 100%;
}

.preview-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.preview-overlay {
    position: absolute;
    inset: 0;
    background: rgba(0, 0, 0, 0.6);
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: white;
    gap: 8px;
    opacity: 0;
    transition: opacity 0.3s ease;
}

.preview-container:hover .preview-overlay {
    opacity: 1;
}

.upload-placeholder {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
    color: #999;
}

.upload-placeholder .el-icon {
    font-size: 40px;
    color: rgba(212, 175, 55, 0.5);
}

.upload-tip {
    font-size: 12px;
    color: #BBB;
    margin-top: 8px;
}

/* 标签编辑器 */
.tags-editor {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    align-items: center;
}

.edit-tag {
    background: rgba(212, 175, 55, 0.1);
    border-color: rgba(212, 175, 55, 0.2);
    color: #D4AF37;
}

.button-new-tag {
    border-color: rgba(212, 175, 55, 0.3);
    color: #D4AF37;
    background: white;
}

.input-new-tag {
    width: 100px;
}

/* 设施编辑器 */
.facility-edit-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-bottom: 20px;
}

.facility-edit-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 16px;
    background: rgba(39, 174, 96, 0.05);
    border-radius: 10px;
    color: #27AE60;
}

.facility-edit-item .el-icon {
    flex-shrink: 0;
}

.facility-edit-item span {
    flex: 1;
    font-weight: 500;
}

.facility-add {
    margin-top: 16px;
}

.facility-suggestions {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 12px;
}

.suggestion-tag {
    padding: 6px 12px;
    background: rgba(212, 175, 55, 0.08);
    color: #D4AF37;
    border-radius: 8px;
    font-size: 12px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.2s ease;
}

.suggestion-tag:hover {
    background: rgba(212, 175, 55, 0.15);
}

/* 政策编辑器 */
.policy-editor {
    max-height: 400px;
    overflow-y: auto;
    padding-right: 8px;
}

.policy-edit-item {
    background: white;
    border: 1px solid rgba(212, 175, 55, 0.1);
    border-radius: 12px;
    padding: 20px;
    margin-bottom: 16px;
}

.policy-edit-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 16px;
}

.remove-policy-btn {
    margin-top: 24px;
}

.add-policy-btn {
    width: 100%;
    padding: 12px;
    margin-top: 8px;
}

/* 价格输入 */
.price-input {
    position: relative;
}

.price-prefix {
    position: absolute;
    left: 12px;
    top: 50%;
    transform: translateY(-50%);
    color: #D4AF37;
    font-weight: 600;
    z-index: 1;
}

.price-input :deep(.el-input) {
    padding-left: 28px;
}

/* 抽屉底部 */
.drawer-footer {
    padding: 20px 24px;
    border-top: 1px solid rgba(212, 175, 55, 0.1);
    display: flex;
    gap: 12px;
    background: white;
}

.orca-btn {
    flex: 1;
    padding: 12px 24px;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.3s ease;
    border: 1px solid transparent;
}

.orca-btn.ghost {
    background: white;
    border-color: rgba(212, 175, 55, 0.3);
    color: #666;
}

.orca-btn.ghost:hover {
    background: rgba(212, 175, 55, 0.05);
    border-color: #D4AF37;
    color: #D4AF37;
}

.orca-btn.primary {
    background: linear-gradient(135deg, #D4AF37 0%, #C19A2C 100%);
    color: white;
    border: none;
}

.orca-btn.primary:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(212, 175, 55, 0.3);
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

/* 骨架屏动画 */
@keyframes shimmer {
    0% {
        background-position: -468px 0;
    }

    100% {
        background-position: 468px 0;
    }
}

.skeleton {
    animation: shimmer 1s linear infinite forwards;
    background: linear-gradient(to right, #f6f7f8 8%, #edeef1 18%, #f6f7f8 33%);
    background-size: 800px 104px;
    position: relative;
}

.skeleton-container {
    display: flex;
    height: 100vh;
}

.skeleton-nav {
    width: 240px;
    background: #fff;
    padding: 20px;
    border-right: 1px solid #f0f0f0;
}

.skeleton-brand {
    height: 40px;
    background: #f6f7f8;
    border-radius: 8px;
    margin-bottom: 40px;
}

.skeleton-nav-item {
    height: 40px;
    background: #f6f7f8;
    border-radius: 8px;
    margin-bottom: 10px;
}

.skeleton-nav-items {
    margin-bottom: 40px;
}

.skeleton-main {
    flex: 1;
    padding: 24px;
}

.skeleton-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
}

.skeleton-title {
    width: 200px;
    height: 32px;
    background: #f6f7f8;
    border-radius: 6px;
}

.skeleton-button {
    width: 100px;
    height: 40px;
    background: #f6f7f8;
    border-radius: 20px;
}

.skeleton-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 24px;
}

.skeleton-card {
    height: 200px;
    background: #f6f7f8;
    border-radius: 12px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
    .charts-container {
        grid-template-columns: 1fr;
    }
}

@media (max-width: 992px) {
    .stats-grid {
        grid-template-columns: repeat(2, 1fr);
    }

    .orca-main {
        padding: 24px;
    }
}

@media (max-width: 768px) {
    .orca-nav {
        width: 60px;
    }

    .nav-label {
        font-size: 10px;
    }

    .orca-main {
        padding: 16px;
    }

    .section-header {
        flex-direction: column;
        gap: 16px;
    }

    .hotel-actions {
        width: 100%;
        justify-content: flex-end;
    }
}

@media (max-width: 576px) {
    .stats-grid {
        grid-template-columns: 1fr;
    }

    .info-grid {
        grid-template-columns: 1fr;
    }

    .room-grid {
        grid-template-columns: 1fr;
    }
}

.location-buttons {
    display: flex;
    gap: 8px;
    margin-top: 8px;
}

/* 地图相关样式 */
.location-map {
    border-radius: 8px;
    overflow: hidden;
    border: 1px solid rgba(212, 175, 55, 0.2);
    background: #f8f9fa;
    position: relative;
}

/* 无地图时的占位符 */
.no-map-placeholder {
    height: 200px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: rgba(212, 175, 55, 0.05);
    border-radius: 8px;
    color: #999;
    margin-bottom: 16px;
    text-align: center;
}

.no-map-placeholder .el-icon {
    font-size: 48px;
    margin-bottom: 12px;
    color: rgba(212, 175, 55, 0.3);
}

.no-map-placeholder small {
    margin-top: 8px;
    font-size: 12px;
    color: #aaa;
}

/* 地图加载中 */
.map-loading {
    height: 200px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: rgba(212, 175, 55, 0.05);
    border-radius: 8px;
    color: #999;
    margin-bottom: 16px;
}

.loading-icon {
    font-size: 24px;
    margin-bottom: 12px;
    animation: rotate 2s linear infinite;
}

@keyframes rotate {
    from {
        transform: rotate(0deg);
    }

    to {
        transform: rotate(360deg);
    }
}

/* 地图加载失败 */
.map-error {
    height: 200px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: rgba(244, 67, 54, 0.05);
    border-radius: 8px;
    color: #f44336;
    margin-bottom: 16px;
}

.map-error .el-icon {
    font-size: 48px;
    margin-bottom: 12px;
}

/* 高德地图信息窗口样式 */
.amap-info-window {
    padding: 8px 12px;
    background: white;
    border-radius: 4px;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
    min-width: 200px;
}

/* 响应式调整 */
@media (max-width: 768px) {
    .location-map {
        height: 180px !important;
    }

    .no-map-placeholder,
    .map-loading,
    .map-error {
        height: 180px !important;
    }
}

/* 地图相关样式 */
.location-map {
    border-radius: 8px;
    overflow: hidden;
    border: 1px solid rgba(212, 175, 55, 0.2);
    background: #f8f9fa;
    position: relative;
}

/* 无地图时的占位符 */
.no-map-placeholder {
    height: 200px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: rgba(212, 175, 55, 0.05);
    border-radius: 8px;
    color: #999;
    margin-bottom: 16px;
    text-align: center;
}

.no-map-placeholder .el-icon {
    font-size: 48px;
    margin-bottom: 12px;
    color: rgba(212, 175, 55, 0.3);
}

.no-map-placeholder small {
    margin-top: 8px;
    font-size: 12px;
    color: #aaa;
}

/* 地图加载中 */
.map-loading {
    height: 200px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: rgba(212, 175, 55, 0.05);
    border-radius: 8px;
    color: #999;
    margin-bottom: 16px;
}

.loading-icon {
    font-size: 24px;
    margin-bottom: 12px;
    animation: rotate 2s linear infinite;
}

@keyframes rotate {
    from {
        transform: rotate(0deg);
    }

    to {
        transform: rotate(360deg);
    }
}

/* 地图加载失败 */
.map-error {
    height: 200px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: rgba(244, 67, 54, 0.05);
    border-radius: 8px;
    color: #f44336;
    margin-bottom: 16px;
    text-align: center;
}

.map-error .el-icon {
    font-size: 48px;
    margin-bottom: 12px;
}

.map-error small {
    margin-top: 8px;
    font-size: 12px;
    cursor: pointer;
}

.map-error small:hover {
    text-decoration: underline;
}

/* 高德地图信息窗口样式 */
.amap-info-window {
    padding: 8px 12px;
    background: white;
    border-radius: 4px;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
    min-width: 200px;
}

/* 响应式调整 */
@media (max-width: 768px) {
    .location-map {
        height: 180px !important;
    }

    .no-map-placeholder,
    .map-loading,
    .map-error {
        height: 180px !important;
    }
}

:deep(.custom-rate .el-rate__item .el-rate__icon.is-active) {
    color: #D4AF37 !important;

}

:deep(.el-rate.is-disabled .el-rate__item .el-rate__icon.is-active) {
    color: #D4AF37 !important;
    opacity: 1;

}
</style>