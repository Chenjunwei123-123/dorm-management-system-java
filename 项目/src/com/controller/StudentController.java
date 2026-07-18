package com.controller;

import com.dao.impl.StudentDAOImpl;
import com.model.Dormitory;
import com.model.Student;

import java.util.List;

/**
 * 学生控制器
 * 处理学生业务逻辑（查询、新增、判断是否存在）
 */
public class StudentController {
    // 变量名统一：studentDAO（避免拼写错误）
    private StudentDAOImpl studentDAO = new StudentDAOImpl();
    // 新增：注入DormitoryController，用于同步宿舍床位
    private DormitoryController dormController = new DormitoryController();

    /**
     * 【核心补充】判断学生是否存在（根据学号）
     * 解决!existStudentById报错的关键：补全该方法定义
     */
    public boolean existStudentById(String studentId) {
        // 1. 参数校验：学号不能为空
        if (studentId == null || studentId.trim().isEmpty()) {
            return false;
        }
        // 2. 调用DAO层查询学生，存在则返回true，否则false
        Student student = studentDAO.getById(studentId.trim());
        return student != null;
    }


    /**
     * 新增学生（若分配宿舍，自动扣减宿舍剩余床位）
     * @param student 学生对象
     * @return 添加成功返回true，失败返回false
     */
    public boolean addStudent(Student student) {
        // 1. 基础参数校验
        if (student == null) return false;
        String studentId = student.getStudentId();
        String name = student.getName();
        String major = student.getMajor();
        String grade = student.getGrade();
        String gender = student.getGender();
        String dormId = student.getDormId();

        // 校验必填字段
        if (studentId == null || studentId.trim().isEmpty() ||
                name == null || name.trim().isEmpty() ||
                major == null || major.trim().isEmpty() ||
                grade == null || grade.trim().isEmpty() ||
                gender == null || gender.trim().isEmpty()) {
            return false;
        }
        studentId = studentId.trim();
        dormId = (dormId == null) ? "" : dormId.trim();

        // 2. 校验学号是否已存在
        if (getStudentById(studentId) != null) {
            return false;
        }

        // 3. 若分配了宿舍，校验宿舍存在且有剩余床位
        boolean hasDorm = !dormId.isEmpty();
        if (hasDorm) {
            Dormitory dorm = dormController.getDormById(dormId);
            // 宿舍不存在 或 无剩余床位
            if (dorm == null || dorm.getRemainBed() <= 0) {
                return false;
            }
            // 先扣减宿舍床位（失败则直接返回）
            if (!dormController.updateDormRemainBed(dormId, -1)) {
                return false;
            }
        }

        // 4. 调用DAO添加学生
        boolean addSuccess = studentDAO.addStudent(student);

        // 5. 若添加失败，回滚宿舍床位
        if (hasDorm && !addSuccess) {
            dormController.updateDormRemainBed(dormId, +1);
        }

        return addSuccess;
    }

    /**
     * 补充实现：查询所有学生（管理员端用）
     */
    public List<Student> getAllStudents() {
        return studentDAO.getAll();
    }

    /**
     * 更新学生的宿舍号（供换宿申请审核使用）
     * @param studentId 学号
     * @param newDormId 新宿舍号
     * @return 更新成功返回true，失败返回false
     */
    public boolean updateStudentDormId(String studentId, String newDormId) {
        // 前置校验：学生必须存在 + 新宿舍号非空
        if (!existStudentById(studentId) || newDormId == null || newDormId.trim().isEmpty()) {
            return false;
        }
        return studentDAO.updateDormId(studentId, newDormId);
    }

    /**
     * 根据姓名查询学生（支持同名，返回列表）
     * @param name 学生姓名
     * @return 学生列表（无结果返回空列表）
     */
    public List<Student> getStudentsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return List.of();
        }
        return studentDAO.getByName(name);
    }

    /**
     * 根据学号查询学生完整信息
     * @param studentId 学号
     * @return 学生对象（null=不存在）
     */
    public Student getStudentById(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return null;
        }
        return studentDAO.getById(studentId);
    }

    /**
     * 按姓名/学号模糊查询
     * @param keyword 姓名/学号关键词
     * @return 匹配的学生列表
     */
    public List<Student> getStudentByKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }
        // 拼接模糊查询符，Controller层处理业务逻辑
        return studentDAO.findByKeyword("%" + keyword.trim() + "%");
    }

    /**
     * 按宿舍号查询学生
     * @param dormId 宿舍号
     * @return 该宿舍的学生列表
     */
    public List<Student> getStudentsByDormId(String dormId) {
        if (dormId == null || dormId.trim().isEmpty()) {
            return List.of();
        }
        // 修正：调用正确的变量名 studentDAO
        return studentDAO.findByDormId(dormId.trim());
    }
    // StudentController.java 中新增方法
    /**
     * 删除学生（同步回滚原宿舍剩余床位）
     * @param studentId 学号
     * @return 删除成功返回true，失败返回false
     */
    public boolean deleteStudent(String studentId) {
        // 1. 参数校验
        if (studentId == null || studentId.trim().isEmpty()) {
            return false;
        }
        studentId = studentId.trim();

        // 2. 校验学生是否存在，获取原宿舍号
        Student student = getStudentById(studentId);
        if (student == null) {
            return false;
        }
        String oldDormId = student.getDormId();

        // 3. 删除学生（DAO层操作）
        boolean deleteSuccess = studentDAO.deleteById(studentId);

        // 4. 若删除成功，同步回滚原宿舍床位（+1）
        if (deleteSuccess && oldDormId != null && !oldDormId.trim().isEmpty()) {
            dormController.updateDormRemainBed(oldDormId, +1);
        }

        return deleteSuccess;
    }


}