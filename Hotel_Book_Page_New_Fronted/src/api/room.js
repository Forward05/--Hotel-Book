import request from '@/utils/request.js'

// 房型添加更改
export const updateRoomtypeService = (RoomType) => {
    return request.post('/roomType/admin/updateRoomType', RoomType)
}


//添加房型
export const saveRoomTypeService = (RoomType) => {
    return request.post('/roomType', RoomType)
}
