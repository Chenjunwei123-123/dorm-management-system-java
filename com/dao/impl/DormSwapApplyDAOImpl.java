package com.dao.impl;

import com.dao.BaseDAO;
import com.model.DormSwapApply;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 换宿申请DAO实现类
 */
public class DormSwapApplyDAOImpl extends BaseDAO {

    /**
     * 新增换宿申请（生成applyId，适配Controller调用）
     */
    public boolean addSwapApply(DormSwapApply apply) {
        if (apply == null) {
            return false;
        }
        // SQL：仅保留数据库中实际存在的字段（移除audit_time/remark，避免字段不存在报错）
        String sql = "INSERT INTO dorm_swap_apply (student_id, old_dorm_id, new_dorm_id, reason, apply_time, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            int rows = executeUpdate(sql,
                    apply.getStudentId(),
                    apply.getOldDormId(),
                    apply.getNewDormId(),
                    apply.getReason(),
                    new Timestamp(apply.getApplyTime().getTime()),
                    apply.getStatus());
            return rows > 0;
        } catch (Exception e) {
            System.err.println("新增换宿申请失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 根据applyId查询换宿申请（核心修正：处理rs=null + 字段类型转换）
     */
    public DormSwapApply getById(String applyId) {
        if (applyId == null || applyId.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT * FROM dorm_swap_apply WHERE apply_id = ?";
        ResultSet rs = null;
        try {
            rs = executeQuery(sql, applyId);
            // 修正1：先校验rs是否为null，避免空指针
            if (rs == null) {
                System.err.println("查询换宿申请失败：ResultSet为空");
                return null;
            }
            // 修正2：遍历结果集（确保有数据）
            if (rs.next()) {
                DormSwapApply apply = new DormSwapApply();
                // 修正3：字段类型适配（apply_id若为INT，先getInt再转String）
                // 方式1：若apply_id是VARCHAR类型
                // apply.setApplyId(rs.getString("apply_id"));
                // 方式2：若apply_id是INT类型（推荐，避免类型转换异常）
                apply.setApplyId(String.valueOf(Integer.valueOf(String.valueOf(rs.getInt("apply_id")))));

                // 确保以下字段名和数据库表完全一致（大小写不敏感，但拼写必须对）
                apply.setStudentId(rs.getString("student_id"));
                apply.setOldDormId(rs.getString("old_dorm_id"));
                apply.setNewDormId(rs.getString("new_dorm_id"));
                apply.setReason(rs.getString("reason"));

                // 修正4：处理时间字段（避免字段不存在报错）
                Timestamp applyTime = rs.getTimestamp("apply_time");
                apply.setApplyTime(applyTime == null ? new Date() : applyTime);

                apply.setStatus(rs.getString("status"));
                return apply;
            }
        } catch (SQLException e) {
            System.err.println("查询换宿申请（applyId=" + applyId + "）失败：" + e.getMessage());
            e.printStackTrace();
        } finally {
            // 修正5：确保rs关闭（即使rs=null也不报错）
            closeResources(null, null, rs);
        }
        return null;
    }

    /**
     * 更新换宿申请状态（移除remark/audit_time，避免字段不存在报错）
     * 若需保留备注/审核时间，先执行SQL新增字段：
     * ALTER TABLE dorm_swap_apply ADD COLUMN remark VARCHAR(500) DEFAULT '';
     * ALTER TABLE dorm_swap_apply ADD COLUMN audit_time DATETIME DEFAULT NULL;
     */
    public boolean updateStatus(String applyId, String result, String remark) {
        if (applyId == null || result == null) {
            return false;
        }
        // 修正：仅更新status（移除remark/audit_time，避免字段不存在导致rs报错）
        String sql = "UPDATE dorm_swap_apply SET status = ? WHERE apply_id = ?";
        try {
            int rows = executeUpdate(sql, result, applyId);
            return rows > 0;
        } catch (Exception e) {
            System.err.println("更新换宿申请状态失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 查询学生的换宿申请（核心修正：处理rs=null + 字段类型）
     */
    public List<DormSwapApply> getByStudentId(String studentId) {
        List<DormSwapApply> list = new ArrayList<>();
        if (studentId == null || studentId.trim().isEmpty()) {
            return list;
        }
        String sql = "SELECT * FROM dorm_swap_apply WHERE student_id = ? ORDER BY apply_time DESC";
        ResultSet rs = null;
        try {
            rs = executeQuery(sql, studentId);
            if (rs == null) {
                return list;
            }
            while (rs.next()) {
                DormSwapApply apply = new DormSwapApply();
                // 适配apply_id的INT/VARCHAR类型
                apply.setApplyId(String.valueOf(Integer.valueOf(String.valueOf(rs.getInt("apply_id")))));
                apply.setStudentId(rs.getString("student_id"));
                apply.setOldDormId(rs.getString("old_dorm_id"));
                apply.setNewDormId(rs.getString("new_dorm_id"));
                apply.setReason(rs.getString("reason"));

                Timestamp applyTime = rs.getTimestamp("apply_time");
                apply.setApplyTime(applyTime == null ? new Date() : applyTime);

                apply.setStatus(rs.getString("status"));
                list.add(apply);
            }
        } catch (SQLException e) {
            System.err.println("查询学生换宿申请（studentId=" + studentId + "）失败：" + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(null, null, rs);
        }
        return list;
    }

    /**
     * 查询所有待审核的换宿申请（核心修正：处理rs=null + 字段类型）
     */
    public List<DormSwapApply> getPendingSwapApplies() {
        List<DormSwapApply> list = new ArrayList<>();
        String sql = "SELECT * FROM dorm_swap_apply WHERE status = '待审核' ORDER BY apply_time ASC";
        ResultSet rs = null;
        try {
            rs = executeQuery(sql);
            if (rs == null) {
                return list;
            }
            while (rs.next()) {
                DormSwapApply apply = new DormSwapApply();
                // 适配apply_id的INT/VARCHAR类型
                apply.setApplyId(String.valueOf(Integer.valueOf(String.valueOf(rs.getInt("apply_id")))));
                apply.setStudentId(rs.getString("student_id"));
                apply.setOldDormId(rs.getString("old_dorm_id"));
                apply.setNewDormId(rs.getString("new_dorm_id"));
                apply.setReason(rs.getString("reason"));

                Timestamp applyTime = rs.getTimestamp("apply_time");
                apply.setApplyTime(applyTime == null ? new Date() : applyTime);

                apply.setStatus(rs.getString("status"));
                list.add(apply);
            }
        } catch (SQLException e) {
            System.err.println("查询待审核换宿申请失败：" + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(null, null, rs);
        }
        return list;
    }
}