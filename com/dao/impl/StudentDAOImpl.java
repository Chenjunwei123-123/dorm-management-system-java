package com.dao.impl;

import com.dao.BaseDAO;
import com.model.Student;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生DAO实现类
 * 操作student表的具体逻辑（复用BaseDAO，避免重复写连接逻辑）
 */
public class StudentDAOImpl extends BaseDAO {

    /**
     * 根据学号查询学生
     */
    public Student getById(String studentId) {
        String sql = "SELECT * FROM student WHERE student_id = ?";
        ResultSet rs = executeQuery(sql, studentId);
        try {
            if (rs.next()) {
                Student student = new Student();
                student.setStudentId(rs.getString("student_id"));
                student.setName(rs.getString("name"));
                student.setMajor(rs.getString("major"));
                student.setGrade(rs.getString("grade"));
                student.setGender(rs.getString("gender"));
                student.setDormId(rs.getString("dorm_id"));
                return student;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(null, null, rs);
        }
        return null;
    }

    /**
     * 新增学生
     */
    public boolean add(Student student) {
        String sql = "INSERT INTO student (student_id, name, major, grade, gender, dorm_id) VALUES (?, ?, ?, ?, ?, ?)";
        int rows = executeUpdate(sql,
                student.getStudentId(),
                student.getName(),
                student.getMajor(),
                student.getGrade(),
                student.getGender(),
                student.getDormId());
        return rows > 0;
    }

    /**
     * 更新学生的宿舍号
     * @param studentId 学号
     * @param newDormId 新宿舍号
     * @return 更新成功返回true，失败返回false
     */
    public boolean updateDormId(String studentId, String newDormId) {
        if (studentId == null || newDormId == null) {
            return false;
        }
        // 执行更新SQL
        String sql = "UPDATE student SET dorm_id = ? WHERE student_id = ?";
        int rows = executeUpdate(sql, newDormId, studentId);
        return rows > 0;
    }

    /**
     * 根据姓名查询学生（支持同名）
     */
    public List<Student> getByName(String name) {
        String sql = "SELECT * FROM student WHERE name = ?";
        ResultSet rs = executeQuery(sql, name);
        List<Student> studentList = new ArrayList<>();
        try {
            while (rs.next()) {
                Student student = new Student();
                student.setStudentId(rs.getString("student_id"));
                student.setName(rs.getString("name"));
                student.setMajor(rs.getString("major"));
                student.setGrade(rs.getString("grade"));
                student.setGender(rs.getString("gender"));
                student.setDormId(rs.getString("dorm_id"));
                studentList.add(student);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(null, null, rs);
        }
        return studentList;
    }

    /**
     * 查询所有学生
     */
    public List<Student> getAll() {
        List<Student> studentList = new ArrayList<>();
        String sql = "SELECT * FROM student ORDER BY student_id"; // 按学号排序
        ResultSet rs = executeQuery(sql); // 复用BaseDAO的查询方法

        try {
            // 遍历结果集，封装成Student对象
            while (rs != null && rs.next()) {
                Student student = new Student();
                student.setStudentId(rs.getString("student_id")); // 数据库字段名要匹配
                student.setName(rs.getString("name"));
                student.setMajor(rs.getString("major"));
                student.setGrade(rs.getString("grade"));
                student.setGender(rs.getString("gender"));
                student.setDormId(rs.getString("dorm_id")); // 关联宿舍号
                studentList.add(student);
            }
        } catch (SQLException e) {
            System.err.println("查询所有学生失败：" + e.getMessage());
            e.printStackTrace();
        } finally {
            // 关闭ResultSet资源
            closeResources(null, null, rs);
        }
        return studentList;
    }

    /**
     * 按姓名/学号模糊查询（复用BaseDAO，统一连接方式）
     */
    public List<Student> findByKeyword(String keyword) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT student_id, name, major, grade, gender, dorm_id FROM student WHERE student_id LIKE ? OR name LIKE ?";
        // 复用BaseDAO的executeQuery，避免重复写Connection逻辑
        ResultSet rs = executeQuery(sql, keyword, keyword);

        try {
            while (rs != null && rs.next()) {
                Student s = new Student();
                s.setStudentId(rs.getString("student_id"));
                s.setName(rs.getString("name"));
                s.setMajor(rs.getString("major"));
                s.setGrade(rs.getString("grade"));
                s.setGender(rs.getString("gender"));
                s.setDormId(rs.getString("dorm_id"));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(null, null, rs);
        }
        return list;
    }

    /**
     * 按宿舍号查询学生（复用BaseDAO，统一连接方式）
     */
    public List<Student> findByDormId(String dormId) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT student_id, name, major, grade, gender, dorm_id FROM student WHERE dorm_id = ?";
        // 复用BaseDAO的executeQuery
        ResultSet rs = executeQuery(sql, dormId);

        try {
            while (rs != null && rs.next()) {
                Student s = new Student();
                s.setStudentId(rs.getString("student_id"));
                s.setName(rs.getString("name"));
                s.setMajor(rs.getString("major"));
                s.setGrade(rs.getString("grade"));
                s.setGender(rs.getString("gender"));
                s.setDormId(rs.getString("dorm_id"));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(null, null, rs);
        }
        return list;
    }

    public boolean deleteById(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return false;
        }
        String sql = "DELETE FROM student WHERE student_id = ?";
        int rows = executeUpdate(sql, studentId.trim());
        return rows > 0;
    }

    public boolean addStudent(Student student) {
        if (student == null) return false;
        String sql = "INSERT INTO student (student_id, name, major, grade, gender, dorm_id) VALUES (?, ?, ?, ?, ?, ?)";
        int rows = executeUpdate(sql,
                student.getStudentId().trim(),
                student.getName().trim(),
                student.getMajor().trim(),
                student.getGrade().trim(),
                student.getGender().trim(),
                student.getDormId() == null ? null : student.getDormId().trim());
        return rows > 0;
    }
}