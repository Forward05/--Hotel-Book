import request from '@/utils/request.js'

// 获得酒店列表页面
export const getHotelPageService = (Info) => {
    return request.get('/hotel/list', { params: Info })
}

// 通过酒店Id获得酒店详情
export const getHotelDetailByIdService = (id, checkIn, checkOut) => {
    return request.get(`/hotel/${id}`, {
        params: { checkIn, checkOut }
    })
}

// ES全文搜索
export const searchHotelsService = (searchParams) => {
    return request.get('/hotel/search', { params: searchParams })
}

// 酒店管理员获得酒店信息
export const hotelForManagerService = () => {
    return request.get('/hotel/admin/Hotelmanager')
}

// 超级管理员搜索
export const searchHotelsForAdminService = (searchParams, tenantId) => {
    return request.get('/hotel/search/admin', {
        params: searchParams,
        headers: {
            'X-Tenant-Id': tenantId
        }
    })
}


// 管理员新增酒店
export const addHotelService = (tenantId) => {
    return request.post('/hotel/admin/manager/add', null, {
        params: {
            hotelId: tenantId
        }
    })
}

// 管理员新增标签
export const updateTagsService = (TagsInfo) => {
    return request.post('/hotel/admin/updateHotelTags', TagsInfo)
}


// 管理员新增设施
export const updateFacilityService = (Facility) => {
    return request.post('/hotel/admin/updateHotelFacility', Facility)
}


// 管理员新增政策
export const updatePolicyService = (PolicyInfo) => {
    return request.post('/hotel/admin/updateHotelPolicy', PolicyInfo)
}

// 管理员修改地址
export const updateAddressService = (addressInfo) => {
    return request.post('/hotel/admin/updateHotelAddress', addressInfo)
}

// 管理员修改酒店信息
export const updateHotelInfoService = (hotelInfo) => {
    return request.post('/hotel/admin/updateHotelInfo', hotelInfo)
}


// 获取酒店申请列表
export const getHotelApplyList = (params) => {
    return request({
        url: '/hotel/system/apply/list',
        method: 'get',
        params
    })
}

// 审核酒店申请
export const auditHotelApply = (data) => {
    return request({
        url: '/hotel/system/audit/apply',
        method: 'post',
        params: data
    })
}

export const hotelSubmitService = (HotelApplyDTO) => {
    return request.post('/hotel/submit', HotelApplyDTO)
}

// 酒店数据板
export const hotelDashBoardService = () => {
    return request.get('/hotel/dashboard/manager');
}

export const uploadLicenseUrlService = () => {
    
}

