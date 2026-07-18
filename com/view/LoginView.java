package com.view;

import com.controller.AdminController;
import com.controller.StudentController;
import com.model.Student;
import com.util.AlertUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class LoginView extends JFrame {
    // 组件
    private JTextField tfName; // 原tfUsername改为tfName（语义更清晰）
    private JPasswordField pfPassword;
    private JRadioButton rbAdmin;
    private JRadioButton rbStudent;
    private ButtonGroup bgRole;

    // 控制器
    private AdminController adminController = new AdminController();
    private StudentController studentController = new StudentController();

    public LoginView() {
        // 窗口配置
        this.setTitle("宿舍管理系统-登录");
        this.setSize(400, 300);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setLayout(new BorderLayout());

        // 顶部：标题
        JPanel topPanel = new JPanel();
        JLabel lblTitle = new JLabel("宿舍管理系统", JLabel.CENTER);
        lblTitle.setFont(new Font("宋体", Font.BOLD, 20));
        topPanel.add(lblTitle);
        this.add(topPanel, BorderLayout.NORTH);

        // 中间：登录表单
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridLayout(4, 2, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // ========== 关键修改1：账号框改为“姓名：” ==========
        centerPanel.add(new JLabel("姓名：")); // 原“账号：”改为“姓名：”
        tfName = new JTextField(); // 原tfUsername改为tfName
        centerPanel.add(tfName);

        // 密码框（不变）
        centerPanel.add(new JLabel("密码："));
        pfPassword = new JPasswordField();
        centerPanel.add(pfPassword);

        // 角色选择（不变）
        centerPanel.add(new JLabel("角色："));
        JPanel rolePanel = new JPanel();
        rbAdmin = new JRadioButton("管理员");
        rbStudent = new JRadioButton("学生");
        bgRole = new ButtonGroup();
        bgRole.add(rbAdmin);
        bgRole.add(rbStudent);
        rbAdmin.setSelected(true);
        rolePanel.add(rbAdmin);
        rolePanel.add(rbStudent);
        centerPanel.add(rolePanel);

        // 登录按钮
        JButton btnLogin = new JButton("登录");
        centerPanel.add(new JLabel());
        centerPanel.add(btnLogin);
        this.add(centerPanel, BorderLayout.CENTER);

        // 登录按钮事件
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
    }

    /**
     * 登录核心逻辑（适配姓名登录）
     */
    private void login() {
        // ========== 关键修改2：获取姓名输入 ==========
        String inputName = tfName.getText().trim(); // 原username改为inputName
        String password = new String(pfPassword.getPassword()).trim();

        // 空值校验
        if (inputName.isEmpty() || password.isEmpty()) {
            AlertUtil.showWarning("姓名/密码不能为空！");
            return;
        }

        try {
            // 管理员登录（逻辑不变，仅变量名适配）
            if (rbAdmin.isSelected()) {
                boolean success = adminController.login(inputName, password); // 管理员仍按账号（姓名）登录
                if (success) {
                    AlertUtil.showInfo("管理员登录成功！");
                    this.dispose();
                    new AdminMainView().setVisible(true);
                } else {
                    AlertUtil.showError("管理员账号/密码错误！");
                }
            }
            // ========== 关键修改3：学生登录逻辑（按姓名查） ==========
            else {
                // 1. 根据姓名查询学生
                List<Student> studentList = studentController.getStudentsByName(inputName);

                // 2. 无匹配姓名
                if (studentList.isEmpty()) {
                    AlertUtil.showError("未找到该姓名的学生！");
                    return;
                }

                // 3. 姓名重复（多个学生同名）
                if (studentList.size() > 1) {
                    StringBuilder tip = new StringBuilder("找到多个同名学生，请输入对应学号的密码：\n");
                    for (Student s : studentList) {
                        tip.append("- ").append(s.getName()).append("（学号：").append(s.getStudentId()).append("）\n");
                    }
                    AlertUtil.showWarning(tip.toString());
                    return;
                }

                // 4. 姓名唯一，校验密码（密码仍为完整学号）
                Student student = studentList.get(0);
                String correctPassword = student.getStudentId(); // 正确密码=该学生的完整学号
                if (password.equals(correctPassword)) {
                    AlertUtil.showInfo("学生登录成功！欢迎你，" + student.getName() + "同学（学号：" + student.getStudentId() + "）");
                    this.dispose();
                    new StudentMainView(student.getStudentId()).setVisible(true);
                } else {
                    AlertUtil.showError("密码错误！正确密码是你的完整学号：" + correctPassword);
                }
            }
        } catch (Exception e) {
            AlertUtil.showError("登录失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    // 程序入口
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginView().setVisible(true));
    }
}