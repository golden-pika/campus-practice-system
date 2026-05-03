package com.hnkj.campuspracticesystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/**
 * 用户实体类
 */
@TableName("sys_user") // 确保数据库表名是 user
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    // --- 字段定义 (根据你数据库的实际列名调整) ---

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    // 如果数据库列名是 username，这里不需要 @TableField
    // 如果数据库列名是 user_name，请加上 @TableField("user_name")
    private String username;

    private String password;

    private String role; // 假设你有角色字段，没有可以删掉

    // 如果有其他字段 (如 email, phone 等)，请在这里补充
    // private String email;
    // private String phone;

    // --- 手动编写的 Getter 和 Setter (核心！) ---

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    // --- 手动编写的 toString (方便调试) ---
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' + // 生产环境建议不打印密码
                ", role='" + role + '\'' +
                '}';
    }
}