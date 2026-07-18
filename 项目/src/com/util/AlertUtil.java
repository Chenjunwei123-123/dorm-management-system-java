package com.util;

import javax.swing.*;

/**
 * 弹窗提示工具类
 * 统一管理系统中的提示框（警告、错误、信息）
 */
public class AlertUtil {
    // 信息提示框
    public static void showInfo(String msg) {
        JOptionPane.showMessageDialog(null, msg, "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    // 警告提示框
    public static void showWarning(String msg) {
        JOptionPane.showMessageDialog(null, msg, "警告", JOptionPane.WARNING_MESSAGE);
    }

    // 错误提示框
    public static void showError(String msg) {
        JOptionPane.showMessageDialog(null, msg, "错误", JOptionPane.ERROR_MESSAGE);
    }
}