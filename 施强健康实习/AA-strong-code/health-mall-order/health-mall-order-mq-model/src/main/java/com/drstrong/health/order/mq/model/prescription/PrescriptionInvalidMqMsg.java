package com.drstrong.health.order.mq.model.prescription;

import com.drstrong.health.common.im.RecommendInvalidMessage;
import com.drstrong.health.common.mq.BaseMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;
import java.util.Set;

/**
 * 处方作废消息
 *
 * @Author zkp
 * @Date 2022/8/20 12:41
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionInvalidMqMsg extends BaseMessage {
    private static final long serialVersionUID = -8020490985637409630L;
    /**
     * 处方id
     */
    private Long prescriptionId;

    @ApiModelProperty("联合处方编号,联合处方时才有此项的值")
    private String parentPrescriptionSn;

    @ApiModelProperty("联合处方时,子处方实例的集合")
    private Map<Integer, Set<Long>> prescriptionTypeRecommendIdsMap;

    /**
     * 处方类型 {@link com.drstrong.health.order.constants.enums.PrescriptionTypeEnum}
     */
    private Integer type;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;


    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;


    /**
     * b2c父订单orderSn
     */
    private String b2cOrderSn;


    /**
     * 作废自定义消息体
     */
    private RecommendInvalidMessage recommendInvalidMessage;
}
