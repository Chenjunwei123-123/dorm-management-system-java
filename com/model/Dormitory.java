package com.model;

/**
 * 宿舍实体类
 * 补充 description 的 getter/setter
 */
public class Dormitory {
    private String dormId;        // 宿舍号
    private String building;      // 楼栋
    private Integer bedCount;     // 总床位
    private Integer remainBed;    // 剩余床位
    private String status;        // 状态（空闲/满员）
    private String description;   // 宿舍描述（新增字段）

    // 空参构造
    public Dormitory() {}

    // getter/setter（补充 description）
    public String getDormId() { return dormId; }
    public void setDormId(String dormId) { this.dormId = dormId; }
    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }
    public Integer getBedCount() { return bedCount; }
    public void setBedCount(Integer bedCount) { this.bedCount = bedCount; }
    public Integer getRemainBed() { return remainBed; }
    public void setRemainBed(Integer remainBed) { this.remainBed = remainBed; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    // 关键补充：description 的 getter/setter
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}