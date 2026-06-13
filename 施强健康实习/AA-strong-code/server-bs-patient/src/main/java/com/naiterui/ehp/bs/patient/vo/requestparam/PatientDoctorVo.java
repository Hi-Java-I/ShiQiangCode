package com.naiterui.ehp.bs.patient.vo.requestparam;

import java.io.Serializable;

/**
 * 根据患者id查询私人医生列表参数

 * @version 2016年4月21日 下午3:16:34 by linhf
 */
public class PatientDoctorVo implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 4696591489976807372L;
    /**
     * /**
     * /**
     * 唯一标识
     */
    private Long patientId;
    /**
     * 页码
     */
    private int page;
    /**
     * 每页数量
     */
    private int num;

    public Long getPatientId() {
        return this.patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public int getPage() {
        return this.page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getNum() {
        return this.num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    @Override
    public String toString() {
        return "PatientDoctorVo{" + "patientId=" + this.patientId + ", page=" + this.page + ", num=" + this.num + '}';
    }
}
