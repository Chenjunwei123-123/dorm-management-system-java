package com.controller;

import com.dao.impl.DormRepairApplyDAOImpl;
import com.model.DormRepairApply;

import java.util.Date;
import java.util.List;

/**
 * 报修申请控制器
 */
public class DormRepairApplyController {
    private DormRepairApplyDAOImpl repairDAO = new DormRepairApplyDAOImpl();

    /**
     * 学生提交报修申请
     */
    public boolean submitRepairApply(String studentId, String dormId, String repairType, String reason) {
        // 参数校验
        if (studentId == null || dormId == null || repairType == null || reason == null || reason.trim().isEmpty()) {
            return false;
        }
        // 构建申请对象
        DormRepairApply apply = new DormRepairApply();
        apply.setStudentId(studentId);
        apply.setDormId(dormId);
        apply.setRepairType(repairType);
        apply.setReason(reason.trim());
        apply.setApplyTime(new Date());
        apply.setStatus("待处理");
        // 提交申请
        return repairDAO.addRepairApply(apply);
    }

    /**
     * 管理员处理报修申请
     */
    public boolean handleRepairApply(Integer applyId, String status, String remark) {
        if (applyId == null || !("已处理".equals(status) || "已驳回".equals(status))) {
            return false;
        }
        return repairDAO.updateRepairStatus(applyId, status, remark == null ? "" : remark.trim());
    }

    /**
     * 查询学生的报修申请
     */
    public List<DormRepairApply> getRepairAppliesByStudentId(String studentId) {
        return repairDAO.getByStudentId(studentId);
    }

    /**
     * 查询所有待处理的报修申请
     */
    public List<DormRepairApply> getPendingRepairApplies() {
        return repairDAO.getPendingRepairApplies();
    }
}