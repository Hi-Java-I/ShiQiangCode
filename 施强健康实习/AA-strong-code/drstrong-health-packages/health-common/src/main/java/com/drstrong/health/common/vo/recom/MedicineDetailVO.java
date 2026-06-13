package com.drstrong.health.common.vo.recom;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class MedicineDetailVO implements Serializable {

    private static final long serialVersionUID = -5933648344089540440L;

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "编码")
    private String code;

    @ApiModelProperty(value = "药材名称")
    private String name;

    @ApiModelProperty(value = "克数")
    private BigDecimal gram;

    @ApiModelProperty(value = "每克价格")
    private BigDecimal gramPrice;

    @ApiModelProperty(value = "饮片剂量克数")
    private BigDecimal decoctionGram;

    @ApiModelProperty(value = "价格")
    private BigDecimal price;

    @ApiModelProperty(value = "实付")
    private BigDecimal realPay;

    @ApiModelProperty(value = "退货数量")
    private Integer returnQuantity;

    @ApiModelProperty(value = "退款金额")
    private BigDecimal returnPrice;
}
