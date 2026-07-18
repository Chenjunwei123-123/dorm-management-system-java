package com.view;

import com.controller.DormRepairApplyController;
import com.controller.DormSwapApplyController;
import com.controller.DormitoryController;
import com.controller.StudentController;
import com.model.DormRepairApply;
import com.model.DormSwapApply;
import com.model.Dormitory;
import com.model.Student;
import com.util.AlertUtil;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * 管理员主视图（新增：删除宿舍功能 + 按钮渲染器/编辑器）
 */
public class AdminMainView extends JFrame {
    private StudentController studentController = new StudentController();
    private DormitoryController dormController = new DormitoryController();
    private DormRepairApplyController repairController = new DormRepairApplyController();
    private DormSwapApplyController swapController = new DormSwapApplyController();

    private String adminUsername;
    private JMenuItem handleRepair;
    private JMenuItem handleSwap;
    private JMenuItem logoutItem;

    // ========== 新增：按钮渲染器（让JTable显示按钮） ==========
    class ButtonRenderer extends DefaultTableCellRenderer {
        private JButton button;

        public ButtonRenderer() {
            button = new JButton();
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            // 如果单元格内容是JButton，渲染成按钮
            if (value instanceof JButton) {
                JButton btn = (JButton) value;
                button.setText(btn.getText()); // 同步按钮文字
                button.setForeground(btn.getForeground()); // 同步按钮文字颜色（如删除按钮的红色）
                button.setFont(btn.getFont()); // 同步字体
                // 适配表格选中状态的背景色
                button.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                return button;
            }
            // 非按钮类型用默认渲染
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        }
    }

    // ========== 新增：按钮编辑器（让JTable中的按钮可点击） ==========
    class ButtonEditor extends AbstractCellEditor implements TableCellEditor, ActionListener {
        private JButton button;
        private Object cellValue; // 存储当前单元格的按钮对象

        public ButtonEditor() {
            button = new JButton();
            button.addActionListener(this); // 绑定点击事件
            button.setFocusPainted(false); // 去掉点击后的焦点框，更美观
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.cellValue = value;
            // 如果是按钮，同步文字、颜色、字体
            if (value instanceof JButton) {
                JButton btn = (JButton) value;
                button.setText(btn.getText());
                button.setForeground(btn.getForeground());
                button.setFont(btn.getFont());
                button.setBackground(table.getBackground());
            }
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return cellValue;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            // 触发按钮原本的点击事件
            if (cellValue instanceof JButton) {
                ((JButton) cellValue).doClick(); // 模拟按钮点击
            }
            fireEditingStopped(); // 结束单元格编辑状态
        }
    }

