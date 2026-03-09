<template>
    <div class="bento-wrapper">
        <div class="mesh-bg"></div>

        <main class="main-console">
            <transition-group name="stagger" appear>
                <div class="console-panel profile-primary" :key="1">
                    <div class="panel-header">
                        <div class="header-main-info">
                            <div class="avatar-container">
                                <el-avatar :size="90" :src="userAvatar" class="avatar-main" />
                                <div v-if="isEditing" class="avatar-edit-mask">
                                    <el-icon>
                                        <Camera />
                                    </el-icon>
                                </div>
                            </div>
                            <div class="title-group">
                                <h1 class="user-id">{{ userForm.username || 'Guest' }}</h1>
                                <div class="user-status-tag">
                                    <span class="status-dot"></span>
                                    <span class="accent-warm">Premium Member</span>
                                </div>
                            </div>
                        </div>
                        <button class="minimal-edit-btn" :class="{ 'is-editing': isEditing }" @click="handleEdit">
                            <el-icon>
                                <component :is="isEditing ? Close : EditPen" />
                            </el-icon>
                            <span>{{ isEditing ? 'CANCEL' : 'EDIT PROFILE' }}</span>
                        </button>
                    </div>

                    <div class="profile-integrity-box">
                        <div class="integrity-header">
                            <span class="integrity-label">资料完善进度</span>
                            <span class="integrity-val">{{ integrityPercentage }}%</span>
                        </div>
                        <div class="custom-progress">
                            <div class="progress-fill" :style="{ width: integrityPercentage + '%' }"></div>
                        </div>
                    </div>

                    <div class="info-sections">
                        <div class="section-group">
                            <h3 class="group-title">Personal <span class="accent-warm">Identity</span></h3>
                            <div class="inline-row-group">
                                <div class="info-row">
                                    <span class="label">真实姓名</span>
                                    <div class="value-container">
                                        <input v-if="isEditing" v-model="userForm.realName" class="luxury-input"
                                            placeholder="请输入姓名" />
                                        <span v-else class="value">{{ userForm.realName || '—' }}</span>
                                    </div>
                                </div>
                                <div class="info-row">
                                    <span class="label">性别</span>
                                    <div class="value-container">
                                        <div v-if="isEditing" class="gender-selector">
                                            <span :class="{ active: userForm.gender === 1 }"
                                                @click="userForm.gender = 1">男</span>
                                            <span :class="{ active: userForm.gender === 2 }"
                                                @click="userForm.gender = 2">女</span>
                                        </div>
                                        <span v-else class="value">{{ userForm.gender === 1 ? '男' : '女' }}</span>
                                    </div>
                                </div>
                                <div class="info-row">
                                    <span class="label">出生日期</span>
                                    <div class="value-container">
                                        <el-date-picker v-if="isEditing" v-model="userForm.birthday" type="date"
                                            value-format="YYYY-MM-DD" size="small" class="luxury-date-picker" />
                                        <span v-else class="value">{{ userForm.birthday || '—' }}</span>
                                    </div>
                                </div>
                                <div class="info-row">
                                    <span class="label">身份证号</span>
                                    <div class="value-container">
                                        <input v-if="isEditing" v-model="userForm.idCard" class="luxury-input"
                                            placeholder="请输入身份证号" />
                                        <span v-else class="value">{{ displayedIdCard }}</span>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div class="section-group">
                            <h3 class="group-title">Contact <span class="accent-warm">Security</span></h3>
                            <div class="inline-row-group">
                                <div class="info-row">
                                    <span class="label">手机号码</span>
                                    <div class="value-container">
                                        <input v-if="isEditing" v-model="userForm.phone" class="luxury-input" />
                                        <span v-else class="value">{{ userForm.phone }}</span>
                                    </div>
                                </div>
                                <div class="info-row">
                                    <span class="label">电子邮箱</span>
                                    <div class="value-container">
                                        <input v-if="isEditing" v-model="userForm.email" class="luxury-input" />
                                        <span v-else class="value">{{ userForm.email }}</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="right-column" :key="2">
                    <div class="console-panel asset-card">
                        <div class="asset-grid">
                            <div class="asset-item">
                                <span class="asset-label">MY POINTS</span>
                                <span class="asset-val">{{ userForm.points || 0 }}</span>
                            </div>
                            <div class="asset-item separator"></div>
                            <div class="asset-item">
                                <span class="asset-label">CREDITS</span>
                                <span class="asset-val">12</span>
                            </div>
                        </div>
                    </div>

                    <div class="console-panel nav-card">
                        <div class="quick-nav-list">
                            <div class="nav-btn-item" @click="router.push('/myself/order')">
                                <div class="icon-box-new"><el-icon>
                                        <List />
                                    </el-icon></div>
                                <div class="nav-text">
                                    <span class="main-t">订单中心</span>
                                    <span class="sub-t">Your Reservations</span>
                                </div>
                                <el-icon class="arrow-ios">
                                    <ArrowRight />
                                </el-icon>
                            </div>
                            <div class="nav-btn-item">
                                <div class="icon-box-new"><el-icon>
                                        <Star />
                                    </el-icon></div>
                                <div class="nav-text">
                                    <span class="main-t">我的收藏</span>
                                    <span class="sub-t">Favorite Hotels</span>
                                </div>
                                <el-icon class="arrow-ios">
                                    <ArrowRight />
                                </el-icon>
                            </div>
                        </div>

                        <div class="action-footer">
                            <button class="apple-btn" :disabled="isSaving"
                                @click="isEditing ? updateSubmit() : handleSync()">
                                <el-icon v-if="isSaving" class="is-loading">
                                    <Loading />
                                </el-icon>
                                {{ isEditing ? 'CONFIRM CHANGES' : 'SYNC DATA' }}
                            </button>
                        </div>
                    </div>
                </div>
            </transition-group>
        </main>
    </div>
