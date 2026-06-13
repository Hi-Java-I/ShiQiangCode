package com.drstrong.health.order.model.old.order;

import cn.hutool.core.util.NumberUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Auther: zkp
 * @Date: 2021/7/23
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@ApiModel(value = "SplitChineseOrderVO", description = "中药订单信息")
@NoArgsConstructor
@AllArgsConstructor
public class SplitChineseOrderVO {

    @ApiModelProperty(value = "贴数")
    private Integer postsNum;
    @ApiModelProperty(value = "药品详情")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "小计")
    private Summation summation;

    @ApiModelProperty(value = "商品总额")
    private Integer totalAmount;

    @ApiModelProperty(value = "邮费")
    private BigDecimal freight;

    @ApiModelProperty(value = "实付金额")
    private BigDecimal realPay;

    @ApiModelProperty(value = "订单备注")
    private String remark;


    public BigDecimal getRealPay() {
        return null != realPay ? NumberUtil.div(String.valueOf(realPay), String.valueOf(100), 2) : null;
    }

    public BigDecimal getFreight() {
        return null != freight ? NumberUtil.div(String.valueOf(freight), String.valueOf(100), 2) : null;
    }

}
