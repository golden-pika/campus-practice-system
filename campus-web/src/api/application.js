// src/api/application.js
import request from '@/utils/request';

// --- 学生端接口 ---

// 1. 获取项目列表
export function getProjectList() {
    return request.get('/project/list');
}

// 2. 学生报名
export function applyProject(data) {
    // data: { projectId, studentId, resumeUrl, coverLetter }
    return request.post('/student/application/apply', data);
}

// 2. 查看我的申请列表
export function getMyApplications(studentId) {
    return request.get(`/student/application/my-list`, { params: { studentId } });
}

// 3. 取消申请
export function cancelApplication(appId, studentId) {
    return request.post('/student/application/cancel', null, {
        params: { appId, studentId }
    });
}

// 4. 编辑申请（审核拒绝后重新提交）
export function updateApplication(data) {
    // data: { id, resumeUrl, coverLetter }
    return request.put('/student/application/update', data);
}

// 5. 上传项目成果
export function uploadProject(data) {
    // data: FormData 对象
    return request.post('/student/application/upload', data, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    });
}

// --- 管理员端接口 ---

// 4. 获取某项目的申请列表 (待审核 + 已通过等)
// 注意：根据你的 Controller 方法名调整 URL，这里假设是 /admin/application/list
export function getProjectApplications(projectId) {
    return request.get(`/admin/application/list`, { params: { projectId } });
}

// --- 企业端接口 ---

// 5. 获取项目的报名列表（使用管理员端接口）
export function getEnterpriseProjectApplications(projectId) {
    return request.get(`/admin/application/list`, { 
        params: { 
            projectId: projectId
        } 
    });
}

// 5. 审核申请 (通过/拒绝)
export function auditApplication(data) {
    // data: { appId, pass (1/0), reason }
    return request.post('/project/application/audit', {
        appId: data.appId,
        pass: data.pass,
        reason: data.reason
    });
}

// 6. 导出已通过名单 (如果需要前端触发下载)
export function exportApprovedList(projectId) {
    // 注意：导出通常需要 blob 类型处理，这里简化为返回数据列表
    return request.get(`/admin/application/export`, { params: { projectId } });
}