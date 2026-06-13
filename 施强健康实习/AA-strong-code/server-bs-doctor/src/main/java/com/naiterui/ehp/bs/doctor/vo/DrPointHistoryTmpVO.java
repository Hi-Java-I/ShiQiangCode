package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * @author guoyongxiang
 * @date 2019-03-21 15:41
 * @since 1.0.0
 */
public class DrPointHistoryTmpVO implements Serializable {

    private static final long serialVersionUID = 6914609612575928974L;
    private int id;
    private long doctorId;
    private int point;
    private int type;
    private Long oid;
    private Date createdAt;
    private int status;
    private String name;
    private String remark;
    private Integer curPoint;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(long doctorId) {
        this.doctorId = doctorId;
    }

    public int getPoint() {
        return point;
    }

    public void setPoint(int point) {
        this.point = point;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public Long getOid() {
        return oid;
    }

    public void setOid(Long oid) {
        this.oid = oid;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getCurPoint() {
        return curPoint;
    }

    public void setCurPoint(Integer curPoint) {
        this.curPoint = curPoint;
    }
}
