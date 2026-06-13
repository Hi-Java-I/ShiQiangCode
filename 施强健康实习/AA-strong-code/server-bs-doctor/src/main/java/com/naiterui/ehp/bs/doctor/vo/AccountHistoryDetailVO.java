/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

import java.util.Date;

/**
 * 账户记录明细
 * @author guoyongxiang
 * @since 2.0.0
 */
public class AccountHistoryDetailVO extends AccountHistoryVO {

    /**
     * 患者ID：<code>patientId</code>
     */
    private Long patientId;
    /**
     * 备注：<code>remark</code>
     */
    private String remark;

    /**
     * 构造函数
     */
    public AccountHistoryDetailVO() {
        super();
    }

    /**
     * 构造函数
     * @param id
     * @param type
     * @param source
     * @param name
     * @param acount
     * @param createdAt
     * @param patientId
     * @param remark
     */
    public AccountHistoryDetailVO(Long id, Integer type, Integer source, String name,
            Integer acount, Date createdAt, Long patientId, String remark) {
        super(id, type, source, name, acount, createdAt);
        this.patientId = patientId;
        this.remark = remark;
    }

    /**
     * @return Long 取得域 patientId 的方法。
     */
    public Long getPatientId() {
        return patientId;
    }

    /**
     * @param patientId 对域 patientId 的设置方法.
     */
    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    /**
     * @return String 取得域 remark 的方法。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * @param remark 对域 remark 的设置方法.
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

}