</template>


<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { EditPen, Close, List, Star, ArrowRight, Camera, Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { updatedInfoService, getUserInfoService } from '@/api/user.js'
import { useTokenStore } from '@/stores/token'

const router = useRouter()
const tokenStore = useTokenStore()
const isEditing = ref(false)
const isSaving = ref(false)
const userAvatar = ref('')
const userForm = ref({})

const integrityPercentage = computed(() => {
    const fields = ['realName', 'gender', 'birthday', 'phone', 'email', 'idCard']
    const filledFields = fields.filter(field => !!userForm.value[field])
    return Math.round((filledFields.length / fields.length) * 100)
})

const handleEdit = () => { isEditing.value = !isEditing.value }

const handleSync = async () => {
    isSaving.value = true
    try {
        const result = await getUserInfoService(tokenStore.userInfo.id)
        if (result.code === 200) {
            tokenStore.setUserInfo(result.data)
            userForm.value = { ...result.data }
            ElMessage.success('同步成功，信息已更新')
        }
    } catch (error) {
        ElMessage.error('同步失败')
    } finally {
        isSaving.value = false
    }
}

const refreshUserData = (newData) => {
    tokenStore.setUserInfo(newData);

    if (newData.birthday && newData.birthday.length > 10) {
        newData.birthday = newData.birthday.substring(0, 10);
    }

    userForm.value = { ...newData };
};

// 修改 updateSubmit
const updateSubmit = async () => {
    isSaving.value = true
    try {
        const res = await updatedInfoService(tokenStore.userInfo.id, userForm.value)
        if (res.code === 200) {
            ElMessage.success("资料更新成功")
            isEditing.value = false
            const result = await getUserInfoService(tokenStore.userInfo.id)
            // 使用新写的刷新函数
            refreshUserData(result.data);
        }
    } catch (error) {
        console.error(error)
    } finally {
        isSaving.value = false
    }
}
// 身份证号脱敏逻辑
const displayedIdCard = computed(() => {
    const card = userForm.value.idCard;
    if (!card) return '—';

    if (isEditing.value) return card;
    if (card.length >= 10) {
        return card.replace(/^(.{6})(?:\d+)(.{4})$/, "$1**********$2");
    }
    return card;
});
import {addHotelService} from '@/api/hotel.js'
onMounted(async () => {
    console.log(tokenStore.userInfo);
    userForm.value = { ...tokenStore.userInfo }
    userAvatar.value = tokenStore.userInfo.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
})
</script>


<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,700;1,400&family=Inter:wght@300;400;600&display=swap');


.bento-wrapper {
    min-height: 100vh;
    background-color: #f2f2f7;
    display: flex;
    justify-content: center;
    align-items: center;
    font-family: 'Inter', sans-serif;
}

.accent-warm {
    font-family: 'Playfair Display', serif;
    font-style: italic;
    color: #b38e4d;
}

.main-console {
    display: flex;
    gap: 20px;
    width: 95%;
    max-width: 1000px;
    height: 650px;
}

.console-panel {
    background: #ffffff;
    border-radius: 30px;
    padding: 35px;
    box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
}

.profile-primary {
    flex: 1.6;
    display: flex;
    flex-direction: column;
}

.right-column {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 20px;
}

/* 头像与标题 */
.avatar-wrapper {
    position: relative;
    border: 3px solid #f2f2f7;
    border-radius: 50%;
    padding: 3px;
}

.avatar-edit-mask {
    position: absolute;
    inset: 0;
    background: rgba(0, 0, 0, 0.4);
    border-radius: 50%;
    display: flex;
    justify-content: center;
    align-items: center;
    color: white;
    cursor: pointer;
}

.user-id {
    font-family: 'Playfair Display', serif;
    font-size: 28px;
    margin: 0;
}

/* 编辑按钮 */
.minimal-edit-btn {
    background: #f2f2f7;
    border: none;
    padding: 8px 16px;
    border-radius: 20px;
    font-size: 10px;
    font-weight: 700;
    letter-spacing: 1px;
    cursor: pointer;
    transition: 0.3s;
    display: flex;
    align-items: center;
    gap: 6px;
}

.minimal-edit-btn.is-editing {
    background: #ffe5e5;
    color: #ff3b30;
}

/* 列表样式 */
.inline-row-group {
    background: #f9f9fb;
    border-radius: 20px;
    padding: 5px 20px;
    margin-top: 10px;
}

.info-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px 0;
    border-bottom: 1px solid #eee;
}

