package com.model;

import java.util.Date;

/**
 * 换宿申请模型类（补充applyId的getter/setter）
 */
public class DormSwapApply {
    // 核心：定义applyId字段（确保和数据库类型一致）
    private String applyId; // 若数据库是INT，改为private int applyId;
    private String studentId;
    private String oldDormId;
    private String newDormId;
    private String reason;
    private Date applyTime;
    private String status;
    private String remark; // 可选：审核备注

    // 补充applyId的getter（核心：方法名必须是getApplyId）
    public String getApplyId() {
        return applyId;
    }

    // 补充applyId的setter
    public void setApplyId(String applyId) {
        this.applyId = applyId;
    }



    // 其他字段的getter/setter
    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getOldDormId() {
        return oldDormId;
    }

    public void setOldDormId(String oldDormId) {
        this.oldDormId = oldDormId;
    }

    public String getNewDormId() {
        return newDormId;
    }

    public void setNewDormId(String newDormId) {
        this.newDormId = newDormId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Date getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(Date applyTime) {
        this.applyTime = applyTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}