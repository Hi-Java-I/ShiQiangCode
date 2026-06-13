package com.naiterui.ehp.bs.cms.modules.oms.vo;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bp.support.bean.annotation.Fen2Yuan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author xialiang
 * @Description
 * @date Created in 9:01 2021/9/11
 */
@Data
@Builder
@AllArgsConstructor
@ApiModel("服务包订单")
public class CureServicePackOrderVO {
    public CureServicePackOrderVO() {
    }

    /**
     * 支付状态 待支付
     */
    public static final int PAY_STATUS_TO_BE_PAID = 0;
    /**
     * 支付状态 支付成功
     */
    public static final int PAY_STATUS_SUCCEED = 1;
    /**
     * 支付状态 支付失败
     */
    public static final int PAY_STATUS_FAILED = 2;
    /**
     * 订单状态 待支付
     */
    public static final int ORDER_STATUS_TO_BE_PAID = 0;
    /**
     * 订单状态 已完成
     */
    public static final int ORDER_STATUS_OVER = 1;
    /**
     * 订单状态 已取消
     */
    public static final int ORDER_STATUS_CANCELED = 2;


    /**
     * id
     */
    @ApiModelProperty("id")
    private Long id;
    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    private String orderSn;
    /**
     * 患者id
     */
    @ApiModelProperty("患者id")
    private Long patientId;
    /**
     * 患者用户中心id
     */
    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;
    /**
     * 患者姓名
     */
    @ApiModelProperty("患者姓名")
    private String patientName;
    /**
     * 医生id
     */
    @ApiModelProperty("医生id")
    private Long doctorId;
    /**
     * 医生用户中心id
     */
    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;
    /**
     * 医生名称
     */
    @ApiModelProperty("医生名称")
    private String doctorName;
    /**
     * 价格
     */
    @Fen2Yuan
    @ApiModelProperty("价格")
    private Integer price;
    /**
     * 微信订单号
     */
    @ApiModelProperty("微信订单号")
    private String wxOrderSn;
    /**
     * 订单状态 0 待付款  1 已完成  2 已取消
     */
    @ApiModelProperty("订单状态 0 待付款  1 已完成  2 已取消")
    private Integer orderStatus;
    /**
     * 支付状态  0待支付 1支付成功 2支付失败
     */
    @ApiModelProperty("支付状态  0待支付 1支付成功 2支付失败")
    private Integer payStatus;
    /**
     * 服务包id
     */
    @ApiModelProperty("服务包id")
    private Long packId;
    /**
     * 支付时间
     */
    @ApiModelProperty("支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date payTimeFrom;
    /**
     * 支付时间
     */
    @ApiModelProperty("支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;
    /**
     * 支付时间
     */
    @ApiModelProperty("支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date payTimeTo;
    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date createdAtFrom;
    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date createdAtTo;
    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private Date updateAt;
    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    private Long createdBy;
    /**
     * 更新人
     */
    @ApiModelProperty("更新人")
    private Long updateBy;

    @ApiModelProperty("服务包当前状态")
    private Integer currentStatus;

}
