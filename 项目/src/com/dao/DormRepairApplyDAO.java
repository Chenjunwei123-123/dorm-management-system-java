package com.dao;

import com.model.DormRepairApply;
import java.util.List;
public interface DormRepairApplyDAO {
    boolean addRepairApply(DormRepairApply apply); // 提交报修申请
    List<DormRepairApply> getByStatus(String status); // 按状态查
    List<DormRepairApply> getByStudentId(String studentId); // 按学生学号查
    List<DormRepairApply> getByBuilding(String building); // 按楼栋查（管理员查看）
    boolean updateProcess(Integer repairId, String status, String processDesc); // 管理员更新处理进度
}
