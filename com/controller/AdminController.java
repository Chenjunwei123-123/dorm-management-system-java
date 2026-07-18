package com.controller;

import com.dao.impl.AdminDAOImpl;
import com.model.Admin;

/**
 * 管理员控制器
 * 处理管理员业务逻辑（登录、新增、改密码）
 */
public class AdminController {
    private AdminDAOImpl adminDAO = new AdminDAOImpl();

    /**
     * 管理员登录
     */
    public boolean login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return false;
        }
        Admin admin = adminDAO.login(username, password);
        return admin != null;
    }

    /**
     * 新增管理员
     */
    public boolean addAdmin(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return false;
        }
        Admin admin = new Admin(null, username, password);
        return adminDAO.addAdmin(admin);
    }


//      修改管理员密码

    public boolean updateAdminPwd(Integer adminId, String newPwd) {
        if (adminId == null || newPwd == null || newPwd.trim().isEmpty()) {
            return false;
        }
        return adminDAO.updateAdminPwd(adminId, newPwd);
    }
}