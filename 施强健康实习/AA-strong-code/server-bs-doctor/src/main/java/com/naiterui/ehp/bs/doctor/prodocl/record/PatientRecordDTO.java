package com.naiterui.ehp.bs.doctor.prodocl.record;

import com.naiterui.ehp.bp.bo.emr.MedicalRecordBO;

public class PatientRecordDTO {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    /** 添加操作 **/
    public static final int ADD = 0;
    /** 修改操作 **/
    public static final int UPDATE = 1;

    // 诊疗记录
    public MedicalRecordBO recordBO;
    // 用户删除的图片
    public String delPicUuids;
    // 操作类型(0：添加，1：更新)
    public Integer type;

    public MedicalRecordBO getRecordBO() {
        return recordBO;
    }

    public void setRecordBO(MedicalRecordBO recordBO) {
        this.recordBO = recordBO;
    }

    public String getDelPicUuids() {
        return delPicUuids;
    }

    public void setDelPicUuids(String delPicUuids) {
        this.delPicUuids = delPicUuids;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

}
