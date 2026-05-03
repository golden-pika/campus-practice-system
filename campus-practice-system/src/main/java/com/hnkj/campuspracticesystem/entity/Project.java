package com.hnkj.campuspracticesystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;

// 如果没有用 Lombok，必须手动写 getter setter！
@TableName("project")
public class Project {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String title;
    private String description;
    private String requirements;
    private Long enterpriseId;
    private String enterpriseName;
    private Integer status; // 注意是 Integer
    private LocalDate startDate;
    private LocalDate endDate;
    private String tags; // 注意字段名是 tags
    private BigDecimal rewardAmount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer isDeleted;
    @TableField("max_students")
    private Integer maxStudents;

    @TableField("current_students")
    private Integer currentStudents;
    @Version
    private Integer version;       // 乐观锁版本号
    @TableField(exist = false)
    private Integer needAudit;     // 是否需要企业审核：1-需要审核，0-无需审核
    // --- 补全缺失的 name 方法 ---
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    // -------------------------

    // --- 必须手动生成下面这些方法 (IDEA快捷键: Alt+Insert -> Getter and Setter) ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getRequirements() { return requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }
    public Long getEnterpriseId() { return enterpriseId; }
    public void setEnterpriseId(Long enterpriseId) { this.enterpriseId = enterpriseId; }
    public String getEnterpriseName() { return enterpriseName; }
    public void setEnterpriseName(String enterpriseName) { this.enterpriseName = enterpriseName; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getMaxStudents() { return maxStudents; }
    public void setMaxStudents(Integer maxStudents) { this.maxStudents = maxStudents; }
    public Integer getCurrentStudents() { return currentStudents; }
    public void setCurrentStudents(Integer currentStudents) { this.currentStudents = currentStudents; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public BigDecimal getRewardAmount() { return rewardAmount; }
    public void setRewardAmount(BigDecimal rewardAmount) { this.rewardAmount = rewardAmount; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
    public Integer getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Integer isDeleted) { this.isDeleted = isDeleted; }
    public Integer getMaxCount() { return maxStudents; }
    public void setMaxCount(Integer maxCount) { this.maxStudents = maxCount; }

    public Integer getCurrentCount() { return currentStudents; }
    public void setCurrentCount(Integer currentCount) { this.currentStudents = currentCount; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    
    public Integer getNeedAudit() { return needAudit; }
    public void setNeedAudit(Integer needAudit) { this.needAudit = needAudit; }
}