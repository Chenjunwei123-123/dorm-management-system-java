package com.dao.impl;

import com.dao.BaseDAO;
import com.model.Dormitory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DormitoryDAOImpl extends BaseDAO {
    /**
     * 根据宿舍号查询宿舍
     */
    public Dormitory getById(String dormId) {
        String sql = "SELECT * FROM dormitory WHERE dorm_id = ?";
        ResultSet rs = executeQuery(sql, dormId);
        try {
            if (rs.next()) {
                Dormitory dorm = new Dormitory();
                dorm.setDormId(rs.getString("dorm_id"));
                dorm.setBuilding(rs.getString("building"));
                dorm.setBedCount(rs.getInt("bed_count"));
                dorm.setRemainBed(rs.getInt("remain_bed"));
                dorm.setStatus(rs.getString("status"));
                return dorm;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(null, null, rs);
        }
        return null;
    }

    /**
     * 更新宿舍剩余床位
     */
    public boolean updateRemainBed(String dormId, Integer newRemainBed) {
        String sql = "UPDATE dormitory SET remain_bed = ?, status = ? WHERE dorm_id = ?";
        // 同步更新宿舍状态：剩余床位>0为空闲，否则为满员
        String status = newRemainBed > 0 ? "空闲" : "满员";
        int rows = executeUpdate(sql, newRemainBed, status, dormId);
        return rows > 0;
    }

    /**
     * 新增宿舍（避免重复插入，使用INSERT IGNORE）
     * @param dorm 宿舍对象
     * @return 新增成功返回true，已存在/失败返回false
     */
    public boolean addDormitory(Dormitory dorm) {
        if (dorm == null || dorm.getDormId() == null || dorm.getBuilding() == null) {
            return false;
        }
        // 执行插入SQL（IGNORE避免主键重复报错）
        String sql = "INSERT IGNORE INTO dormitory (dorm_id, building, bed_count, remain_bed, status) VALUES (?, ?, ?, ?, ?)";
        int rows = executeUpdate(sql,
                dorm.getDormId(),
                dorm.getBuilding(),
                dorm.getBedCount(),
                dorm.getRemainBed(),
                dorm.getStatus());
        return rows > 0;
    }

    /**
     * 查询所有宿舍信息
     */
    public List<Dormitory> getAllDormitories() {
        List<Dormitory> list = new ArrayList<>();
        String sql = "SELECT * FROM dormitory ORDER BY dorm_id";
        ResultSet rs = executeQuery(sql);
        try {
            while (rs.next()) {
                Dormitory dorm = new Dormitory();
                dorm.setDormId(rs.getString("dorm_id"));
                dorm.setBuilding(rs.getString("building"));
                dorm.setBedCount(rs.getInt("bed_count"));
                dorm.setRemainBed(rs.getInt("remain_bed"));
                dorm.setStatus(rs.getString("status"));
                dorm.setDescription(rs.getString("description"));
                list.add(dorm);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(null, null, rs);
        }
        return list;
    }

    public boolean deleteById(String dormId) {
        if (dormId == null || dormId.trim().isEmpty()) {
            return false;
        }
        String sql = "DELETE FROM dormitory WHERE dorm_id = ?";
        int rows = executeUpdate(sql, dormId.trim());
        return rows > 0;
    }
}