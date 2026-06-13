package com.naiterui.ehp.bs.cms.modules.recommend.vo.sub;

import com.naiterui.ehp.bs.cms.common.json.DecimalConvert;
import com.naiterui.ehp.bs.cms.common.json.Fen2Yuan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "药品详情")
public class MedicineDetail {

    @ApiModelProperty(value = "ID")
    private Long id;
    @ApiModelProperty(value = "编码")
    private String code;
    @ApiModelProperty(value = "药材名称")
    private String name;
    @ApiModelProperty(value = "克数")
    @DecimalConvert
    private BigDecimal gram;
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
    
    @ApiModelProperty("应退金额(元)")
    private BigDecimal shouldRefund;
}
