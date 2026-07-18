package com.dao;

import com.model.Admin;
public interface AdminDAO {
    Admin login(String username, String password); // 登录校验
    boolean addAdmin(Admin admin); // 新增管理员
    boolean deleteAdmin(Integer adminId); // 删除管理员
    boolean updateAdminPwd(Integer adminId, String newPwd); // 修改密码
}
