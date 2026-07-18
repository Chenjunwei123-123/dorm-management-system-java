package com.dao.impl;

import com.dao.BaseDAO;
import com.model.Admin;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 管理员DAO实现类
 * 操作admin表的具体逻辑
 */
public class AdminDAOImpl extends BaseDAO {

    /**
     * 管理员登录（根据账号+密码查询）
     */
    public Admin login(String username, String password) {
        String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";
        ResultSet rs = executeQuery(sql, username, password);
        try {
            if (rs.next()) {
                Admin admin = new Admin();
                admin.setAdminId(rs.getInt("admin_id"));
                admin.setUsername(rs.getString("username"));
                admin.setPassword(rs.getString("password"));
                return admin;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(null, null, rs);
        }
        return null; // 登录失败
    }

    /**
     * 新增管理员
     */
    public boolean addAdmin(Admin admin) {
        String sql = "INSERT IGNORE INTO admin (username, password) VALUES (?, ?)";
        int rows = executeUpdate(sql, admin.getUsername(), admin.getPassword());
        return rows > 0;
    }

    /**
     * 修改管理员密码
     */
    public boolean updateAdminPwd(Integer adminId, String newPwd) {
        String sql = "UPDATE admin SET password = ? WHERE admin_id = ?";
        int rows = executeUpdate(sql, newPwd, adminId);
        return rows > 0;
    }
}