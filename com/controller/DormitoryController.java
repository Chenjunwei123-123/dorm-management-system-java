package com.controller;

import com.dao.impl.DormitoryDAOImpl;
import com.model.Dormitory;
import com.model.Student;

import java.util.ArrayList;
import java.util.List;

public class DormitoryController {
    private DormitoryDAOImpl dormDAO = new DormitoryDAOImpl();

    /**
     * 根据宿舍号查询宿舍（含总床位，用于后续校验）
     */
    public Dormitory getDormById(String dormId) {
        if (dormId == null || dormId.trim().isEmpty()) {
            return null;
        }
        return dormDAO.getById(dormId);
    }

    /**
     * 更新宿舍剩余床位（新增核心校验）
     * @param dormId 宿舍号
     * @param changeNum 变化量（+1=床位增加，-1=床位减少）
     * @return 成功返回true，失败返回false
     */
    public boolean updateDormRemainBed(String dormId, int changeNum) {
        // 1. 先查询宿舍的当前状态（总床位、剩余床位）
        Dormitory dorm = getDormById(dormId);
        if (dorm == null) {
            return false;
        }

        // 2. 计算新的剩余床位，并校验合法性
        int newRemainBed = dorm.getRemainBed() + changeNum;
        if (newRemainBed < 0 || newRemainBed > dorm.getBedCount()) {
            // 剩余床位不能为负，也不能超过总床位
            return false;
        }

        // 3. 更新宿舍剩余床位 + 同步状态（满员/空闲）
        return dormDAO.updateRemainBed(dormId, newRemainBed);
    }

    /**
     * 更新宿舍剩余床位
     */
    public boolean updateDormRemainBed(String dormId, Integer newRemainBed) {
        // 校验：剩余床位不能为负数
        if (newRemainBed < 0 || dormId == null || dormId.trim().isEmpty()) {
            return false;
        }
        return dormDAO.updateRemainBed(dormId, newRemainBed);
    }

    /**
     * 新增宿舍（适配DataInitializer的调用参数）
     * @param dormId 宿舍号
     * @param building 楼栋
     * @param bedCount 总床位数
     * @param remainBed 剩余床位数
     * @param status 状态（空闲/满员）
     * @return 新增成功返回true，失败返回false
     */
    public boolean addDormitory(String dormId, String building, Integer bedCount, Integer remainBed, String status) {
        // 前置校验：核心参数不能为空 + 床位数合法
        if (dormId == null || dormId.trim().isEmpty() ||
                building == null || building.trim().isEmpty() ||
                bedCount == null || bedCount <= 0 ||
                remainBed == null || remainBed < 0 || remainBed > bedCount) {
            return false;
        }
        // 构建宿舍对象
        Dormitory dorm = new Dormitory();
        dorm.setDormId(dormId);
        dorm.setBuilding(building);
        dorm.setBedCount(bedCount);
        dorm.setRemainBed(remainBed);
        dorm.setStatus(status);
        // 调用DAO层新增方法
        return dormDAO.addDormitory(dorm);
    }

    /**
     * 查询所有宿舍信息
     */
    public List<Dormitory> getAllDormitories() {
        return dormDAO.getAllDormitories();
    }

    // DormitoryController.java 中新增方法
    /**
     * 新增宿舍（供管理员添加）
     */
    public boolean addDormitory(String dormId, String building, int bedCount, int remainBed, String status, String desc) {
        // 参数校验
        if (dormId == null || dormId.trim().isEmpty() || building == null || building.trim().isEmpty()) {
            return false;
        }
        if (bedCount <= 0 || remainBed < 0 || remainBed > bedCount) {
            return false;
        }
        // 校验宿舍号是否已存在
        if (getDormById(dormId) != null) {
            return false;
        }
        // 构建宿舍对象
        Dormitory dorm = new Dormitory();
        dorm.setDormId(dormId.trim());
        dorm.setBuilding(building.trim());
        dorm.setBedCount(bedCount);
        dorm.setRemainBed(remainBed);
        dorm.setStatus(status == null ? "正常" : status.trim());
        dorm.setDescription(desc == null ? "" : desc.trim());
        // 调用DAO新增
        return dormDAO.addDormitory(dorm);
    }

    /**
     * 获取所有宿舍号（供下拉选择使用）
     */
    public List<String> getAllDormIds() {
        List<Dormitory> dormList = getAllDormitories();
        List<String> dormIds = new ArrayList<>();
        for (Dormitory dorm : dormList) {
            dormIds.add(dorm.getDormId());
        }
        return dormIds;
    }

    /**
     * 删除宿舍（仅允许删除无学生的空宿舍）
     * @param dormId 宿舍号
     * @return 删除成功返回true，失败返回false
     */
    public boolean deleteDormitory(String dormId) {
        // 1. 参数校验
        if (dormId == null || dormId.trim().isEmpty()) {
            return false;
        }
        dormId = dormId.trim();

        // 2. 校验宿舍是否存在
        Dormitory dorm = getDormById(dormId);
        if (dorm == null) {
            return false;
        }

        // 3. 校验宿舍内是否有学生（关联StudentController查询）
        StudentController studentController = new StudentController();
        List<Student> dormStudents = studentController.getStudentsByDormId(dormId);
        if (!dormStudents.isEmpty()) {
            // 宿舍有学生，不允许删除
            return false;
        }

        // 4. 调用DAO删除宿舍
        return dormDAO.deleteById(dormId);
    }
}