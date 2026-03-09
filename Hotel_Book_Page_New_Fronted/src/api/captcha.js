import request from '@/utils/request.js'

export const getCaptchaService = () => {
    return request.get('/captcha/generate')
}