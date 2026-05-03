package com.hnkj.campuspracticesystem.dto;

// 注意：这里不再需要 import lombok.Data;

public class ApplyDTO {
    // 1. 定义私有字段 (Private Fields)
    private Long projectId;
    private Long studentId;
    private String resumeUrl;
    private String coverLetter;

    // 2. 无参构造函数 (默认就有，但显式写出来是个好习惯)
    public ApplyDTO() {
    }

    // 3. 全参构造函数 (可选，方便测试或快速创建对象)
    public ApplyDTO(Long projectId, Long studentId, String resumeUrl, String coverLetter) {
        this.projectId = projectId;
        this.studentId = studentId;
        this.resumeUrl = resumeUrl;
        this.coverLetter = coverLetter;
    }

    // 4. Getter 和 Setter 方法 (核心部分！)

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getResumeUrl() {
        return resumeUrl;
    }

    public void setResumeUrl(String resumeUrl) {
        this.resumeUrl = resumeUrl;
    }

    public String getCoverLetter() {
        return coverLetter;
    }

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }
}