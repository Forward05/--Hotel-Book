import request from '@/utils/request.js'

// 提交评论
export const submitReviewServie = (info) => {
    return request.post('review/user/submit', info)
}

// 获取用户评论列表
export const getUserReviewService = (params) => {
    return request.get('/review/user/page', params)
}


// 酒店经理获取评论列表
export const getHotelReviewService = (params) => {
    return request.get('/review/hotel/list', { params })
}


// 酒店回复评论
export const submitReplyService = (ManagerReplyDTO) => {
    return request.post('/review/hotel/reply', ManagerReplyDTO)
}

// 超级管理员获取评论列表 
export const getAdminReviewService = (params) => {
    return request.get('/review/admin/list', {
        params: params
    })
}

// 管理员审核
export const auditReviewService = (AdminReviewAuditDTO) => {
    return request.post('/review/admin/audit', AdminReviewAuditDTO)
}


// 获取酒店评价列表
export const getHotelReviews = (hotelId, params) => {
    return request({
        url: `/review/user/${hotelId}`,
        method: 'get',
        params
    })
}

// 获取酒店评价统计
export const getHotelReviewStat = (hotelId) => {
    return request({
        url: '/review/hotel/reviews/statistics',
        method: 'get',
        params: { hotelId }
    })
}