package com.hnkj.campuspracticesystem.common;

import java.io.Serializable;

/**
 * 报名请求参数 VO
 */
public class ApplyRequestVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long projectId;

    // --- 手动 Getter 和 Setter ---
    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }
}