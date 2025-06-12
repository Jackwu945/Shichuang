import { api } from '@/utils/request'

// 公告相关API
export const announcementApi = {
    // 获取所有公告（管理员）
    getAllAnnouncements: () => api.get('/announcements'),

    // 获取活跃公告（公开）
    getActiveAnnouncements: () => api.get('/announcements/active'),

    // 根据分类获取活跃公告
    getAnnouncementsByCategory: (category) => api.get(`/announcements/active/category/${category}`),

    // 获取公告详情
    getAnnouncementDetail: (id) => api.get(`/announcements/${id}`),

    // 创建公告（管理员）
    createAnnouncement: (data) => api.post('/announcements', data),

    // 更新公告（管理员）
    updateAnnouncement: (id, data) => api.put(`/announcements/${id}`, data),

    // 删除公告（管理员）
    deleteAnnouncement: (id) => api.delete(`/announcements/${id}`),

    // 学生端API
    student: {
        // 获取我的公告
        getMyAnnouncements: () => api.get('/announcements/student/my'),

        // 创建公告草稿
        createAnnouncement: (data) => api.post('/announcements/student', data),

        // 更新公告
        updateAnnouncement: (id, data) => api.put(`/announcements/student/${id}`, data),

        // 删除公告
        deleteAnnouncement: (id) => api.delete(`/announcements/student/${id}`),

        // 提交审核
        submitForReview: (id) => api.post(`/announcements/student/${id}/submit`, {})
    },

    // 管理员审核相关
    admin: {
        // 获取待审核公告
        getPendingAnnouncements: () => api.get('/announcements/admin/pending'),

        // 审核通过
        approveAnnouncement: (id, comment = '') => api.post(`/announcements/admin/${id}/approve`, { comment }),

        // 审核拒绝
        rejectAnnouncement: (id, comment) => api.post(`/announcements/admin/${id}/reject`, { comment })
    }
}

export default announcementApi