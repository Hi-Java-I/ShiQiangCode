package com.naiterui.ehp.bs.patient.vo.inquiry;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author: zkp
 * @Date: 2021/6/23
 */

@Data
@ApiModel(value = "DrCustomChargeVO", description = "问诊订单VO")
public class MessageConsultOrderVO {


    /**
     * 问诊状态 0：待支付 1：进行中 2:已结束 3：已取消 4：已删除
     */
    public static final Integer TO_PAY_STATUS = 0;
    public static final Integer DOING_STATUS = 1;
    public static final Integer OVER_STATUS = 2;
    public static final Integer CANCEL_STATUS = 3;
    public static final Integer DEL_STATUS = 4;


    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "订单号")
    private String orderSn;

    @ApiModelProperty(value = "患者 id")
    private Long patientId;

    @ApiModelProperty(value = "医生 id")
    private Long doctorId;


    @ApiModelProperty(value = "创建时间")
    private Date createdAt;


    @ApiModelProperty(value = "更新时间")
    private Date changedAt;

    @ApiModelProperty(value = "诊费")
    private Integer price;

    @ApiModelProperty(value = "会话id(mysql)")
    private Long consultSessionId;

    @ApiModelProperty(value = "会话id(mongo)")
    private String sessionId;


    /**
     * 以下为新加字段
     */
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "医生头像")
    private String headUrl;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者性别")
    private Integer gender;

    @ApiModelProperty(value = "患者年龄")
    private Integer age;

    @ApiModelProperty(value = "医院名称")
    private String hospital;

    @ApiModelProperty(value = "问诊状态 0：待支付 1：进行中 2:已结束 3：已取消 4：已删除")
    private Integer status;
}
