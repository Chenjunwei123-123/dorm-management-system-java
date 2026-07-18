package com.view;

import com.controller.DormRepairApplyController;
import com.controller.DormSwapApplyController;
import com.controller.StudentController;
import com.model.Student;
import com.util.AlertUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 学生主视图（含个人信息+报修/换宿申请 + 退出登录，修复studentId报错）
 */
public class StudentMainView extends JFrame {
    private StudentController studentController = new StudentController();
    private DormRepairApplyController repairController = new DormRepairApplyController();
    private DormSwapApplyController swapController = new DormSwapApplyController();
    private String studentId; // 成员变量
    private Student student;

    // 信息展示标签
    private JLabel lblName, lblMajor, lblGrade, lblGender, lblDormId;

    // ========== 构造方法增加studentId非空校验 ==========
    public StudentMainView(String studentId) {
        // 1. 第一步校验：studentId不能为空/空字符串
        if (studentId == null || studentId.trim().isEmpty()) {
            AlertUtil.showError("学号不能为空！");
            this.dispose(); // 关闭当前窗口
            new LoginView().setVisible(true); // 回到登录界面
            return; // 终止构造方法执行
        }

        this.studentId = studentId.trim(); // 去除空格，避免无效字符
        // 2. 第二步：查询学生信息，增加异常捕获
        try {
            this.student = studentController.getStudentById(this.studentId);
        } catch (Exception e) {
            AlertUtil.showError("查询学生信息失败：" + e.getMessage());
            e.printStackTrace();
            this.dispose();
            new LoginView().setVisible(true);
            return;
        }

        // 3. 第三步：校验查询结果，student不能为空
        if (this.student == null) {
            AlertUtil.showError("未查询到学号为【" + this.studentId + "】的学生信息！");
            this.dispose();
            new LoginView().setVisible(true);
            return;
        }

        // 窗口配置
        this.setTitle("宿舍管理系统-学生端（学号：" + this.studentId + "）");
        this.setSize(800, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setLayout(new BorderLayout());

        // 顶部：欢迎标题
        JPanel topPanel = new JPanel();
        JLabel welcomeLabel = new JLabel("宿舍管理系统 - 学生个人中心", JLabel.CENTER);
        welcomeLabel.setFont(new Font("宋体", Font.BOLD, 20));
        topPanel.add(welcomeLabel);
        this.add(topPanel, BorderLayout.NORTH);

        // 中间：个人信息 + 申请面板（左右布局）
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridLayout(1, 2, 20, 0));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 左侧：个人信息面板
        JPanel infoPanel = new JPanel();
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("个人信息"),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        infoPanel.setLayout(new GridLayout(3, 4, 20, 10));
        // 初始化信息标签
        lblName = new JLabel();
        lblMajor = new JLabel();
        lblGrade = new JLabel();
        lblGender = new JLabel();
        lblDormId = new JLabel();
        // 添加信息项
        infoPanel.add(new JLabel("学号："));
        infoPanel.add(new JLabel(this.studentId)); // 用校验后的studentId
        infoPanel.add(new JLabel("姓名："));
        infoPanel.add(lblName);
        infoPanel.add(new JLabel("专业："));
        infoPanel.add(lblMajor);
        infoPanel.add(new JLabel("年级："));
        infoPanel.add(lblGrade);
        infoPanel.add(new JLabel("性别："));
        infoPanel.add(lblGender);
        infoPanel.add(new JLabel("宿舍号："));
        infoPanel.add(lblDormId);
        centerPanel.add(infoPanel);

        // 右侧：申请功能面板
        JPanel applyPanel = new JPanel();
        applyPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("申请功能"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        applyPanel.setLayout(new GridLayout(2, 1, 10, 10));
        // 报修申请按钮
        JButton repairBtn = new JButton("提交报修申请");
        repairBtn.setFont(new Font("宋体", Font.PLAIN, 14));
        applyPanel.add(repairBtn);
        // 换宿申请按钮
        JButton swapBtn = new JButton("提交换宿申请");
        swapBtn.setFont(new Font("宋体", Font.PLAIN, 14));
        applyPanel.add(swapBtn);
        centerPanel.add(applyPanel);

        this.add(centerPanel, BorderLayout.CENTER);

        // 底部：刷新按钮 + 退出登录按钮
        JPanel btnPanel = new JPanel();
        btnPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 10));
        // 刷新按钮
        JButton refreshBtn = new JButton("刷新个人信息");
        refreshBtn.setFont(new Font("宋体", Font.PLAIN, 14));
        btnPanel.add(refreshBtn);
        // 退出登录按钮
        JButton logoutBtn = new JButton("退出登录");
        logoutBtn.setFont(new Font("宋体", Font.PLAIN, 14));
        logoutBtn.setForeground(Color.RED);
        logoutBtn.setPreferredSize(new Dimension(100, 30));
        btnPanel.add(logoutBtn);
        this.add(btnPanel, BorderLayout.SOUTH);