.info-row:last-child {
    border-bottom: none;
}

.label {
    font-size: 12px;
    color: #8e8e93;
    font-weight: 600;
}

.value {
    font-size: 14px;
    color: #1c1c1e;
    font-weight: 500;
}

/* 奢华输入框 */
.luxury-input {
    border: none;
    background: transparent;
    text-align: right;
    font-size: 14px;
    color: #b38e4d;
    outline: none;
    border-bottom: 1px dashed #b38e4d;
    padding: 2px 0;
    width: 150px;
}

.gender-selector {
    display: flex;
    gap: 10px;
}

.gender-selector span {
    font-size: 12px;
    padding: 4px 12px;
    background: #eee;
    border-radius: 12px;
    cursor: pointer;
}

.gender-selector span.active {
    background: #1c1c1e;
    color: white;
}

/* 资产卡片 */
.asset-card {
    padding: 25px;
    text-align: center;
}

.asset-grid {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 30px;
}

.asset-label {
    font-size: 10px;
    color: #8e8e93;
    font-weight: 800;
    letter-spacing: 1px;
}

.asset-val {
    font-family: 'Playfair Display', serif;
    font-size: 32px;
    font-weight: 700;
    color: #1c1c1e;
}

.separator {
    width: 1px;
    height: 40px;
    background: #eee;
}

/* 导航 */
.nav-card {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
}

.nav-btn-item {
    display: flex;
    align-items: center;
    padding: 12px;
    border-radius: 18px;
    margin-bottom: 8px;
    transition: 0.2s;
    cursor: pointer;
}

.nav-btn-item:hover {
    background: #f2f2f7;
}

.icon-box-new {
    width: 36px;
    height: 36px;
    background: #1c1c1e;
    color: white;
    border-radius: 10px;
    display: flex;
    justify-content: center;
    align-items: center;
    margin-right: 15px;
}

.main-t {
    display: block;
    font-size: 14px;
    font-weight: 600;
}

