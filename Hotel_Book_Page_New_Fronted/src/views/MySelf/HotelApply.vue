<template>
    <div class="editorial-apply-page">
        <div class="luxury-container">
            <header class="editorial-header">
                <span class="top-label">商务合作 · 全球入驻</span>
                <h1 class="editorial-title">开启您的 <span class="italic">奢华篇章</span></h1>
                <div class="h-line"></div>
            </header>

            <nav class="editorial-steps">
                <div v-for="(name, index) in stepNames" :key="index"
                    :class="['step-node', { 'active': activeStep === index, 'passed': activeStep > index }]">
                    <span class="node-index">{{ (index + 1).toString().padStart(2, '0') }}</span>
                    <span class="node-name">{{ name }}</span>
                </div>
            </nav>

            <main class="editorial-content">
                <transition name="fade-up" mode="out-in">
                    <div :key="activeStep" class="form-wrapper">
                        <el-form ref="applyFormRef" :model="applyForm" :rules="rules" label-position="top">

                            <div v-if="activeStep === 0" class="form-section">
                                <div class="section-meta">SECTION 01 / 品牌身份档案</div>
                                <el-row :gutter="40">
                                    <el-col :span="24">
                                        <el-form-item label="HOTEL NAME / 酒店官方名称" prop="hotelName">
                                            <input v-model="applyForm.hotelName" class="luxury-input"
                                                placeholder="请输入酒店全称" />
                                        </el-form-item>
                                    </el-col>
                                    <el-col :span="12">
                                        <el-form-item label="HOTEL TYPE / 酒店类型" prop="hotelType">
                                            <el-select v-model="applyForm.hotelType" class="luxury-select"
                                                placeholder="请选择酒店类型">
                                                <el-option label="连锁酒店" :value="0" />
                                                <el-option label="精品酒店" :value="1" />
                                                <el-option label="度假酒店" :value="2" />
                                                <el-option label="商务酒店" :value="3" />
                                            </el-select>
                                        </el-form-item>
                                    </el-col>
                                    <el-col :span="12">
                                        <el-form-item label="STAR LEVEL / 星级" prop="starLevel">
                                            <el-select v-model="applyForm.starLevel" class="luxury-select"
                                                placeholder="请选择星级">
                                                <el-option label="1星" :value="1" />
                                                <el-option label="2星" :value="2" />
                                                <el-option label="3星" :value="3" />
                                                <el-option label="4星" :value="4" />
                                                <el-option label="5星" :value="5" />
                                            </el-select>
                                        </el-form-item>
                                    </el-col>
                                    <el-col :span="24">
                                        <el-form-item label="LOCATION / 经营详细地址" prop="address">
                                            <input v-model="applyForm.address" class="luxury-input"
                                                placeholder="请输入酒店所在的街道及门牌号" />
                                        </el-form-item>
                                    </el-col>
                                    <el-col :span="12">
                                        <el-form-item label="ROOM COUNT / 客房数量" prop="roomCount">
                                            <el-input-number v-model="applyForm.roomCount" :min="1" :max="9999"
                                                class="luxury-input-number" placeholder="请输入客房数量" />
                                        </el-form-item>
                                    </el-col>
                                </el-row>
                            </div>

                            <!-- 第二步：联系人信息 -->
                            <div v-if="activeStep === 1" class="form-section">
                                <div class="section-meta">SECTION 02 / 首席联络官</div>
                                <el-row :gutter="40">
                                    <el-col :span="12">
                                        <el-form-item label="REPRESENTATIVE / 联系人姓名" prop="contactName">
                                            <input v-model="applyForm.contactName" class="luxury-input"
                                                placeholder="负责人姓名" />
                                        </el-form-item>
                                    </el-col>
                                    <el-col :span="12">
                                        <el-form-item label="MOBILE / 联络电话" prop="contactPhone">
                                            <input v-model="applyForm.contactPhone" class="luxury-input"
                                                placeholder="11位手机号码" />
                                        </el-form-item>
                                    </el-col>
                                    <el-col :span="12">
                                        <el-form-item label="EMAIL / 电子邮箱" prop="email">
                                            <input v-model="applyForm.email" class="luxury-input"
                                                placeholder="用于接收审核通知" />
                                        </el-form-item>
                                    </el-col>
                                </el-row>
                            </div>

                            <!-- 第三步：资质文件 -->
                            <div v-if="activeStep === 2" class="form-section centered">
                                <div class="section-meta">SECTION 03 / 法律与合规文件</div>
                                <el-row :gutter="40">
                                    <el-col :span="24">
                                        <el-form-item label="BUSINESS LICENSE / 营业执照扫描件" prop="licenseUrl">
                                            <el-upload class="editorial-uploader"  :auto-upload="true" action="/hotel/upload/licenseUrl"
                                                :show-file-list="false" :on-success="handleUploadSuccess"
                                                :before-upload="beforeUpload"  :headers="uploadHeaders">
                                                <div v-if="applyForm.licenseUrl" class="preview-box">
                                                    <img :src="applyForm.licenseUrl" alt="营业执照" />
                                                    <div class="overlay">更换凭证图片</div>
                                                </div>
                                                <div v-else class="upload-trigger">
                                                    <el-icon :size="30" color="#c5a059">
                                                        <Plus />
                                                    </el-icon>
                                                    <span class="up-text">点击上传高清彩色扫描件</span>
                                                    <p class="up-tip">支持 JPG、PNG 格式，大小不超过 5MB</p>
                                                </div>
                                            </el-upload>
                                            <div v-if="applyForm.licenseUrl" class="upload-hint">
                                                <el-icon color="#34c759">
                                                    <Check />
                                                </el-icon>
                                                <span>已上传营业执照</span>
                                            </div>
                                        </el-form-item>
                                    </el-col>
                                    <el-col :span="24">
                                        <el-form-item label="ADDITIONAL NOTES / 合作备注说明">
                                            <textarea v-model="applyForm.remark" class="luxury-textarea" rows="4"
                                                placeholder="您可以简单描述酒店规模、客房数、品牌愿景或合作需求..."></textarea>
                                        </el-form-item>
                                    </el-col>
                                </el-row>
                            </div>

                            <!-- 第四步：完成 -->
                            <div v-if="activeStep === 3" class="form-section result-section">
                                <div class="success-icon">✓</div>
                                <h2 class="result-title">申请已进入审核</h2>
                                <p class="result-desc">尊敬的合作伙伴，您的申请已提交至平台风控部。我们的商务顾问将在 24 小时内与您联络。请关注系统通知及您的联络邮箱。</p>
                                <div class="result-summary">
                                    <h3>申请概要</h3>
                                    <div class="summary-item">
                                        <span class="label">酒店名称:</span>
                                        <span class="value">{{ applyForm.hotelName }}</span>
                                    </div>
                                    <div class="summary-item">
                                        <span class="label">酒店类型:</span>
                                        <span class="value">{{ getHotelTypeText(applyForm.hotelType) }}</span>
                                    </div>
                                    <div class="summary-item">
                                        <span class="label">酒店地址:</span>
                                        <span class="value">{{ applyForm.address }}</span>
                                    </div>
                                </div>
                                <button class="black-btn" @click="$router.push('/home')">返回探索首页</button>
                            </div>

                        </el-form>

                        <div v-if="activeStep < 3" class="editorial-footer">
                            <button v-if="activeStep > 0" class="text-btn" @click="activeStep--">PREVIOUS / 上一步</button>
                            <button v-if="activeStep < 2" class="black-btn" @click="nextStep">NEXT STEP / 下一步</button>
                            <button v-else class="gold-btn" @click="submitApply" :loading="submitting">SUBMIT /
                                确认提交申请</button>
                        </div>
                    </div>
                </transition>
            </main>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive ,computed} from 'vue'
