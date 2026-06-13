package com.drstrong.health.order.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Auther: zkp
 * @Date: 2021/7/13
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "MallSettlementChineseVO", description = "中药结算页详情" )
public class MallSettlementChineseVO {

    @ApiModelProperty("药库id(供应商 id)")
    private Long supplierId;

    @ApiModelProperty(value = "中药信息")
    private List<ChineseDetailVO> chineseDetailList;

    @ApiModelProperty(value = "价格 不展示",hidden = true)
    private BigDecimal price;

    @ApiModelProperty(value = "是否存在下架的商品:true存在下架，false不存在下架")
    private Boolean hasCanNotUp = Boolean.FALSE;

    @ApiModelProperty(value = "此处方：未上架不可下单的药品名称,按照、分隔,hasCanNotUp=true 时有值", hidden = true)
    private String canNotUpMedicineName;

    @ApiModelProperty(value = "是否没有库存不足的药品,true=没有,可以下单,false=存在库存不足,不能下单", hidden = true)
    private Boolean isCanStock = Boolean.FALSE;

    @ApiModelProperty(value = "此处方：没有库存的药品名称,按照、分隔,isCanStock=false 时有值", hidden = true)
    private String notStockMedicineName;

    @ApiModelProperty(value = "是否可以下单:true可以下单，false不可下单")
    private Boolean isCanOrder = Boolean.TRUE;

    /**
     * mall运费总价
     */
    @ApiModelProperty(value = "当前供应商运费")
    private BigDecimal deliveryTotalAmount;
}
