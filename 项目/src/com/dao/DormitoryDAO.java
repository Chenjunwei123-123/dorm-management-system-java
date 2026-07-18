package com.dao;

import com.model.Dormitory;
import java.util.List;
public interface DormitoryDAO {
    boolean addDormitory(Dormitory dorm); // 新增宿舍
    boolean deleteDormitory(String dormId); // 删除宿舍
    boolean updateDormitory(Dormitory dorm); // 修改宿舍基础信息
    Dormitory getById(String dormId); // 按宿舍号查
    List<Dormitory> getAll(); // 查询所有宿舍
    List<Dormitory> getByBuilding(String building); // 按楼栋查
    boolean checkDormIdExists(String dormId); // 校验宿舍号唯一性
    boolean updateRemainBed(String dormId, Integer remainBed); // 更新剩余床位
    boolean updateStatus(String dormId, String status); // 更新状态
}