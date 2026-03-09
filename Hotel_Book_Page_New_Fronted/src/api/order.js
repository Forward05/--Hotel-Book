import request from '@/utils/request.js'

//创建订单
export const createOrderService = (orderInfo) => {
    return request.post('/orders/create', orderInfo)
}

// 获取支付详情（含剩余秒数）
export const getPayDetailService = (orderNo) => {
    return request.get(`/orders/pay-detail/${orderNo}`)
}

//获取个人订单
export const getOrderListService = (userId, pageNum, pageSize, status) => {
    return request.get(`/orders/list/${userId}`, {
        params: { pageNum, pageSize, status: status === 0 ? null : status }
    })
}


// 手动取消订单
export const cancelOrderService = (orderNo) => {
    return request.post(`/orders/cancel/${orderNo}`)
}


// 获得数据图
export const getDashBoard = () => {
    return request.get('/orders/dashboard/all')
}

// 获取订单详情
export const getOrderDetailService = (orderNo) => {
    return request.get(`/orders/detail/${orderNo}`)
}

export const getHotelAllOrders = (params) => {
    return request.get('/orders/hotel-order-list', { params })
}

export const updateOrderStatus = (id, status) => {
    return request.get(`/orders/hotel-order-status/${id}`, status)
}