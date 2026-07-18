package com.model;

/**
 * 管理员实体类
 * 对应数据库admin表
 */
public class Admin {
    private Integer adminId;  // 管理员ID
    private String username; // 登录账号
    private String password; // 登录密码

    // 空参构造
    public Admin() {}

    // 带参构造（新增管理员用）
    public Admin(Integer adminId, String username, String password) {
        this.adminId = adminId;
        this.username = username;
        this.password = password;
    }

    // getter/setter
    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}