package com.dao.impl;

import com.dao.BaseDAO;
import com.model.DormRepairApply;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 报修申请DAO实现类
 */
public class DormRepairApplyDAOImpl extends BaseDAO {

    /**
     * 提交报修申请
     */
    public boolean addRepairApply(DormRepairApply apply) {
        if (apply == null) return false;
        String sql = "INSERT INTO dorm_repair_apply (student_id, dorm_id, repair_type, reason, apply_time, status) VALUES (?, ?, ?, ?, ?, ?)";
        int rows = executeUpdate(sql,
                apply.getStudentId(),
                apply.getDormId(),
                apply.getRepairType(),
                apply.getReason(),
                apply.getApplyTime(),
                apply.getStatus());
        return rows > 0;
    }

    /**
     * 根据学号查询报修申请
     */
    public List<DormRepairApply> getByStudentId(String studentId) {
        List<DormRepairApply> list = new ArrayList<>();
        String sql = "SELECT * FROM dorm_repair_apply WHERE student_id = ? ORDER BY apply_time DESC";
        ResultSet rs = executeQuery(sql, studentId);
        try {
            while (rs.next()) {
                DormRepairApply apply = new DormRepairApply();
                apply.setApplyId(String.valueOf(rs.getInt("apply_id")));
                apply.setStudentId(rs.getString("student_id"));
                apply.setDormId(rs.getString("dorm_id"));
                apply.setRepairType(rs.getString("repair_type"));
                apply.setReason(rs.getString("reason"));
                apply.setApplyTime(rs.getDate("apply_time"));
                apply.setStatus(rs.getString("status"));
                apply.setHandlerRemark(rs.getString("handler_remark"));
                list.add(apply);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(null, null, rs);
        }
        return list;
    }

    /**
     * 查询所有待处理的报修申请
     */
    public List<DormRepairApply> getPendingRepairApplies() {
        List<DormRepairApply> list = new ArrayList<>();
        String sql = "SELECT * FROM dorm_repair_apply WHERE status = '待处理' ORDER BY apply_time DESC";
        ResultSet rs = executeQuery(sql);
        try {
            while (rs.next()) {
                DormRepairApply apply = new DormRepairApply();
                apply.setApplyId(String.valueOf(rs.getInt("apply_id")));
                apply.setStudentId(rs.getString("student_id"));
                apply.setDormId(rs.getString("dorm_id"));
                apply.setRepairType(rs.getString("repair_type"));
                apply.setReason(rs.getString("reason"));
                apply.setApplyTime(rs.getDate("apply_time"));
                apply.setStatus(rs.getString("status"));
                apply.setHandlerRemark(rs.getString("handler_remark"));
                list.add(apply);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(null, null, rs);
        }
        return list;
    }

    /**
     * 更新报修申请状态
     */
    public boolean updateRepairStatus(Integer applyId, String status, String remark) {
        String sql = "UPDATE dorm_repair_apply SET status = ?, handler_remark = ? WHERE apply_id = ?";
        int rows = executeUpdate(sql, status, remark, applyId);
        return rows > 0;
    }
}