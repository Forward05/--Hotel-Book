import request from '@/utils/request.js'
import { useTokenStore } from '@/stores/token.js'

export const userRegisterService = (registerData) => {
    return request.post('/user/register', registerData);
}

export const userLoginService = (loginData) => {
    return request.post('/user/login', loginData);
}

// 获得用户信息
export const getUserInfoService = (id) => {
    return request.get(`/user/info/${id}`);
}

// export const updatePwdService = (pwd) => {
//     return request.post('/user/updatePwd', pwd,{
//         headers: {
//             'Content-Type': 'application/json;charset=UTF-8',
//             'Authorization': useTokenStore().token
//         }
//     });
// }

export const updatedInfoService = (id, updatedInfo) => {
    return request.put(`/user/info/${id}`, updatedInfo)
}

export const logoutService = (id) => {
    return request.post(`/user/logout/${id}`)
}

export const updateAvatarService = (avatarUrl) => {
    return request.patch(`/user/updateAvatar/${id}`, {}, { params: { avatarUrl } })
}

export const getMenusService = () => {
    return request.get(`/user/menus`)
}


// 分页获取消息
export const getNotificationList = (params) => {
    return request.get('/user/notification/list', params)
}

// 标记单条已读
export const markRead = (id) => {
    return request.put(`/user/notification/read/${id}`)
}

// 全部标记已读
export const markAllRead = () => {
    request.put('/user/notification/readAll')
}

// 发送消息
export function sendNotification(data) {
    return request({
        url: '/user/notification/send',
        method: 'POST',
        data
    })
}

// 获取发送者信息
export function getSenderInfo() {
    return request({
        url: '/user/notification/sender/info',
        method: 'GET'
    })
}

// 搜索用户
export function searchUsers(keyword) {
    return request({
        url: '/user/notification/search/users',
        method: 'GET',
        params: { keyword }
    })
}

// 获取发送统计
export function getSendStats() {
    return request({
        url: '/user/notification/stats',
        method: 'GET'
    })
}

// 删除消息
export function deleteNotification(id) {
    return request({
        url: `/user/notification/${id}`,
        method: 'DELETE'
    })
}


// 获取酒店管理员列表
export const getHotelManagers = (params) => {
    return request.get('/user/hotel-managers', { params })
}

// 更新用户状态
export const updateUserStatus = (params) => {
    return request.post('/user/update-status', params)
}

// 绑定/解绑酒店
export const manageUserHotel = (params) => {
    return request.post('/user/bind-hotel', params)
}