.sub-t {
    font-size: 11px;
    color: #8e8e93;
}

.arrow-ios {
    margin-left: auto;
    color: #c7c7cc;
    font-size: 12px;
}

/* 按钮 */
.apple-btn {
    width: 100%;
    background: #1c1c1e;
    color: white;
    border: none;
    height: 50px;
    border-radius: 15px;
    font-weight: 600;
    font-size: 13px;
    letter-spacing: 1px;
    cursor: pointer;
    transition: 0.3s;
}

.apple-btn:hover {
    transform: scale(1.02);
    background: #b38e4d;
}

/* 进度条 */
.custom-progress {
    width: 100%;
    height: 6px;
    background: #f2f2f7;
    border-radius: 3px;
    overflow: hidden;
    margin-top: 10px;
}

.progress-fill {
    height: 100%;
    background: linear-gradient(90deg, #1c1c1e, #b38e4d);
    transition: width 0.6s cubic-bezier(0.16, 1, 0.3, 1);
}

/* 1. 头像修复：解决椭圆问题 */
.avatar-container {
    position: relative;
    width: 90px;
    height: 90px;
    flex-shrink: 0;
    /* 防止被挤压 */
    border: 4px solid #fff;
    border-radius: 50%;
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.avatar-main {
    width: 100% !important;
    height: 100% !important;
    border-radius: 50%;
    object-fit: cover;
    /* 核心：确保图片不拉伸 */
}

/* 2. 头部间距优化 */
.panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    /* 垂直居中 */
    margin-bottom: 30px;
    padding-bottom: 20px;
    border-bottom: 1px solid #f0f0f0;
}

.header-main-info {
    display: flex;
    align-items: center;
    gap: 25px;
    /* 头像和名字的间距 */
}

/* 3. 按钮样式优化 */
.minimal-edit-btn {
    padding: 10px 20px;
    border-radius: 12px;
    background: #f5f5f7;
    border: 1px solid #e5e5e7;
    font-size: 12px;
    font-weight: 600;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    display: flex;
    align-items: center;
    gap: 8px;
    color: #1d1d1f;
}

.minimal-edit-btn:hover {
    background: #fff;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    transform: translateY(-1px);
}

/* 4. 进度条位置优化 */
.profile-integrity-box {
    margin-bottom: 30px;
    padding: 0 10px;
}

.integrity-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 8px;
}

.integrity-label {
    font-size: 13px;
    color: #86868b;
}

.integrity-val {
    font-weight: 700;
    color: #b38e4d;
}

.custom-progress {
    height: 8px;
    background: #ebebed;
    border-radius: 4px;
}

/* 5. 整体高度与滚动处理 */
.main-console {
    height: auto;
    /* 取消固定高度，改为由内容撑开 */
    min-height: 700px;
}

.profile-primary {
    min-width: 580px;
}

/* 列表行样式微调 */
.info-row {
    padding: 18px 0;
}

.luxury-input {
    border-bottom: 1px solid #d2d2d7;
    transition: border-color 0.3s;
}

.luxury-input:focus {
    border-bottom: 1px solid #b38e4d;
}

/* 状态点 */
.status-dot {
    width: 8px;
    height: 8px;
    background: #34c759;
    border-radius: 50%;
    display: inline-block;
    margin-right: 6px;
    box-shadow: 0 0 8px rgba(52, 199, 89, 0.5);
}

.asset-val {
    font-family: 'Playfair Display', serif;
    font-size: 32px;
    font-weight: 700;
    color: #1c1c1e;
    background: linear-gradient(135deg, #1c1c1e 0%, #b38e4d 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    transition: all 0.5s ease;
}

/* 当分数变化时（你可以通过动态绑定 class 触发） */
.score-bump {
    animation: pulse-gold 0.5s ease-in-out;
}

@keyframes pulse-gold {
    0% {
        transform: scale(1);
    }

    50% {
        transform: scale(1.1);
        text-shadow: 0 0 10px rgba(179, 142, 77, 0.4);
    }

    100% {
        transform: scale(1);
    }
}
</style>