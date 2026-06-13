package com.naiterui.ehp.bs.recommend.vo.recom;

import com.naiterui.ehp.bs.recommend.json.DecimalConvert;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class MedicineDetail implements Serializable {
    private static final long serialVersionUID = 8357122299301654246L;
    @ApiModelProperty(value = "ID")
    private Long id;
    @ApiModelProperty(value = "编码")
    private String code;
    @ApiModelProperty(value = "药材名称")
    private String name;
    @ApiModelProperty(value = "克数")
    @DecimalConvert
    private BigDecimal gram;
    @ApiModelProperty(value = "每克价格")
    @DecimalConvert
    private BigDecimal gramPrice;
    @ApiModelProperty(value = "饮片剂量克数")
    @DecimalConvert
    private BigDecimal decoctionGram;
    @ApiModelProperty(value = "价格")
    @DecimalConvert
    private BigDecimal price;
    @ApiModelProperty(value = "实付")
    @DecimalConvert
    private BigDecimal realPay;
    /**
     * 退货数量
     */
    @ApiModelProperty(value = "退货数量")
    private Integer returnQuantity;
    /**
     * 退款金额
     */
    @ApiModelProperty(value = "退款金额")
    private BigDecimal returnPrice;
}
