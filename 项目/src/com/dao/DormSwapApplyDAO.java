package com.dao;

import com.model.DormSwapApply;
import java.util.List;
public interface DormSwapApplyDAO {
    boolean addApply(DormSwapApply apply); // 提交换宿申请
    DormSwapApply getById(Integer applyId); // 按申请ID查
    List<DormSwapApply> getByStatus(String status); // 按状态查
    List<DormSwapApply> getByStudentId(String studentId); // 按学生学号查
    boolean updateStatus(Integer applyId, String status); // 更新审核状态
    boolean deleteApply(Integer applyId); // 删除申请
}
