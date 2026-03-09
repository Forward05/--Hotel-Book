import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '@/views/HomeView.vue'
import LoginView from '@/views/Login.vue'
import SelfView from '@/views/MySelf/selfPage.vue'
import Welcome from '@/views/Welcome.vue'
import AdminDashboard from '@/views/AdminDashBoard.vue'
import HotelInfo from '@/views/Hotel/HotelInfo.vue'
import HotelDetailVue from '@/views/Hotel/HotelDetail.vue'
import PaymentVue from '@/views/Order/Payment.vue'
import BookingConfirmVue from '@/views/Order/BookingConfirm.vue'
import MyOrderVue from '@/views/Order/MyOrder.vue'
import UserReviewVue from '@/views/Review/UserReview.vue'
import HotelManagementVue from '@/views/HotelManager/HotelManagement.vue'
import ReviewReplyVue from '@/views/HotelManager/ReviewReply.vue'
import MessageCenterVue from '@/views/MessageCenter.vue'
import HotelApplyVue from '@/views/MySelf/HotelApply.vue'
import HotelApplyAuditVue from '@/views/Admin/HotelApplyAudit.vue'
import HotelOrdersVue from '@/views/HotelManager/HotelOrders.vue'
import UserManageVue from '@/views/Admin/UserManage.vue'
import { useTokenStore } from '@/stores/token.js'


const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: LoginView },
  {
    path: '/home', component: HomeView, redirect: '/home/welcome', children: [
      { path: '', component: Welcome },
      { path: 'welcome', component: Welcome },
      { path: 'admin/dashboard', component: AdminDashboard },
      { path: '/Hotel/Info', component: HotelInfo },
      { path: '/Hotel/Detail/:id', component: HotelDetailVue },
      { path: '/user/self', component: SelfView },
      { path: '/booking', component: BookingConfirmVue },
      { path: '/payment', component: PaymentVue },
      { path: '/myself/order', component: MyOrderVue },
      { path: '/myself/review', component: UserReviewVue },
      { path: '/admin/hotels', component: HotelManagementVue },
      { path: '/admin/operate/reviews', component: ReviewReplyVue },
      { path: '/user/messagecenter', component: MessageCenterVue },
      { path: '/user/apply-hotel', component: HotelApplyVue },
      { path: '/admin/audit/apply', component: HotelApplyAuditVue },
      { path: '/admin/orders', component: HotelOrdersVue },
      { path: '/admin/users', component: UserManageVue }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: routes
})

router.beforeEach(async (to, from, next) => {
  const tokenStore = useTokenStore()
  const token = tokenStore.token

  // 假设用户信息里存了角色
  const roles = tokenStore.userInfo?.roles || []

  // 如果去的是管理页面
  if (to.path.startsWith('/admin')) {
    const isAdmin = roles.includes('ADMIN') || roles.includes('HOTEL_MANAGER')
    if (isAdmin) {
      next() // 管理员放行
    } else {
      ElMessage.error('权限不足，正在返回首页')
      next('/home') // 普通用户踢回首页
    }
  } else {
    next() // 普通页面（登录、首页）直接放行
  }
})

export default router