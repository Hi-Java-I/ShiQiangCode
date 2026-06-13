package com.naiterui.ehp.bs.patient.prodocl;

import java.util.Date;

/**
 * 肝病随访问卷记录
 * @since 1.0.0
 */
public class MHepatopathyRecord {

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 患者姓名
     */
    private String name;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 上次检查时间
     */
    private Date lastCheckAt;

    /**
     * 上次检查项目
     */
    private String lastCheckItem;

    /**
     * 创建时间
     */
    private Date createTime;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Date getLastCheckAt() {
        return lastCheckAt;
    }

    public void setLastCheckAt(Date lastCheckAt) {
        this.lastCheckAt = lastCheckAt;
    }

    public String getLastCheckItem() {
        return lastCheckItem;
    }

    public void setLastCheckItem(String lastCheckItem) {
        this.lastCheckItem = lastCheckItem;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

}
