package com.drstrong.health.cure.vo.consult;

import com.drstrong.health.common.annotation.Fen2Yuan;
import com.drstrong.health.cure.vo.OrderPayInfoVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 问诊订单分享接口
 * @author xialiang
 * @Description
 * @date Created in 16:12 2021/10/29
 */
@Data
@ApiModel
@Builder
public class ConsultOrderShareVO {

    @ApiModelProperty(value = "发起人")
    private String createdBy;
    //剩余时间
    @ApiModelProperty(value = "剩余时间 单位秒 为负表示已超时")
    private Long timeLeft;
    /**
     * 头像地址
     */
    @ApiModelProperty(value = "头像地址")
    private String headUrl;
    @ApiModelProperty(value = "患者ID")
    private Long ucPatientId;
    //问诊类型   图文问诊
    private String consultType;
    //订单编号
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty("支付状态，1:待支付，2:已支付，3：支付失败，4:支付中 5：订单已关闭 6：退款")
    private Integer payStatus;
    //下单时间
    @ApiModelProperty(value = "下单时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    //应付金额
    @Fen2Yuan
    @ApiModelProperty(value = "实付金额")
    private Integer shouldPayAmount;
    @ApiModelProperty(value = "支付相关信息")
    OrderPayInfoVO orderPayInfoVO;
}
