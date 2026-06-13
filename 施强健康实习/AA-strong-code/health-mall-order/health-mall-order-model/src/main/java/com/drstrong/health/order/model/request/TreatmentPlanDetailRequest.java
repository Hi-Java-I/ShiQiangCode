package com.drstrong.health.order.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description TreatmentPlanDetailRequest
 * @since 2023/12/15
 */
@Data
@ApiModel("治疗方案明细请求体")
public class TreatmentPlanDetailRequest extends PageRequestVO implements Serializable {

    @ApiModelProperty("父订单号")
    private String parentOrderSn;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者电话")
    private String patientPhone;

    @ApiModelProperty("收货人电话")
    private String receiverPhone;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    private List<String> instanceSnList;

    @ApiModelProperty("患者ID")
    private List<Long> patientUcIdList;

    @ApiModelProperty("互联网医院id:1-海南 2-桐庐")
    private Long agencyId;

    @ApiModelProperty("订单创建开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createStartTime;

    @ApiModelProperty("订单创建结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createEndTime;

    @ApiModelProperty("支付开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payStartTime;

    @ApiModelProperty("支付结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payEndTime;

    @ApiModelProperty("医生ID集合")
    private List<Long> doctorIds;
}
