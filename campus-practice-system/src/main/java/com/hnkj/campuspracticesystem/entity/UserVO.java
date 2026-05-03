package com.hnkj.campuspracticesystem.entity;

/**
 * 用户视图对象 (VO)
 * 用于向前端返回数据，刻意不包含密码字段
 * 注意：这里没有使用 Lombok，所有方法都是手写的
 */
public class UserVO {
    private Long id;
    private String username;
    private String role;

    // 默认构造方法
    public UserVO() {
    }

    // 全参构造方法 (可选，方便初始化)
    public UserVO(Long id, String username, String role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    // --- 手动编写的 Getter 和 Setter 方法 ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    // 如果需要 toString 方便打印日志，也可以手写一个
    @Override
    public String toString() {
        return "UserVO{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}