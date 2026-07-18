package com.model;

import java.util.Date;

/**
 * 报修申请模型类（补充applyId的getter/setter）
 */
public class DormRepairApply {
    // 核心：定义applyId字段（确保和数据库类型一致，String/int均可）
    private String applyId; // 若数据库是INT，改为private int applyId;
    private String studentId;
    private String dormId;
    private String repairType;
    private String reason;
    private Date applyTime;
    private String status;
    private String remark; // 可选：处理备注

    // 补充applyId的getter（核心：方法名必须是getApplyId，和视图中调用一致）
    public String getApplyId() {
        return applyId;
    }

    // 补充applyId的setter
    public void setApplyId(String applyId) {
        this.applyId = applyId;
    }



    // 其他字段的getter/setter（必须保留，确保视图能获取其他属性）
    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getDormId() {
        return dormId;
    }

    public void setDormId(String dormId) {
        this.dormId = dormId;
    }

    public String getRepairType() {
        return repairType;
    }

    public void setRepairType(String repairType) {
        this.repairType = repairType;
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

    public void setHandlerRemark(String handlerRemark) {
        this.remark = handlerRemark;
    }
}