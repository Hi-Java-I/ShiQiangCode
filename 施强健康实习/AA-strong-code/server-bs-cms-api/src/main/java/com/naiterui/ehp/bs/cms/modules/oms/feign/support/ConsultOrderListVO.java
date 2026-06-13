package com.naiterui.ehp.bs.cms.modules.oms.feign.support;

import com.alibaba.excel.annotation.ExcelProperty;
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
public class ConsultOrderListVO {

    @ApiModelProperty("问诊订单id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty("问诊id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long consultId;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("应付金额，单位元")
    private BigDecimal shouldPayAmount;

    @ApiModelProperty("优惠金额，单位元")
    private BigDecimal discountAmount;

    @ApiModelProperty("支付状态，1:待支付，2:已支付，3：支付失败，4:支付中 5：订单已关闭 6：退款")
    private Integer payStatus;
    //***************************为导出excel新增的字段
    /**
     * 支付状态(0:未支付,1:已支付,2:退款)
     */
    @ExcelProperty(value = "支付状态", index = 8 )
    private String payStatusStr;
    @ExcelProperty(value = "订单状态", index = 7 )
    private String statusStr;
    //****************************

    @ApiModelProperty("支付方式：0微信、1支付宝")
    private Integer payWay;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("支付时间")
    private Date payTime;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("取消时间")
    private Date cancelTime;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("所属互联网医院")
    private String netHospitalName;

    /**
     * 其实是问诊的状态,3自动取消和4医生主动取消统一为5已取消
     */
    @ApiModelProperty("订单状态：0待支付、1进行中、2已结束、5已取消")
    private Integer orderStatus;

    @ApiModelProperty("流水号")
    private String tradeSn;

    @ApiModelProperty("问诊来源：0：在线问诊  1：预约挂号")
    private Integer consultSource;

    @ApiModelProperty("问诊来源：0：在线问诊  1：预约挂号")
    private String consultSourceString;

    @ApiModelProperty("0患者发起、1医生发起、2医助发起")
    private Integer creatorType;

    @ApiModelProperty("：0患者发起、1医生发起、2医助发起")
    private String creatorTypeString;
}
