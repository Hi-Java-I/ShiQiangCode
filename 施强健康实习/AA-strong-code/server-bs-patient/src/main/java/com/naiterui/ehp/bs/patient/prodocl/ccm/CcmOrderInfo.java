package com.naiterui.ehp.bs.patient.prodocl.ccm;

import java.io.Serializable;
import java.util.Map;

import javax.persistence.Id;

import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 肠常美通知信息记录
 * @author zhoupeipei
 * @date 2019/4/9 下午8:48
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CcmOrderInfo implements Serializable {
    private static final long serialVersionUID = 6814714311441672222L;
    @Id
    private String id;
    /**
     * 订单id
     */
    private Long orderId;
    /**
     * 患者id
     */
    private Long patientId;
    /**
     * key:推荐id-value:医生id
     */
    private Map<Long,Long> recomMap;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Map<Long, Long> getRecomMap() {
        return recomMap;
    }

    public void setRecomMap(Map<Long, Long> recomMap) {
        this.recomMap = recomMap;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