        // 加载个人信息
        loadStudentInfo();

        // ========== 报修申请按钮事件（增加student非空防御） ==========
        repairBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 防御性校验：防止student被意外置空
                if (student == null) {
                    AlertUtil.showWarning("个人信息已失效，请刷新或重新登录！");
                    loadStudentInfo();
                    return;
                }
                // 弹出报修申请表单
                JDialog repairDialog = new JDialog(StudentMainView.this, "提交报修申请", true);
                repairDialog.setSize(400, 300);
                repairDialog.setLocationRelativeTo(StudentMainView.this);
                JPanel dialogContent = new JPanel();
                dialogContent.setLayout(new GridLayout(4, 2, 10, 10));
                dialogContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                repairDialog.setContentPane(dialogContent);

                // 表单组件（用student.getDormId()前先校验）
                dialogContent.add(new JLabel("报修宿舍："));
                JTextField tfDorm = new JTextField(student.getDormId() == null ? "" : student.getDormId());
                tfDorm.setEditable(false);
                dialogContent.add(tfDorm);

                dialogContent.add(new JLabel("报修类型："));
                String[] types = {"水电故障", "家具损坏", "网络问题", "其他"};
                JComboBox<String> cbType = new JComboBox<>(types);
                dialogContent.add(cbType);

                dialogContent.add(new JLabel("报修原因："));
                JTextArea taReason = new JTextArea();
                taReason.setLineWrap(true);
                dialogContent.add(new JScrollPane(taReason));

