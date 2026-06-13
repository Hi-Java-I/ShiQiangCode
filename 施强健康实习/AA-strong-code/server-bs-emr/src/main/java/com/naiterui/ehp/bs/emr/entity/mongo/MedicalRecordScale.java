package com.naiterui.ehp.bs.emr.entity.mongo;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * 病历量表祥情
 *
 * @author yingsu
 * @date 2018/11/14 10:34
 * @since 1.0.0
 */
@SuppressWarnings("unused")
public class MedicalRecordScale implements Serializable {
    private static final long serialVersionUID = 5735090489366615256L;
    /**
     * 量表业务id
     */
    private String extBizId;

    public MedicalRecordScale() {
    }

    public MedicalRecordScale(String extBizId) {
        this.extBizId = extBizId;
    }

    public String getExtBizId() {
        return this.extBizId;
    }

    public void setExtBizId(String extBizId) {
        this.extBizId = extBizId;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
