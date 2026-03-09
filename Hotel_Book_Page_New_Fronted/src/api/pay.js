import request from '@/utils/request.js'

export const PayService = (PayInfo) => {
    return request.post('/payment/pay', PayInfo)
}
