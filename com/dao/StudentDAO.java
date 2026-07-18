package com.dao;

import com.model.Student;
import java.util.List;
public interface StudentDAO {
    boolean addStudent(Student student); // 新增学生
    boolean deleteStudent(String studentId); // 删除学生
    boolean updateStudent(Student student); // 修改学生基础信息
    Student getById(String studentId); // 按学号查
    List<Student> getAll(); // 查询所有学生
    List<Student> getByDormId(String dormId); // 按宿舍号查
    List<Student> getByMajorGrade(String major, String grade); // 按专业/年级查
    List<Student> getByKeyWord(String keyWord); // 模糊查询（学号/姓名）
    boolean checkStudentIdExists(String studentId); // 校验学号唯一性
    boolean updateDormId(String studentId, String dormId); // 更新学生宿舍号
    List<Student> getStudentsByName(String name); // 按姓名查（适配姓名登录）
    boolean updateStudentPwd(String studentId, String newPwd); // 修改密码

}