                // 提交按钮
                JButton submitBtn = new JButton("提交");
                submitBtn.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        String repairType = (String) cbType.getSelectedItem();
                        String reason = taReason.getText().trim();
                        if (reason.isEmpty()) {
                            AlertUtil.showWarning("报修原因不能为空！");
                            return;
                        }
                        // 提交申请（用校验后的studentId）
                        boolean success = repairController.submitRepairApply(StudentMainView.this.studentId,
                                tfDorm.getText(), repairType, reason);
                        if (success) {
                            AlertUtil.showInfo("报修申请提交成功！");
                            repairDialog.dispose();
                        } else {
                            AlertUtil.showError("报修申请提交失败！");
                        }
                    }
                });
                dialogContent.add(submitBtn);

                // 取消按钮
                JButton cancelBtn = new JButton("取消");
                cancelBtn.addActionListener(e1 -> repairDialog.dispose());
                dialogContent.add(cancelBtn);

                repairDialog.setVisible(true);
            }
        });

        // ========== 换宿申请按钮事件（增加student非空防御） ==========
        swapBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 防御性校验
                if (student == null) {
                    AlertUtil.showWarning("个人信息已失效，请刷新或重新登录！");
                    loadStudentInfo();
                    return;
                }
                // 弹出换宿申请表单
                JDialog swapDialog = new JDialog(StudentMainView.this, "提交换宿申请", true);
                swapDialog.setSize(400, 350);
                swapDialog.setLocationRelativeTo(StudentMainView.this);
                JPanel dialogContent = new JPanel();
                dialogContent.setLayout(new GridLayout(5, 2, 10, 10));
                dialogContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                swapDialog.setContentPane(dialogContent);

                // 表单组件
                dialogContent.add(new JLabel("原宿舍号："));
                JTextField tfOldDorm = new JTextField(student.getDormId() == null ? "" : student.getDormId());
                tfOldDorm.setEditable(false);
                dialogContent.add(tfOldDorm);

                dialogContent.add(new JLabel("目标宿舍号："));
                JTextField tfNewDorm = new JTextField();
                dialogContent.add(tfNewDorm);

                dialogContent.add(new JLabel("换宿原因："));
                JTextArea taReason = new JTextArea();
                taReason.setLineWrap(true);
                dialogContent.add(new JScrollPane(taReason));

                // 提交按钮
                JButton submitBtn = new JButton("提交");
                submitBtn.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        String newDorm = tfNewDorm.getText().trim();
                        String reason = taReason.getText().trim();
                        String oldDorm = tfOldDorm.getText().trim();

                        if (newDorm.isEmpty() || reason.isEmpty()) {
                            AlertUtil.showWarning("目标宿舍号和换宿原因不能为空！");
                            return;
                        }
                        if (newDorm.equals(oldDorm)) {
                            AlertUtil.showWarning("目标宿舍号不能和原宿舍号相同！");
                            return;
                        }
                        // 提交申请（用当前类的studentId，避免内部类作用域问题）
                        boolean success = swapController.submitSwapApply(StudentMainView.this.studentId,
                                oldDorm, newDorm, reason);
                        if (success) {
                            AlertUtil.showInfo("换宿申请提交成功！等待管理员审核");
                            swapDialog.dispose();
                        } else {
                            AlertUtil.showError("换宿申请提交失败！\n可能原因：\n1. 目标宿舍不存在\n2. 目标宿舍无剩余床位");
                        }
                    }
                });
                dialogContent.add(submitBtn);

                // 取消按钮
                JButton cancelBtn = new JButton("取消");
                cancelBtn.addActionListener(e1 -> swapDialog.dispose());
                dialogContent.add(cancelBtn);

                swapDialog.setVisible(true);
            }
        });

        // 刷新信息按钮事件
        refreshBtn.addActionListener(e -> loadStudentInfo());

        // ========== 退出登录按钮事件 ==========
        logoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int confirmResult = JOptionPane.showConfirmDialog(
                        StudentMainView.this,
                        "确定要退出登录吗？",
                        "退出确认",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (confirmResult == JOptionPane.YES_OPTION) {
                    // 清理登录信息
                    StudentMainView.this.studentId = null;
                    StudentMainView.this.student = null;
                    // 关闭当前界面
                    StudentMainView.this.dispose();
                    // 打开登录界面
                    new LoginView().setVisible(true);
                    AlertUtil.showInfo("已成功退出登录！");
                }
            }
        });
    }

    /**
     * 加载/刷新学生个人信息（增强版：重新查询数据库，避免缓存问题）
     */
    private void loadStudentInfo() {
        // 重新从数据库查询，保证信息最新
        try {
            this.student = studentController.getStudentById(this.studentId);
        } catch (Exception e) {
            AlertUtil.showError("刷新信息失败：" + e.getMessage());
            e.printStackTrace();
            return;
        }

        if (this.student != null) {
            lblName.setText(student.getName() == null ? "" : student.getName());
            lblMajor.setText(student.getMajor() == null ? "" : student.getMajor());
            lblGrade.setText(student.getGrade() == null ? "" : student.getGrade());
            lblGender.setText(student.getGender() == null ? "" : student.getGender());
            lblDormId.setText(student.getDormId() == null ? "" : student.getDormId());
        } else {
            lblName.setText("未查询到信息");
            lblMajor.setText("未查询到信息");
            lblGrade.setText("未查询到信息");
            lblGender.setText("未查询到信息");
            lblDormId.setText("未查询到信息");
            AlertUtil.showWarning("个人信息查询失败！请重新登录");
        }
    }
}