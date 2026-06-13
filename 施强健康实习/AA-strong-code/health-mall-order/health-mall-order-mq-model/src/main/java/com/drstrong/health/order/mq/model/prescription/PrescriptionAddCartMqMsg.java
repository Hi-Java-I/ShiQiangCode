package com.drstrong.health.order.mq.model.prescription;

import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.bo.b2c.VirtualGoodsDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 处方添加购物车消息
 *
 * @Author zkp
 * @Date 2022/8/20 12:41
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PrescriptionAddCartMqMsg extends BaseMessage {

    private static final long serialVersionUID = -4979342772934387922L;

    /**
     * 处方类型 1-西药，2-中药，3-健康辅助方
     * @see PrescriptionTypeEnum
     */
    private Integer recommendType;

    /**
     * 处方id
     */
    private Long prescriptionId;

    /**
     * 处方失效时间
     */
    private Date expireAt;

    /**
     * 互联网医院 id
     */
    private Integer agencyId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    private VirtualGoodsDTO virtualGoods;
}
