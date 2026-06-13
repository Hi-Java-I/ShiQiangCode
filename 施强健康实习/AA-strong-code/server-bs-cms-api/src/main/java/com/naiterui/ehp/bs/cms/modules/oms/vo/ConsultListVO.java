package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel
public class ConsultListVO {

    @ApiModelProperty("问诊订单id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty("问诊id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long consultId;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("支付订单号")
    private String orderSn;

    @ApiModelProperty("应付金额，单位元")
    private BigDecimal shouldPayAmount;

    @ApiModelProperty("优惠金额，单位元")
    private BigDecimal discountAmount;

    @ApiModelProperty("支付状态，1:待支付，2:已支付，3：支付失败，4:支付中 5：订单已关闭 6：退款")
    private Integer payStatus;

    @ApiModelProperty("支付方式：0微信、1支付宝")
    private Integer payWay;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("支付时间")
    private Date payTime;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("退款时间")
    private Date refundTime;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("取消时间")
    private Date cancelTime;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("结束时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTIme;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("互联网医院id")
    private Integer agencyId;

    @ApiModelProperty("所属互联网医院")
    private String netHospitalName;

    @ApiModelProperty("是否免费：0是、1否")
    private Integer free;

    /**
     * 0待支付：0待支付
     * 5待接诊：5待接诊
     * 22已拒诊：22医生拒诊
     * 1进行中：1进行中
     * 50已结束：2问诊自动结束、21医生主动关闭
     * 51已取消：4医生手动取消、3超时自动取消、23医生超时未接诊
     */
    @ApiModelProperty("问诊状态：0待支付、1进行中、22已拒诊、50已结束、5待接诊、51已取消")
    private Integer orderStatus;

    @ApiModelProperty("问诊状态描述")
    private String orderStatusDesc;

    @ApiModelProperty("流水号")
    private String tradeSn;

    @ApiModelProperty("问诊来源：0：在线问诊  1：预约挂号  12：电话咨询")
    private Integer consultSource;

    @ApiModelProperty("问诊来源：0：在线问诊  1：预约挂号  12：电话咨询")
    private String consultSourceString;

    @ApiModelProperty("0患者发起、1医生发起、2医助发起")
    private Integer creatorType;

    @ApiModelProperty("：0患者发起、1医生发起、2医助发起")
    private String creatorTypeString;

    @ApiModelProperty("1 患者发起、2 宁波有内涵")
    private String channelType;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人姓名")
    private String patientProfileName;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;
}
