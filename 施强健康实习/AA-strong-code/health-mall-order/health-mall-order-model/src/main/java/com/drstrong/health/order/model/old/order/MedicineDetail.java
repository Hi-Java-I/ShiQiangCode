package com.drstrong.health.order.model.old.order;

import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoExtendVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "MedicineDetail", description = "中药药材信息")
public class MedicineDetail implements Serializable {
    private static final long serialVersionUID = 431887362314223078L;
    @ApiModelProperty(value = "ID")
    private Long id;
    @ApiModelProperty(value = "编码")
    private String code;
    @ApiModelProperty(value = "药材名称")
    private String name;
    @ApiModelProperty(value = "药材数量")
    private Integer quantity;
    @ApiModelProperty(value = "价格")
    private BigDecimal price;
    @ApiModelProperty(value = "实付")
    private BigDecimal realPay;
    /**
     * 退货数量
     */
    @ApiModelProperty(value = "退货数量")
    private Integer returnQuantity;
    /**
     * 退款金额
     */
    @ApiModelProperty(value = "实退金额（元）")
    private BigDecimal returnPrice;

    @ApiModelProperty("应退金额(元)")
    private BigDecimal shouldRefund;

    @ApiModelProperty("医生id")
    private Long doctorId;


    public void createByChineseSkuInfoExtendVO(ChineseSkuInfoExtendVO chineseSkuInfoExtendVO, BigDecimal price){
        this.id = chineseSkuInfoExtendVO.getMedicineId();
        this.code = chineseSkuInfoExtendVO.getMedicineCode();
        this.name = chineseSkuInfoExtendVO.getSkuName();
        this.price = price;
    }

    public BigDecimal getPrice() {
        return null != price ? price : BigDecimal.ZERO;
    }

    public Integer getQuantity() {
        return null != quantity ? quantity : 0;
    }
}
