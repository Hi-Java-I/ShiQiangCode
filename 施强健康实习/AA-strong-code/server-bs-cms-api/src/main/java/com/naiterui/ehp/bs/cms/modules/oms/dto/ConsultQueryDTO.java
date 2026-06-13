package com.naiterui.ehp.bs.cms.modules.oms.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@ApiModel
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultQueryDTO {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("互联网医院")
    private Integer agencyId;

    /**
     * 其实是问诊的状态,3自动取消和4医生主动取消统一为5已取消
     */
    @ApiModelProperty("订单状态：0待支付、1进行中、2已结束、5已取消")
    private Integer orderStatus;

    @ApiModelProperty("订单支付状态（1:待支付，2:已支付，3：支付失败，4:支付中 5：订单已关闭 6：退款）")
    private Integer payStatus;

    @ApiModelProperty("支付方式：0微信、1支付宝")
    private Integer payWay;

    @ApiModelProperty("支付开始时间")
    private String payStartTime;

    @ApiModelProperty("支付结束时间")
    private String payEndTime;

    @ApiModelProperty("创建开始时间")
    private String createdStartTime;

    @ApiModelProperty("创建结束时间")
    private String createdEndTime;

    @ApiModelProperty("退款开始时间")
    private String refundStartTime;

    @ApiModelProperty("退款结束时间")
    private String refundEndTime;

    @ApiModelProperty("问诊id")
    private Long consultId;

    @ApiModelProperty("订单号")
    private String tradeSn;

    @ApiModelProperty("排序方式,asc升序、desc降序")
    private String orderBy;

    @ApiModelProperty("排序字段")
    private String orderByField;

    private String createTimeNotNUllFlag;

    private String payTimeNotNUllFlag;

    private String refundTimeNotNUllFlag;

    @ApiModelProperty("问诊来源：0：在线问诊  1：预约挂号")
    private Integer consultSource;

    @ApiModelProperty("发起人类型：0患者发起、1医生发起、2医助发起")
    private Integer creatorType;

    @ApiModelProperty("医生id")
    private Long doctorId;


    @ApiModelProperty("医生名字")
    private String doctorName;

    @ApiModelProperty("用户名字")
    private String userName;

    @ApiModelProperty("搜索字段")
    private String patientProfileSearchKey;

}