    public AdminMainView(String adminUsername) {
        this.adminUsername = (adminUsername == null || adminUsername.trim().isEmpty())
                ? "未知管理员" : adminUsername.trim();

        // 窗口配置
        this.setTitle("宿舍管理系统-管理员端（账号：" + this.adminUsername + "）");
        this.setSize(1000, 700);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setLayout(new BorderLayout());

        // 顶部菜单条
        JMenuBar menuBar = new JMenuBar();

        // 1. 学生管理菜单
        JMenu studentMenu = new JMenu("学生管理");
        JMenuItem viewStudents = new JMenuItem("查看所有学生");
        JMenuItem addStudent = new JMenuItem("添加学生");
        JMenuItem editStudentDorm = new JMenuItem("修改学生宿舍");
        JMenuItem deleteStudent = new JMenuItem("删除学生");
        studentMenu.add(viewStudents);
        studentMenu.add(addStudent);
        studentMenu.add(editStudentDorm);
        studentMenu.add(deleteStudent);
        menuBar.add(studentMenu);

        // 2. 学生查询菜单
        JMenu studentQueryMenu = new JMenu("学生查询");
        JMenuItem queryByKeyword = new JMenuItem("按姓名/学号查询");
        JMenuItem queryByDorm = new JMenuItem("按宿舍号查询人员");
        studentQueryMenu.add(queryByKeyword);
        studentQueryMenu.add(queryByDorm);
        menuBar.add(studentQueryMenu);

        // 3. 宿舍管理菜单
        JMenu dormMenu = new JMenu("宿舍管理");
        JMenuItem viewDorms = new JMenuItem("查看所有宿舍");
        JMenuItem addDorm = new JMenuItem("添加宿舍");
        dormMenu.add(viewDorms);
        dormMenu.add(addDorm);
        menuBar.add(dormMenu);

        // 4. 申请处理菜单
        JMenu applyMenu = new JMenu("申请处理");
        this.handleRepair = new JMenuItem("处理报修申请");
        this.handleSwap = new JMenuItem("处理换宿申请");
        applyMenu.add(this.handleRepair);
        applyMenu.add(this.handleSwap);
        menuBar.add(applyMenu);

        // 5. 系统菜单
        JMenu systemMenu = new JMenu("系统");
        this.logoutItem = new JMenuItem("退出登录");
        this.logoutItem.setForeground(Color.RED);
        this.logoutItem.setFont(new Font("宋体", Font.PLAIN, 12));
        systemMenu.add(this.logoutItem);
        menuBar.add(systemMenu);

        this.setJMenuBar(menuBar);

        // 中间默认欢迎面板
        JPanel welcomePanel = new JPanel();
        JLabel welcomeLabel = new JLabel("欢迎使用宿舍管理系统-管理员端（当前账号：" + this.adminUsername + "）", JLabel.CENTER);
        welcomeLabel.setFont(new Font("宋体", Font.PLAIN, 18));
        welcomePanel.add(welcomeLabel);
        this.add(welcomePanel, BorderLayout.CENTER);

        // ========== 原有：添加学生功能 ==========
        addStudent.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JDialog addStuDialog = new JDialog(AdminMainView.this, "添加学生", true);
                addStuDialog.setSize(450, 350);
                addStuDialog.setLocationRelativeTo(AdminMainView.this);

                JPanel dialogContent = new JPanel();
                dialogContent.setLayout(new GridLayout(7, 2, 10, 10));
                dialogContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                addStuDialog.setContentPane(dialogContent);

                dialogContent.add(new JLabel("学号*："));
                JTextField tfStuId = new JTextField();
                dialogContent.add(tfStuId);

                dialogContent.add(new JLabel("姓名*："));
                JTextField tfName = new JTextField();
                dialogContent.add(tfName);

                dialogContent.add(new JLabel("专业*："));
                JTextField tfMajor = new JTextField();
                dialogContent.add(tfMajor);

                dialogContent.add(new JLabel("年级*："));
                JTextField tfGrade = new JTextField();
                dialogContent.add(tfGrade);

                dialogContent.add(new JLabel("性别*："));
                String[] genders = {"男", "女"};
                JComboBox<String> cbGender = new JComboBox<>(genders);
                dialogContent.add(cbGender);

                dialogContent.add(new JLabel("宿舍号："));
                List<String> allDormIds = dormController.getAllDormIds();
                String[] dormOptions = new String[allDormIds.size() + 1];
                dormOptions[0] = "";
                for (int i = 0; i < allDormIds.size(); i++) {
                    dormOptions[i + 1] = allDormIds.get(i);
                }
                JComboBox<String> cbDormId = new JComboBox<>(dormOptions);
                dialogContent.add(cbDormId);

                JButton confirmBtn = new JButton("添加");
                confirmBtn.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        String stuId = tfStuId.getText().trim();
                        String name = tfName.getText().trim();
                        String major = tfMajor.getText().trim();
                        String grade = tfGrade.getText().trim();
                        String gender = (String) cbGender.getSelectedItem();
                        String dormId = (String) cbDormId.getSelectedItem();
                        dormId = (dormId == null) ? "" : dormId.trim();

                        if (stuId.isEmpty() || name.isEmpty() || major.isEmpty() || grade.isEmpty()) {
                            AlertUtil.showWarning("带*的字段为必填项！");
                            return;
                        }

                        Student student = new Student();
                        student.setStudentId(stuId);
                        student.setName(name);
                        student.setMajor(major);
                        student.setGrade(grade);
                        student.setGender(gender);
                        student.setDormId(dormId.isEmpty() ? null : dormId);

                        boolean success = studentController.addStudent(student);

                        if (success) {
                            AlertUtil.showInfo("学生【" + name + "（学号：" + stuId + "）】添加成功！");
                            addStuDialog.dispose();
                            viewStudents.doClick();
                        } else {
                            if (studentController.getStudentById(stuId) != null) {
                                AlertUtil.showError("添加失败！学号【" + stuId + "】已存在");
                            } else if (!dormId.isEmpty() && dormController.getDormById(dormId) == null) {
                                AlertUtil.showError("添加失败！宿舍【" + dormId + "】不存在");
                            } else if (!dormId.isEmpty() && dormController.getDormById(dormId).getRemainBed() <= 0) {
                                AlertUtil.showError("添加失败！宿舍【" + dormId + "】无剩余床位");
                            } else {
                                AlertUtil.showError("添加失败！请检查参数是否正确");
                            }
                        }
                    }
                });
                dialogContent.add(confirmBtn);

                JButton cancelBtn = new JButton("取消");
                cancelBtn.addActionListener(e1 -> addStuDialog.dispose());
                dialogContent.add(cancelBtn);

                addStuDialog.setVisible(true);
            }
        });

        // ========== 原有：删除学生功能 ==========
        deleteStudent.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String studentId = JOptionPane.showInputDialog(
                        AdminMainView.this,
                        "请输入要删除的学生学号：",
                        "删除学生",
                        JOptionPane.QUESTION_MESSAGE
                );
                if (studentId == null || studentId.trim().isEmpty()) {
                    AlertUtil.showWarning("学号不能为空！");
                    return;
                }
                studentId = studentId.trim();

                Student student = studentController.getStudentById(studentId);
                if (student == null) {
                    AlertUtil.showError("学号【" + studentId + "】的学生不存在！");
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(
                        AdminMainView.this,
                        "确认要删除学生【" + student.getName() + "（学号：" + studentId + "）】吗？\n删除后将同步释放原宿舍床位！",
                        "删除确认",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                boolean success = studentController.deleteStudent(studentId);
                if (success) {
                    AlertUtil.showInfo("学生【" + student.getName() + "】删除成功！原宿舍床位已释放");
                    viewStudents.doClick();
                } else {
                    AlertUtil.showError("删除失败！请检查学生是否存在或数据库连接");
                }
            }
        });

        // ========== 原有：添加宿舍功能 ==========
        addDorm.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JDialog addDormDialog = new JDialog(AdminMainView.this, "添加宿舍", true);
                addDormDialog.setSize(400, 300);
                addDormDialog.setLocationRelativeTo(AdminMainView.this);

                JPanel dialogContent = new JPanel();
                dialogContent.setLayout(new GridLayout(6, 2, 10, 10));
                dialogContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                addDormDialog.setContentPane(dialogContent);

                dialogContent.add(new JLabel("宿舍号："));
                JTextField tfDormId = new JTextField();
                dialogContent.add(tfDormId);

                dialogContent.add(new JLabel("楼栋："));
                JTextField tfBuilding = new JTextField();
                dialogContent.add(tfBuilding);

                dialogContent.add(new JLabel("总床位："));
                JTextField tfBedCount = new JTextField();
                dialogContent.add(tfBedCount);

                dialogContent.add(new JLabel("剩余床位："));
                JTextField tfRemainBed = new JTextField();
                dialogContent.add(tfRemainBed);

                dialogContent.add(new JLabel("状态："));
                String[] status = {"正常", "维修中", "停用"};
                JComboBox<String> cbStatus = new JComboBox<>(status);
                dialogContent.add(cbStatus);

                dialogContent.add(new JLabel("描述："));
                JTextField tfDesc = new JTextField();
                dialogContent.add(tfDesc);

                JButton confirmBtn = new JButton("添加");
                confirmBtn.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        String dormId = tfDormId.getText().trim();
                        String building = tfBuilding.getText().trim();
                        int bedCount;
                        int remainBed;
                        try {
                            bedCount = Integer.parseInt(tfBedCount.getText().trim());
                            remainBed = Integer.parseInt(tfRemainBed.getText().trim());
                        } catch (NumberFormatException ex) {
                            AlertUtil.showWarning("床位数量必须是数字！");
                            return;
                        }
                        String status = (String) cbStatus.getSelectedItem();
                        String desc = tfDesc.getText().trim();

                        boolean success = dormController.addDormitory(dormId, building, bedCount, remainBed, status, desc);
                        if (success) {
                            AlertUtil.showInfo("宿舍添加成功！");
                            addDormDialog.dispose();
                            viewDorms.doClick();
                        } else {
                            AlertUtil.showError("添加失败！请检查参数（宿舍号唯一/总床位>0/剩余床位≤总床位）");
                        }
                    }
                });
                dialogContent.add(confirmBtn);

                JButton cancelBtn = new JButton("取消");
                cancelBtn.addActionListener(e1 -> addDormDialog.dispose());
                dialogContent.add(cancelBtn);

                addDormDialog.setVisible(true);
            }
        });

        // ========== 核心修改：查看所有宿舍（新增删除宿舍按钮 + 绑定渲染器/编辑器） ==========
        viewDorms.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                List<Dormitory> dormList = dormController.getAllDormitories();
                if (dormList.isEmpty()) {
                    AlertUtil.showInfo("暂无宿舍数据！");
                    return;
                }
                // 表格列新增“删除”按钮，操作列改为两个按钮
                String[] columns = {"宿舍号", "楼栋", "总床位", "剩余床位", "状态", "描述", "操作1", "操作2"};
                DefaultTableModel model = new DefaultTableModel(columns, 0);
                for (Dormitory d : dormList) {
                    // 原有：查看人员按钮
                    JButton viewPersonBtn = new JButton("查看人员");
                    viewPersonBtn.setFont(new Font("宋体", Font.PLAIN, 12)); // 统一字体
                    viewPersonBtn.addActionListener(new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            String dormId = d.getDormId();
                            List<Student> dormStudents = studentController.getStudentsByDormId(dormId);
                            if (dormStudents.isEmpty()) {
                                AlertUtil.showInfo("【" + dormId + "】宿舍暂无入住学生！");
                                return;
                            }
                            String[] cols = {"学号", "姓名", "专业", "年级", "性别", "宿舍号"};
                            Object[][] data = new Object[dormStudents.size()][6];
                            for (int i = 0; i < dormStudents.size(); i++) {
                                Student s = dormStudents.get(i);
                                data[i][0] = s.getStudentId();
                                data[i][1] = s.getName();
                                data[i][2] = s.getMajor();
                                data[i][3] = s.getGrade();
                                data[i][4] = s.getGender();
                                data[i][5] = s.getDormId();
                            }
                            JTable dormTable = new JTable(new DefaultTableModel(data, cols));
                            dormTable.setFont(new Font("宋体", Font.PLAIN, 14));
                            dormTable.setRowHeight(25);
                            JPanel resultPanel = new JPanel(new BorderLayout());
                            JLabel title = new JLabel("宿舍【" + dormId + "】入住学生（总床位：" + d.getBedCount() + "，剩余：" + d.getRemainBed() + "）", JLabel.CENTER);
                            title.setFont(new Font("宋体", Font.BOLD, 14));
                            resultPanel.add(title, BorderLayout.NORTH);
                            resultPanel.add(new JScrollPane(dormTable), BorderLayout.CENTER);
                            updatePanel(resultPanel);
                        }
                    });

                    // 新增：删除宿舍按钮
                    JButton deleteDormBtn = new JButton("删除宿舍");
                    deleteDormBtn.setFont(new Font("宋体", Font.PLAIN, 12)); // 统一字体
                    deleteDormBtn.setForeground(Color.RED); // 红色突出显示
                    deleteDormBtn.addActionListener(new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            String dormId = d.getDormId();
                            // 1. 二次确认删除
                            int confirm = JOptionPane.showConfirmDialog(
                                    AdminMainView.this,
                                    "确认要删除宿舍【" + dormId + "】吗？\n注意：仅允许删除无学生的空宿舍！",
                                    "删除宿舍确认",
                                    JOptionPane.YES_NO_OPTION,
                                    JOptionPane.WARNING_MESSAGE
                            );
                            if (confirm != JOptionPane.YES_OPTION) {
                                return;
                            }

                            // 2. 调用控制器删除宿舍
                            boolean success = dormController.deleteDormitory(dormId);

                            // 3. 结果提示
                            if (success) {
                                AlertUtil.showInfo("宿舍【" + dormId + "】删除成功！");
                                // 刷新宿舍列表
                                viewDorms.doClick();
                            } else {
                                // 失败原因判断
                                List<Student> dormStudents = studentController.getStudentsByDormId(dormId);
                                if (!dormStudents.isEmpty()) {
                                    AlertUtil.showError("删除失败！宿舍【" + dormId + "】内有学生，请先移出学生再删除！");
                                } else if (dormController.getDormById(dormId) == null) {
                                    AlertUtil.showError("删除失败！宿舍【" + dormId + "】不存在！");
                                } else {
                                    AlertUtil.showError("删除失败！请检查数据库连接或权限！");
                                }
                            }
                        }
                    });

                    // 填充宿舍数据（新增deleteDormBtn到表格）
                    model.addRow(new Object[]{
                            d.getDormId(),
                            d.getBuilding(),
                            d.getBedCount(),
                            d.getRemainBed(),
                            d.getStatus(),
                            d.getDescription() == null ? "" : d.getDescription(),
                            viewPersonBtn,
                            deleteDormBtn // 新增删除按钮
                    });
                }
                JTable dormTable = new JTable(model);
                dormTable.setFont(new Font("宋体", Font.PLAIN, 14));
                dormTable.setRowHeight(35); // 增加行高，适配按钮显示
                dormTable.getColumnModel().getColumn(6).setPreferredWidth(90); // 操作1列宽度
                dormTable.getColumnModel().getColumn(7).setPreferredWidth(90); // 操作2列宽度

                // ========== 新增：绑定按钮渲染器/编辑器 ==========
                ButtonRenderer btnRenderer = new ButtonRenderer();
                ButtonEditor btnEditor = new ButtonEditor();
                // 给操作1列（查看人员）绑定
                dormTable.getColumnModel().getColumn(6).setCellRenderer(btnRenderer);
                dormTable.getColumnModel().getColumn(6).setCellEditor(btnEditor);
                // 给操作2列（删除宿舍）绑定
                dormTable.getColumnModel().getColumn(7).setCellRenderer(btnRenderer);
                dormTable.getColumnModel().getColumn(7).setCellEditor(btnEditor);

                updatePanel(new JScrollPane(dormTable));
            }
        });

        // ========== 原有：修改学生宿舍 ==========
        editStudentDorm.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String studentId = JOptionPane.showInputDialog(
                        AdminMainView.this,
                        "请输入要修改的学生学号：",
                        "修改学生宿舍",
                        JOptionPane.QUESTION_MESSAGE
                );
                if (studentId == null || studentId.trim().isEmpty()) {
                    AlertUtil.showWarning("学号不能为空！");
                    return;
                }
                studentId = studentId.trim();
                Student student = studentController.getStudentById(studentId);
                if (student == null) {
                    AlertUtil.showWarning("该学生不存在！");
                    return;
                }

                JDialog editDialog = new JDialog(AdminMainView.this, "修改学生宿舍", true);
                editDialog.setSize(400, 200);
                editDialog.setLocationRelativeTo(AdminMainView.this);

                JPanel dialogContent = new JPanel();
                dialogContent.setLayout(new GridLayout(3, 2, 10, 10));
                dialogContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                editDialog.setContentPane(dialogContent);

                dialogContent.add(new JLabel("学生姓名："));
                dialogContent.add(new JLabel(student.getName()));
                dialogContent.add(new JLabel("原宿舍号："));
                dialogContent.add(new JLabel(student.getDormId()));

                dialogContent.add(new JLabel("新宿舍号："));
                List<String> allDormIds = dormController.getAllDormIds();
                if (allDormIds.isEmpty()) {
                    AlertUtil.showWarning("暂无可用宿舍！");
                    editDialog.dispose();
                    return;
                }
                JComboBox<String> cbNewDorm = new JComboBox<>(allDormIds.toArray(new String[0]));
                dialogContent.add(cbNewDorm);

                JButton confirmBtn = new JButton("确认修改");
                String finalStudentId = studentId;
                confirmBtn.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        String newDormId = (String) cbNewDorm.getSelectedItem();
                        String oldDormId = student.getDormId();

                        if (newDormId.equals(oldDormId)) {
                            AlertUtil.showWarning("新宿舍号与原宿舍号一致！");
                            return;
                        }

                        if (!dormController.updateDormRemainBed(newDormId, -1)) {
                            AlertUtil.showError("新宿舍无剩余床位！");
                            return;
                        }
                        boolean success = studentController.updateStudentDormId(finalStudentId, newDormId);
                        if (success) {
                            dormController.updateDormRemainBed(oldDormId, +1);
                            AlertUtil.showInfo("学生宿舍修改成功！");
                            editDialog.dispose();
                            viewStudents.doClick();
                        } else {
                            dormController.updateDormRemainBed(newDormId, +1);
                            AlertUtil.showError("修改失败！");
                        }
                    }
                });
                dialogContent.add(confirmBtn);

                JButton cancelBtn = new JButton("取消");
                cancelBtn.addActionListener(e1 -> editDialog.dispose());
                dialogContent.add(cancelBtn);

                editDialog.setVisible(true);
            }
        });

        // ========== 原有：查看所有学生 ==========
        viewStudents.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                List<Student> studentList = studentController.getAllStudents();
                if (studentList.isEmpty()) {
                    AlertUtil.showInfo("暂无学生数据！");
                    return;
                }
                String[] columns = {"学号", "姓名", "专业", "年级", "性别", "宿舍号"};
                Object[][] data = new Object[studentList.size()][6];
                for (int i = 0; i < studentList.size(); i++) {
                    Student s = studentList.get(i);
                    data[i][0] = s.getStudentId();
                    data[i][1] = s.getName();
                    data[i][2] = s.getMajor();
                    data[i][3] = s.getGrade();
                    data[i][4] = s.getGender();
                    data[i][5] = s.getDormId();
                }
                updatePanel(new JScrollPane(new JTable(new DefaultTableModel(data, columns))));
            }
        });

        // ========== 原有：按姓名/学号查询学生 ==========
        queryByKeyword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String keyword = JOptionPane.showInputDialog(
                        AdminMainView.this,
                        "请输入学生姓名/学号：",
                        "学生查询",
                        JOptionPane.QUESTION_MESSAGE
                );
                if (keyword == null || keyword.trim().isEmpty()) {
                    AlertUtil.showWarning("查询关键词不能为空！");
                    return;
                }
                keyword = keyword.trim();
                List<Student> studentList = studentController.getStudentByKeyword(keyword);
                if (studentList.isEmpty()) {
                    AlertUtil.showInfo("未查询到【" + keyword + "】相关的学生信息！");
                    return;
                }
                String[] columns = {"学号", "姓名", "专业", "年级", "性别", "宿舍号"};
                Object[][] data = new Object[studentList.size()][6];
                for (int i = 0; i < studentList.size(); i++) {
                    Student s = studentList.get(i);
                    data[i][0] = s.getStudentId();
                    data[i][1] = s.getName();
                    data[i][2] = s.getMajor();
                    data[i][3] = s.getGrade();
                    data[i][4] = s.getGender();
                    data[i][5] = s.getDormId();
                }
                JTable resultTable = new JTable(new DefaultTableModel(data, columns));
                resultTable.setFont(new Font("宋体", Font.PLAIN, 14));
                resultTable.setRowHeight(25);
                updatePanel(new JScrollPane(resultTable));
            }
        });

        // ========== 原有：按宿舍号查询学生 ==========
        queryByDorm.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String dormId = JOptionPane.showInputDialog(
                        AdminMainView.this,
                        "请输入宿舍号（如：1号楼301）：",
                        "宿舍人员查询",
                        JOptionPane.QUESTION_MESSAGE
                );
                if (dormId == null || dormId.trim().isEmpty()) {
                    AlertUtil.showWarning("宿舍号不能为空！");
                    return;
                }
                dormId = dormId.trim();
                Dormitory dorm = dormController.getDormById(dormId);
                if (dorm == null) {
                    AlertUtil.showWarning("【" + dormId + "】宿舍不存在！");
                    return;
                }
                List<Student> dormStudents = studentController.getStudentsByDormId(dormId);
                if (dormStudents.isEmpty()) {
                    AlertUtil.showInfo("【" + dormId + "】宿舍暂无入住学生！");
                    return;
                }
                String[] columns = {"学号", "姓名", "专业", "年级", "性别", "宿舍号"};
                Object[][] data = new Object[dormStudents.size()][6];
                for (int i = 0; i < dormStudents.size(); i++) {
                    Student s = dormStudents.get(i);
                    data[i][0] = s.getStudentId();
                    data[i][1] = s.getName();
                    data[i][2] = s.getMajor();
                    data[i][3] = s.getGrade();
                    data[i][4] = s.getGender();
                    data[i][5] = s.getDormId();
                }
                JTable dormTable = new JTable(new DefaultTableModel(data, columns));
                dormTable.setFont(new Font("宋体", Font.PLAIN, 14));
                dormTable.setRowHeight(25);
                JPanel resultPanel = new JPanel(new BorderLayout());
                JLabel dormTitle = new JLabel("宿舍【" + dormId + "】入住学生（总床位：" + dorm.getBedCount() + "，剩余：" + dorm.getRemainBed() + "）", JLabel.CENTER);
                dormTitle.setFont(new Font("宋体", Font.BOLD, 14));
                resultPanel.add(dormTitle, BorderLayout.NORTH);
                resultPanel.add(new JScrollPane(dormTable), BorderLayout.CENTER);
                updatePanel(resultPanel);
            }
        });

        // ========== 原有：处理报修申请 ==========
        this.handleRepair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                List<DormRepairApply> repairList = repairController.getPendingRepairApplies();
                if (repairList.isEmpty()) {
                    AlertUtil.showInfo("暂无待处理的报修申请！");
                    return;
                }
                String[] columns = {"申请ID", "申请人学号", "报修宿舍", "报修类型", "报修原因", "申请时间", "操作"};
                DefaultTableModel model = new DefaultTableModel(columns, 0);
                for (DormRepairApply apply : repairList) {
                    JButton handleBtn = new JButton("处理");
                    handleBtn.setFont(new Font("宋体", Font.PLAIN, 12));
                    handleBtn.addActionListener(new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            JDialog handleDialog = new JDialog(AdminMainView.this, "处理报修申请", true);
                            handleDialog.setSize(400, 250);
                            handleDialog.setLocationRelativeTo(AdminMainView.this);
                            JPanel dialogContent = new JPanel();
                            dialogContent.setLayout(new GridLayout(3, 2, 10, 10));
                            dialogContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                            handleDialog.setContentPane(dialogContent);
                            dialogContent.add(new JLabel("处理结果："));
                            String[] results = {"已处理", "已驳回"};
                            JComboBox<String> cbResult = new JComboBox<>(results);
                            dialogContent.add(cbResult);
                            dialogContent.add(new JLabel("处理备注："));
                            JTextArea taRemark = new JTextArea();
                            taRemark.setLineWrap(true);
                            dialogContent.add(new JScrollPane(taRemark));
                            JButton confirmBtn = new JButton("确认");
                            confirmBtn.addActionListener(new ActionListener() {
                                @Override
                                public void actionPerformed(ActionEvent e) {
                                    String result = (String) cbResult.getSelectedItem();
                                    String remark = taRemark.getText().trim();
                                    boolean success = repairController.handleRepairApply(Integer.valueOf(apply.getApplyId().toString()), result, remark);
                                    if (success) {
                                        AlertUtil.showInfo("报修申请处理成功！");
                                        handleDialog.dispose();
                                        handleRepair.doClick();
                                    } else {
                                        AlertUtil.showError("处理失败！");
                                    }
                                }
                            });
                            dialogContent.add(confirmBtn);
                            JButton cancelBtn = new JButton("取消");
                            cancelBtn.addActionListener(e1 -> handleDialog.dispose());
                            dialogContent.add(cancelBtn);
                            handleDialog.setVisible(true);
                        }
                    });
                    String applyIdStr;
                    Object applyIdObj = apply.getApplyId();
                    if (applyIdObj == null) {
                        applyIdStr = "未知ID";
                    } else if (applyIdObj instanceof Integer) {
                        applyIdStr = applyIdObj.toString();
                    } else if (applyIdObj instanceof String) {
                        applyIdStr = (String) applyIdObj;
                    } else {
                        applyIdStr = applyIdObj.toString();
                    }
                    model.addRow(new Object[]{
                            applyIdStr,
                            apply.getStudentId(),
                            apply.getDormId(),
                            apply.getRepairType(),
                            apply.getReason(),
                            apply.getApplyTime(),
                            handleBtn
                    });
                }
                JTable repairTable = new JTable(model);
                repairTable.setFont(new Font("宋体", Font.PLAIN, 14));
                repairTable.setRowHeight(35);
                repairTable.getColumnModel().getColumn(6).setPreferredWidth(90);
                // 给报修申请的操作列也绑定渲染器/编辑器
                ButtonRenderer btnRenderer = new ButtonRenderer();
                ButtonEditor btnEditor = new ButtonEditor();
                repairTable.getColumnModel().getColumn(6).setCellRenderer(btnRenderer);
                repairTable.getColumnModel().getColumn(6).setCellEditor(btnEditor);
                updatePanel(new JScrollPane(repairTable));
            }
        });

        // ========== 原有：处理换宿申请 ==========
        this.handleSwap.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                List<DormSwapApply> swapList = swapController.getPendingSwapApplies();
                if (swapList.isEmpty()) {
                    AlertUtil.showInfo("暂无待审核的换宿申请！");
                    return;
                }
                String[] columns = {"申请ID", "申请人学号", "原宿舍", "目标宿舍", "换宿原因", "申请时间", "操作"};
                DefaultTableModel model = new DefaultTableModel(columns, 0);
                for (DormSwapApply apply : swapList) {
                    JButton auditBtn = new JButton("审核");
                    auditBtn.setFont(new Font("宋体", Font.PLAIN, 12));
                    auditBtn.addActionListener(new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            JDialog auditDialog = new JDialog(AdminMainView.this, "审核换宿申请", true);
                            auditDialog.setSize(400, 250);
                            auditDialog.setLocationRelativeTo(AdminMainView.this);
                            JPanel dialogContent = new JPanel();
                            dialogContent.setLayout(new GridLayout(3, 2, 10, 10));
                            dialogContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                            auditDialog.setContentPane(dialogContent);
                            dialogContent.add(new JLabel("审核结果："));
                            String[] results = {"通过", "驳回"};
                            JComboBox<String> cbResult = new JComboBox<>(results);
                            dialogContent.add(cbResult);
                            dialogContent.add(new JLabel("审核备注："));
                            JTextArea taRemark = new JTextArea();
                            taRemark.setLineWrap(true);
                            dialogContent.add(new JScrollPane(taRemark));
                            JButton confirmBtn = new JButton("确认");
                            confirmBtn.addActionListener(new ActionListener() {
                                @Override
                                public void actionPerformed(ActionEvent e) {
                                    String result = (String) cbResult.getSelectedItem();
                                    String remark = taRemark.getText().trim();
                                    boolean success = swapController.auditSwapApply(apply.getApplyId().toString(), result, remark);
                                    if (success) {
                                        AlertUtil.showInfo("换宿申请审核成功！");
                                        auditDialog.dispose();
                                        handleSwap.doClick();
                                    } else {
                                        AlertUtil.showError("审核失败！");
                                    }
                                }
                            });
                            dialogContent.add(confirmBtn);
                            JButton cancelBtn = new JButton("取消");
                            cancelBtn.addActionListener(e1 -> auditDialog.dispose());
                            dialogContent.add(cancelBtn);
                            auditDialog.setVisible(true);
                        }
                    });
                    String applyIdStr;
                    Object applyIdObj = apply.getApplyId();
                    if (applyIdObj == null) {
                        applyIdStr = "未知ID";
                    } else if (applyIdObj instanceof Integer) {
                        applyIdStr = applyIdObj.toString();
                    } else if (applyIdObj instanceof String) {
                        applyIdStr = (String) applyIdObj;
                    } else {
                        applyIdStr = applyIdObj.toString();
                    }
                    model.addRow(new Object[]{
                            applyIdStr,
                            apply.getStudentId(),
                            apply.getOldDormId(),
                            apply.getNewDormId(),
                            apply.getReason(),
                            apply.getApplyTime(),
                            auditBtn
                    });
                }
                JTable swapTable = new JTable(model);
                swapTable.setFont(new Font("宋体", Font.PLAIN, 14));
                swapTable.setRowHeight(35);
                swapTable.getColumnModel().getColumn(6).setPreferredWidth(90);
                // 给换宿申请的操作列也绑定渲染器/编辑器
                ButtonRenderer btnRenderer = new ButtonRenderer();
                ButtonEditor btnEditor = new ButtonEditor();
                swapTable.getColumnModel().getColumn(6).setCellRenderer(btnRenderer);
                swapTable.getColumnModel().getColumn(6).setCellEditor(btnEditor);
                updatePanel(new JScrollPane(swapTable));
            }
        });

        // ========== 原有：退出登录 ==========
        this.logoutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int confirmResult = JOptionPane.showConfirmDialog(
                        AdminMainView.this,
                        "确定要退出登录吗？",
                        "退出确认",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );
                if (confirmResult == JOptionPane.YES_OPTION) {
                    AdminMainView.this.adminUsername = null;
                    AdminMainView.this.dispose();
                    new LoginView().setVisible(true);
                    AlertUtil.showInfo("已成功退出登录！");
                }
            }
        });
    }

    public AdminMainView() {
        this("未知管理员");
    }

    private void updatePanel(JComponent newPanel) {
        this.getContentPane().removeAll();
        this.add(newPanel, BorderLayout.CENTER);
        this.revalidate();
        this.repaint();
    }
}