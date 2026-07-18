package com.controller;

import com.dao.impl.DormSwapApplyDAOImpl;
import com.model.DormSwapApply;
import com.model.Dormitory;

import java.util.Date;
import java.util.List;

/**
 * 换宿申请控制器（修正applyId空值、updateStatus参数匹配问题）
 */
public class DormSwapApplyController {
    private DormSwapApplyDAOImpl swapDAO = new DormSwapApplyDAOImpl();
    private StudentController studentController = new StudentController();
    private DormitoryController dormController = new DormitoryController();

    /**
     * 学生提交换宿申请
     */
    public boolean submitSwapApply(String studentId, String oldDormId, String newDormId, String reason) {
        // 强化参数校验
        if (studentId == null || studentId.trim().isEmpty() ||
                oldDormId == null || oldDormId.trim().isEmpty() ||
                newDormId == null || newDormId.trim().isEmpty() ||
                reason == null || reason.trim().isEmpty()) {
            return false;
        }
        // 不能申请相同宿舍
        if (oldDormId.trim().equals(newDormId.trim())) {
            return false;
        }
        // 目标宿舍是否有剩余床位
        Dormitory newDorm = dormController.getDormById(newDormId.trim());
        if (newDorm == null || newDorm.getRemainBed() <= 0) {
            return false;
        }
        // 构建申请对象
        DormSwapApply apply = new DormSwapApply();
        apply.setStudentId(studentId.trim());
        apply.setOldDormId(oldDormId.trim());
        apply.setNewDormId(newDormId.trim());
        apply.setReason(reason.trim());
        apply.setApplyTime(new Date());
        apply.setStatus("待审核");
        // 提交申请
        return swapDAO.addSwapApply(apply);
    }

    /**
     * 审核换宿申请（通过时同步更新宿舍床位）
     */
    public boolean auditSwapApply(String applyId, String result, String remark) {
        // 核心修正1：补充applyId空值校验
        if (applyId == null || applyId.trim().isEmpty() || result == null) {
            return false;
        }
        result = result.trim();
        remark = (remark == null) ? "" : remark.trim();

        // 1. 查询申请详情（确保applyId能查到数据）
        DormSwapApply apply = swapDAO.getById(applyId.trim());
        if (apply == null) {
            return false; // applyId不存在，直接返回失败
        }

        // 2. 审核不通过：直接更新状态
        if (!"通过".equals(result)) {
            return swapDAO.updateStatus(applyId.trim(), result, remark);
        }

        // 3. 审核通过：校验目标宿舍剩余床位 + 同步床位
        String oldDormId = apply.getOldDormId();
        String newDormId = apply.getNewDormId();

        // 校验目标宿舍是否存在且有床位
        Dormitory newDorm = dormController.getDormById(newDormId);
        if (newDorm == null || newDorm.getRemainBed() <= 0) {
            return false;
        }

        // 4. 目标宿舍剩余床位减1
        boolean updateNewDorm = dormController.updateDormRemainBed(newDormId, -1);
        if (!updateNewDorm) {
            return false;
        }

        // 5. 更新学生的宿舍号
        boolean updateStudent = studentController.updateStudentDormId(apply.getStudentId(), newDormId);
        if (!updateStudent) {
            // 学生更新失败，回滚目标宿舍床位
            dormController.updateDormRemainBed(newDormId, +1);
            return false;
        }

        // 6. 原宿舍剩余床位加1
        dormController.updateDormRemainBed(oldDormId, +1);

        // 核心修正2：调用DAO层正确的updateStatus方法（参数匹配）
        return swapDAO.updateStatus(applyId.trim(), "通过", remark);
    }

    /**
     * 查询学生的换宿申请
     */
    public List<DormSwapApply> getSwapAppliesByStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return List.of();
        }
        return swapDAO.getByStudentId(studentId.trim());
    }

    /**
     * 查询所有待审核的换宿申请
     */
    public List<DormSwapApply> getPendingSwapApplies() {
        return swapDAO.getPendingSwapApplies();
    }
}