import { Plus, Check } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { hotelSubmitService } from '@/api/hotel.js'
import { useTokenStore } from '@/stores/token'
const tokenStore=useTokenStore();

const activeStep = ref(0)
const stepNames = ['品牌信息', '联系信息', '资质文件', '完成申请']
const submitting = ref(false)
const applyFormRef = ref(null)

const applyForm = reactive({
    hotelName: '',
    hotelType: null,
    starLevel: null,
    address: '',
    roomCount: null,
    contactName: '',
    contactPhone: '',
    email: '',
    licenseUrl: 'https://cdn.pixabay.com/photo/2020/04/13/19/40/sun-5039871_1280.jpg',
    remark: ''
})

const rules = {
    hotelName: [{ required: true, message: '酒店名称为必填项', trigger: 'blur' }],
    hotelType: [{ required: true, message: '请选择酒店类型', trigger: 'change' }],
    starLevel: [{ required: true, message: '请选择酒店星级', trigger: 'change' }],
    address: [{ required: true, message: '经营地址为必填项', trigger: 'blur' }],
    roomCount: [{ required: true, message: '请输入客房数量', trigger: 'blur' }],
    contactName: [{ required: true, message: '联系人姓名为必填项', trigger: 'blur' }],
    contactPhone: [
        { required: true, message: '联系电话为必填项', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' }
    ],
    email: [
        { required: true, message: '邮箱为必填项', trigger: 'blur' },
        { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
    ]
}

const getHotelTypeText = (type) => {
    const types = ['连锁酒店', '精品酒店', '度假酒店', '商务酒店']
    return types[type] || '未知类型'
}

const nextStep = async () => {
    try {
        await applyFormRef.value.validate()
        activeStep.value++
    } catch (error) {
        console.log('表单验证失败', error)
    }
}

const uploadHeaders = computed(() => ({
  'Authorization': `Bearer ${tokenStore.token || ''}`
}))

// 上传之前校验
const beforeUpload = (file) => {
    const isImage = file.type.startsWith('image/')
    const isLt5M = file.size / 1024 / 1024 < 5

    if (!isImage) {
        ElMessage.error('只能上传图片文件!')
        return false
    }
    if (!isLt5M) {
        ElMessage.error('图片大小不能超过 5MB!')
        return false
    }
    return true
}

// 上传成功回调
const handleUploadSuccess = async (response) => {
    console.log("response:", response.data);

    if (response.code === 0 || response.data) {
        applyForm.licenseUrl = response.data
        console.log(applyForm.licenseUrl);
    }
}

const submitApply = async () => {
    try {
        await applyFormRef.value.validate()

        if (!applyForm.licenseUrl) {
            ElMessage.warning('请上传营业执照')
            return
        }

        submitting.value = true

        const res = await hotelSubmitService(applyForm)

        if (res.code === 200) {
            activeStep.value = 3
            ElMessage.success('申请提交成功')
        } else {
            ElMessage.error('提交失败: ' + res.msg)
        }
    } catch (error) {
        console.error('提交申请失败:', error)
        ElMessage.error('提交失败，请稍后重试')
    } finally {
        submitting.value = false
    }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,700;1,400&family=Inter:wght@300;400;600;800&display=swap');

.editorial-apply-page {
    background-color: #fdfdfd;
    min-height: 100vh;
    padding: 80px 40px;
    font-family: 'Inter', -apple-system, "PingFang SC", sans-serif;
    color: #1a1a1a;
}

.luxury-container {
    max-width: 850px;
    margin: 0 auto;
}

/* Header */
.editorial-header {
    text-align: center;
    margin-bottom: 60px;
}

.top-label {
    font-size: 10px;
    letter-spacing: 4px;
    color: #c5a059;
    font-weight: 800;
    text-transform: uppercase;
}

.editorial-title {
    font-family: 'Playfair Display', serif;
    font-size: 3rem;
    margin: 15px 0;
    font-weight: 700;
}

.editorial-title .italic {
    font-style: italic;
    font-weight: 400;
    color: #c5a059;
    margin-left: 10px;
}

.h-line {
    width: 50px;
    height: 1.5px;
    background: #1a1a1a;
    margin: 25px auto;
}

/* Steps - 极简排版 */
.editorial-steps {
    display: flex;
    justify-content: center;
    gap: 80px;
    margin-bottom: 80px;
}

.step-node {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
    color: #d1d1d1;
    transition: 0.5s cubic-bezier(0.19, 1, 0.22, 1);
}

.step-node.active {
    color: #1a1a1a;
    transform: translateY(-5px);
}

.step-node.passed {
    color: #c5a059;
}

.node-index {
    font-size: 12px;
    font-weight: 800;
    font-family: 'Playfair Display';
}

.node-name {
    font-size: 11px;
    letter-spacing: 2px;
    font-weight: 600;
}

/* Form Components */
.section-meta {
    font-size: 10px;
    font-weight: 800;
    color: #c5a059;
    margin-bottom: 30px;
    letter-spacing: 2px;
    border-left: 3px solid #c5a059;
    padding-left: 12px;
}

.luxury-input,
.luxury-textarea {
    width: 100%;
    border: none;
    border-bottom: 1px solid #eee;
    padding: 15px 0;
    font-size: 15px;
    font-weight: 500;
    background: transparent;
    outline: none;
    transition: 0.3s;
    color: #1a1a1a;
}

.luxury-input:focus {
    border-bottom-color: #c5a059;
}

:deep(.el-form-item__label) {
    font-size: 10px !important;
    font-weight: 800 !important;
    color: #aaa !important;
    letter-spacing: 1px;
    margin-bottom: 0px !important;
}

/* Uploader - 模拟社论插图框 */
.editorial-uploader {
    width: 100%;
    height: 280px;
    border: 1px solid #f2f2f2;
    background: #fafafa;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: 0.3s;
}

.editorial-uploader:hover {
    border-color: #c5a059;
}

.upload-trigger {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 15px;
    color: #999;
}

.up-text {
    font-size: 11px;
    font-weight: 800;
    letter-spacing: 1px;
    color: #bbb;
}

.preview-box {
    width: 100%;
    height: 100%;
    position: relative;
}

.preview-box img {
    width: 100%;
    height: 100%;
    object-fit: contain;
}

.preview-box .overlay {
    position: absolute;
    inset: 0;
    background: rgba(26, 26, 26, 0.6);
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 11px;
    font-weight: 800;
    opacity: 0;
    transition: 0.3s;
}

.preview-box:hover .overlay {
    opacity: 1;
}

/* Buttons */
.editorial-footer {
    margin-top: 80px;
    display: flex;
    justify-content: flex-end;
    align-items: center;
    gap: 40px;
}

.black-btn {
    background: #1a1a1a;
    color: white;
    border: none;
    padding: 18px 45px;
    font-size: 11px;
    font-weight: 800;
    letter-spacing: 2px;
    cursor: pointer;
    transition: 0.4s;
}

.black-btn:hover {
    background: #c5a059;
    transform: translateY(-3px);
}

.gold-btn {
    background: #c5a059;
    color: white;
    border: none;
    padding: 18px 45px;
    font-size: 11px;
    font-weight: 800;
    letter-spacing: 2px;
    cursor: pointer;
}

.text-btn {
    background: none;
    border: none;
    font-size: 11px;
    font-weight: 800;
    letter-spacing: 1px;
    color: #bbb;
    cursor: pointer;
}

.text-btn:hover {
    color: #1a1a1a;
}

/* 结果页 */
.result-section {
    text-align: center;
    padding: 60px 0;
}

.success-icon {
    font-size: 50px;
    color: #c5a059;
    margin-bottom: 30px;
    font-weight: 200;
}

.result-title {
    font-family: 'Playfair Display', serif;
    font-size: 2.8rem;
    margin-bottom: 25px;
}

.result-desc {
    color: #888;
    line-height: 2;
    max-width: 500px;
    margin: 0 auto 50px;
    font-size: 14px;
}

/* 动画过渡 */
.fade-up-enter-active,
.fade-up-leave-active {
    transition: all 0.6s cubic-bezier(0.19, 1, 0.22, 1);
}

.fade-up-enter-from {
    opacity: 0;
    transform: translateY(40px);
}

.fade-up-leave-to {
    opacity: 0;
    transform: translateY(-40px);
}

.mt-40 {
    margin-top: 50px;
}

.luxury-select :deep(.el-select__wrapper) {
    box-shadow: none;
    border: 1px solid #e0e0e0;
    border-radius: 8px;
    padding: 0 12px;
    height: 48px;
    transition: 0.3s;
}

.luxury-select :deep(.el-select__wrapper:hover) {
    border-color: #c5a059;
}

.luxury-input-number :deep(.el-input-number__decrease),
.luxury-input-number :deep(.el-input-number__increase) {
    border: none;
    background: #f5f5f5;
}

.upload-hint {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-top: 8px;
    color: #34c759;
    font-size: 12px;
}

.result-summary {
    background: #f9f9f9;
    padding: 24px;
    border-radius: 12px;
    margin: 30px 0;
    text-align: left;
}

.result-summary h3 {
    margin-bottom: 16px;
    color: #1a1a1a;
    font-size: 16px;
    font-weight: 600;
}

.summary-item {
    display: flex;
    margin-bottom: 12px;
    line-height: 1.5;
}

.summary-item .label {
    width: 80px;
    color: #666;
    font-weight: 500;
}

.summary-item .value {
    color: #1a1a1a;
    flex: 1;
}
</style>