package com.model;

/**
 * 学生实体类
 * 对应数据库student表
 */
public class Student {
    private String studentId; // 学号（主键）
    private String name;      // 姓名
    private String major;     // 专业
    private String grade;     // 年级
    private String gender;    // 性别
    private String dormId;    // 宿舍号

    // 空参构造
    public Student() {}

    // 带参构造（新增学生用）
    public Student(String studentId, String name, String major, String grade, String gender, String dormId) {
        this.studentId = studentId;
        this.name = name;
        this.major = major;
        this.grade = grade;
        this.gender = gender;
        this.dormId = dormId;
    }

    // getter/setter
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getDormId() { return dormId; }
    public void setDormId(String dormId) { this.dormId = dormId; }
}